<template>
  <!-- 嵌入模式 -->
  <div v-if="embedded" class="modal-body" v-loading="loading" element-loading-text="加载中...">
    <!-- 菜谱详情 -->
    <template v-if="targetType === 'recipe' && detail">
      <div class="recipe-header">
        <div class="cover">
          <img :src="baseUrl + detail.coverUrl" alt="" />
        </div>
        <div class="recipe-meta">
          <h3>{{ detail.title }}</h3>
          <div class="tag-row">
            <span class="tag">{{ detail.categoryName }}</span>
            <span v-if="detail.difficulty === 'easy'" class="tag tag-green">简单</span>
            <span v-else-if="detail.difficulty === 'medium'" class="tag tag-orange">中等</span>
            <span v-else-if="detail.difficulty === 'hard'" class="tag tag-red">困难</span>
            <span class="tag tag-blue">{{ detail.cookTime }}</span>
          </div>
          <p class="intro">{{ detail.intro }}</p>
        </div>
      </div>
      <div class="section-box">
        <h4 class="section-title">作者</h4>
        <div class="user-info-row">
          <el-avatar :size="36" :src="detail.authorAvatarUrl ? baseUrl + detail.authorAvatarUrl : ''" :icon="UserFilled" />
          <span class="user-name">{{ detail.authorName || '-' }}</span>
        </div>
      </div>
      <div class="section-box" v-if="detail.ingredientsJson && detail.ingredientsJson.length">
        <h4 class="section-title">所需食材</h4>
        <div class="ingredients-list">
          <div v-for="(item, idx) in detail.ingredientsJson" :key="idx">{{ item.name }} {{ item.amount }}</div>
        </div>
      </div>
      <div class="section-box" v-if="detail.stepsJson && detail.stepsJson.length">
        <h4 class="section-title">图文步骤</h4>
        <div class="steps-list">
          <div v-for="(item, idx) in detail.stepsJson" :key="idx" class="step-item">
            <div class="step-number">{{ idx + 1 }}</div>
            <div class="step-content">{{ item.content }}</div>
          </div>
        </div>
      </div>
      <div class="meta-row">
        <span>点赞 {{ detail.likeCount || 0 }}</span>
        <span>收藏 {{ detail.favoriteCount || 0 }}</span>
        <span>评论 {{ detail.commentCount || 0 }}</span>
      </div>
    </template>

    <!-- 动态/Feed 详情 -->
    <template v-if="(targetType === 'feed' || targetType === 'post') && detail">
      <div class="section-box">
        <div class="detail-label">发布用户</div>
        <div class="user-info-row">
          <el-avatar :size="36" :src="detail.avatarUrl ? baseUrl + detail.avatarUrl : ''" :icon="UserFilled" />
          <div>
            <div class="user-name">{{ detail.nickname || '-' }}</div>
            <div class="user-sub">UID: {{ detail.userId || '-' }}</div>
          </div>
        </div>
      </div>
      <div class="section-box" v-if="detail.content || imageList.length">
        <div class="detail-label">动态内容</div>
        <div v-if="detail.content" class="content-text">{{ detail.content }}</div>
        <div v-if="imageList.length" class="image-row">
          <img v-for="(img, idx) in imageList" :key="idx" :src="baseUrl + img" class="detail-img" />
        </div>
      </div>
      <div class="meta-grid">
        <div><span class="meta-label">发布时间</span><span>{{ formatDate(detail.createdAt) }}</span></div>
        <div><span class="meta-label">点赞数</span><span>{{ detail.likeCount || 0 }}</span></div>
        <div><span class="meta-label">评论数</span><span>{{ detail.commentCount || 0 }}</span></div>
        <div><span class="meta-label">状态</span><span>{{ statusLabel(detail.status) }}</span></div>
      </div>
    </template>

    <!-- 评论详情 -->
    <template v-if="targetType === 'comment' && detail">
      <div class="section-box" v-if="detail.content">
        <div class="detail-label">评论内容</div>
        <div class="content-text">{{ detail.content }}</div>
      </div>
      <!-- 被举报用户 -->
      <div v-if="detail.targetUser" class="section-box">
        <div class="detail-label">被举报用户</div>
        <div class="user-info-row">
          <el-avatar :size="36" :src="detail.targetUser.avatarUrl ? baseUrl + detail.targetUser.avatarUrl : ''" :icon="UserFilled" />
          <div>
            <div class="user-name">{{ detail.targetUser.nickname || '-' }}</div>
            <div class="user-sub">UID: {{ detail.targetUser.id || '-' }}</div>
          </div>
        </div>
      </div>
      <div class="meta-grid">
        <div><span class="meta-label">发布时间</span><span>{{ formatDate(detail.createdAt) }}</span></div>
        <div><span class="meta-label">点赞数</span><span>{{ detail.likeCount || 0 }}</span></div>
      </div>
    </template>

    <!-- 用户详情 -->
    <template v-if="targetType === 'user' && detail">
      <div class="user-header">
        <el-avatar :size="56" :src="detail.avatarUrl ? baseUrl + detail.avatarUrl : ''" :icon="UserFilled" />
        <div class="user-name-lg">
          <h3>{{ detail.nickname || '-' }}</h3>
          <span class="user-sub">UID: {{ detail.id || detail.userId || '-' }}</span>
        </div>
      </div>
      <div class="user-grid">
        <div class="user-info-item">
          <div class="detail-label">手机号</div>
          <div class="detail-value">{{ detail.phone || '-' }}</div>
        </div>
        <div class="user-info-item">
          <div class="detail-label">个性签名</div>
          <div class="detail-value">{{ detail.bio || '-' }}</div>
        </div>
        <div class="user-info-item">
          <div class="detail-label">发布作品</div>
          <div class="detail-value">{{ detail.postCount ?? '-' }}</div>
        </div>
        <div class="user-info-item">
          <div class="detail-label">粉丝</div>
          <div class="detail-value">{{ detail.followerCount ?? '-' }}</div>
        </div>
        <div class="user-info-item">
          <div class="detail-label">获赞总数</div>
          <div class="detail-value">{{ detail.likeCount ?? '-' }}</div>
        </div>
        <div class="user-info-item">
          <div class="detail-label">加入群组</div>
          <div class="detail-value">{{ detail.groupCount ?? '-' }}</div>
        </div>
        <div class="user-info-item">
          <div class="detail-label">地区</div>
          <div class="detail-value">{{ detail.region || '-' }}</div>
        </div>
        <div class="user-info-item">
          <div class="detail-label">性别</div>
          <div class="detail-value">{{ genderLabel(detail.gender) }}</div>
        </div>
        <div class="user-info-item">
          <div class="detail-label">注册时间</div>
          <div class="detail-value">{{ formatDate(detail.createdAt) }}</div>
        </div>
        <div class="user-info-item">
          <div class="detail-label">状态</div>
          <div class="detail-value">{{ userStatusLabel(detail.status) || '-' }}</div>
        </div>
      </div>
    </template>

    <div v-if="!detail && !loading" class="empty">暂无详情数据</div>
  </div>

  <!-- 弹窗模式 -->
  <el-dialog v-else style="border-radius: 12px;" align-center v-model="showDialog" :title="dialogTitle" width="680px"
    destroy-on-close>
    <div class="modal-body" v-loading="loading" element-loading-text="加载中...">
      <!-- 菜谱详情 -->
      <template v-if="targetType === 'recipe' && detail">
        <div class="recipe-header">
          <div class="cover">
            <img :src="baseUrl + detail.coverUrl" alt="" />
          </div>
          <div class="recipe-meta">
            <h3>{{ detail.title }}</h3>
            <div class="tag-row">
              <span class="tag">{{ detail.categoryName }}</span>
              <span v-if="detail.difficulty === 'easy'" class="tag tag-green">简单</span>
              <span v-else-if="detail.difficulty === 'medium'" class="tag tag-orange">中等</span>
              <span v-else-if="detail.difficulty === 'hard'" class="tag tag-red">困难</span>
              <span class="tag tag-blue">{{ detail.cookTime }}</span>
            </div>
            <p class="intro">{{ detail.intro }}</p>
          </div>
        </div>
        <div class="section-box">
          <h4 class="section-title">作者</h4>
          <div class="user-info-row">
            <el-avatar :size="36" :src="detail.authorAvatarUrl ? baseUrl + detail.authorAvatarUrl : ''" :icon="UserFilled" />
            <span class="user-name">{{ detail.authorName || '-' }}</span>
          </div>
        </div>
        <div class="section-box" v-if="detail.ingredientsJson && detail.ingredientsJson.length">
          <h4 class="section-title">所需食材</h4>
          <div class="ingredients-list">
            <div v-for="(item, idx) in detail.ingredientsJson" :key="idx">{{ item.name }} {{ item.amount }}</div>
          </div>
        </div>
        <div class="section-box" v-if="detail.stepsJson && detail.stepsJson.length">
          <h4 class="section-title">图文步骤</h4>
          <div class="steps-list">
            <div v-for="(item, idx) in detail.stepsJson" :key="idx" class="step-item">
              <div class="step-number">{{ idx + 1 }}</div>
              <div class="step-content">{{ item.content }}</div>
            </div>
          </div>
        </div>
        <div class="meta-row">
          <span>点赞 {{ detail.likeCount || 0 }}</span>
          <span>收藏 {{ detail.favoriteCount || 0 }}</span>
          <span>评论 {{ detail.commentCount || 0 }}</span>
        </div>
        <div v-if="detail.status === 'rejected' || detail.status === 'blocked'" class="section-box">
          <div class="detail-label">处理结果</div>
          <div class="content-text">{{ detail.blockReason || detail.rejectReason || '-' }}</div>
        </div>
      </template>

      <!-- 评论详情 -->
      <template v-if="targetType === 'comment' && detail">
        <div class="section-box" v-if="detail.content">
          <div class="detail-label">评论内容</div>
          <div class="content-text">{{ detail.content }}</div>
        </div>
        <!-- 被举报用户 -->
        <div v-if="detail.targetUser" class="section-box">
          <div class="detail-label">被举报用户</div>
          <div class="user-info-row">
            <el-avatar :size="36" :src="detail.targetUser.avatarUrl ? baseUrl + detail.targetUser.avatarUrl : ''" :icon="UserFilled" />
            <div>
              <div class="user-name">{{ detail.targetUser.nickname || '-' }}</div>
              <div class="user-sub">UID: {{ detail.targetUser.id || '-' }}</div>
            </div>
          </div>
        </div>
        <div class="meta-grid">
          <div><span class="meta-label">发布时间</span><span>{{ formatDate(detail.createdAt) }}</span></div>
          <div><span class="meta-label">点赞数</span><span>{{ detail.likeCount || 0 }}</span></div>
        </div>
      </template>

      <!-- 用户详情 -->
      <template v-if="targetType === 'user' && detail">
        <div class="user-header">
          <el-avatar :size="56" :src="detail.avatarUrl ? baseUrl + detail.avatarUrl : ''" :icon="UserFilled" />
          <div class="user-name-lg">
            <h3>{{ detail.nickname || '-' }}</h3>
            <span class="user-sub">UID: {{ detail.id || detail.userId || '-' }}</span>
          </div>
        </div>
        <div class="user-grid">
          <div class="user-info-item">
            <div class="detail-label">手机号</div>
            <div class="detail-value">{{ detail.phone || '-' }}</div>
          </div>
          <div class="user-info-item">
            <div class="detail-label">个性签名</div>
            <div class="detail-value">{{ detail.bio || '-' }}</div>
          </div>
          <div class="user-info-item">
            <div class="detail-label">发布作品</div>
            <div class="detail-value">{{ detail.postCount ?? '-' }}</div>
          </div>
          <div class="user-info-item">
            <div class="detail-label">粉丝</div>
            <div class="detail-value">{{ detail.followerCount ?? '-' }}</div>
          </div>
          <div class="user-info-item">
            <div class="detail-label">获赞总数</div>
            <div class="detail-value">{{ detail.likeCount ?? '-' }}</div>
          </div>
          <div class="user-info-item">
            <div class="detail-label">加入群组</div>
            <div class="detail-value">{{ detail.groupCount ?? '-' }}</div>
          </div>
          <div class="user-info-item">
            <div class="detail-label">地区</div>
            <div class="detail-value">{{ detail.region || '-' }}</div>
          </div>
          <div class="user-info-item">
            <div class="detail-label">性别</div>
            <div class="detail-value">{{ genderLabel(detail.gender) }}</div>
          </div>
          <div class="user-info-item">
            <div class="detail-label">注册时间</div>
            <div class="detail-value">{{ formatDate(detail.createdAt) }}</div>
          </div>
          <div class="user-info-item">
            <div class="detail-label">状态</div>
            <div class="detail-value">{{ userStatusLabel(detail.status) || '-' }}</div>
          </div>
        </div>
      </template>

      <div v-if="!detail && !loading" class="empty">暂无详情数据</div>
    </div>
    <template #footer>
      <button class="btn btn-default" @click="showDialog = false">关闭</button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { adminReportDetail } from "@/api/reports";
