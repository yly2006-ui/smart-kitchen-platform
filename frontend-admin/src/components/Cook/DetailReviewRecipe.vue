<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="菜谱审核详情" width="680px">
        <!-- 弹窗内容 -->
        <div class="modal-body">
            <!-- 菜谱详情 -->
            <div class="detail-header">
                <div class="detail-cover">
                    <img :src="baseUrl + props.recipe.coverUrl" alt="">
                </div>
                <div class="detail-info">
                    <h3>{{ props.recipe.title }}</h3>
                    <div class="tags">
                        <div class="tag">{{ props.recipe.categoryName }}</div>
                        <span v-if="props.recipe.difficulty == 'easy'" class="tag tag-green">简单</span>
                        <span v-if="props.recipe.difficulty == 'medium'" class="tag tag-orange">中等</span>
                        <span v-if="props.recipe.difficulty == 'hard'" class="tag tag-red">困难</span>
                        <span class="tag tag-blue">{{ props.recipe.cookTime }}</span>
                    </div>
                    <div class="desc">{{ props.recipe.intro }}</div>
                    <div class="submitter">
                        <el-avatar v-if="authorAvatar" :size="24" :src="authorAvatar" />
                        <div v-else class="s-avatar">{{ authorName.charAt(0) }}</div>
                        <span>{{ authorName }}</span>
                        <span>·</span>
                        <span>提交于 {{ props.recipe.createdAt }}</span>
                    </div>
                </div>
            </div>
            <!-- 🥘 所需食材 -->
            <div class="detail-section">
                <h4>🥘 所需食材</h4>
                <div class="ingredient-grid">
                    <div class="item" v-for="(value, index) in props.recipe.ingredientsJson" :key="index">
                        <span>{{ value.name }}</span>
                        <span>{{ value.amount }}</span>
                    </div>
                </div>
            </div>
            <!-- 🎬 教学视频 -->
            <div class="detail-section">
                <h4>🎬 教学视频</h4>
                <div v-if="props.recipe.videoJson?.hlsUrl" class="detail-video">
                    <video  style="width: 100%;" ref="videoContainer" class="video-js vjs-big-play-centered"
                    playsinline></video>
                </div>
                <div v-else class="video-placeholder">
                    <el-icon size="48" color="#ccc"><icon-video-camera /></el-icon>
                    <p>暂无教学视频</p>
                </div>
            </div>
            <!-- 📖 图文步骤 -->
            <div class="detail-section">
                <h4>📖 图文步骤</h4>
                <div class="step-list">
                    <div class="step-row" v-for="(value, index) in props.recipe.stepsJson" :key="index">
                        <div class="num">{{ index + 1 }}</div>
                        <div class="step-img">
                            <img v-if="value.imageUrl" :src="baseUrl + value.imageUrl" alt="" />
                            <el-icon v-else size="24"><icon-picture /></el-icon>
                        </div>
                        <div class="step-text">{{ value.content }}</div>
                    </div>
                </div>
            </div>
            <!-- 💡 烹饪小贴士 -->
            <div class="detail-section">
                <h4>💡 烹饪小贴士</h4>
                <div class="tips" v-for="(value, index) in props.recipe.tipsJson" :key="index">{{ index + 1 }}. {{
                    value.text }}</div>
            </div>
        </div>
        <!-- 底部按钮 -->
        <template #footer>
            <div style="display:flex;gap:5px;justify-content: end;">
                <button class="btn btn-default" @click="handleClose">关闭</button>
                <template v-if="props.recipe.reviewStatus === 'pending'">
                    <button class="btn btn-danger" @click="handleReject">驳回</button>
                    <button class="btn btn-success" @click="handlePass">通过审核</button>
                </template>
            </div>
        </template>
    </el-dialog>
</template>

<script lang="ts" setup>
import '@videojs/http-streaming';
import videojs from 'video.js';
import 'video.js/dist/video-js.css';
import { VideoCamera as IconVideoCamera, Picture as IconPicture } from '@element-plus/icons-vue';

// 定义 props
const showDialog = defineModel<boolean>();
const props = defineProps({
    recipe: {
        type: Object,
        default: () => ({})
    }
});

const baseUrl = import.meta.env.VITE_APP_BASE_API;

// 提交用户信息（兼容后端多种返回结构，与列表 authorName 保持一致）
const authorName = computed(() => {
  const r = props.recipe || {};
  return r.authorName ?? r.author?.nickname ?? r.user?.nickname ?? r.nickname ?? '未知用户';
});
const authorAvatar = computed(() => {
  const r = props.recipe || {};
  const raw = r.authorAvatarUrl ?? r.author?.avatarUrl ?? r.user?.avatarUrl ?? r.avatarUrl;
  return raw ? baseUrl + raw : '';
});

// 播放器容器
const videoContainer = ref<HTMLVideoElement | null>(null);
const player = ref<ReturnType<typeof videojs> | null>(null);

