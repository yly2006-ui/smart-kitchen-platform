<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="菜谱详情" width="680px">
        <div class="modal-body">
            <div class="recipe-info">
                <!-- 菜谱封面 -->
                <div class="cover">
                    <img :src="props.recipe.coverUrl" alt="">
                </div>
                <!-- 菜谱信息 -->
                <div class="recipe-info-content">
                    <h3>{{ props.recipe.title }}</h3>
                    <div class="tag-container">
                        <span class="tag">{{ props.recipe.categoryName }}</span>
                        <span v-if="props.recipe.difficulty == 'easy'" class="tag tag-green">简单</span>
                        <span v-if="props.recipe.difficulty == 'medium'" class="tag tag-orange">中等</span>
                        <span v-if="props.recipe.difficulty == 'hard'" class="tag tag-red">困难</span>
                        <span class="tag tag-blue">{{ props.recipe.cookTime }}</span>
                    </div>
                    <p>{{ props.recipe.intro }}</p>
                </div>
            </div>
            <!-- 所需食材 -->
            <div class="section-box">
                <h4 class="section-title">🥘 所需食材</h4>
                <div class="ingredients-list">
                    <div v-for="(item, index) in props.recipe.ingredientsJson" :key="index">• {{ item.name }} {{
                        item.amount }}</div>
                </div>
            </div>
            <!-- 烹饪小贴士 -->
            <div class="section-box">
                <h4 class="section-title">💡 烹饪小贴士</h4>
                <div class="tips-content">
                    <div v-for="(item, index) in props.recipe.tipsJson" :key="index">{{ index + 1 }}. {{ item.text }}
                    </div>
                    <div v-if="!props.recipe.tipsJson">暂无烹饪小贴士</div>
                </div>
            </div>
            <!-- 图文步骤 -->
            <div class="steps-section">
                <h4 class="section-title">📝 图文步骤</h4>
                <div class="steps-list">
                    <div v-for="(item, index) in props.recipe.stepsJson" :key="index" class="step-item">
                        <div class="step-number">{{ index + 1 }}</div>
                        <div class="step-content">{{ item.content }}</div>
                        <div v-if="item.imageUrl" class="step-img">
                            <img :src="baseUrl + item.imageUrl" alt="">
                        </div>
                    </div>
                </div>
            </div>
            <!-- 教学视频 -->
            <div class="video-section">
                <h4 class="section-title">🎬 教学视频</h4>
                <div v-if="props.recipe.videoJson && (props.recipe.videoJson.url || props.recipe.videoJson.hlsUrl)"
                    class="video-wrapper">
                    <video ref="videoRef" class="video-js vjs-big-play-centered" playsinline></video>
                    <div class="hls-badge">HLS · m3u8</div>
                </div>
                <div v-else class="video-placeholder">
                    <el-icon size="48" color="#ccc"><icon-video-camera /></el-icon>
                    <p>暂无教学视频</p>
                </div>
                <div v-if="props.recipe.videoJson" class="video-info">
                    <span>{{ (props.recipe.videoJson.url || props.recipe.videoJson.hlsUrl) ?
                        getVideoFileName(props.recipe.videoJson.url || props.recipe.videoJson.hlsUrl) : '未知视频' }} · {{
                            props.recipe.videoJson.duration }}</span>
                    <span
                        :class="['status-badge', props.recipe.videoJson.status === 'ready' ? 'status-success' : 'status-pending']">
                        <div v-if="props.recipe.videoJson.status === 'failed'">❌ 处理失败</div>
                        <div v-else-if="props.recipe.videoJson.status === 'ready'">✅ 已完成</div>
                        <div v-else>⏳ 处理中</div>
                    </span>
                </div>
            </div>
            <div class="meta-info">
                <span>创建时间：{{ props.recipe.createdAt }}</span>
                <span>点赞数：{{ props.recipe.likeCount }}</span>
                <span>收藏数：{{ props.recipe.favoriteCount }}</span>
            </div>
        </div>
        <template #footer>
            <button class="btn btn-default" style="margin-right:5px;" @click="showDialog = false">关闭</button>
            <button class="btn btn-primary" @click="emit('edit')">编辑</button>
        </template>
    </el-dialog>
</template>

<script setup lang="ts">
import videojs from 'video.js';
import 'video.js/dist/video-js.css';
import '@videojs/http-streaming'; // 添加 HLS 支持
import { VideoCamera as IconVideoCamera } from '@element-plus/icons-vue';

// 定义props
const showDialog = defineModel();
const emit = defineEmits(['edit']);

const props = defineProps({
    recipe: {
        type: Object,
        default: () => { },
    },
});
//图片路径前缀
const baseUrl = import.meta.env.VITE_APP_BASE_API;
const videoRef = ref<any>(null);
let player: any = null;

// 获取视频文件名
const getVideoFileName = (url: string) => {
    if (!url) return '未知视频';
    const parts = url.split('/');
    const fileName = parts[parts.length - 1];
    return fileName;
};

