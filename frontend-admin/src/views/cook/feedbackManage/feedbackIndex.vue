<template>
  <div>
    <div class="page-header">
      <h2>📝 反馈管理</h2>
    </div>
    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background-color: #e6f7ff;">📊</div>
        <div class="stat-info">
          <h4>{{ statInfo.total }}</h4>
          <p>总反馈</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background-color: #fff7e6;">⏳</div>
        <div class="stat-info">
          <h4>{{ statInfo.processingCount }}</h4>
          <p>待处理</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background-color: #f6ffed;">✅</div>
        <div class="stat-info">
          <h4>{{ statInfo.resolvedCount }}</h4>
          <p>已回复</p>
        </div>
      </div>
    </div>
    <!-- 工具栏 -->
    <div class="toolbar">
      <input type="text" v-model="searchParams.keyword" class="search-input" placeholder="搜索反馈内容、用户...">
      <select v-model="searchParams.status" class="select-box" style="width: 120px;">
        <option value="">全部状态</option>
        <option value="processing">待处理</option>
        <option value="resolved">已回复</option>
      </select>
      <button class="btn btn-default" @click="debouncedHandleSearch" :loading="searchLoading">🔍 搜索</button>
      <button class="btn btn-default" @click="handleReset">重置</button>
    </div>
    <!-- 列表表格 -->
    <div class="table-card">
      <el-table :data="feedbackList" style="width: 100%" v-loading="tableLoading" element-loading-text="数据加载中..." element-loading-background="rgba(255,255,255,0.7)">
        <!-- 反馈内容 -->
        <el-table-column prop="content" label="反馈内容" min-width="200">
          <template #default="{ row }">
            <div class="content-preview">{{ row.content }}</div>
          </template>
        </el-table-column>
        <!-- 反馈用户 -->
        <el-table-column prop="userNickname" label="反馈用户" width="120" />
        <!-- 联系方式 -->
        <el-table-column prop="contact" label="联系方式" width="130">
          <template #default="{ row }">
            <span>{{ row.contact || '-' }}</span>
          </template>
        </el-table-column>
        <!-- 类型 -->
        <el-table-column prop="type" label="类型" width="110">
          <template #default="{ row }">
            <span :class="['tag', typeTagClass(row.type)]">{{ typeMap[row.type] || '其他' }}</span>
          </template>
        </el-table-column>
        <!-- 状态 -->
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <div v-if="row.status === 'processing'" class="status status-pending">
              <span class="status-dot"></span>待处理
            </div>
            <div v-else class="status status-published">
              <span class="status-dot"></span>已回复
            </div>
          </template>
        </el-table-column>
        <!-- 提交时间 -->
        <el-table-column prop="createdAt" label="提交时间" width="170">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <!-- 操作 -->
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <button class="btn-link" style="margin-right: 5px;" @click="openDetail(row)">详情</button>
            <button v-if="row.status !== 'resolved'" class="btn-link success" @click="openReply(row)">回复</button>
          </template>
        </el-table-column>
      </el-table>
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination background layout="total, prev, pager, next" :total="pagination.total"
          :page-size="pagination.pageSize" :current-page="pagination.pageNum"
          @current-change="handleCurrentChange" />
      </div>
    </div>
    <!-- 详情弹窗 -->
    <el-dialog style="border-radius: 12px;" align-center v-model="detailVisible" title="反馈详情" width="600px" destroy-on-close>
      <div class="detail-grid" v-if="currentRow">
        <div class="detail-section">
          <div class="detail-label">反馈用户</div>
          <div class="detail-value">{{ currentRow.userNickname }}</div>
        </div>
        <div class="detail-section">
          <div class="detail-label">联系方式</div>
          <div class="detail-value">{{ currentRow.contact || '-' }}</div>
        </div>
      </div>
      <div class="detail-grid" v-if="currentRow">
        <div class="detail-section">
          <div class="detail-label">反馈类型</div>
          <div class="detail-value">
            <span :class="['tag', typeTagClass(currentRow.type)]">{{ typeMap[currentRow.type] || '其他' }}</span>
          </div>
        </div>
        <div class="detail-section">
          <div class="detail-label">反馈状态</div>
          <div class="detail-value">
            <span v-if="currentRow.status === 'processing'" style="color: #fa8c16;">待处理</span>
            <span v-else style="color: #52c41a;">已回复</span>
          </div>
        </div>
      </div>
      <div class="detail-section" v-if="currentRow">
        <div class="detail-label">反馈内容</div>
        <div class="detail-value content-box">{{ currentRow.content }}</div>
      </div>
      <div class="detail-section" v-if="currentRow?.images?.length">
        <div class="detail-label">反馈图片</div>
        <div class="detail-images">
          <img v-for="(img, idx) in currentRow.images" :key="idx" :src="baseUrl + img" class="detail-img" />
        </div>
      </div>
      <div class="detail-section" v-if="currentRow?.replyContent">
        <div class="detail-label">回复内容</div>
        <div class="detail-value content-box">{{ currentRow.replyContent }}</div>
      </div>
      <div class="detail-grid" v-if="currentRow">
        <div class="detail-section">
          <div class="detail-label">提交时间</div>
          <div class="detail-value">{{ formatDate(currentRow.createdAt) }}</div>
        </div>
        <div class="detail-section">
          <div class="detail-label">回复时间</div>
          <div class="detail-value">{{ currentRow.repliedAt ? formatDate(currentRow.repliedAt) : '-' }}</div>
        </div>
      </div>
      <template #footer>
        <button class="btn btn-default" @click="detailVisible = false">关闭</button>
      </template>
    </el-dialog>
    <!-- 回复弹窗 -->
    <el-dialog style="border-radius: 12px;" align-center v-model="replyVisible" title="回复反馈" width="550px" destroy-on-close>
      <div class="detail-section" v-if="currentRow">
        <div class="detail-label">反馈内容</div>
        <div class="detail-value content-box">{{ currentRow.content }}</div>
      </div>
      <div class="detail-section">
        <div class="detail-label">回复内容</div>
        <textarea v-model="replyForm.replyContent" class="form-textarea" rows="5" placeholder="请输入回复内容" />
      </div>
      <template #footer>
        <button class="btn btn-default" @click="replyVisible = false">取消</button>
        <button class="btn btn-primary" style="margin-left: 10px;" @click="submitReply">提交回复</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { useDebounceFn } from '@vueuse/core'
