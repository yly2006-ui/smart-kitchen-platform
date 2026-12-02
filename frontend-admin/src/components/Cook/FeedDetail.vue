<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="动态详情" width="600px" destroy-on-close>
        <div class="detail-section" v-if="detailData">
            <div class="detail-label">发布用户</div>
            <div class="detail-value user-info">
                <el-avatar :size="36" :src="detailData.avatarUrl ? baseUrl + detailData.avatarUrl : ''" :icon="UserFilled" />
                <div>
                    <div class="detail-username">{{ detailData.nickname }}</div>
                    <div class="detail-uid">UID: {{ detailData.userId || '-' }}</div>
                </div>
            </div>
        </div>
        <div class="detail-section" v-if="detailData">
            <div class="detail-label">动态内容</div>
            <div class="detail-value">{{ detailData.content }}</div>
        </div>
        <div class="detail-section" v-if="detailData?.images?.length">
            <div class="detail-label">图片/视频</div>
            <div class="detail-images">
                <img v-for="(img, idx) in detailData.images" :key="idx" :src="img" class="detail-img" />
            </div>
        </div>
        <div class="detail-section" v-if="detailData?.tags?.length">
            <div class="detail-label">关联标签</div>
            <div>
                <span v-for="(tag, idx) in detailData.tags" :key="idx" :class="['tag', tagColor(idx)]">{{ tag }}</span>
            </div>
        </div>
        <div class="detail-grid" v-if="detailData">
            <div class="detail-section">
                <div class="detail-label">发布时间</div>
                <div class="detail-value">{{ formatDate(detailData.createdAt) }}</div>
            </div>
            <div class="detail-section">
                <div class="detail-label">审核状态</div>
                <div class="detail-value"><span :class="['post-status', statusClass(detailData.status)]">{{ statusLabel(detailData.status) }}</span></div>
            </div>
            <div class="detail-section">
                <div class="detail-label">点赞数</div>
                <div class="detail-value">{{ detailData.likeCount || 0 }}</div>
            </div>
            <div class="detail-section">
                <div class="detail-label">评论数</div>
                <div class="detail-value">{{ detailData.commentCount || 0 }}</div>
            </div>
        </div>
        <div class="detail-section" v-if="detailData?.status === 'rejected'">
            <div class="detail-label">驳回原因</div>
            <div class="detail-value reject-reason-text">{{ detailData.blockReason || '涉嫌违规' }}</div>
        </div>
        <template #footer>
            <div class="dialog-footer">
                <button class="btn btn-default" style="margin-right: 10px" @click="showDialog = false">关闭</button>
                <button v-if="detailData?.status === 'pending'" class="btn btn-success" style="margin-right: 10px" @click="handleApprove">通过</button>
                <button v-if="detailData?.status === 'pending'" class="btn btn-danger" @click="handleBlock">驳回</button>
            </div>
        </template>
    </el-dialog>
</template>

<script lang="ts" setup>
import dayjs from 'dayjs'
import { UserFilled } from '@element-plus/icons-vue'

const baseUrl = import.meta.env.VITE_APP_BASE_API

const showDialog = defineModel<boolean>()

const props = defineProps<{
    detailData: any
}>()

const emit = defineEmits<{
    approve: []
    block: []
}>()

const handleApprove = () => {
    showDialog.value = false
    emit('approve')
}

const handleBlock = () => {
    showDialog.value = false
    emit('block')
}

// 状态映射
const statusLabel = (s: string) => ({ pending: '待审核', published: '已通过', rejected: '已驳回' }[s] || s)
const statusClass = (s: string) => ({ pending: 'status-pending', published: 'status-published', rejected: 'status-rejected' }[s] || '')

const tagColors = ['tag-red', 'tag-blue', 'tag-orange', 'tag-green']
const tagColor = (idx: number) => tagColors[idx % tagColors.length]

const formatDate = (date: string) => {
    if (!date) return '-'
    // 后端返回 GMT+8 时间字符串，dayjs 默认按本地时区解析，在 UTC+8 浏览器上直接显示正确
    return dayjs(date).format('YYYY-MM-DD HH:mm')
}
</script>

<style lang="scss" scoped>
.detail-section {
    margin-bottom: 20px;
}

.detail-label {
    font-size: 13px;
    color: #999;
    margin-bottom: 6px;
}

.detail-value {
    font-size: 14px;
    color: #333;
}

.user-info {
    display: flex;
    align-items: center;
    gap: 10px;
}

.user-info .el-avatar {
    flex-shrink: 0;
    margin-right: 10px;
}

.detail-username {
    font-weight: 600;
}

.detail-uid {
    font-size: 12px;
    color: #999;
}

.detail-images {
    display: flex;
    gap: 8px;
}

.detail-img {
    width: 140px;
    height: 100px;
    border-radius: 8px;
    object-fit: cover;
    background: #f0f0f0;
}

.detail-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;
}

.tag {
    display: inline-block;
    padding: 2px 8px;
    border-radius: 4px;
    font-size: 12px;
    margin-right: 6px;
    margin-bottom: 4px;
}

.tag-red { background: #fff1f0; color: #ff4d4f; }
.tag-orange { background: #fff7e6; color: #fa8c16; }
.tag-green { background: #f6ffed; color: #52c41a; }
.tag-blue { background: #e6f7ff; color: #1890ff; }

.post-status {
    padding: 3px 10px;
    border-radius: 12px;
    font-size: 12px;
    font-weight: 500;
}
.status-pending { background: #fff7e6; color: #fa8c16; }
.status-published { background: #f6ffed; color: #52c41a; }
.status-rejected { background: #fff1f0; color: #ff4d4f; }

.btn {
    padding: 8px 18px;
    border-radius: 6px;
    font-size: 14px;
    cursor: pointer;
    border: none;
    transition: all 0.3s;
}
.btn-success { background: #52c41a; color: #fff; &:hover { background: #45a817; } }
.btn-danger { background: #ff4d4f; color: #fff; &:hover { background: #d9363e; } }
.btn-default { background: #fff; color: #333; border: 1px solid #d9d9d9; &:hover { border-color: #ff6b35; color: #ff6b35; } }

.reject-reason-text {
    color: #ff4d4f;
    background: #fff1f0;
    padding: 8px 12px;
    border-radius: 6px;
    border: 1px solid #ffccc7;
}

.el-dialog:not(.is-fullscreen) { margin-top: auto !important; }
</style>
