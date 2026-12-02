<template>
  <view class="publish-feed">
    <!-- 导航栏 -->
    <van-nav-bar :fixed="true" :title="isEditMode ? '编辑打卡' : (isResubmit ? '修改重发' : '发布动态')" @click-left="onClickLeft">
      <template #left>
        <van-icon name="cross" size="25" color="#333" />
      </template>
      <template #right>
        <view class="publish-btn" :class="{ disabled: !canSubmit }" @click="debouncedSubmit">
          {{ isEditMode ? '保存' : (isResubmit ? '重新提交' : '发布') }}
        </view>
      </template>
    </van-nav-bar>

    <!-- 表单区域 -->
    <view class="form-section">
      <textarea
        class="content-input"
        v-model="content"
        placeholder="分享你的美食故事、烹饪心得..."
        :maxlength="500"
        auto-height
      />
      <view class="char-count">{{ content.length }}/500</view>

      <!-- 图片上传区域 -->
      <view class="image-upload">
        <view
          class="upload-item"
          v-for="(item, index) in mediaList"
          :key="item.tempPath || item.url"
        >
          <image :src="item.tempPath || item.url" mode="aspectFill" class="upload-img" />
          <view v-if="item.status === 'uploading'" class="upload-progress">
            <van-loading size="20" color="#fff" />
          </view>
          <view class="remove" @click="removeImage(index)">✕</view>
        </view>
        <view class="upload-add" v-if="mediaList.length < 9" @click="chooseImage">
          <text class="add-icon">📷</text>
          <text class="add-text">添加图片</text>
        </view>
      </view>

      <!-- 关联菜谱卡片 -->
      <view class="recipe-link-card" v-if="recipeId" @click="removeRecipe">
        <text class="recipe-icon">📖</text>
        <text class="recipe-name">关联菜谱：{{ recipeName }}</text>
        <view v-if="!lockedRecipe" class="recipe-remove">✕</view>
        <text v-else class="recipe-locked">🔒</text>
      </view>
    </view>

    <!-- 选项区（编辑模式不显示） -->
    <view class="link-section" v-if="!isEditMode">
      <view class="link-row" @click="onSelectRecipe" :class="{ disabled: lockedRecipe }">
        <text class="link-icon">📖</text>
        <text class="link-label">关联菜谱</text>
        <text class="link-value">{{ recipeId ? (lockedRecipe ? '已关联（不可取消）' : '已选择1个') : '选择菜谱' }}</text>
        <text class="link-arrow">›</text>
      </view>
      <view class="link-row" @click="onAddTopic">
        <text class="link-icon">🏷️</text>
        <text class="link-label">添加话题</text>
        <text class="link-value">{{ topics.length ? topics.map(t => '#' + t).join(' ') : '添加话题' }}</text>
        <text class="link-arrow">›</text>
      </view>
      <view class="link-row" @click="onChooseLocation">
        <text class="link-icon">📍</text>
        <text class="link-label">添加位置</text>
        <text class="link-value">{{ location || '选择位置' }}</text>
        <text class="link-arrow">›</text>
      </view>

    </view>

    <!-- 话题输入弹层 -->
    <van-dialog
      v-model:show="showTopicDialog"
      title="添加话题"
      :show-confirm-button="true"
      :show-cancel-button="true"
      confirm-button-text="确定"
      cancel-button-text="取消"
      @confirm="confirmTopic"
    >
      <view class="topic-dialog-body">
        <view class="topic-tags" v-if="topics.length">
          <view class="topic-tag" v-for="(t, i) in topics" :key="i">
            #{{ t }}
            <text v-if="!lockedTopics.includes(t)" class="topic-tag-remove" @click.stop="topics.splice(i, 1)">✕</text>
            <text v-else class="topic-tag-lock">🔒</text>
          </view>
        </view>
        <input
          class="topic-input"
          v-model="topicInput"
          placeholder="输入话题名称，回车添加"
          @keydown.enter.prevent="addTopic"
        />
        <view class="hot-topics" v-if="hotTopicList.length">
          <view class="hot-topics-title">热门话题</view>
          <view class="hot-topic-item" v-for="t in hotTopicList" :key="t.name" @click="addHotTopic(t.name)">
            #{{ t.name }}
            <text class="hot-topic-count">{{ t.count }}</text>
          </view>
        </view>
      </view>
    </van-dialog>


  </view>
</template>

