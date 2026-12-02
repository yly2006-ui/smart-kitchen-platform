<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="识图详情" width="640px">
        <!-- 内容区域 -->
        <div class="modal-body">
            <div class="model-top">
                <div class="detail-photo">
                    <img v-if="imageBlobUrl" :src="imageBlobUrl" alt="">
                </div>
                <div style="flex:1;">
                    <div class="detail-section">
                        <div class="detail-label">识别菜品</div>
                        <div class="detail-title">{{ props.recognition.recognizedName }}</div>
                    </div>
                    <div class="detail-section">
                        <div class="detail-label">识别置信度</div>
                        <div class="detail-value">{{ formatConfidence(props.recognition.confidence) }}</div>
                    </div>
                    <div class="detail-section">
                        <div class="detail-label">识别用户</div>
                        <div class="detail-value" style="display:flex;align-items:center;gap:6px;">
                            <el-avatar :size="24" :src="props.recognition.userAvatarUrl ? baseUrl + props.recognition.userAvatarUrl : ''" :icon="UserFilled" />
                            {{ props.recognition.userNickname }}
                        </div>
                    </div>
                    <div class="detail-section">
                        <div class="detail-label">识别时间</div>
                        <div class="detail-value">
                            {{ formatDate(new Date(props.recognition.createdAt)) }}
                        </div>
                    </div>
                    <div class="detail-section">
                        <div class="detail-label">使用模型</div>
                        <div class="detail-value">
                            {{ props.recognition.modelName }}
                        </div>
                    </div>
                </div>
            </div>
            <div class="detail-section">
                <div class="detail-label">
                    预估卡路里
                </div>
                <div class="calories">
                    <div class="calories-value">{{ props.recognition.calories }}</div>
                    <div class="calories-unit">千卡 (kcal) / 每份</div>
                </div>
            </div>
            <div class="detail-section">
                <div class="detail-label">
                    主要营养成分
                </div>
                <div class="nutrition-grid">
                    <!-- 蛋白质 -->
                    <div class="nutrition-item">
                        <div class="value" style="color:#1890ff;">{{ props.recognition.nutrition?.protein.grams }}g</div>
                        <div class="unit">蛋白质</div>
                        <div class="label">{{ props.recognition.nutrition?.protein.percent }}%</div>
                    </div>
                    <!-- 脂肪 -->
                    <div class="nutrition-item">
                        <div class="value" style="color:#fa8c16;">{{ props.recognition.nutrition?.fat.grams }}g</div>
                        <div class="unit">脂肪</div>
                        <div class="label">{{ props.recognition.nutrition?.fat.percent }}%</div>
                    </div>
                    <!-- 碳水化合物 -->
                    <div class="nutrition-item">
                        <div class="value" style="color:#52c41a;">{{ props.recognition.nutrition?.carbohydrate.grams }}g
                        </div>
                        <div class="unit">碳水化合物</div>
                        <div class="label">{{ props.recognition.nutrition?.carbohydrate.percent }}%</div>
                    </div>
                </div>
            </div>
            <div class="detail-section">
                <div class="detail-label">
                    AI分析建议
                </div>
                <div class="ai-suggestions">
                    {{ props.recognition.suggestion }}
                </div>
            </div>
            <div class="detail-section">
                <div class="detail-label">
                    其他可能识别结果
                </div>
                <div class="rec-result">
                    <span
                        :class="['tag', { 'tag-blue': index === 0 }, { 'tag-orange': index === 1 }, { 'tag-green': index === 2 }]"
                        v-for="(item, index) in props.recognition.candidates" :key="index">
                        {{ typeof item === 'string' ? item : item.name }}
                    </span>
                </div>
            </div>
        </div>
        <!-- 按钮 -->
        <template #footer>
            <div class="dialog-footer">
                <button class="btn btn-default" style="margin-right: 10px" @click="showDialog = false">
                    关闭
                </button>
                <button class="btn btn-danger" @click="handleSubmit">删除记录</button>
            </div>
        </template>
    </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from "vue";
import { UserFilled } from "@element-plus/icons-vue";
import { getUploadResource, getUploadBlob } from "@/api/recognition";

const showDialog = defineModel();
const props = defineProps({
    recognition: {
        type: Object,
    }
});

const baseUrl = import.meta.env.VITE_APP_BASE_API;
const imageBlobUrl = ref("");

// 监听识别数据变化，解析图片
watch(() => props.recognition?.imageMediaId, async (mediaId) => {
    imageBlobUrl.value = "";
    if (!mediaId) return;
    try {
        const res = await getUploadResource(mediaId);
        const url = res?.data?.url;
        if (url) {
            const blob = await getUploadBlob(url);
            imageBlobUrl.value = URL.createObjectURL(blob);
        }
    } catch (e) {
        console.error("Failed to load recognition image", e);
    }
}, { immediate: true });

// 格式化置信度
const formatConfidence = (val: number) => {
    if (val == null) return "-";
    if (val > 1) return `${Math.round(val)}%`;
    return `${Math.round(val * 100)}%`;
};

//格式化时间
const formatDate = (date: Date) => {
    const year = date.getFullYear();
    const month = date.getMonth() + 1;
    const day = date.getDate();
    const hour = date.getHours();
    const minute = date.getMinutes();
    const second = date.getSeconds();
    const millisecond = date.getMilliseconds();
    const time = `${year}-${month}-${day} ${hour}:${minute}:${second}.${millisecond}`;
    return `${year}-${month}-${day} ${hour}:${minute}:${second}`;

}
const emit = defineEmits(["submit"]);

const handleSubmit = () => {
    showDialog.value = false
    emit("submit");
}
</script>

<style lang="scss" scoped>
.modal-body {
        max-height: 70vh;
    overflow-y: auto;
    .detail-section {
        margin-bottom: 20px;

        .detail-label {
            font-size: 13px;
            color: #999;
            margin-bottom: 6px;
            text-wrap: nowrap;
        }

        .detail-title {
            font-size: 20px;
            font-weight: 700;
            color: #ff6b35;
        }

        .detail-value {
            font-size: 14px;
            color: #333;
        }

    }

    .calories {
        background: #fff7e6;
        border-radius: 10px;
        padding: 16px;
        text-align: center;

        .calories-value {
            font-size: 36px;
            font-weight: 700;
            color: #ff6b35;
        }

        .calories-unit {
            font-size: 14px;
            color: #999;
        }
    }


    .model-top {
        display: flex;
        gap: 20px;
        margin-bottom: 20px;

        .detail-photo {
            width: 100%;
            max-width: 300px;
            aspect-ratio: 4 / 3;
            border-radius: 12px;
            background: #f0f0f0;
            margin-bottom: 16px;
            position: relative;
            overflow: hidden;

            img {
                width: 100%;
                height: 100%;
                object-fit: cover;
            }
        }
    }

    .nutrition-grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 12px;
        margin-bottom: 16px;

        .nutrition-item {
            background: #fafafa;
            border-radius: 8px;
            padding: 12px;
            text-align: center;

            .value {
                font-size: 20px;
                font-weight: 700;
            }

            .unit {
                font-size: 12px;
                color: #999;
            }

            .label {
                font-size: 12px;
                color: #666;
                margin-top: 2px;
            }
        }
    }

    .ai-suggestions {
        background: #fafafa;
        border-radius: 8px;
        padding: 14px;
        font-size: 13px;
        color: #666;
        line-height: 1.8;
    }

    .rec-result {
        display: flex;
        gap: 8px;
    }

}
</style>