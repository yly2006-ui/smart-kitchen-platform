<template>
  <view class="recipe-detail-container">
    <van-nav-bar placeholder style="background-color: #fff;" :fixed="true" title="菜谱详情" @click-left="goBack"
    @click-right="handleShare">
    <template #left>
      <van-icon name="cross" size="25" color="#333" />
    </template>
    <template #right>
      <view class="share-btn">↗ 分享</view>
    </template>
  </van-nav-bar>
  <view class="video-wrapper" ref="wrapperRef" v-if="detail.videoJson && (detail.videoJson.url || detail.videoJson.hlsUrl)"></view>
  <!-- 菜谱信息 -->
  <view class="recipe-header">
    <!-- 封面图 -->
    <image
      v-if="detail.coverUrl"
      :src="resolveUrl(detail.coverUrl)"
      mode="widthFix"
      class="recipe-cover"
      @error="detail.coverUrl = ''"
    />
    <view class="recipe-title">{{ detail.title }}</view>

    <view class="recipe-stats">
      <view class="stat-item">
        <text class="stat-icon">❤️</text>
        <text>{{ detail.likeCount || 0 }} 点赞</text>
      </view>
      <view class="stat-item">
        <text class="stat-icon">⭐</text>
        <text>{{ detail.favoriteCount || 0 }} 收藏</text>
      </view>
      <view class="stat-item">
        <text class="stat-icon">⏱</text>
        <text>{{ detail.cookTime || '0分钟' }}</text>
      </view>
      <view class="stat-item">
        <text class="stat-icon">📊</text>
        <text>{{ getDifficultyText(detail.difficulty) }}</text>
      </view>
    </view>

    <!-- 作者信息 -->
    <view class="author-info" v-if="detail.authorId">
      <image v-if="detail.authorAvatarUrl" :src="resolveUrl(detail.authorAvatarUrl)" class="author-avatar-img" @click="goToUserProfile(detail.authorId)"></image>
      <view v-else class="author-avatar" @click="goToUserProfile(detail.authorId)">
        <text>{{ getAvatarText(detail.authorName) }}</text>
      </view>
      <view class="author-name" @click="goToUserProfile(detail.authorId)">{{ detail.authorName || '未知用户' }}</view>
      <view class="follow-btn" @click="handleFollow" v-if="!isFollowing && detail.authorId !== userStore.userId">+ 关注</view>
      <view class="follow-btn followed" @click="handleUnfollow" v-else-if="isFollowing">已关注</view>
    </view>
  </view>

  <!-- 菜品简介 -->
  <view class="recipe-info">
    <view class="section-title">📝 菜品简介</view>
    <view class="desc">{{ detail.intro || '暂无简介' }}</view>
  </view>

  <!-- 所需食材 -->
  <view class="recipe-info" v-if="detail.ingredientsJson && detail.ingredientsJson.length">
    <view class="section-title">🥬 所需食材</view>
    <view class="ingredients-list">
      <view class="ingredient-item" v-for="(item, index) in detail.ingredientsJson" :key="index">
        <view class="name">{{ item.name }}</view>
        <view class="amount">{{ item.amount }}</view>
      </view>
    </view>
  </view>

  <!-- 烹饪小贴士 -->
  <view class="tips-section" v-if="detail.tipsJson && detail.tipsJson.length">
    <view class="section-title">💡 烹饪小贴士</view>
    <view class="tips-list">
      <view class="tip-item" v-for="(tip, index) in detail.tipsJson" :key="index">
        <text class="tip-icon">💡</text>
        <text class="tip-text">{{ tip.text || tip }}</text>
      </view>
    </view>
  </view>

  <!-- 图文步骤 -->
  <view class="steps-section" v-if="detail.stepsJson && detail.stepsJson.length">
    <view class="section-title">📖 图文步骤</view>
    <view class="steps-list">
      <view class="step-item" v-for="(step, index) in detail.stepsJson" :key="index">
        <view class="step-num">{{ index + 1 }}</view>
        <view class="step-content">
          <image :src="resolveUrl(step.imageUrl)" mode="widthFix" class="step-image" v-if="step.imageUrl" @error="step.imageUrl = ''"></image>
          <view class="step-text" v-if="step.content">{{ step.content }}</view>
        </view>
      </view>
    </view>
  </view>

  <!-- 评论区 -->
  <view class="comment-section">
    <view class="section-title">💬 评论区 <text class="comment-count">共 {{ commentTotal || 0 }} 条评论</text></view>

    <!-- 评论输入框 -->
    <view class="comment-input-bar">
      <image v-if="currentUser?.avatarUrl" :src="resolveUrl(currentUser.avatarUrl)" class="input-avatar-img"></image>
      <view v-else class="input-avatar">{{ getCurrentUserAvatar() }}</view>
      <view class="input-wrap">
        <view v-if="replyTo" class="reply-tip">
          回复 @{{ replyTo.name }}
          <text class="cancel-reply" @click="cancelReply">✕</text>
        </view>
        <input type="text" v-model="commentInput" :placeholder="replyTo ? `回复 @${replyTo.name}：` : '说点什么吧...'" @confirm="handleSendComment" confirm-type="send" />
      </view>
      <button class="send-btn" @click="handleSendComment" :disabled="!commentInput.trim()">发送</button>
    </view>

    <!-- 评论列表 -->
    <view class="comments-list">
      <view class="comment-item" v-for="comment in comments" :key="comment.id" @longpress="handleCommentLongpress(comment)" @touchstart="onTouchStart" @touchmove="onTouchMove">
        <image v-if="comment.userAvatar" :src="resolveUrl(comment.userAvatar)" class="comment-avatar-img" @click="goToUserProfile(comment.userId)"></image>
        <view v-else class="comment-avatar" @click="goToUserProfile(comment.userId)">{{ getAvatarText(comment.userName) }}</view>
        <view class="comment-body">
          <view class="comment-header">
            <view class="comment-name" @click="goToUserProfile(comment.userId)">{{ comment.userName || '匿名用户' }}</view>
            <view class="comment-time">{{ comment.timeText }}</view>
          </view>
          <view class="comment-text disabled" v-if="comment.status === 'rejected'">该评论违规已被屏蔽</view>
          <view class="comment-text" v-else>{{ comment.content }}</view>
          <view v-if="comment.status !== 'rejected'" class="comment-actions">
            <view class="action-item" @click="handleLikeComment(comment.id, comment.isLiked)">
              <text :class="['like-icon', comment.isLiked ? 'liked' : '']">{{ comment.isLiked ? '❤️' : '🤍' }}</text>
              <text>{{ comment.likeCount || 0 }}</text>
            </view>
            <view class="action-item" @click="handleReply(comment.id, comment.userName)">
              <text>💬 回复</text>
            </view>
          </view>
          <!-- 回复子项 -->
          <view class="reply-item" v-for="reply in comment.replies" :key="reply.id" @longpress.stop="handleReplyLongpress(reply)" @touchstart.stop="onTouchStart" @touchmove.stop="onTouchMove">
            <image v-if="reply.userAvatar" :src="resolveUrl(reply.userAvatar)" class="reply-avatar-img" @click="goToUserProfile(reply.userId)"></image>
            <view v-else class="reply-avatar" @click="goToUserProfile(reply.userId)">{{ getAvatarText(reply.userName) }}</view>
            <view class="reply-body">
              <view class="reply-header">
                <view class="reply-name" @click="goToUserProfile(reply.userId)">
                  {{ reply.userName || '匿名用户' }}
                  <text v-if="reply.isAuthor" class="author-tag">作者</text>
                </view>
                <view class="reply-time">{{ reply.timeText }}</view>
              </view>
              <view class="reply-text disabled" v-if="reply.status === 'rejected'">该评论违规已被屏蔽</view>
              <view class="reply-text" v-else>{{ reply.content }}</view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="load-more" @click="loadMoreComments" v-if="hasMoreComments">
      查看更多评论 ↓
    </view>
  </view>

  <!-- 底部操作栏 -->
  <view class="bottom-bar">
    <view class="action-btn" @click="handleLike" :class="{ liked: isLiked }">
      <text class="icon">{{ isLiked ? '❤️' : '🤍' }}</text>
      <text>{{ detail.likeCount || 0 }}</text>
    </view>
    <view class="action-btn" @click="handleCollect" :class="{ favorited: isFavorited }">
      <text class="icon">{{ isFavorited ? '★' : '☆' }}</text>
      <text>收藏</text>
    </view>
    <view class="action-btn" @click="scrollToComments">
      <text class="icon">💬</text>
      <text>评论</text>
    </view>
    <view class="submit-work" @click="handleSubmitWork">📸 交作业</view>
  </view>
  </view>

  <view v-if="backTopVisible" class="back-top" @click="scrollToTop">↑</view>

  <!-- 分享面板 -->
  <van-popup
    v-model:show="showShareSheet"
    position="bottom"
    :overlay="true"
    :close-on-click-overlay="true"
    round
    :style="{ background: '#f5f5f5' }"
  >
    <view class="share-panel">
      <!-- 标题栏 -->
      <view class="share-header">
        <text class="share-title">分享至</text>
        <van-icon name="cross" size="22" color="#999" @click="showShareSheet = false" />
      </view>

      <!-- 互关好友行 -->
      <view class="friend-section" v-if="friends.length > 0">
        <scroll-view scroll-x class="friend-scroll" :show-scrollbar="false">
          <view class="friend-list">
            <view
              class="friend-item"
              v-for="friend in friends.slice(0, 10)"
              :key="friend.userId"
              @click="shareToFriend(friend)"
            >
              <image
                v-if="friend.avatar"
                :src="resolveUrl(friend.avatar)"
                class="friend-avatar"
                mode="aspectFill"
              />
              <view v-else class="friend-avatar-placeholder">
                <text>{{ (friend.nickName || '?').charAt(0).toUpperCase() }}</text>
              </view>
              <text class="friend-name">{{ friend.nickName || '好友' }}</text>
            </view>
          </view>
        </scroll-view>
      </view>

      <!-- 分享渠道 -->
      <view class="channel-row">
        <!-- 微信好友 -->
        <view class="channel-item" @click="shareToWechat">
          <view class="channel-icon wechat-icon">
            <van-icon name="wechat" size="28" color="#fff" />
          </view>
          <text class="channel-label">微信好友</text>
        </view>

        <!-- 复制链接 -->
        <view class="channel-item" @click="shareCopyLink">
          <view class="channel-icon link-icon">
            <van-icon name="link-o" size="24" color="#666" />
          </view>
          <text class="channel-label">复制链接</text>
        </view>
      </view>

      <!-- 取消 -->
      <view class="share-cancel" @click="showShareSheet = false">
        <text>取消</text>
      </view>
    </view>
  </van-popup>

  <!-- 长按操作选项 -->
  <van-action-sheet
    v-model:show="showSheet"
    :actions="reportTargetType === 'comment' ? sheetActions : sheetActionsReply"
    cancel-text="取消"
    close-on-click-action
    @cancel="showSheet = false"
    @select="handleSelect"
  />
  <!-- 举报原因选择 -->
  <van-action-sheet
    v-model:show="showReportSheet"
    title="选择举报原因"
    :actions="reportActions"
    cancel-text="取消"
    close-on-click-action
    @cancel="showReportSheet = false"
    @select="handleReportSelect"
  />
  <!-- 补充原因输入弹窗 -->
  <van-dialog
    v-model:show="showReasonDialog"
    title="补充举报原因（可选）"
    show-cancel-button
    confirm-button-text="提交"
    cancel-button-text="跳过"
    @confirm="confirmReport"
    @cancel="cancelReasonInput"
  >
    <van-field
      v-model="reportReasonInput"
      :placeholder="`已选择：${selectedReportType}，可补充具体描述...`"
      type="textarea"
      :autosize="{ minHeight: 60, maxHeight: 120 }"
      maxlength="200"
      show-word-limit
    />
  </van-dialog>