<script setup lang="ts">
import { ref, computed } from "vue";
import { showConfirmDialog, showToast } from "vant";
import { publishFeed } from "@/api/feed";
import { getCheckinDetail, updateCheckin } from "@/api/checkins";
import { uploadImage, uploadResourceInfo } from "@/api/uploads";
import { hotTopics, dynamicsDetail, resubmitPost } from "@/api/community";
import { onLoad } from "@dcloudio/uni-app";
import env from "@/utils/env";

const baseUrl = env.BASE_URL;

// ========== 状态 ==========
const content = ref("");
const mediaList = ref([]);
const recipeId = ref(null);
const recipeName = ref("");
const recipeCoverUrl = ref("");
const lockedRecipe = ref(false);
const topics = ref([]);
const lockedTopics = ref<string[]>([]);
const location = ref("");
const publishing = ref(false);
const isEditMode = ref(false);
const isResubmit = ref(false);
const checkinId = ref<number | null>(null);
const postId = ref<number | null>(null);
const showTopicDialog = ref(false);
const topicInput = ref("");
const hotTopicList = ref([]);

// ========== 计算属性 ==========
const canSubmit = computed(() => {
  return content.value.trim().length > 0 && !publishing.value;
});

const hasContent = computed(() => {
  return (
    content.value.trim().length > 0 ||
    mediaList.value.length > 0 ||
    recipeId.value !== null
  );
});

// ========== 初始化 ==========
hotTopics().then((res) => {
  if (res.data && Array.isArray(res.data)) {
    hotTopicList.value = res.data.slice(0, 8);
  }
}).catch(() => {});

onLoad(async (options: any) => {
  if (options?.recipeId) {
    recipeId.value = options.recipeId;
    recipeName.value = decodeURIComponent(options.recipeName || "");
    lockedRecipe.value = true;
    if (!topics.value.includes("打卡")) {
      topics.value.push("打卡");
      lockedTopics.value.push("打卡");
    }
  }

  if (options?.checkinId) {
    isEditMode.value = true;
    checkinId.value = Number(options.checkinId);
    try {
      const res = await getCheckinDetail(checkinId.value);
      if (res.data) {
        const d = res.data;
        content.value = d.note || "";
        lockedRecipe.value = true;
        if (d.recipeId) recipeId.value = d.recipeId;
        if (d.recipeName) recipeName.value = d.recipeName;
        // 预填关联媒体（只有 status=done 的已完成图片）
        if (d.mediaIds && d.mediaIds.length > 0) {
          for (const mediaId of d.mediaIds) {
            try {
              const urlRes = await uploadResourceInfo(mediaId);
              if (urlRes.data?.url) {
                const fullUrl = urlRes.data.url.startsWith("http")
                  ? urlRes.data.url
                  : baseUrl + urlRes.data.url;
                mediaList.value.push({
                  id: mediaId,
                  url: fullUrl,
                  loading: false,
                });
                mediaIds.value.push(mediaId);
              }
            } catch {}
          }
        }
        if (d.topics && Array.isArray(d.topics)) {
          topics.value = [...d.topics];
          lockedTopics.value = [...d.topics];
        }
        if (d.location) location.value = d.location;
      }
    } catch {}
  }

  if (options?.id) {
    isResubmit.value = true;
    postId.value = Number(options.id);
    try {
      const res = await dynamicsDetail(postId.value);
      if (res.data) {
        const d = res.data;
        content.value = d.content || "";
        if (d.mediaIds && d.mediaIds.length > 0) {
          for (const mediaId of d.mediaIds) {
            try {
              const urlRes = await uploadResourceInfo(mediaId);
              if (urlRes.data?.url) {
                const fullUrl = urlRes.data.url.startsWith("http")
                  ? urlRes.data.url
                  : baseUrl + urlRes.data.url;
                mediaList.value.push({
                  mediaId: mediaId,
                  url: fullUrl,
                  status: "done",
                });
              }
            } catch {}
          }
        } else if (d.images && d.images.length > 0) {
          for (const imgUrl of d.images) {
            const fullUrl = imgUrl.startsWith("http") ? imgUrl : baseUrl + imgUrl;
            mediaList.value.push({
              url: fullUrl,
              status: "done",
            });
          }
        }
        if (d.relatedRecipeId) {
          recipeId.value = d.relatedRecipeId;
          recipeName.value = d.recipeTitle || "";
        }
        if (d.topics && Array.isArray(d.topics)) {
          topics.value = [...d.topics];
        }
        if (d.location) location.value = d.location;
      }
    } catch {}
  }
});

