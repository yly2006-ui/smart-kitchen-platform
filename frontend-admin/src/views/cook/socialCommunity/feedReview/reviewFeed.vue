<template>
    <div>
        <div class="page-header">
            <h2>📝 动态审核</h2>
        </div>
        <div class="toolbar">
            <input type="text" class="search-input" v-model="searchParams.keyword" placeholder="搜索用户名、动态内容...">
            <select class="select-box" v-model="searchParams.status">
                <option value="">全部状态</option>
                <option value="pending">待审核</option>
                <option value="published">已通过</option>
                <option value="rejected">已驳回</option>
            </select>
            <button class="btn btn-default" @click="debouncedHandleSearch" :loading="searchLoading">🔍 搜索</button>
            <button class="btn btn-default" @click="handleReset">重置</button>
        </div>

        <div class="post-list" v-loading="tableLoading" element-loading-text="数据加载中..." element-loading-background="rgba(255,255,255,0.7)">
            <div v-for="item in postList" :key="item.id" :class="['post-card', { rejected: item.status === 'rejected' }]">
                <div class="post-header">
                    <el-avatar :size="40" :src="item.avatarUrl ? baseUrl + item.avatarUrl : ''" :icon="UserFilled" />
                    <div class="post-user-info">
                        <div class="post-username">{{ item.nickname }}</div>
                        <div class="post-time">{{ formatDate(item.createdAt) }} · ID: {{ item.id }}
                        </div>
                    </div>
                    <span :class="['post-status', statusClass(item.status)]">{{ statusLabel(item.status) }}</span>
                </div>
                <div :class="['post-content', { 'rejected-text': item.status === 'rejected' }]">
                    {{ item.content || '[无内容]' }}
                </div>
                <div v-if="item.status === 'rejected'" class="reject-reason-banner">
                    <span class="reject-reason-label">已驳回</span>
                    <span v-if="item.rejectReason">原因：{{ item.rejectReason }}</span>
                    <span v-else>原因：涉嫌违规</span>
                </div>
                <div class="post-images" v-if="item.images && item.images.length">
                    <img v-for="(img, idx) in item.images" :key="idx" :src="baseUrl + img" class="post-img" />
                </div>
                <div v-if="item.tags && item.tags.length">
                    <span v-for="(tag, idx) in item.tags" :key="idx" :class="['post-tag', tagColor(idx)]">🏷️ {{ tag
                        }}</span>
                </div>
                <div class="post-actions">
                    <div class="post-stats">
                        <span>❤️ {{ item.likeCount || 0 }} 点赞</span>
                        <span>💬 {{ item.commentCount || 0 }} 评论</span>
                    </div>
                    <div class="post-ops">
                        <button class="btn btn-sm btn-default" @click="openDetail(item.id)">详情</button>
                        <button v-if="item.status === 'pending'" class="btn btn-sm btn-success"
                            @click="openApprove(item)">通过</button>
                        <button v-if="item.status === 'pending'" class="btn btn-sm btn-danger"
                            @click="openBlock(item)">驳回</button>

                        <button v-if="item.status === 'rejected'" class="btn btn-sm btn-success"
                            @click="handleRestore(item)">恢复</button>
                    </div>
                </div>
            </div>
        </div>

        <div class="pagination">
            <el-pagination background layout="total, prev, pager, next" :total="pagination.total"
                :page-size="pagination.pageSize" :current-page="pagination.pageNum"
                @current-change="handleCurrentChange"></el-pagination>
        </div>

        <!-- 详情弹窗 -->
        <FeedDetail v-model="detailVisible" :detailData="detailData" @approve="fromDetailApprove"
            @block="fromDetailBlock" />

        <!-- 通过确认弹窗 -->
        <PassDialog v-model="approveVisible" title="审核通过" content1="确定通过该动态审核吗？" content2="通过后该动态将在社区广场公开展示"
            confirmText="确认通过" @passItem="debouncedHandleApprove" />

        <!-- 驳回弹窗 -->
        <RejectFeedDialog v-model="blockVisible" @confirm="debouncedHandleBlockConfirm" />
    </div>
</template>

<script lang="ts" setup>
import { useDebounceFn } from '@vueuse/core'
import { postAudits, postAuditDetail, approvePostAudit, blockPostAudit, restorePostAudit } from '@/api/reviewFeed'
import { blockUser, banUser, removePunishment } from '@/api/users'
import { uploadMediaInfo } from '@/api/recipes'
import { dayjs } from 'element-plus'
import { ElMessage } from 'element-plus'
import PassDialog from '@/components/Cook/PassDialog.vue'
import FeedDetail from '@/components/Cook/FeedDetail.vue'
import RejectFeedDialog from '@/components/Cook/RejectFeedDialog.vue'
import { UserFilled } from '@element-plus/icons-vue'