</template>

<script setup lang="ts">
// #ifdef H5
import videojs from "video.js";
import "video.js/dist/video-js.css";
import "@videojs/http-streaming";
// #endif

import { ref, watch, nextTick, onMounted, onUnmounted } from "vue";
import env from "@/utils/env";
import { getRecipeDetail, likeRecipe, unlikeRecipe, collectRecipe, uncollectRecipe, shareRecipe } from "@/api/recipe";
import { recipeComments, createRecipeComment, likeComment, cancelLikeComment, reportComment } from "@/api/comments";
import { followUser, unfollowUser, userInfo, friendList } from "@/api/user";
import { useUserStore } from "@/stores/user";
import { onLoad, onPageScroll } from '@dcloudio/uni-app';
import { useLongPressGuard } from '@/composables/useLongPressGuard'

const userStore = useUserStore();

const { hasMoved, onTouchStart, onTouchMove } = useLongPressGuard()

const detail = ref<any>({
  coverUrl: "",
  videoJson: null,
});

const wrapperRef = ref<any>(null);
const videoRef = ref<any>(null);
let player: any = null;

// 评论相关
const comments = ref<any[]>([]);
const commentInput = ref("");
const commentPage = ref(1);
const commentTotal = ref(0);
const hasMoreComments = ref(false);
const replyTo = ref<{ id: number; name: string } | null>(null);