// ========== 退出拦截 ==========
const onClickLeft = () => {
  if (hasContent.value) {
    showConfirmDialog({
      message: "内容尚未发布，确认退出吗？",
      confirmButtonText: "退出",
      cancelButtonText: "继续编辑",
    })
      .then(() => {
        uni.navigateBack();
      })
      .catch(() => {});
  } else {
    uni.navigateBack();
  }
};

// ========== 图片处理 ==========
const chooseImage = () => {
  const remain = 9 - mediaList.value.length;
  uni.chooseImage({
    count: remain,
    sizeType: ["compressed"],
    sourceType: ["album", "camera"],
    success: (res) => {
      const files = res.tempFiles || [];
      files.forEach((file) => {
        uploadSingleImage(file);
      });
    },
  });
};

const uploadSingleImage = (file) => {
  const item = {
    tempPath: file.path,
    url: "",
    status: "uploading",
    mediaId: null,
  };
  mediaList.value.push(item);
  const index = mediaList.value.length - 1;

  uploadImage(file)
    .then((res) => {
      mediaList.value[index].status = "done";
      mediaList.value[index].url = res.data?.url || "";
      mediaList.value[index].mediaId = res.data?.id;
    })
    .catch(() => {
      mediaList.value[index].status = "failed";
      showToast({ message: "图片上传失败", icon: "none" });
    });
};

const removeImage = (index) => {
  mediaList.value.splice(index, 1);
};

// ========== 菜谱 ==========
const onSelectRecipe = () => {
  if (lockedRecipe.value) return;
  uni.navigateTo({
    url: "/pages/tab-feed/publish-feed/select-recipe",
    events: {
      onRecipeSelected: (data) => {
        recipeId.value = data.recipeId;
        recipeName.value = data.title;
        recipeCoverUrl.value = data.coverUrl;
      },
    },
  });
};

const removeRecipe = () => {
  if (lockedRecipe.value) return;
  recipeId.value = null;
  recipeName.value = "";
  recipeCoverUrl.value = "";
};

// ========== 话题 ==========
const onAddTopic = () => {
  showTopicDialog.value = true;
};

const addTopic = () => {
  const tag = topicInput.value.trim().replace(/^#/, "");
  if (tag && !topics.value.includes(tag) && topics.value.length < 5) {
    topics.value.push(tag);
  }
  topicInput.value = "";
};

const addHotTopic = (tag) => {
  if (!topics.value.includes(tag) && topics.value.length < 5) {
    topics.value.push(tag);
  }
};

const confirmTopic = () => {
  addTopic();
  showTopicDialog.value = false;
};

// ========== 位置 ==========
const onChooseLocation = () => {
  uni.chooseLocation({
    success: (res) => {
      location.value = res.name || res.address || "";
    },
    fail: (err) => {
      if (err.errMsg !== "chooseLocation:fail cancel") {
        console.error("chooseLocation fail:", err);
        uni.showToast({ title: "位置获取失败", icon: "none" });
      }
    },
  });
};

// ========== 发布 / 保存 ==========
const onSubmit = () => {
  if (!canSubmit.value) return;

  const completedMediaIds = mediaList.value
    .filter((m) => m.status === "done" && m.mediaId)
    .map((m) => m.mediaId);

  const uploading = mediaList.value.some((m) => m.status === "uploading");
  if (uploading) {
    showToast({ message: "图片正在上传中，请稍候", icon: "none" });
    return;
  }

  publishing.value = true;

  if (isEditMode.value && checkinId.value) {
    updateCheckin(checkinId.value, {
      note: content.value.trim(),
      mediaIds: completedMediaIds,
    })
      .then(() => {
        showToast({ message: "保存成功", icon: "success" });
        setTimeout(() => {
          uni.navigateBack();
        }, 800);
      })
      .catch(() => {
        publishing.value = false;
      });
  } else if (isResubmit.value && postId.value) {
    resubmitPost(postId.value, {
      content: content.value.trim(),
      mediaIds: completedMediaIds.length ? completedMediaIds : undefined,
      relatedRecipeId: recipeId.value || undefined,
      topics: topics.value.length ? topics.value : undefined,
      location: location.value || undefined,
    })
      .then(() => {
        showToast({ message: "重新提交成功", icon: "success" });
        setTimeout(() => {
          uni.navigateBack();
        }, 800);
      })
      .catch(() => {
        publishing.value = false;
      });
  } else {
    publishFeed({
      content: content.value.trim(),
      mediaIds: completedMediaIds.length ? completedMediaIds : undefined,
      relatedRecipeId: recipeId.value || undefined,
      topics: topics.value.length ? topics.value : undefined,
      location: location.value || undefined,
    })
      .then(() => {
        showToast({ message: "发布成功", icon: "success" });
        setTimeout(() => {
          uni.navigateBack();
        }, 800);
      })
      .catch(() => {
        publishing.value = false;
      });
  }
};

// 防抖工具函数
function debounce<T extends (...args: any[]) => any>(fn: T, delay = 1000): T {
  let timer: ReturnType<typeof setTimeout> | null = null
  return ((...args: any[]) => {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => fn(...args), delay)
  }) as unknown as T
}
const debouncedSubmit = debounce(onSubmit)
</script>