const baseUrl = import.meta.env.VITE_APP_BASE_API

const searchParams = ref({
    keyword: '',
    status: '',
})

// 分页参数
const pagination = ref({
    pageNum: 1,
    pageSize: 5,
    total: 0,
})

const postList = ref<any[]>([])
const tableLoading = ref(false)
const searchLoading = ref(false)

// 并发限制工具：将数组按批次执行，避免请求过多
const batchRun = async <T, R>(items: T[], fn: (item: T) => Promise<R>, batchSize = 5): Promise<R[]> => {
    const results: R[] = []
    for (let i = 0; i < items.length; i += batchSize) {
        const batch = items.slice(i, i + batchSize)
        const batchResults = await Promise.all(batch.map(fn))
        results.push(...batchResults)
    }
    return results
}

const fetchList = async () => {
    const res = await postAudits({
        ...searchParams.value,
        pageNum: pagination.value.pageNum,
        pageSize: pagination.value.pageSize,
    })
    if (res.code === 200) {
        const rawItems = res.data.items || res.data.records || []
        const list = await batchRun(rawItems, async (item: any) => ({
            ...item,
            tags: parseTags(item.topicsJson),
            images: await fetchImages(item.mediaIdsJson)
        }))
        postList.value = list
        pagination.value.total = res.data.total || 0
    }
}

onMounted(() => {
    fetchList()
})

const handleSearch = async () => {
    searchLoading.value = true
    pagination.value.pageNum = 1
    try {
        await fetchList()
    } finally {
        searchLoading.value = false
    }
}

const debouncedHandleSearch = useDebounceFn(handleSearch, 500)

const handleReset = () => {
    searchParams.value = { keyword: '', status: '' }
    pagination.value = { pageNum: 1, pageSize: 5, total: 0 }
    fetchList()
}

const handleCurrentChange = (page: number) => {
    pagination.value.pageNum = page
    fetchList()
}

// 状态映射
const statusLabel = (s: string) => ({ pending: '待审核', published: '已通过', rejected: '已驳回' }[s] || s)
const statusClass = (s: string) => ({ pending: 'status-pending', published: 'status-published', rejected: 'status-rejected' }[s] || '')

// 标签颜色
const tagColors = ['tag-red', 'tag-blue', 'tag-orange', 'tag-green']
const tagColor = (idx: number) => tagColors[idx % tagColors.length]

const formatDate = (date: string) => {
    if (!date) return '-'
    // 后端返回 GMT+8 时间字符串，dayjs 默认按本地时区解析。这里显式按 GMT+8 解析后转本地显示
    // 如果后端已修复返回东八区时间，dayjs(input) 在 UTC+8 浏览器上会直接显示正确时间
    return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const parseTags = (json: string) => {
    if (!json) return []
    try {
        return JSON.parse(json)
    } catch {
        return []
    }
}

const parseMediaIds = (json: string): string[] => {
    if (!json) return []
    try {
        return JSON.parse(json)
    } catch {
        return []
    }
}

const fetchImages = async (mediaIdsJson: string): Promise<string[]> => {
    const ids = parseMediaIds(mediaIdsJson)
    if (!ids.length) return []
    const results = await Promise.all(
        ids.map(async (id: string) => {
            try {
                const res = await uploadMediaInfo(id)
                return res.data?.url
            } catch {
                return ''
            }
        })
    )
    return results.filter(Boolean)
}

// 详情
const detailVisible = ref(false)
const detailData = ref<any>(null)

const openDetail = async (id: number) => {
    const res = await postAuditDetail(id)
    if (res.code === 200) {
        detailData.value = {
            ...res.data,
            tags: parseTags(res.data.topicsJson),
            images: await fetchImages(res.data.mediaIdsJson)
        }
        detailVisible.value = true
    }
}

// 通过
const approveVisible = ref(false)
const approveItem = ref<any>(null)

const openApprove = (item: any) => {
    approveItem.value = item
    approveVisible.value = true
}

const handleApprove = async () => {
    const res = await approvePostAudit(approveItem.value.id)
    if (res.code === 200) {
        ElMessage.success('审核通过')
        approveVisible.value = false
        fetchList()
    }
}

const debouncedHandleApprove = useDebounceFn(handleApprove, 500)

const fromDetailApprove = async () => {
    detailVisible.value = false
    const res = await approvePostAudit(detailData.value.id)
    if (res.code === 200) {
        ElMessage.success('审核通过')
        fetchList()
    }
}

// 驳回
const blockVisible = ref(false)
const blockItem = ref<any>(null)

const openBlock = (item: any) => {
    blockItem.value = item
    blockVisible.value = true
}

const handleBlockConfirm = async (form: { reason: string; description: string; handleType: string; durationType: string }) => {
    const res = await blockPostAudit(blockItem.value.id, form)
    if (res.code === 200) {
        if (form.handleType === '2') {
            await banUser(blockItem.value.userId, { durationType: form.durationType, reason: form.reason })
        } else if (form.handleType === '3') {
            await blockUser(blockItem.value.userId, { durationType: form.durationType, reason: form.reason })
        }
        ElMessage.success('已驳回')
        fetchList()
    }
}

const debouncedHandleBlockConfirm = useDebounceFn(handleBlockConfirm, 500)

const fromDetailBlock = () => {
    detailVisible.value = false
    blockItem.value = detailData.value
    blockVisible.value = true
}

// 恢复
const handleRestore = async (item: any) => {
    const res = await restorePostAudit(item.id)
    if (res.code === 200) {
        await removePunishment(item.userId)
        ElMessage.success('已恢复')
        fetchList()
    }
}
</script>

<style lang="scss" scoped>
.page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 20px;

    h2 {
        font-size: 20px;
        font-weight: 600;
        color: #333;
    }
}