// 长按举报相关
const showSheet = ref(false);
const showReportSheet = ref(false);
const reportTargetId = ref(0);
const reportTargetType = ref<"comment" | "reply">("comment");
const sheetActions = [
  { name: "回复" },
  { name: "举报", color: "#ee0a24" },
];
const sheetActionsReply = [
  { name: "举报", color: "#ee0a24" },
];
const reportActions = [
  { name: "垃圾广告" },
  { name: "不实信息" },
  { name: "人身攻击" },
  { name: "抄袭" },
  { name: "其他" },
];
const selectedReportType = ref("");
const showReasonDialog = ref(false);
const reportReasonInput = ref("");

// 用户状态
const isFollowing = ref(false);
const isLiked = ref(false);
const isFavorited = ref(false);

const backTopVisible = ref(false)
onPageScroll((e: any) => {
	backTopVisible.value = e.scrollTop > 500
})
const scrollToTop = () => {
	uni.pageScrollTo({ scrollTop: 0, duration: 300 })
}

const currentUser = ref<any>(null);

// 当前菜谱 ID
const currentRecipeId = ref<number>(0);


function getDifficultyText(level: string) {
  const map: any = { easy: "简单", medium: "中等", hard: "困难" };
  return map[level] || level || "未知";
}

function getAvatarText(name: string) {
  return name ? name.charAt(0).toUpperCase() : "?";
}