<style lang="scss" scoped>
.publish-feed {
  min-height: 100vh;
  background: #f5f5f5;
  padding-top: 46px;
}

.publish-btn {
  padding: 5px 20px;
  background: linear-gradient(135deg, #ff6b35, #ff8f5e);
  color: #fff;
  border: none;
  border-radius: 18px;
  font-size: 14px;
  font-weight: 600;

  &.disabled {
    opacity: 0.5;
  }
}

// 表单区域
.form-section {
  background: #fff;
  margin: 12px 0;
  padding: 16px;
}

.content-input {
  width: 100%;
  border: none;
  font-size: 15px;
  line-height: 1.6;
  min-height: 120px;
  color: #333;
  outline: none;
  resize: none;
}

.content-input::placeholder {
  color: #ccc;
}

.char-count {
  text-align: right;
  font-size: 12px;
  color: #ccc;
  margin-top: 8px;
}

// 图片上传
.image-upload {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-top: 12px;
}

.upload-item {
  aspect-ratio: 1;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
  background: #f0f0f0;
}

.upload-img {
  width: 100%;
  height: 100%;
}

.upload-progress {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.4);
}

.remove {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-add {
  aspect-ratio: 1;
  border: 2px dashed #ddd;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: #ccc;

  .add-icon {
    font-size: 28px;
  }

  .add-text {
    font-size: 11px;
  }
}

// 菜谱关联卡片
.recipe-link-card {
  background: #fff7e6;
  border-radius: 8px;
  padding: 10px 12px;
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 12px;

  .recipe-icon {
    font-size: 20px;
  }

  .recipe-name {
    font-size: 13px;
    color: #fa8c16;
    font-weight: 500;
    flex: 1;
  }

  .recipe-remove {
    color: #999;
    font-size: 16px;
  }

  .recipe-locked {
    color: #999;
    font-size: 14px;
  }
}

// 选项区
.link-section {
  background: #fff;
  margin: 0 0 12px;
  padding: 0 16px;
}

.link-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px solid #f8f8f8;
  font-size: 14px;
  color: #333;

  &:last-child {
    border-bottom: none;
  }

  &.disabled {
    opacity: 0.5;
    pointer-events: none;
  }
}

.link-icon {
  font-size: 20px;
}

.link-label {
  flex: 1;
}

.link-value {
  color: #999;
  font-size: 13px;
  max-width: 50%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.link-arrow {
  color: #ccc;
}

// 话题弹层
.topic-dialog-body {
  padding: 16px;
}

.topic-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.topic-tag {
  background: linear-gradient(135deg, #ff9a9e, #fecfef);
  color: #333;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 4px;

  .topic-tag-remove {
    font-size: 11px;
    color: #999;
  }

  .topic-tag-lock {
    font-size: 11px;
    color: #999;
  }
}

.topic-input {
  width: 100%;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 10px 12px;
  font-size: 14px;
  outline: none;
}

.hot-topics {
  margin-top: 12px;

  .hot-topics-title {
    font-size: 13px;
    color: #999;
    margin-bottom: 8px;
  }

  .hot-topic-item {
    display: inline-block;
    background: #f5f5f5;
    padding: 6px 12px;
    border-radius: 12px;
    font-size: 13px;
    color: #666;
    margin-right: 8px;
    margin-bottom: 8px;

    .hot-topic-count {
      font-size: 11px;
      color: #999;
      margin-left: 4px;
    }
  }
}


</style>
