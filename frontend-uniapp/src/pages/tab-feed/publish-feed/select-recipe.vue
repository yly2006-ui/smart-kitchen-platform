<template>
  <view class="select-recipe">
    <!-- 导航栏 -->
    <van-nav-bar title="选择菜谱" @click-left="onClickLeft">
      <template #left>
        <van-icon name="arrow-left" size="20" color="#333" />
      </template>
    </van-nav-bar>

    <!-- 搜索框 -->
    <van-search
      v-model="keyword"
      placeholder="搜索菜谱"
      shape="round"
      @search="onSearch"
      @clear="onClearSearch"
    />

    <!-- 菜谱列表 -->
    <scroll-view
      class="recipe-scroll"
      scroll-y
      :lower-threshold="100"
      @scrolltolower="throttledLoadMore"
    >
      <view class="recipe-list">
        <van-empty v-if="!loading && list.length === 0" description="暂无菜谱" />
        <view
          class="recipe-item"
          v-for="item in list"
          :key="item.id"
          @click="selectRecipe(item)"
        >
          <view class="thumb">
            <van-image
              width="100"
              height="100"
              lazy-load
              fit="cover"
              :src="baseUrl + item.coverUrl"
            />
          </view>
          <view class="info">
            <h4>{{ item.title }}</h4>
            <view class="desc">{{ item.intro }}</view>
            <view class="meta">
              <text v-if="item.difficulty === 'easy'" class="difficulty">简单</text>
              <text v-if="item.difficulty === 'medium'" class="difficulty">中等</text>
              <text v-if="item.difficulty === 'hard'" class="difficulty">困难</text>
              <text>⏱ {{ item.cookTime }}</text>
              <text>❤️ {{ item.likeCount }}</text>
            </view>
          </view>
        </view>

        <view class="load-more" v-if="loadingMore">
          <van-loading size="20" />
          <text class="load-more-text">加载中...</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref, getCurrentInstance } from "vue";
import { globalSearch } from "@/api/search";
import env from "@/utils/env";

const baseUrl = env.BASE_URL;

// ========== 事件通道 ==========
const instance = getCurrentInstance();
const eventChannel = (instance?.proxy as any)?.getOpenerEventChannel?.();

// ========== 状态 ==========
const keyword = ref("");
const list = ref<any[]>([]);
const pageNum = ref(1);
const pageSize = ref(10);
const loading = ref(false);
const loadingMore = ref(false);
const hasMore = ref(true);

// ========== 返回 ==========
const onClickLeft = () => {
  uni.navigateBack();
};

// ========== 加载数据 ==========
const fetchData = (reset = false) => {
  if (loading.value || loadingMore.value) return;

  if (reset) {
    pageNum.value = 1;
    hasMore.value = true;
    loading.value = true;
  } else {
    pageNum.value++;
    loadingMore.value = true;
  }

  const fetcher = globalSearch(
    { keyword: keyword.value.trim(), pageNum: pageNum.value, pageSize: pageSize.value },
    true
  ).then((res: any) => {
    const records = res.data?.recipes?.records || [];
    return { records, total: res.data?.recipes?.total || 0 };
  });

  fetcher
    .then(({ records, total }) => {
      if (reset) {
        list.value = records;
      } else {
        list.value.push(...records);
      }
      hasMore.value = list.value.length < total;
    })
    .catch(() => {})
    .finally(() => {
      loading.value = false;
      loadingMore.value = false;
    });
};

// ========== 搜索 ==========
const onSearch = () => {
  fetchData(true);
};

const onClearSearch = () => {
  keyword.value = "";
  fetchData(true);
};

// 节流工具函数（Date.now() 实现，uni-app 全端兼容）
function throttle<T extends (...args: any[]) => void>(fn: T, delay: number): (...args: Parameters<T>) => void {
  let lastTime = 0
  return (...args: Parameters<T>) => {
    const now = Date.now()
    if (now - lastTime >= delay) {
      lastTime = now
      fn(...args)
    }
  }
}

// ========== 加载更多 ==========
const loadMore = () => {
  if (!hasMore.value || loadingMore.value) return;
  fetchData(false);
};

const throttledLoadMore = throttle(loadMore, 1000)

// ========== 选择菜谱 ==========
const selectRecipe = (item: any) => {
  if (eventChannel) {
    eventChannel.emit("onRecipeSelected", {
      recipeId: item.id,
      title: item.title,
      coverUrl: item.coverUrl,
    });
  }
  uni.navigateBack();
};

// ========== 初始化 ==========
fetchData(true);
</script>

<style lang="scss" scoped>
.select-recipe {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f5f5;
}

.recipe-scroll {
  flex: 1;
  overflow: hidden;
}

.recipe-list {
  margin: 12px 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;

  .recipe-item {
    display: flex;
    gap: 12px;
    background: #fff;
    border-radius: 12px;
    padding: 12px;

    .thumb {
      width: 100px;
      height: 100px;
      border-radius: 8px;
      background: #eee;
      flex-shrink: 0;
      overflow: hidden;
    }

    .info {
      flex: 1;
      display: flex;
      flex-direction: column;
      justify-content: space-around;

      h4 {
        font-size: 14px;
        font-weight: 500;
        color: #333;
      }

      .desc {
        font-size: 12px;
        color: #999;
        line-height: 1.4;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .meta {
        display: flex;
        gap: 8px;
        font-size: 11px;
        color: #bbb;

        .difficulty {
          background: #fff7e6;
          color: #fa8c16;
          padding: 1px 6px;
          border-radius: 4px;
        }
      }
    }
  }
}

.load-more {
  display: flex;
  justify-content: center;
  padding: 16px 0;

  .load-more-text {
    font-size: 13px;
    color: #999;
  }
}
</style>