function resolveUrl(path: string) {
  if (!path) return "";
  if (path.startsWith("http")) return path;
  return env.BASE_URL + path;
}

function getCurrentUserAvatar() {
  return currentUser.value?.nickname ? currentUser.value.nickname.charAt(0).toUpperCase() : "我";
}

function formatTime(dateStr: string) {
  if (!dateStr) return "";
  const date = new Date(dateStr);
  const now = new Date();
  const diff = now.getTime() - date.getTime();
  const minutes = Math.floor(diff / 60000);
  const hours = Math.floor(diff / 3600000);
  const days = Math.floor(diff / 86400000);
  if (minutes < 1) return "刚刚";
  if (minutes < 60) return `${minutes}分钟前`;
  if (hours < 24) return `${hours}小时前`;
  if (days < 7) return `${days}天前`;
  return dateStr.split("T")[0];
}

function goBack() {
  uni.navigateBack();
}

// ========== 分享面板 ==========
const showShareSheet = ref(false);
const shareLoading = ref(false);
const friends = ref<any[]>([]);

interface Friend {
  userId: number;
  nickName: string;
  avatar: string;
}

function handleShare() {
  showShareSheet.value = true;
  if (friends.value.length === 0) {
    fetchFriends();
  }
}

async function fetchFriends() {
  try {
    const res = await friendList();
    const list: any[] = res.data?.items || res.data?.list || res.data || [];
    friends.value = list
      .map((item: any) => ({
        userId: item.userId || item.id,
        nickName: item.nickName || item.nickname || item.name || "好友",
        avatar: item.avatar || item.avatarUrl || "",
      }))
      .filter((f: Friend) => f.userId && f.userId !== userStore.userId);
  } catch {
    // 好友列表加载失败不阻塞分享面板
  }
}

/** 分享给互关好友 */
async function shareToFriend(friend: Friend) {
  if (!currentRecipeId.value) return;
  showShareSheet.value = false;
  shareLoading.value = true;
  try {
    const res: any = await shareRecipe(
      currentRecipeId.value,
      "user",
      friend.userId,
      detail.value.title || "分享了一个菜谱"
    );
    if (res.code === 200) {
      uni.showToast({ title: `已分享给 ${friend.nickName}`, icon: "success" });
    } else {
      uni.showToast({ title: res.msg || "分享失败", icon: "none" });
    }
  } catch {
    uni.showToast({ title: "分享失败", icon: "none" });
  } finally {
    shareLoading.value = false;
  }
}

/** 分享到微信 */
function shareToWechat() {
  showShareSheet.value = false;
  const shareText = `【${detail.value.title || "菜谱"}】${detail.value.intro || ""}`;
  const shareUrl = `${env.BASE_URL}/#/pages/tab-recipe/recipe-detail/recipe-detail?id=${currentRecipeId.value}`;

  // #ifdef H5
  uni.setClipboardData({
    data: `${shareText}\n${shareUrl}`,
    success: () => {
      uni.showToast({ title: "已复制链接，请打开微信粘贴", icon: "none", duration: 2500 });
      // 尝试唤起微信
      setTimeout(() => {
        const link = document.createElement("a");
        link.href = "weixin://";
        link.click();
      }, 300);
    },
  });
  // #endif

  // #ifdef MP-WEIXIN
  uni.showToast({ title: "请点击右上角菜单分享", icon: "none" });
  // #endif
}

/** 复制链接 */
function shareCopyLink() {
  showShareSheet.value = false;
  const shareUrl = `${env.BASE_URL}/#/pages/tab-recipe/recipe-detail/recipe-detail?id=${currentRecipeId.value}`;
  uni.setClipboardData({
    data: shareUrl,
    success: () => {
      uni.showToast({ title: "链接已复制", icon: "success" });
    },
  });
}

function goToUserProfile(userId: number) {
  if (!userId) return
  if (userId === userStore.userId) {
    uni.switchTab({ url: '/pages/profile/profile' })
    return
  }
  uni.navigateTo({
    url: '/pages/user-profile/user-profile?userId=' + userId
  })
}

async function fetchDetail(id: number) {
  try {
    const res: any = await getRecipeDetail(id);
    if (res.code === 200 && res.data) {
      const data = res.data;
      detail.value = { ...detail.value, ...data };
      currentRecipeId.value = id;
      isLiked.value = data.isLiked || false;
      isFavorited.value = data.isFavorited || false;
      isFollowing.value = data.isFollowed || false;
      fetchComments();
    }
  } catch {
    uni.showToast({ title: "加载失败", icon: "none" });
  }
}