import { feedbacks, handleFeedback, feedbackDetail } from '@/api/feedback'
import { uploadMediaInfo } from '@/api/recipes'
import { dayjs } from 'element-plus'
import { ElMessage } from 'element-plus'

const baseUrl = import.meta.env.VITE_APP_BASE_API

// 类型映射
const typeMap: Record<string, string> = {
  bug: '功能异常',
  experience: '体验问题',
  report: '内容举报',
  suggestion: '功能建议',
  other: '其他',
}

// 类型标签样式
const typeTagClass = (type: string) => {
  const map: Record<string, string> = {
    bug: 'tag-red',
    experience: 'tag-orange',
    report: 'tag-purple',
    suggestion: 'tag-blue',
  }
  return map[type] || ''
}

// 统计信息
const statInfo = ref({ total: 0, processingCount: 0, resolvedCount: 0 })

// 分页
const pagination = ref({ pageNum: 1, pageSize: 5, total: 0 })

// 搜索条件
const searchParams = ref({ keyword: '', status: '' })

// 反馈列表
const feedbackList = ref<any[]>([])
const tableLoading = ref(false)
const searchLoading = ref(false)

// 获取列表
const fetchList = async () => {
  tableLoading.value = true
  try {
    const res = await feedbacks({
      ...searchParams.value,
      page: pagination.value.pageNum,
      pageSize: pagination.value.pageSize,
    })
    if (res.code === 200) {
      feedbackList.value = res.data.items
      pagination.value.total = res.data.total
      statInfo.value = {
        total: res.data.total || 0,
        processingCount: res.data.totalUnreadCount ?? 0,
        resolvedCount: (res.data.total || 0) - (res.data.totalUnreadCount ?? 0),
      }
    } else {
      ElMessage.error(res.msg)
    }
  } finally {
    tableLoading.value = false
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
  pagination.value.pageNum = 1
  searchParams.value = { keyword: '', status: '' }
  fetchList()
}

const handleCurrentChange = (page: number) => {
  pagination.value.pageNum = page
  fetchList()
}

const formatDate = (date: string) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 当前选中行
const currentRow = ref<any>(null)

// 详情弹窗
const detailVisible = ref(false)

const openDetail = async (row: any) => {
  const res = await feedbackDetail(row.id)
  if (res.code === 200) {
    const data = res.data
    const imageUrls = await Promise.all(
      (data.mediaIds || []).map(async (mediaId: number) => {
        try {
          const r = await uploadMediaInfo(mediaId)
          return r.data?.url
        } catch {
          return ''
        }
      })
    )
    currentRow.value = { ...data, images: imageUrls.filter(Boolean) }
    detailVisible.value = true
  } else {
    ElMessage.error(res.msg)
  }
}

// 回复弹窗
const replyVisible = ref(false)
const replyForm = ref({ replyContent: '' })

const openReply = (row: any) => {
  currentRow.value = row
  replyForm.value = { replyContent: '' }
  replyVisible.value = true
}

const submitReply = async () => {
  if (!replyForm.value.replyContent.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  const res = await handleFeedback(currentRow.value.id, {
    replyContent: replyForm.value.replyContent,
    status: 'resolved',
  })
  if (res.code === 200) {
    ElMessage.success('回复成功')
    replyVisible.value = false
    fetchList()
  } else {
    ElMessage.error(res.msg)
  }
}
</script>

<style lang="scss" scoped>
.content-preview {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 260px;
}

.table-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

.tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;

  .status-dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
  }
}

.status-pending {
  color: #fa8c16;

  .status-dot {
    background: #fa8c16;
  }
}

.status-published {
  color: #52c41a;

  .status-dot {
    background: #52c41a;
  }
}

.detail-section {
  margin-bottom: 16px;
}

.detail-label {
  font-weight: 600;
  color: #606266;
  margin-bottom: 6px;
  font-size: 13px;
}

.detail-value {
  color: #333;
}

.content-box {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 6px;
  word-break: break-all;
  color: #606266;
}

.detail-images {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.detail-img {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid #ebeef5;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.form-textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  font-size: 14px;
  resize: vertical;
  outline: none;

  &:focus {
    border-color: #409eff;
  }
}
</style>