import { detailRecipe } from "@/api/recipes";
import { postAuditDetail } from "@/api/reviewFeed";
import { userDetail } from "@/api/users";
import dayjs from "dayjs";
import { UserFilled } from "@element-plus/icons-vue";

const showDialog = defineModel<boolean>();
const props = defineProps<{ reportId: number | null; embedded?: boolean }>();

const baseUrl = import.meta.env.VITE_APP_BASE_API;
const loading = ref(false);
const targetType = ref("");
const detail = ref<any>(null);

const dialogTitle = computed(() => {
  const map: Record<string, string> = { recipe: "菜谱详情", feed: "动态详情", post: "动态详情", comment: "评论详情", user: "用户详情" };
  return map[targetType.value] || "详情";
});

const imageList = computed(() => {
  if (!detail.value) return [];
  if (Array.isArray(detail.value.images)) return detail.value.images;
  if (typeof detail.value.mediaIdsJson === "string") {
    try {
      const ids: number[] = JSON.parse(detail.value.mediaIdsJson);
      return ids.map((id) => `/api/v1/uploads/${id}/raw`);
    } catch { return []; }
  }
  return [];
});

const statusLabel = (s: string) => ({ pending: "待审核", published: "已通过", rejected: "已屏蔽", blocked: "已屏蔽" }[s] || s);