// 获取评论列表
async function fetchComments() {
  if (!currentRecipeId.value) return;
  try {
    const res: any = await recipeComments(currentRecipeId.value, {
      pageNum: commentPage.value,
      pageSize: 10,
    });
    if (res.code === 200 && res.data) {
      const list = res.data.page?.records || [];
      if (commentPage.value === 1) {
        comments.value = list;
      } else {
        comments.value = [...comments.value, ...list];
      }
      commentTotal.value = res.data.totalComments || res.data.page?.total || 0;
      hasMoreComments.value = list.length >= 10;
    }
  } catch {
    // 静默失败
  }
}

function loadMoreComments() {
  commentPage.value++;
  fetchComments();
}

async function handleSendComment() {
  const content = commentInput.value.trim();
  if (!content) return;
  try {
    const data: any = { content };
    if (replyTo.value) {
      data.parentId = replyTo.value.id;
    }
    const res: any = await createRecipeComment(currentRecipeId.value, data);
    if (res.code === 200) {
      commentInput.value = "";
      replyTo.value = null;
      commentPage.value = 1;
      fetchComments();
    } else {
      uni.showToast({ title: res.msg || "评论失败", icon: "none" });
    }
  } catch {
    uni.showToast({ title: "评论失败", icon: "none" });
  }
}

async function handleLikeComment(commentId: number, liked: boolean) {
  try {
    const res: any = liked
      ? await cancelLikeComment(commentId)
      : await likeComment(commentId);
    if (res.code === 200) {
      // 更新本地状态
      const comment = comments.value.find((c: any) => c.id === commentId);
      if (comment) {
        comment.isLiked = !liked;
        comment.likeCount = (comment.likeCount || 0) + (liked ? -1 : 1);
      }
    }
  } catch {
    uni.showToast({ title: "操作失败", icon: "none" });
  }
}

function handleReply(commentId: number, userName: string) {
  replyTo.value = { id: commentId, name: userName };
  commentInput.value = "";
}

function cancelReply() {
  replyTo.value = null;
  commentInput.value = "";
}

// 长按一级评论
function handleCommentLongpress(comment: any) {
  if (hasMoved.value) return
  reportTargetId.value = comment.id;
  reportTargetType.value = "comment";
  showSheet.value = true;
}

// 长按回复评论
function handleReplyLongpress(reply: any) {
  if (hasMoved.value) return
  reportTargetId.value = reply.id;
  reportTargetType.value = "reply";
  showSheet.value = true;
}

// 选择操作选项
function handleSelect(action: any) {
  if (action.name === "回复") {
    const comment = comments.value.find((c: any) => c.id === reportTargetId.value);
    if (comment) {
      handleReply(comment.id, comment.userName);
    }
  } else if (action.name === "举报") {
    showReportSheet.value = true;
  }
}

// 选择举报类型 → 弹出原因输入框
function handleReportSelect(action: any) {
  selectedReportType.value = action.name;
  reportReasonInput.value = "";
  showReasonDialog.value = true;
}

// 确认提交举报（可选补充原因）
function confirmReport() {
  const data: any = {
    targetType: "comment",
    targetId: reportTargetId.value,
    reasonType: selectedReportType.value,
  };
  const detail = reportReasonInput.value.trim();
  if (detail) {
    data.reason = detail;
  }
  reportComment(data).then(() => {
    uni.showToast({ title: "举报成功", icon: "success" });
  }).catch(() => {
    uni.showToast({ title: "举报失败", icon: "none" });
  });
  showReasonDialog.value = false;
}

// 取消输入原因 — 仍以举报类型提交
function cancelReasonInput() {
  reportComment({
    targetType: "comment",
    targetId: reportTargetId.value,
    reasonType: selectedReportType.value,
  }).then(() => {
    uni.showToast({ title: "举报成功", icon: "success" });
  }).catch(() => {
    uni.showToast({ title: "举报失败", icon: "none" });
  });
  showReasonDialog.value = false;
}

function scrollToComments() {
  const commentEl = document.querySelector(".comment-section");
  if (commentEl) {
    commentEl.scrollIntoView({ behavior: "smooth" });
  }
}

async function handleFollow() {
  if (!detail.value.authorId) return;
  try {
    const res: any = await followUser(detail.value.authorId);
    if (res.code === 200) {
      isFollowing.value = true;
      uni.showToast({ title: "已关注", icon: "none" });
    }
  } catch {
    uni.showToast({ title: "关注失败", icon: "none" });
  }
}

async function handleUnfollow() {
  if (!detail.value.authorId) return;
  try {
    const res: any = await unfollowUser(detail.value.authorId);
    if (res.code === 200) {
      isFollowing.value = false;
      uni.showToast({ title: "已取消关注", icon: "none" });
    }
  } catch {
    uni.showToast({ title: "操作失败", icon: "none" });
  }
}

