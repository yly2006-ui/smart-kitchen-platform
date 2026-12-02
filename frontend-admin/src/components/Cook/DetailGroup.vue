<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="群组详情" width="680px">
        <!-- 弹窗内容 -->
        <div class="modal-body">
            <!-- 群组信息 -->
            <div class="group-info">
                <div class="icon" :style="{ background: props.group.color }">{{ props.group.icon }}</div>
                <div class="info">
                    <div class="name">{{ props.group.name }}</div>
                    <div class="group-no">{{ props.group.groupNo }} · 创建于 {{ props.group.createdAt }}</div>
                </div>
            </div>
            <!-- 统计数据 -->
            <div class="statistics">
                <!-- 成员数 -->
                <div class="member-count">
                    <div class="value">{{ props.group.memberCount }}</div>
                    <div class="lable">成员数</div>
                </div>
                <!-- 消息总数 -->
                <div class="message-count">
                    <div class="value">{{ props.group.messageCount }}</div>
                    <div class="lable">消息总数</div>
                </div>
                <!-- 状态 -->
                <div class="status-box">
                    <div class="value" :class="props.group.status == 'active' ? 'g' : 'o'">{{ props.group.status ==
                        'active' ? '活跃' : '已警告' }}</div>
                    <div class="lable">群状态</div>
                </div>
            </div>
            <!-- 群公告 -->
            <div v-if="props.group.notices?.length > 0" class="detail-section">
                <div class="detail-label">群公告</div>
                <div class="announcement-box" v-for="(value, index) in props.group.notices" :key="index">
                    <div class="title">{{ value.title }}</div>
                    <div class="content">{{ value.content }}</div>
                    <div class="time">{{ value.createdAt }} · {{ value.publisherName }}</div>
                </div>
            </div>
            <!-- 群成员 -->
            <div v-if="props.group.members?.length > 0" class="detail-section">
                <div class="detail-label">群成员（部分）</div>
                <div class="member-list">
                    <div class="member-item" v-for="value in props.group.members" :key="value.id">
                        <el-avatar :size="32" :src="value.avatarUrl ? baseUrl + value.avatarUrl : ''" :icon="UserFilled" />
                        <div class="member-name">{{ value.nickname }}</div>
                        <div class="member-role role-owner" v-if="value.role === 'owner'">群主</div>
                        <div class="member-role role-admin" v-if="value.role === 'admin'">管理员</div>
                        <div class="member-role role-member" v-if="value.role === 'member'">成员</div>
                    </div>
                </div>
            </div>
        </div>
        <!-- 底部按钮 -->
        <template #footer>
            <div style="display:flex;gap:5px;justify-content: end;">
                <button class="btn btn-default" @click="handleClose">关闭</button>
                <button class="btn btn-danger" @click="handleDeleteGroup">解散群组</button>
            </div>
        </template>
    </el-dialog>
</template>
<script lang="ts" setup>
import { UserFilled } from '@element-plus/icons-vue'
// 定义 props
const showDialog = defineModel<boolean>();
const props = defineProps({
    group: {
        type: Object,
        default: () => ({})
    }
});
const baseUrl = import.meta.env.VITE_APP_BASE_API;
const handleClose = () => {
    showDialog.value = false;
};
const emit = defineEmits(["deleteGroup"]);

const handleDeleteGroup = () => {
    showDialog.value = false;
    emit("deleteGroup");
};
</script>
<style scoped lang="scss">
.modal-body {
    height: 70vh;
    overflow: auto;

    .group-info {
        display: flex;
        align-items: center;
        gap: 16px;
        margin-bottom: 20px;

        .icon {
            width: 56px;
            height: 56px;
            border-radius: 14px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 28px;
        }

        .info {
            .name {
                font-size: 18px;
                font-weight: 600;
                color: #333;
            }

            .group-no {
                font-size: 13px;
                color: #999;

            }
        }
    }

    .statistics {
        display: grid;
        grid-template-columns: 1fr 1fr 1fr;
        gap: 12px;
        margin-bottom: 20px;

        .member-count,
        .message-count,
        .status-box {
            background: #fafafa;
            border-radius: 8px;
            padding: 12px;
            text-align: center;

            .value {
                font-size: 20px;
                font-weight: 700;
            }

            .lable {
                font-size: 12px;
                color: #999;
            }
        }

        .member-count {
            .value {
                color: #ff6b35;
            }
        }

        .message-count {

            .value {
                color: #1890ff;
            }
        }

        .status-box {
            .value.g {
                color: #52c41a;
            }

            .value.o {
                color: #faad14;
            }
        }
    }

    .detail-section {
        margin-bottom: 20px;

        .detail-label {
            text-wrap: nowrap;
            font-size: 13px;
            color: #999;
            margin-bottom: 6px;
        }

        .announcement-box {
            background: #fafafa;
            border-radius: 8px;
            padding: 12px 16px;
            margin-bottom: 12px;

            .title {
                font-size: 13px;
                font-weight: 600;
                color: #333;
                margin-bottom: 4px;
            }

            .content {
                font-size: 13px;
                color: #666;
                padding: 24px;
            }

            .time {
                font-size: 12px;
                color: #ccc;
                margin-top: 4px;
            }
        }

        .member-list {
            display: flex;
            flex-direction: column;
            gap: 10px;
            max-height: 300px;
            overflow-y: auto;

            .member-item {
                display: flex;
                align-items: center;
                gap: 10px;
                padding: 8px 12px;
                background: #fafafa;
                border-radius: 8px;

                .member-name {
                    flex: 1;
                    font-size: 14px;
                    color: #333;
                }

                .member-role {
                    font-size: 12px;
                    padding: 1px 8px;
                    border-radius: 10px;
                }

                .role-owner {
                    background: #fff7e6;
                    color: #fa8c16;
                }

                .role-admin {
                    background: #e6f7ff;
                    color: #1890ff;
                }

                .role-member {
                    background: #f5f5f5;
                    color: #999;
                }
            }
        }
    }
}
</style>