const userStatusLabel = (s: string) => ({ normal: "正常", blocked: "已封禁", banned: "已禁用", muted: "已禁言" }[s] || s);

const genderLabel = (g: number | string) => {
  if (g == null || g === "") return "-";
  const num = Number(g);
  if (isNaN(num)) return "-";
  return num === 1 ? "男" : num === 2 ? "女" : "-";
};

const formatDate = (d: string) => {
  if (!d) return "-";
  // 后端返回 GMT+8 时间字符串，dayjs 在 UTC+8 浏览器上直接显示正确
  return dayjs(d).format("YYYY-MM-DD HH:mm");
};

const extractData = (res: any) => res?.data ?? res ?? {};

// 按 targetType 调已有详情接口
const fetchTargetDetail = async (tt: string, tid: number) => {
  if (tt === "recipe") {
    const data = extractData(await detailRecipe(String(tid)));
    return {
      ...data,
      authorId: data.authorId,
      authorName: data.authorName ?? data.author?.nickname,
      authorAvatarUrl: data.authorAvatarUrl ?? data.author?.avatarUrl,
      ingredientsJson: typeof data.ingredientsJson === "string" ? JSON.parse(data.ingredientsJson) : data.ingredientsJson,
      stepsJson: typeof data.stepsJson === "string" ? JSON.parse(data.stepsJson) : data.stepsJson,
    };
  }
  if (tt === "feed" || tt === "post") {
    const data = extractData(await postAuditDetail(tid));
    const authorName = data.authorName ?? data.author?.nickname ?? data.user?.nickname ?? data.nickname;
    const avatarUrl = data.avatarUrl ?? data.author?.avatarUrl ?? data.user?.avatarUrl;
    return {
      ...data,
      userId: data.userId ?? data.id,
      content: data.content ?? data.text,
      createdAt: data.createdAt ?? data.createTime,
      images: Array.isArray(data.images) ? data.images : data.mediaIds,
      nickname: authorName,
      authorName,
      avatarUrl,
    };
  }
  if (tt === "user") {
    const data = extractData(await userDetail(tid));
    return data;
  }
  return null;
};