async function handleLike() {
  const recipeId = currentRecipeId.value;
  if (!recipeId) return;
  try {
    const res: any = isLiked.value
      ? await unlikeRecipe(recipeId)
      : await likeRecipe(recipeId);
    if (res.code === 200) {
      isLiked.value = !isLiked.value;
      if (isLiked.value) {
        detail.value.likeCount = (detail.value.likeCount || 0) + 1;
      } else {
        detail.value.likeCount = Math.max(0, (detail.value.likeCount || 0) - 1);
      }
    }
  } catch {
    uni.showToast({ title: "操作失败", icon: "none" });
  }
}

async function handleCollect() {
  const recipeId = currentRecipeId.value;
  if (!recipeId) return;
  try {
    const res: any = isFavorited.value
      ? await uncollectRecipe(recipeId)
      : await collectRecipe(recipeId);
    if (res.code === 200) {
      isFavorited.value = !isFavorited.value;
      if (isFavorited.value) {
        detail.value.favoriteCount = (detail.value.favoriteCount || 0) + 1;
      } else {
        detail.value.favoriteCount = Math.max(0, (detail.value.favoriteCount || 0) - 1);
      }
    }
  } catch {
    uni.showToast({ title: "操作失败", icon: "none" });
  }
}

function handleSubmitWork() {
  uni.navigateTo({
    url: `/pages/tab-feed/publish-feed/publish-feed?recipeId=${currentRecipeId.value}&recipeName=${encodeURIComponent(detail.value.title || '')}`
  });
}

// 获取当前用户信息
async function fetchCurrentUser() {
  try {
    const res: any = await userInfo();
    if (res.code === 200 && res.data) {
      currentUser.value = res.data;
    }
  } catch {
    // 静默失败
  }
}

// #ifdef H5
function initPlayer() {
  if (!videoRef.value) {
    console.warn("video 元素未就绪");
    return;
  }

  const videoJson = detail.value.videoJson;
  if (!videoJson?.url && !videoJson?.hlsUrl) return;

  if (player) {
    player.dispose();
    player = null;
  }

  player = videojs(videoRef.value, {
    controls: true,
    autoplay: false,
    preload: "auto",
    fluid: true,
    poster: videoJson?.cover || resolveUrl(detail.value.coverUrl),
    sources: [
      {
        src: videoJson.hlsUrl ? resolveUrl(videoJson.hlsUrl) : resolveUrl(videoJson.url),
        type: videoJson.hlsUrl ? "application/x-mpegURL" : "video/mp4",
      },
    ],
    controlBar: {
      volumePanel: { inline: false },
      children: [
        "playToggle",
        "volumePanel",
        "currentTimeDisplay",
        "timeDivider",
        "durationDisplay",
        "progressControl",
        "playbackRateMenuButton",
        "fullscreenToggle",
      ],
    },
  });

  player.ready(() => {
    console.log("Video.js initialized");
  });
}

watch(
  () => detail.value.videoJson,
  (videoJson) => {
    if (!videoJson) return;
    nextTick(() => {
      if (!videoRef.value) {
        const wrapper = wrapperRef.value?.$el || wrapperRef.value;
        if (!wrapper) return;
        const videoEl = document.createElement("video");
        videoEl.className = "video-js vjs-big-play-centered vjs-theme-city";
        videoEl.setAttribute("playsinline", "");
        videoEl.setAttribute("webkit-playsinline", "");
        videoEl.setAttribute("preload", "auto");
        wrapper.appendChild(videoEl);
        videoRef.value = videoEl;
      }
      initPlayer();
    });
  },
);

onMounted(() => {
  const wrapper = wrapperRef.value?.$el || wrapperRef.value;
  if (!wrapper) return;

  // 用原生 DOM API 创建 video 元素，绕开 uni-app 的 video 组件包装
  const videoEl = document.createElement("video");
  videoEl.className = "video-js vjs-big-play-centered vjs-theme-city";
  videoEl.setAttribute("playsinline", "");
  videoEl.setAttribute("webkit-playsinline", "");
  videoEl.setAttribute("preload", "auto");
  wrapper.appendChild(videoEl);
  videoRef.value = videoEl;
});

onUnmounted(() => {
  if (player) {
    player.dispose();
    player = null;
  }
});
// #endif

onLoad((options: any) => {
  const id = Number(options?.id);
  if (id) {
    currentRecipeId.value = id;
    fetchDetail(id);
    fetchCurrentUser();
  }
});
</script>

<style lang="scss" scoped>
::v-deep .vjs-icon-placeholder:before {
  font-size: 1.4em;
  color: #fff;
}

::v-deep .vjs-button {
  background: none;
  border: none;
}

.cover-image {
  width: 100%;
  display: block;
}

.video-wrapper {
  width: 100%;
  background: #000;
}

