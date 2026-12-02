<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="对话详情" width="640px">
        <!-- 内容 -->
        <div class="model-body">
            <!-- 对话详情顶部 -->
            <div class="model-top">
                <div class="detail-section">
                    <div class="detail-label">用户</div>
                    <div class="detail-value" style="display: flex;align-items: center;gap: 6px;">
                        <img :src="props.conversation.summary?.userAvatarUrl" alt="">
                        {{ props.conversation.summary?.userNickname }}
                    </div>
                </div>
                <div class="detail-section">
                    <div class="detail-label">使用模型</div>
                    <div class="detail-value">
                        {{ props.conversation.summary?.modelName }}
                    </div>
                </div>
                <div class="detail-section">
                    <div class="detail-label">Token消耗</div>
                    <div class="detail-value">
                        {{ props.conversation.summary?.totalTokens
                        }} (输入: {{ props.conversation.summary?.inputTokens
                        }} / 输出: {{ props.conversation.summary?.outputTokens }})
                    </div>
                </div>
            </div>
            <!-- 对话内容 -->
            <div class="detail-section">
                <div class="detail-label">
                    对话内容
                </div>
                <div class="conversation-info">
                    <div class="chat-item" v-for="item in props.conversation.messages" :key="item.id">
                        <div v-if="item.role === 'assistant'" class="chat-label">🤖 {{ item.modelName }} · {{
                            formatDate(new Date(item.createdAt)) }}</div>
                        <div v-if="item.role === 'user'" class="chat-label">👤 {{ item.userNickname || '用户' }} · {{
                            formatDate(new Date(item.createdAt)) }}</div>
                        <div :class="['chat-bubble', item.role === 'user' ? 'chat-user' : 'chat-ai']">
                            {{ item.content }}
                        </div>
                    </div>

                </div>
            </div>
            <div class="model-bottom">
                <div class="detail-section">
                    <div class="detail-label">对话类型</div>
                    <div class="detail-value">
                        <div class="tag tag-green">{{ props.conversation.summary?.conversationTypeName }}</div>
                    </div>
                </div>
                <div class="detail-section">
                    <div class="detail-label">内容标记</div>
                    <div class="detail-value">
                        <span v-if="props.conversation.summary?.flag == 'normal'" class="flag-badge flag-normal">
                            ✅正常</span>
                        <span v-if="props.conversation.summary?.flag == 'warning'" class="flag-badge flag-warning">
                            ⚠️ 警告</span>
                        <span v-if="props.conversation.summary?.flag == 'violation'" class="flag-badge flag-danger">
                            🚫 违规</span>
                    </div>
                </div>
                <div class="detail-section">
                    <div class="detail-label">响应时间</div>
                    <div class="detail-value">
                        {{ (props.conversation.summary?.responseTimeMs / 1000).toFixed(1) }} s
                    </div>
                </div>
                <div class="detail-section">
                    <div class="detail-label">对话轮次</div>
                    <div class="detail-value">
                        {{ props.conversation.summary?.rounds }}轮
                    </div>
                </div>
            </div>
        </div>
        <!-- 按钮 -->
        <template #footer>
            <div class="dialog-footer">
                <button class="btn btn-default" style="margin-right: 10px" @click="showDialog = false">
                    取消
                </button>
                <button class="btn btn-danger" @click="handleSubmit">标记违规</button>
            </div>
        </template>
    </el-dialog>
</template>

<script lang="ts" setup>
const showDialog = defineModel();
const props = defineProps({
    conversation: {
        type: Object
    }
})
//格式化时间
const formatDate = (date: Date) => {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hour = String(date.getHours()).padStart(2, '0');
    const minute = String(date.getMinutes()).padStart(2, '0');
    const second = String(date.getSeconds()).padStart(2, '0');
    return `${year}-${month}-${day} ${hour}:${minute}:${second}`;
}
const emit = defineEmits(['submit'])
//点击提交
const handleSubmit = () => {
    showDialog.value = false
    emit('submit')
}

</script>

<style lang="scss" scoped>
.model-body {
    max-height: 70vh;
    overflow-y: auto;

    .model-top {
        display: grid;
        grid-template-columns: 1fr 1fr 1fr;
        gap: 12px;
        margin-bottom: 20px;
    }

    .conversation-info {
        background: #fafafa;
        border-radius: 12px;
        padding: 16px;

        .chat-label {
            font-size: 11px;
            color: #999;
            margin-bottom: 4px;
        }

        .chat-user {
            background: #e6f7ff;
            color: #333;
            margin-left: auto;
            border-bottom-right-radius: 4px;
        }

        .chat-ai {
            background: #f5f5f5;
            color: #333;
            margin-right: auto;
            border-bottom-left-radius: 4px;
        }

        .chat-bubble {
            padding: 12px 16px;
            border-radius: 12px;
            margin-bottom: 12px;
            max-width: 90%;
            font-size: 14px;
            line-height: 1.6;
        }
    }

    .model-bottom {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 12px;
    }

    .detail-section {
        margin-bottom: 20px;

        .detail-label {
            font-size: 13px;
            color: #999;
            margin-bottom: 6px;
        }

        .detail-value {
            font-size: 14px;
            color: #333;

            img {
                width: 24px;
                height: 24px;
                border-radius: 50%;
            }
        }
    }
}
</style>