const loadDetail = async (id: number) => {
  loading.value = true;
  detail.value = null;
  try {
    const reportRes: any = await adminReportDetail(id);
    const report = reportRes?.data ?? reportRes ?? {};
    targetType.value = report.targetType || "";
    const tid = report.targetId;

    if (targetType.value === "comment") {
      const base: any = {
        content: report.targetName ?? "",
        createdAt: report.createdAt ?? report.createTime,
        targetId: tid,
        targetType: targetType.value,
      };
      if (report.targetUserId) {
        try {
          const userRes = await userDetail(report.targetUserId);
          const userData = userRes?.data ?? userRes ?? {};
          detail.value = { ...base, targetUser: userData };
        } catch {
          detail.value = base;
        }
      } else {
        detail.value = base;
      }
    } else if (tid != null) {
      detail.value = await fetchTargetDetail(targetType.value, tid);
    }
  } catch {
    detail.value = null;
  } finally {
    loading.value = false;
  }
};

// 弹窗模式
watch(
  () => [showDialog.value, props.reportId],
  async ([visible, id]) => {
    if (props.embedded) return;
    if (!visible || !id) return;
    await loadDetail(id as number);
  }
);

// 嵌入模式
watch(
  () => props.reportId,
  async (id) => {
    if (!props.embedded || !id) return;
    await loadDetail(id);
  },
  { immediate: true }
);
</script>

