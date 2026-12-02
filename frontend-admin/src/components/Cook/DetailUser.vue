<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="用户详情" width="520px">
        <!-- 内容区域 -->
        <div class="modal-body">
            <!-- 用户信息单元 -->
            <div class="user-cell">
                <el-avatar :size="56" :src="props.user.avatarUrl || undefined" :icon="UserFilled" />
                <div>
                    <div class="user-name">
                        {{ props.user.nickname }}
                    </div>
                    <div class="user-uid">UID: {{ props.user.id || props.user.userId }}</div>
                </div>

            </div>
            <!-- 用户详情单元 -->
            <div class="user-info">
                <!-- 手机号项 -->
                <div class="user-info-item">
                    <div class="detail-label">手机号</div>
                    <div class="detail-value">{{ props.user.phone }}</div>
                </div>
                <!-- 个性签名 -->
                <div class="user-info-item">
                    <div class="detail-label">个性签名</div>
                    <div class="detail-value">{{ props.user.bio }}</div>
                </div>
                <!-- 发布作品 -->
                <div class="user-info-item">
                    <div class="detail-label">发布作品</div>
                    <div class="detail-value">{{ props.user.postCount }}</div>
                </div>
                <!-- 收藏菜谱 -->
                <div class="user-info-item">
                    <div class="detail-label">粉丝</div>
                    <div class="detail-value">{{ props.user.followerCount }}</div>
                </div>
                <!-- 被收藏 -->
                <div class="user-info-item">
                    <div class="detail-label">被收藏</div>
                    <div class="detail-value">{{ props.user.favoriteCount ?? '-' }}</div>
                </div>
                <!-- 获赞总数 -->
                <div class="user-info-item">
                    <div class="detail-label">获赞总数</div>
                    <div class="detail-value">{{ props.user.likeCount }}</div>
                </div>
                <!-- 加入群组 -->
                <div class="user-info-item">
                    <div class="detail-label">加入群组</div>
                    <div class="detail-value">{{ props.user.groupCount }}</div>
                </div>
                <!-- 地区 -->
                <div class="user-info-item">
                    <div class="detail-label">地区</div>
                    <div class="detail-value">{{ props.user.region || '-' }}</div>
                </div>
                <!-- 性别 -->
                <div class="user-info-item">
                    <div class="detail-label">性别</div>
                    <div class="detail-value">{{ genderLabel }}</div>
                </div>
                <!-- 注册时间 -->
                <div class="user-info-item">
                    <div class="detail-label">注册时间</div>
                    <div class="detail-value">{{ formatDate(props.user.createdAt) }}</div>
                </div>
            </div>
            <!-- 最近动态 -->
            <div class="detail-section">
                <h4 class="detail-title">最近动态</h4>
                <div v-if="props.user.recentActivities && props.user.recentActivities.length" class="activity-list">
                    <div class="activity-item" v-for="(act, idx) in props.user.recentActivities" :key="idx">
                        <span class="activity-desc">{{ act.description }}</span>
                    </div>
                </div>
                <div v-else class="empty-hint">暂无动态</div>
            </div>
        </div>
        <!-- 按钮 -->
        <template #footer>
            <div style="display:flex;gap:5px;justify-content: end;">
                <button class="btn btn-default" @click="handleClose">取消</button>
                <button
                    v-if="props.user.status === 'banned' || props.user.status === 'muted'"
                    class="btn btn-success"
                    @click="handleSubmitItem"
                >解禁</button>
                <button
                    v-else
                    class="btn btn-danger"
                    @click="handleSubmitItem"
                >封禁用户</button>
            </div>
        </template>
    </el-dialog>
</template>

<script lang="ts" setup>
import { UserFilled } from "@element-plus/icons-vue";

import { computed } from "vue";

const showDialog = defineModel();
const props = defineProps({
    user: {
        type: Object,
    }
});
const emit = defineEmits(['banUser', 'unbanUser']);

const handleClose = () => {
  showDialog.value = false;
};

const handleSubmitItem = () => {
  const userId = props.user?.id || props.user?.userId;
  if (props.user?.status === 'banned' || props.user?.status === 'muted') {
    emit('unbanUser', userId);
  } else {
    emit('banUser', userId);
  }
  showDialog.value = false;
};

const genderLabel = computed(() => {
  const map: Record<string, string> = { '1': '男', '2': '女' };
  return map[props.user?.gender] || '-';
});

const formatDate = (dateStr: string) => {
  if (!dateStr) return '-';
  return new Date(dateStr).toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' });
};
</script>

<style scoped lang="scss">
::v-deep(.el-dialog__body) {
    max-height: 65vh;
    overflow-y: auto;
}

.modal-body {
    .user-cell {
        display: flex;
        align-items: center;
        gap: 16px;
        margin-bottom: 24px;

        .user-name {
            font-size: 18px;
            font-weight: 600;
            color: #333;
        }

        .user-uid {
            font-size: 13px;
            color: #999;
        }

        .tag {
            margin-left: auto;
        }
    }

    .user-info {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 16px;
        margin-bottom: 20px;

        .user-info-item {
            background: #fafafa;
            border-radius: 8px;
            padding: 14px;

            .detail-label {
                font-size: 13px;
                color: #999;
                margin-bottom: 6px;
            }

            .detail-value {
                font-size: 14px;
                color: #333;
            }
        }
    }

    .detail-section {
        margin-bottom: 20px;

        .detail-label {
            font-size: 13px;
            color: #999;
            margin-bottom: 6px;
        }

        .activity-list {
            display: flex;
            flex-direction: column;
            gap: 6px;
        }

        .activity-item {
            padding: 8px 12px;
            background: #f5f7fa;
            border-radius: 6px;
            font-size: 13px;
            color: #555;
        }

        .empty-hint {
            font-size: 13px;
            color: #bbb;
            text-align: center;
            padding: 20px 0;
        }

        .detail-list {
            display: flex;
            flex-direction: column;
            gap: 8px;

            .detail-item {
                padding: 10px;
                background: #fafafa;
                border-radius: 8px;
                font-size: 13px;
                color: #666;

                span {
                    color: #999;
                }
            }
        }
    }
}
</style>