.toolbar {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 20px;
    flex-wrap: wrap;
}

.search-input {
    padding: 8px 14px;
    border: 1px solid #d9d9d9;
    border-radius: 6px;
    font-size: 14px;
    width: 240px;
    outline: none;
    transition: border-color 0.3s;

    &:focus {
        border-color: #ff6b35;
    }
}

.select-box {
    padding: 8px 14px;
    border: 1px solid #d9d9d9;
    border-radius: 6px;
    font-size: 14px;
    outline: none;
    background: #fff;
    cursor: pointer;
    min-width: 120px;
}

.btn {
    padding: 8px 18px;
    border-radius: 6px;
    font-size: 14px;
    cursor: pointer;
    border: none;
    transition: all 0.3s;
    display: inline-flex;
    align-items: center;
    gap: 6px;
}

.btn-success {
    background: #52c41a;
    color: #fff;

    &:hover {
        background: #45a817;
    }
}

.btn-danger {
    background: #ff4d4f;
    color: #fff;

    &:hover {
        background: #d9363e;
    }
}

.btn-default {
    background: #fff;
    color: #333;
    border: 1px solid #d9d9d9;

    &:hover {
        border-color: #ff6b35;
        color: #ff6b35;
    }
}

.btn-sm {
    padding: 4px 10px;
    font-size: 12px;
}

.post-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.post-card {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

    &.rejected {
        opacity: 0.7;
    }
}

.post-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 14px;
}

.post-header .el-avatar {
    flex-shrink: 0;
    margin-right: 12px;
}

.post-user-info {
    flex: 1;
}

.post-username {
    font-size: 14px;
    font-weight: 600;
    color: #333;
}

.post-time {
    font-size: 12px;
    color: #999;
}

.post-status {
    padding: 3px 10px;
    border-radius: 12px;
    font-size: 12px;
    font-weight: 500;
}

.status-pending {
    background: #fff7e6;
    color: #fa8c16;
}

.status-published {
    background: #f6ffed;
    color: #52c41a;
}

.status-rejected {
    background: #fff1f0;
    color: #ff4d4f;
}

.post-content {
    font-size: 14px;
    color: #333;
    line-height: 1.6;
    margin-bottom: 12px;

    &.rejected-text {
        text-decoration: line-through;
        color: #999;
    }
}

.reject-reason-banner {
    background: #fff1f0;
    border: 1px solid #ffccc7;
    border-radius: 6px;
    padding: 8px 12px;
    margin-bottom: 12px;
    font-size: 13px;
    color: #ff4d4f;
}

.reject-reason-label {
    font-weight: 600;
    margin-right: 8px;
    padding: 1px 6px;
    background: #ff4d4f;
    color: #fff;
    border-radius: 4px;
    font-size: 12px;
}

.post-images {
    display: flex;
    gap: 8px;
    margin-bottom: 12px;
}

.post-img {
    width: 120px;
    height: 90px;
    border-radius: 8px;
    object-fit: cover;
    background: #f0f0f0;
}

.post-tag {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 2px 8px;
    background: #f5f5f5;
    border-radius: 4px;
    font-size: 12px;
    color: #999;
    margin-right: 8px;
}

.post-actions {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-top: 14px;
    padding-top: 14px;
    border-top: 1px solid #f5f5f5;
}

.post-stats {
    display: flex;
    gap: 16px;
    font-size: 13px;
    color: #999;
}

.post-ops {
    display: flex;
    gap: 8px;
}
</style>