// 初始化视频播放器
const initVideoPlayer = () => {
    // 确保视频元素存在于 DOM 中
    if (!videoRef.value) {
        console.warn('视频元素不存在于 DOM 中');
        return;
    }
    // 检查元素是否在 DOM 中
    const isInDOM = document.body.contains(videoRef.value);
    if (!isInDOM) {
        console.warn('视频元素不在 DOM 中，稍后重试');
        setTimeout(initVideoPlayer, 100);
        return;
    }
    // 确保有视频 URL
    if (!props.recipe.videoJson?.url && !props.recipe.videoJson?.hlsUrl) return;
    player = videojs(videoRef.value, {
        controls: true,
        autoplay: false,
        preload: 'auto',
        fluid: true,
        poster: props.recipe.videoJson?.cover || props.recipe.coverUrl,
        sources: [
            {
                src: props.recipe.videoJson.hlsUrl ? baseUrl + props.recipe.videoJson.hlsUrl : props.recipe.videoJson.url,
                type: props.recipe.videoJson.hlsUrl ? 'application/x-mpegURL' : 'video/mp4', // HLS m3u8或MP4
            },
        ],
        controlBar: {
            volumePanel: {
                inline: false,
            },
            children: [
                'playToggle',
                'volumePanel',
                'currentTimeDisplay',
                'timeDivider',
                'durationDisplay',
                'progressControl',
                'playbackRateMenuButton',
                'chaptersButton',
                'subtitlesButton',
                'fullscreenToggle',
            ],
        },
    });
};

// 监听弹窗显示
watch(
    () => showDialog.value,
    (newVal: boolean) => {
        if (newVal) {
            nextTick(() => {
                initVideoPlayer();
            });
        } else {
            if (player) {
                player.pause();
            }
        }
    }
);

// 监听recipe变化
watch(
    () => props.recipe,
    () => {
        if (showDialog.value) {
            nextTick(() => {
                initVideoPlayer();
            });
        }
    },
    { deep: true }
);

onMounted(() => {
    if (showDialog.value) {
        nextTick(() => {
            initVideoPlayer();
        });
    }
});

onUnmounted(() => {
    if (player) {
        player.dispose();
        player = null;
    }
});
</script>

<style lang="scss" scoped>
.modal-body {
    max-height: 70vh;
    overflow-y: auto;

    .recipe-info {
        display: flex;
        gap: 20px;
        margin-bottom: 20px;

        .cover {
            width: 200px;
            height: fit-content;
            border-radius: 10px;
            flex-shrink: 0;
            overflow: hidden;

            img {
                display: block;
                object-fit: contain;
                width: 100%;
            }
        }

        .recipe-info-content {
            flex: 1;

            h3 {
                font-size: 20px;
                color: #333;
                margin-bottom: 8px;
            }

            .tag-container {
                display: flex;
                gap: 8px;
                margin-bottom: 12px;
            }

            p {
                font-size: 14px;
                color: #666;
                line-height: 1.6;
            }
        }
    }

    .section-box {
        background: #fafafa;
        border-radius: 8px;
        padding: 16px;
        margin-bottom: 16px;
    }

    .section-title {
        font-size: 14px;
        font-weight: 600;
        color: #333;
        margin-bottom: 10px;
    }

    .ingredients-list {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 6px;
        font-size: 13px;
        color: #666;
    }

    .tips-content {
        font-size: 13px;
        color: #666;
        line-height: 1.8;
    }

    .steps-section {
        margin-bottom: 16px;
    }

    .steps-list {
        display: flex;
        flex-direction: column;
        gap: 12px;
    }

    .step-item {
        display: flex;
        gap: 12px;
        align-items: flex-start;
    }

    .step-number {
        width: 28px;
        height: 28px;
        border-radius: 50%;
        background: #ff6b35;
        color: #fff;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 13px;
        flex-shrink: 0;
    }

    .step-content {
        flex: 1;
        font-size: 13px;
        color: #666;
    }

    .step-img {
        width: 80px;
        height: 60px;
        border-radius: 6px;
        flex-shrink: 0;
        overflow: hidden;

        img {
            width: 100%;
            height: 100%;
            object-fit: cover;
        }
    }

    .video-section {
        margin-bottom: 16px;
    }

    .video-wrapper {
        position: relative;
        border-radius: 8px;
        overflow: hidden;
        background: #000;

        .hls-badge {
            position: absolute;
            top: 8px;
            right: 8px;
            padding: 2px 8px;
            background: rgba(0, 0, 0, 0.7);
            color: #fff;
            font-size: 11px;
            border-radius: 4px;
            z-index: 10;
        }
    }

    .video-placeholder {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        height: 200px;
        background: #f5f5f5;
        border-radius: 8px;

        p {
            margin-top: 12px;
            font-size: 14px;
            color: #999;
        }
    }

    .video-info {
        display: flex;
        align-items: center;
        justify-content: space-between;
        font-size: 13px;
        color: #999;
        margin-top: 8px;

        .status-badge {
            font-size: 12px;

            &.status-success {
                color: #52c41a;
            }

            &.status-pending {
                color: #fa8c16;
            }
        }
    }

    /* Video.js 自定义样式 */
    :deep(.video-js) {
        width: 100%;
        height: 380px;

        .vjs-big-play-button {
            border-radius: 50%;
            width: 64px;
            height: 64px;
            line-height: 64px;
            font-size: 32px;
            background: rgba(255, 107, 53, 0.9);
            border: none;

            &:hover {
                background: rgba(255, 107, 53, 1);
            }
        }

        .vjs-control-bar {
            background: linear-gradient(to top, rgba(0, 0, 0, 0.9), transparent);
            backdrop-filter: blur(10px);
        }

        .vjs-progress-control {
            .vjs-play-progress {
                background: #ff6b35;
            }
        }
    }

    .meta-info {
        display: flex;
        gap: 16px;
        font-size: 13px;
        color: #999;
    }
}
</style>