<style lang="scss" scoped>
.modal-body {
  max-height: 65vh;
  overflow-y: auto;

  .recipe-header {
    display: flex;
    gap: 20px;
    margin-bottom: 20px;
    .cover {
      width: 180px;
      border-radius: 10px;
      overflow: hidden;
      flex-shrink: 0;
      img { width: 100%; display: block; object-fit: contain; }
    }
    .recipe-meta {
      flex: 1;
      h3 { font-size: 18px; color: #333; margin-bottom: 8px; }
      .intro { font-size: 13px; color: #666; line-height: 1.6; margin-top: 8px; }
    }
  }

  .tag-row { display: flex; gap: 6px; flex-wrap: wrap; }

  .section-box {
    background: #fafafa;
    border-radius: 8px;
    padding: 14px;
    margin-bottom: 14px;
  }

  .section-title { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 10px; }

  .detail-label { font-size: 13px; color: #999; margin-bottom: 6px; }

  .detail-value { font-size: 14px; color: #333; }

  .user-info-row { display: flex; align-items: center; gap: 10px; }

  .user-header {
    display: flex; align-items: center; gap: 16px; margin-bottom: 20px;
  }

  .user-name { font-weight: 600; color: #333; }
  .user-name-lg { h3 { margin: 0 0 4px 0; font-size: 18px; color: #333; } }

  .user-sub { font-size: 12px; color: #999; }

  .content-text { font-size: 14px; color: #333; line-height: 1.7; word-break: break-word; }

  .image-row { display: flex; gap: 8px; flex-wrap: wrap; }

  .detail-img { width: 140px; height: 100px; border-radius: 8px; object-fit: cover; background: #f0f0f0; }

  .ingredients-list {
    display: grid; grid-template-columns: 1fr 1fr; gap: 6px;
    font-size: 13px; color: #666;
  }

  .steps-list { display: flex; flex-direction: column; gap: 10px; }

  .step-item { display: flex; gap: 10px; align-items: flex-start; }

  .step-number {
    width: 26px; height: 26px; border-radius: 50%; background: #ff6b35; color: #fff;
    display: flex; align-items: center; justify-content: center; font-size: 12px; flex-shrink: 0;
  }

  .step-content { flex: 1; font-size: 13px; color: #666; }

  .meta-row { display: flex; gap: 16px; font-size: 13px; color: #999; }

  .meta-grid {
    display: grid; grid-template-columns: 1fr 1fr; gap: 10px;
    font-size: 13px;
    .meta-label { color: #999; margin-right: 6px; }
  }

  .user-grid {
    display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px;
  }

  .user-info-item {
    background: #fafafa; border-radius: 8px; padding: 12px;
  }

  .empty { text-align: center; padding: 40px; color: #999; }
}

.tag {
  display: inline-block; padding: 2px 8px; border-radius: 4px; font-size: 12px;
  background: #f5f5f5; color: #666;
}
.tag-green { background: #f6ffed; color: #52c41a; }
.tag-orange { background: #fff7e6; color: #fa8c16; }
.tag-red { background: #fff1f0; color: #ff4d4f; }
.tag-blue { background: #e6f7ff; color: #1890ff; }

.btn {
  padding: 8px 18px; border-radius: 6px; font-size: 14px; cursor: pointer; border: none;
}
.btn-default { background: #fff; color: #333; border: 1px solid #d9d9d9; &:hover { border-color: #ff6b35; color: #ff6b35; } }

.el-dialog:not(.is-fullscreen) { margin-top: auto !important; }
</style>