/* 菜谱头部 */
.recipe-header {
  background: #fff;
  padding: 0 16px 16px;

  .recipe-cover {
    width: calc(100% + 32px);
    margin: 0 -16px 16px;
    border-radius: 0;
    display: block;
  }

  .nav-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8px 0;
  }

  .back,
  .share {
    font-size: 16px;
    color: #333;
    padding: 4px 8px;
  }

  .title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
  }

  .recipe-title {
    font-size: 20px;
    font-weight: 700;
    color: #333;
    margin-bottom: 8px;
  }

  .recipe-stats {
    display: flex;
    gap: 16px;
    font-size: 13px;
    color: #999;
    margin-bottom: 12px;
  }

  .stat-item {
    display: flex;
    align-items: center;
    gap: 2px;
  }

  .stat-icon {
    font-size: 14px;
  }
}

/* 作者信息 */
.author-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid #f5f5f5;

  .author-avatar {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    background: linear-gradient(135deg, #ff9a9e, #fecfef);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    color: #fff;
  }

  .author-avatar-img {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    object-fit: cover;
  }

  .author-name {
    font-size: 14px;
    color: #333;
    font-weight: 500;
  }

  .follow-btn {
    margin-left: auto;
    padding: 4px 16px;
    border: 1px solid #ff6b35;
    color: #ff6b35;
    border-radius: 16px;
    font-size: 12px;
    background: none;

    &.followed {
      background: #f5f5f5;
      border-color: #ddd;
      color: #999;
    }
  }
}

/* 菜品简介 / 食材 */
.recipe-info {
  background: #fff;
  margin-top: 10px;
  padding: 16px;

  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 12px;
  }

  .desc {
    font-size: 14px;
    color: #666;
    line-height: 1.6;
  }

  .ingredients-list {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 8px;
  }

  .ingredient-item {
    display: flex;
    justify-content: space-between;
    padding: 8px 12px;
    background: #f9f9f9;
    border-radius: 8px;
    font-size: 13px;

    .name {
      color: #333;
    }

    .amount {
      color: #999;
    }
  }
}

/* 烹饪小贴士 */
.tips-section {
  background: #fff;
  margin-top: 10px;
  padding: 16px;

  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 12px;
  }

  .tips-list {
    .tip-item {
      display: flex;
      gap: 8px;
      font-size: 13px;
      color: #666;
      line-height: 1.6;
      margin-bottom: 8px;
    }

    .tip-icon {
      color: #fa8c16;
      flex-shrink: 0;
    }
  }
}

/* 图文步骤 */
.steps-section {
  background: #fff;
  margin-top: 10px;
  padding: 16px;

  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 16px;
  }

  .steps-list {
    .step-item {
      display: flex;
      gap: 12px;
      margin-bottom: 20px;
    }

    .step-num {
      width: 28px;
      height: 28px;
      border-radius: 50%;
      background: linear-gradient(135deg, #ff6b35, #ff8f5e);
      color: #fff;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 13px;
      font-weight: 600;
      flex-shrink: 0;
      margin-top: 2px;
    }

    .step-content {
      flex: 1;
    }

    .step-text {
      font-size: 14px;
      color: #333;
      line-height: 1.6;
    }
    .step-image {
      width: 100%;
      border-radius: 8px;
      margin-bottom: 8px;
    }
  }
}

/* 评论区 */
.comment-section {
  background: #fff;
  margin-top: 10px;
  padding: 16px;
  padding-bottom: 80px;

  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 16px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .comment-count {
    font-size: 13px;
    color: #999;
    font-weight: 400;
  }
}