// ✅ 正确的初始化函数（这是核心修复）
const initPlayer = () => {
    // 如果已有播放器实例，先销毁
    if (player.value) {
        player.value.dispose();
        player.value = null;
    }
    // 确保视频元素存在于 DOM 中
    if (!videoContainer.value && (props.recipe.videoJson?.url || props.recipe.videoJson?.hlsUrl)) {
        console.warn('视频元素不在 DOM 中，稍后重试');
        setTimeout(initPlayer, 100);
        return;
    }

    // 确保有'有视频 URL
    if (!props.recipe.videoJson?.url && !props.recipe.videoJson?.hlsUrl) {
        console.warn('没有可用的视频URL');
        return;
    }
    // 构建视频源URL
    const videoSrc = props.recipe.videoJson.hlsUrl
        ? baseUrl + props.recipe.videoJson.hlsUrl
        : props.recipe.videoJson.url;


    // 初始化播放器
    player.value = videojs(videoContainer.value, {
        controls: true,
        autoplay: false,
        preload: 'metadata',
        fluid: true,
        poster: props.recipe.videoJson?.cover,
        sources: [
            {
                src: videoSrc,
                type: props.recipe.videoJson.hlsUrl ? 'application/x-mpegURL' : 'video/mp4',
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

    // 添加错误处理
    player.value.on('error', (e: any) => {
        console.error('视频加载失败:', player.value?.error());
        // 显示错误信息或回退到占位图
    });
    player.value.on('loadedmetadata', () => {
        console.log('视频元数据加载成功');
    });

    // 错误监听
    player.value.on('error', () => {
        console.error('视频错误：', player.value?.error());
    });
};

// 弹窗打开时初始化
watch(showDialog, (newVal: any) => {
    if (newVal) {
        nextTick(() => initPlayer());
    } else {
        if (player.value) {
            player.value.dispose();
            player.value = null;
        }
    }
});

// 视频数据变化时刷新
watch(
    () => props.recipe.videoJson,
    () => {
        if (showDialog.value) initPlayer();
    },
    { deep: true }
);

// 组件销毁清理
onUnmounted(() => {
    if (player.value) {
        player.value.dispose();
        player.value = null;
    }
});

const emit = defineEmits<{
  pass: []
  reject: []
}>()

const handleClose = () => {
    showDialog.value = false;
};

const handlePass = () => {
    showDialog.value = false;
    emit('pass');
};

const handleReject = () => {
    showDialog.value = false;
    emit('reject');
};
</script>

<style scoped lang="scss">
.modal-body {
    max-height: 70vh;
    overflow-y: auto;

    .detail-header {
        display: flex;
        gap: 20px;
        margin-bottom: 20px;

        .detail-cover {
            height: 150px;
            border-radius: 10px;
            flex-shrink: 0;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 48px;
            color: #fff;
            overflow: hidden;

            img {
                height: 100%;
            }
        }

        .detail-info {
            flex: 1;

            h3 {
                font-size: 20px;
                color: #333;
                margin-top: 0;
                margin-bottom: 8px;
            }

            .tags {
                display: flex;
                gap: 6px;
                margin-bottom: 10px;
                flex-wrap: wrap;
            }

            .desc {
                font-size: 14px;
                color: #666;
                line-height: 1.6;
            }

            .submitter {
                display: flex;
                align-items: center;
                gap: 8px;
                margin-top: 10px;
                font-size: 13px;
                color: #999;

                .s-avatar {
                    width: 24px;
                    height: 24px;
                    border-radius: 50%;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    font-size: 11px;
                    color: #fff;
                    background: #ff6b35;
                }
            }
        }
    }

    .detail-section {
        background: #fafafa;
        border-radius: 8px;
        padding: 16px;
        margin-bottom: 16px;

        .tips {
            font-size: 13px;
            color: #666;
            line-height: 1.8;
        }

        h4 {
            font-size: 14px;
            font-weight: 600;
            color: #333;
            margin-bottom: 10px;
        }

        .ingredient-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 6px;

            .item {
                font-size: 13px;
                color: #666;
                display: flex;
                justify-content: space-between;
                padding: 4px 8px;
                background: #fff;
                border-radius: 4px;
            }
        }

        .detail-video {
            width: 100%;
            background: #000;
            border-radius: 8px;
            display: flex;
            align-items: center;
            justify-content: center;
            position: relative;
            overflow: hidden;
            video{
                display: block;
            }

            .play-icon {
                width: 50px;
                height: 50px;
                border-radius: 50%;
                background: rgba(255, 255, 255, 0.25);
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 24px;
                color: #fff;
            }

            .hls-badge {
                position: absolute;
                top: 8px;
                left: 8px;
                background: rgba(255, 107, 53, 0.85);
                color: #fff;
                padding: 2px 8px;
                border-radius: 4px;
                font-size: 11px;
            }

            .duration {
                position: absolute;
                bottom: 8px;
                right: 8px;
                background: rgba(0, 0, 0, 0.6);
                color: #fff;
                padding: 2px 8px;
                border-radius: 4px;
                font-size: 11px;
            }
        }

        .video-meta {
            font-size: 12px;
            color: #999;
            display: flex;
            align-items: center;
            justify-content: space-between;
        }

        .step-list {
            display: flex;
            flex-direction: column;
            gap: 12px;
        }

        .step-row {
            display: flex;
            gap: 12px;
            align-items: flex-start;

            .num {
                width: 24px;
                height: 24px;
                border-radius: 50%;
                background: #ff6b35;
                color: #fff;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 12px;
                flex-shrink: 0;
            }

            .step-img {
                width: 80px;
                height: 60px;
                border-radius: 6px;
                background: #f0f0f0;
                flex-shrink: 0;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 20px;
                overflow: hidden;
                color: #999;

                img {
                    width: 100%;
                    height: 100%;
                    object-fit: cover;
                }
            }

            .step-text {
                font-size: 13px;
                color: #666;
                line-height: 1.6;
                flex: 1;
            }
        }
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
</style>