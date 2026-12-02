<template>
  <div>
    <div class="page-header">
      <h2>🚨 举报管理</h2>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background-color: #e6f7ff;">📊</div>
        <div class="stat-info">
          <h4>{{ statInfo.total || 0 }}</h4>
          <p>总举报</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background-color: #fff7e6;">⏳</div>
        <div class="stat-info">
          <h4>{{ statInfo.pending || 0 }}</h4>
          <p>待处理</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background-color: #f6ffed;">✅</div>
        <div class="stat-info">
          <h4>{{ statInfo.resolved || 0 }}</h4>
          <p>已处理</p>
        </div>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="toolbar">
      <select v-model="searchParams.status" class="select-box" style="width: 120px;">
        <option value="">全部状态</option>
        <option value="pending">待处理</option>
        <option value="resolved">已处理</option>
      </select>
      <select v-model="searchParams.targetType" class="select-box" style="width: 130px;">
        <option value="">全部对象</option>
        <option value="recipe">菜谱</option>
        <option value="feed">动态</option>
        <option value="comment">评论</option>
        <option value="user">用户</option>
      </select>
      <button class="btn btn-default" @click="debouncedHandleSearch" :loading="searchLoading">🔍 搜索</button>
      <button class="btn btn-default" @click="handleReset">重置</button>
    </div>

    <!-- 表格 -->
    <div class="table-card">
      <el-table :data="reportList" style="width: 100%" table-layout="auto" v-loading="tableLoading"
        element-loading-text="数据加载中..." element-loading-background="rgba(255,255,255,0.7)">
        <el-table-column prop="reporterNickname" label="举报人" min-width="100" />
        <el-table-column label="举报对象" min-width="90">
          <template #default="{ row }">
            <span :class="['tag', targetTypeTagClass(row.targetType)]">
              {{ targetTypeMap[row.targetType] || row.targetType }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="原因类型" min-width="100">
          <template #default="{ row }">
            <span :class="['tag', reasonTagClass(row.reasonType)]">
              {{ getReasonTypeLabel(row.reasonType) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="举报原因" min-width="120">
          <template #default="{ row }">
            <span class="text-ellipsis">{{ row.reason || "无" }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" min-width="80">
          <template #default="{ row }">
            <div v-if="row.status === 'pending'" class="status status-pending">
              <span class="status-dot"></span>待处理
            </div>
            <div v-else class="status status-resolved">
              <span class="status-dot"></span>已处理
            </div>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" min-width="150">
          <template #default="{ row }">
            {{ row.createdAt ? dayjs(row.createdAt).format("YYYY-MM-DD HH:mm:ss") : "" }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <button class="btn-link" @click="openDetail(row)">查看</button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination background v-model:current-page="pagination.pageNum" :page-size="pagination.pageSize"
          :total="pagination.total" layout="total, prev, pager, next" @current-change="fetchList" />
      </div>
    </div>

    <!-- 查看详情 & 处理举报 -->
    <el-dialog style="border-radius: 12px;" align-center v-model="detailVisible" title="举报详情" width="680px"
      destroy-on-close>
      <div class="detail-body">
        <div style="margin-right: 10px;">
          <div class="detail-section">
          <div class="detail-label">举报信息</div>
          <div class="content-box">
            <p><strong>举报人：</strong>{{ currentRow.reporterNickname }}</p>
            <p><strong>举报对象：</strong>
              <template
                v-if="currentRow.targetName && (currentRow.targetType === 'recipe' || currentRow.targetType === 'user')">
                {{ currentRow.targetName }}的<span :class="['tag', targetTypeTagClass(currentRow.targetType)]">{{
                  targetTypeMap[currentRow.targetType] || '' }}</span>
              </template>
              <template v-else-if="currentRow.targetName">
                <span :class="['tag', targetTypeTagClass(currentRow.targetType)]">{{
                  targetTypeMap[currentRow.targetType] || '' }}</span>
              </template>
              <template v-else>
                {{ targetTypeMap[currentRow.targetType] || currentRow.targetType }} #{{ currentRow.targetId }}
              </template>
            </p>
            <p>
              <strong>举报原因：</strong>
              <span :class="['tag', reasonTagClass(currentRow.reasonType)]">
                {{ getReasonTypeLabel(currentRow.reasonType) }}
              </span>
              <span class="ml-8">{{ currentRow.reason || "无" }}</span>
            </p>
            <p><strong>状态：</strong>
              <span v-if="currentRow.status === 'pending'" class="status-pending">待处理</span>
              <span v-else class="status-resolved">已处理</span>
            </p>
            <div v-if="currentRow.status !== 'pending' && currentRow.handleResult">
              <p><strong>处理结果：</strong>{{ currentRow.handleResult }}</p>
              <p><strong>处理时间：</strong>{{ currentRow.handledAt ? dayjs(currentRow.handledAt).format('YYYY-MM-DD HH:mm:ss') : '-' }}</p>
            </div>
          </div>
        </div>

        <div class="detail-divider"></div>
        <ReportTargetDetail v-if="detailVisible" :report-id="currentRow.id" :embedded="true" />

        <div v-if="currentRow.status === 'pending'" class="detail-section">
          <div class="handle-choice">
            <button class="btn btn-default" style="width:48%;" @click="goResolve">未发现违规</button>
            <button class="btn btn-danger" style="width:48%; margin-left:4%;" @click="goReject">发现违规</button>
          </div>
        </div>
        </div>
      </div>
    </el-dialog>

    <!-- 未发现违规：填写处理结果 -->
    <el-dialog style="border-radius: 12px;" align-center v-model="resolveVisible" title="处理结果" width="480px"
      destroy-on-close>
      <div class="detail-section">
        <textarea v-model="resolveForm.handleResult" class="form-textarea" rows="4" placeholder="请输入处理结果说明" />
      </div>
      <template #footer>
        <button class="btn btn-default" @click="resolveVisible = false">取消</button>
        <button class="btn btn-primary" style="margin-left: 10px;" :disabled="resolveLoading"
          @click="submitResolve">确认</button>
      </template>
    </el-dialog>

    <!-- 发现违规：处罚方式选择 -->
    <el-dialog style="border-radius: 12px;" align-center v-model="penaltyVisible" title="选择处罚方式" width="480px"
      destroy-on-close>
      <div class="detail-section">
        <div class="penalty-options">
          <div v-for="opt in currentPenaltyOptions" :key="opt.value"
            :class="['penalty-option', { selected: selectedPenalty === opt.value }]"
            @click="selectedPenalty = opt.value">
            <div class="penalty-title">{{ opt.label }}</div>
          </div>
        </div>
        <!-- 禁言/封禁参数表单 -->
        <template v-if="showPenaltyForm">
          <div class="penalty-form">
            <div class="form-group">
              <label>时长</label>
              <select v-model="penaltyDuration" class="form-select">
                <option value="SEVEN_DAYS">7天</option>
                <option value="THIRTY_DAYS">30天</option>
                <option value="NINETY_DAYS">90天</option>
                <option value="PERMANENT">永久</option>
              </select>
            </div>
            <div class="form-group">
              <label>原因</label>
              <textarea v-model="penaltyReason" class="form-textarea" rows="3" placeholder="请输入原因"></textarea>
            </div>
          </div>
        </template>
      </div>
      <template #footer>
        <button class="btn btn-default" @click="penaltyVisible = false">取消</button>
        <button class="btn btn-danger" style="margin-left: 10px;" :disabled="confirmPenaltyDisabled"
          @click="confirmPenalty">确认</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { useDebounceFn } from '@vueuse/core'
import { ref, reactive, computed, onMounted } from "vue";
import dayjs from "dayjs";
import { adminReports, adminReportDetail, handleReport, deleteCommentAdmin, blockPost } from "@/api/reports";
import { blockRecipe } from "@/api/reviewRcipes";
import { blockUser, banUser } from "@/api/users";
import { ElMessage } from "element-plus";
import ReportTargetDetail from "@/components/Cook/ReportTargetDetail.vue";

const targetTypeMap: Record<string, string> = {
  recipe: "菜谱",
  feed: "动态",
  post: "动态",
  comment: "评论",
  user: "用户",
};

const reasonTypeMap: Record<string, string> = {
  spam: "垃圾广告",
  harassment: "人身攻击",
  fake: "不实信息",
  porn: "色情低俗",
  violence: "违法违规",
  copyright: "涉嫌侵权",
  other: "其他",
};

// 历史数据兼容：中文 reasonType → 英文 key
const cnToEnMap: Record<string, string> = {
  "垃圾广告": "spam",
  "不实信息": "fake",
  "涉嫌侵权": "copyright",
  "色情低俗": "porn",
  "违法违规": "violence",
  "人身攻击": "harassment",
  "其他": "other",
};
const normalizeReasonType = (type: string) => cnToEnMap[type] || type;

const getReasonTypeLabel = (type: string) => {
  const key = normalizeReasonType(type);
  return reasonTypeMap[key] || type;
};

const reasonTagClass = (type: string) => {
  const map: Record<string, string> = {
    spam: "tag-orange",
    harassment: "tag-red",
    fake: "tag-purple",
    porn: "tag-red",
    violence: "tag-red",
    copyright: "tag-blue",
    other: "tag-gray",
  };
  return map[normalizeReasonType(type)] || "";
};

const targetTypeTagClass = (type: string) => {
  const map: Record<string, string> = {
    recipe: "tag-blue",
    feed: "tag-orange",
    post: "tag-orange",
    comment: "tag-purple",
    user: "tag-green",
  };
  return map[type] || "tag-gray";
};

// 统计
const statInfo = reactive({ total: 0, pending: 0, resolved: 0 });

// 分页
const pagination = reactive({ pageNum: 1, pageSize: 5, total: 0 });

// 搜索参数
const searchParams = reactive({ status: "", targetType: "" });

// 表格
const reportList = ref<any[]>([]);
const tableLoading = ref(false);
const searchLoading = ref(false);

// 处罚方式选择弹窗
const penaltyVisible = ref(false);
const selectedPenalty = ref(0);
// 禁言/封禁参数
const penaltyDuration = ref("SEVEN_DAYS");
const penaltyReason = ref("");

// 当前处罚选项（根据 targetType 动态）
const penaltyOptionsMap: Record<string, { label: string; value: number }[]> = {
  user: [
    { label: '禁言用户', value: 1 },
    { label: '封禁用户', value: 2 },
  ],
  comment: [
    { label: '标记违规', value: 1 },
    { label: '标记违规 + 禁言用户', value: 2 },
    { label: '标记违规 + 封禁用户', value: 3 },
  ],
  recipe: [
    { label: '下架菜谱', value: 1 },
    { label: '下架菜谱 + 禁言用户', value: 2 },
    { label: '下架菜谱 + 封禁用户', value: 3 },
  ],
  feed: [
    { label: '屏蔽动态', value: 1 },
    { label: '屏蔽动态 + 禁言用户', value: 2 },
    { label: '屏蔽动态 + 封禁用户', value: 3 },
  ],
  post: [
    { label: '屏蔽动态', value: 1 },
    { label: '屏蔽动态 + 禁言用户', value: 2 },
    { label: '屏蔽动态 + 封禁用户', value: 3 },
  ],
};

const currentPenaltyOptions = computed(() => {
  return penaltyOptionsMap[currentRow.value.targetType] || [];
});

// 是否展开禁言/封禁参数表单
const showPenaltyForm = computed(() => {
  const row = currentRow.value;
  if (row.targetType === 'user') return selectedPenalty.value === 1 || selectedPenalty.value === 2;
  return selectedPenalty.value === 2 || selectedPenalty.value === 3;
});

// 确认按钮禁用条件
const confirmPenaltyDisabled = computed(() => {
  if (!selectedPenalty.value) return true;
  return false;
});

// 已处理弹窗（通用）
const resolveVisible = ref(false);
const resolveLoading = ref(false);
const resolveForm = reactive({ handleResult: "" });

// 当前行数据
const currentRow = ref<any>({});

// 查看详情弹窗
const detailVisible = ref(false);

// 获取列表
const fetchList = async () => {
  tableLoading.value = true;
  try {
    const status = searchParams.status || undefined;
    const targetType = searchParams.targetType || undefined;

    if (targetType === 'feed') {
      // 动态类型需同时查询 feed 和 post（targetTypeMap 中两者都映射为"动态"）
      const [resFeed, resPost] = await Promise.all([
        adminReports({ status, targetType: 'feed', page: pagination.pageNum, pageSize: pagination.pageSize }),
        adminReports({ status, targetType: 'post', page: pagination.pageNum, pageSize: pagination.pageSize }),
      ]);

      const dataFeed = resFeed.data || {};
      const dataPost = resPost.data || {};
      const itemsFeed = dataFeed.items || dataFeed.records || [];
      const itemsPost = dataPost.items || dataPost.records || [];

      // 合并并按 createdAt 降序排列
      const merged = [...itemsFeed, ...itemsPost].sort((a, b) => {
        const timeA = a.createdAt ? new Date(a.createdAt).getTime() : 0;
        const timeB = b.createdAt ? new Date(b.createdAt).getTime() : 0;
        return timeB - timeA;
      });

      // 只取 pageSize 条
      reportList.value = merged.slice(0, pagination.pageSize);
      pagination.total = (dataFeed.total || 0) + (dataPost.total || 0);
      statInfo.total = pagination.total;
      statInfo.pending = (dataFeed.totalUnreadCount ?? 0) + (dataPost.totalUnreadCount ?? 0);
      statInfo.resolved = Math.max(0, pagination.total - statInfo.pending);
    } else {
      const res = await adminReports({
        status,
        targetType,
        page: pagination.pageNum,
        pageSize: pagination.pageSize,
      });
      const data = res.data || {};
      reportList.value = data.items || data.records || [];
      pagination.total = data.total || 0;
      statInfo.total = data.total || 0;
      statInfo.pending = data.totalUnreadCount ?? 0;
      statInfo.resolved = Math.max(0, (data.total || 0) - (data.totalUnreadCount ?? 0));
    }
  } catch {
    ElMessage.error("获取举报列表失败");
  } finally {
    tableLoading.value = false;
  }
};

// 搜索
const handleSearch = async () => {
  searchLoading.value = true;
  pagination.pageNum = 1;
  try {
    await fetchList();
  } finally {
    searchLoading.value = false;
  }
};

const debouncedHandleSearch = useDebounceFn(handleSearch, 500)

// 重置
const handleReset = () => {
  searchParams.status = "";
  searchParams.targetType = "";
  pagination.pageNum = 1;
  fetchList();
};

// 打开详情弹窗
const openDetail = async (row: any) => {
  currentRow.value = { ...row };
  detailVisible.value = true;
  // 拉取完整举报详情以获取 handleResult / handledAt
  try {
    const res: any = await adminReportDetail(row.id);
    const detail = res?.data ?? res ?? {};
    currentRow.value.handleResult = detail.handleResult || currentRow.value.handleResult;
    currentRow.value.handledAt = detail.handledAt || currentRow.value.handledAt;
  } catch { /* 使用列表数据兜底 */ }
};

// 选择"未发现违规" → 关闭详情弹窗，打开处理结果弹窗
const goResolve = () => {
  detailVisible.value = false;
  resolveForm.handleResult = "";
  resolveVisible.value = true;
};

// 选择"发现违规" → 关闭详情弹窗，打开处罚选择弹窗
const goReject = () => {
  detailVisible.value = false;
  selectedPenalty.value = 0;
  penaltyDuration.value = "SEVEN_DAYS";
  penaltyReason.value = "";
  penaltyVisible.value = true;
};

// 确认处罚方式：一次性调用所有 API
const confirmPenalty = async () => {
  if (!selectedPenalty.value) return;
  penaltyVisible.value = false;

  const row = currentRow.value;
  const type = row.targetType;
  const needMute = (type === 'user' && selectedPenalty.value === 1) || selectedPenalty.value === 2;
  const needBan = (type === 'user' && selectedPenalty.value === 2) || selectedPenalty.value === 3;
  const userId = type === 'user'
    ? String(row.targetId)
    : String(row.targetUserId);

  const parts: string[] = [];
  let hasError = false;

  // 1. 内容处罚
  if (type === 'comment') {
    try {
      await deleteCommentAdmin(Number(row.targetId));
      parts.push('评论已标记为违规');
    } catch {
      ElMessage.error('标记违规失败');
      hasError = true;
    }
  } else if (type === 'recipe') {
    try {
      await blockRecipe(String(row.targetId), penaltyReason.value || '违规下架');
      parts.push('菜谱已下架');
    } catch {
      ElMessage.error('下架菜谱失败');
      hasError = true;
    }
  } else if (type === 'feed' || type === 'post') {
    try {
      await blockPost(Number(row.targetId), penaltyReason.value || '违规屏蔽');
      parts.push('动态已屏蔽');
    } catch {
      ElMessage.error('屏蔽动态失败');
      hasError = true;
    }
  }

  // 2. 用户处罚
  if (!hasError && (needMute || needBan)) {
    try {
      if (needMute) {
        await blockUser(userId, { durationType: penaltyDuration.value, reason: penaltyReason.value });
        parts.push(`用户已禁言${penaltyDuration.value}`);
      } else {
        await banUser(userId, { durationType: penaltyDuration.value, reason: penaltyReason.value });
        parts.push(`用户已封禁${penaltyDuration.value}`);
      }
    } catch {
      ElMessage.error(`${needMute ? '禁言' : '封禁'}用户失败`);
      hasError = true;
    }
  }

  // 3. 标记举报为已处理
  if (!hasError) {
    const handleResult = parts.join('，') + '：' + (penaltyReason.value || '违规');
    await handleReport(row.id, { status: 'resolved', handleResult });
    ElMessage.success('举报已处理');
    fetchList();
  }
};

// 提交已处理
const submitResolve = async () => {
  resolveLoading.value = true;
  try {
    await handleReport(currentRow.value.id, {
      status: "resolved",
      handleResult: resolveForm.handleResult || undefined,
    });
    ElMessage.success("已处理");
    resolveVisible.value = false;
    fetchList();
  } catch {
    ElMessage.error("处理失败");
  } finally {
    resolveLoading.value = false;
  }
};

onMounted(() => {
  fetchList();
});
</script>

<style lang="scss" scoped>
.text-ellipsis {
  display: inline-block;
  max-width: 140px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-pending {
  color: #fa8c16;

  .status-dot {
    background: #fa8c16;
  }
}

.status-resolved {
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

.detail-divider {
  border-top: 1px solid #eee;
  margin: 16px 0;
}

.detail-body {
  max-height: 60vh;
  overflow-y: auto;
}

.content-box {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 6px;
  word-break: break-all;
  color: #606266;
  font-size: 13px;
  line-height: 1.8;

  p {
    margin: 0;
  }

  .tag {
    background: transparent;
  }
}

.form-select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  background: #fff;

  &:focus {
    border-color: #409eff;
  }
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

.ml-8 {
  margin-left: 8px;
}

.handle-choice {
  display: flex;
  justify-content: center;
  margin-top: 12px;

  .btn {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 10px 0;
    font-size: 14px;
  }
}

.penalty-options {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.penalty-form {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #eee;
}

.form-group {
  margin-bottom: 12px;

  label {
    display: block;
    font-size: 13px;
    font-weight: 600;
    color: #606266;
    margin-bottom: 6px;
  }
}

.penalty-option {
  padding: 12px 16px;
  border: 1px solid #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;

  .penalty-title {
    font-size: 14px;
    font-weight: 500;
    color: #333;
  }

  &.selected {
    border-color: #ff6b35;
    background: #fff7e6;
  }
}
</style>