/* 评论输入框 - 吸顶 */
.comment-input-bar {
  position: sticky;
  top: calc(var(--status-bar-height, 0px) + 44px);
  z-index: 10;
  background: #fff;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;

  .input-avatar-img {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    object-fit: cover;
    flex-shrink: 0;
  }

  .input-avatar {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    background: linear-gradient(135deg, #ff6b35, #ff8f5e);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    color: #fff;
    flex-shrink: 0;
  }

  .input-wrap {
    flex: 1;
    display: flex;
    flex-direction: column;
    background: #f5f5f5;
    border-radius: 20px;
    padding: 4px 14px 8px;

    .reply-tip {
      font-size: 12px;
      color: #ff6b35;
      padding: 4px 0;
      display: flex;
      align-items: center;
      justify-content: space-between;

      .cancel-reply {
        font-size: 14px;
        color: #999;
      }
    }

    input {
      border: none;
      background: none;
      outline: none;
      font-size: 14px;
      color: #333;
      width: 100%;
    }
  }

  .send-btn {
    padding: 6px 14px;
    background: #ff6b35;
    color: #fff;
    border: none;
    border-radius: 16px;
    font-size: 13px;
    flex-shrink: 0;

    &[disabled] {
      opacity: 0.5;
    }
  }
}

/* 评论列表 */
.comments-list {
  .comment-item {
    display: flex;
    gap: 10px;
    margin-bottom: 18px;
  }

  .comment-avatar {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    background: linear-gradient(135deg, #ff9a9e, #fecfef);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    color: #fff;
    flex-shrink: 0;
  }

  .comment-avatar-img {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    flex-shrink: 0;
  }

  .comment-body {
    flex: 1;
  }

  .comment-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 4px;
  }

  .comment-name {
    font-size: 13px;
    color: #333;
    font-weight: 500;
  }

  .comment-time {
    font-size: 11px;
    color: #bbb;
  }

  .comment-text {
    font-size: 14px;
    color: #333;
    line-height: 1.6;
    margin-bottom: 6px;
  }

  .comment-actions {
    display: flex;
    align-items: center;
    gap: 16px;
    font-size: 12px;
    color: #999;

    .action-item {
      display: flex;
      align-items: center;
      gap: 3px;

      .liked {
        color: #ff4d4f;
      }
    }
  }

  .reply-item {
    display: flex;
    gap: 8px;
    margin-top: 10px;
    padding: 10px 12px;
    background: #f9f9f9;
    border-radius: 8px;

    .reply-avatar {
      width: 24px;
      height: 24px;
      border-radius: 50%;
      background: linear-gradient(135deg, #a1c4fd, #c2e9fb);
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 10px;
      color: #fff;
      flex-shrink: 0;
    }

    .reply-avatar-img {
      width: 24px;
      height: 24px;
      border-radius: 50%;
      flex-shrink: 0;
    }

    .reply-body {
      flex: 1;
    }

    .reply-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 2px;
    }

    .reply-name {
      font-size: 12px;
      color: #333;
      font-weight: 500;
    }

    .author-tag {
      font-size: 10px;
      color: #ff6b35;
      background: #fff7e6;
      padding: 1px 6px;
      border-radius: 4px;
      margin-left: 4px;
    }

    .reply-time {
      font-size: 11px;
      color: #bbb;
    }

    .reply-text {
      font-size: 13px;
      color: #666;
      line-height: 1.5;
    }
  }
}

.load-more {
  text-align: center;
  padding: 12px 0;
  font-size: 13px;
  color: #ff6b35;
}

/* 底部操作栏 */
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  border-top: 1px solid #eee;
  padding: 8px 16px;
  display: flex;
  align-items: center;
  gap: 16px;
  z-index: 200;

  .action-btn {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 2px;
    font-size: 10px;
    color: #999;

    .icon {
      font-size: 22px;
    }

    &.liked .icon {
      color: #ff4d4f;
    }

    &.favorited .icon {
      color: #faad14;
    }
  }

  .submit-work {
    flex: 1;
    background: linear-gradient(135deg, #ff6b35, #ff8f5e);
    color: #fff;
    border: none;
    border-radius: 22px;
    padding: 10px 0;
    font-size: 15px;
    font-weight: 600;
    text-align: center;
  }
}

.back-top {
	position: fixed;
	bottom: 120rpx;
	right: 40rpx;
	width: 80rpx;
	height: 80rpx;
	border-radius: 50%;
	background: #ff6b35;
	color: #fff;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 36rpx;
	z-index: 999;
	box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.15);
}

/* ========== 分享面板 ========== */
.share-panel {
  padding: 0 16px 20px;
  background: #f5f5f5;
  border-radius: 16px 16px 0 0;
}

.share-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 4px 12px;
}

.share-title {
  font-size: 17px;
  font-weight: 600;
  color: #333;
}

/* 互关好友行 */
.friend-section {
  margin-bottom: 16px;
}

.friend-scroll {
  width: 100%;
  white-space: nowrap;
}

.friend-list {
  display: inline-flex;
  gap: 16px;
}

.friend-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  min-width: 60px;
}

.friend-avatar {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: #e8e8e8;
}

.friend-avatar-placeholder {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff9a9e, #fecfef);
  display: flex;
  align-items: center;
  justify-content: center;
}

.friend-avatar-placeholder text {
  font-size: 18px;
  color: #fff;
  font-weight: 600;
}

.friend-name {
  font-size: 11px;
  color: #666;
  max-width: 60px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  text-align: center;
}

/* 分享渠道 */
.channel-row {
  display: flex;
  justify-content: center;
  gap: 48px;
  padding: 8px 0 16px;
  background: #fff;
  border-radius: 12px;
  margin-bottom: 12px;
}

.channel-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.channel-icon {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.wechat-icon {
  background: #07c160;
}

.link-icon {
  background: #f0f0f0;
  border: 1px solid #e0e0e0;
}

.channel-label {
  font-size: 12px;
  color: #666;
}

/* 取消按钮 */
.share-cancel {
  background: #fff;
  border-radius: 12px;
  padding: 14px 0;
  text-align: center;
  font-size: 16px;
  color: #333;
}

</style>
