<template>
  <view>
    <van-nav-bar
      placeholder
      left-arrow
      :fixed="true"
      title="打卡记录"
      @click-left="onClickLeft"
    >
      <template #right>
        <text class="nav-count">共{{ totalCount }}次</text>
      </template>
    </van-nav-bar>

    <view class="stats-bar">
      <view class="stat">
        <view class="num">{{ totalCount }}</view>
        <view class="label">累计打卡</view>
      </view>
      <view class="stat">
        <view class="num">{{ monthCount }}</view>
        <view class="label">本月打卡</view>
      </view>
      <view class="stat">
        <view class="num">{{ consecutiveDays }}</view>
        <view class="label">连续天数</view>
      </view>
    </view>

    <view class="calendar-section">
      <view class="calendar-header">
        <text class="month">{{ calendarYear }}年{{ calendarMonth }}月</text>
        <view class="nav">
          <text class="nav-btn" @click="prevMonth">‹</text>
          <text class="nav-btn" @click="nextMonth">›</text>
        </view>
      </view>
      <view class="calendar-grid">
        <text class="day-label">日</text>
        <text class="day-label">一</text>
        <text class="day-label">二</text>
        <text class="day-label">三</text>
        <text class="day-label">四</text>
        <text class="day-label">五</text>
        <text class="day-label">六</text>
        <text
          v-for="(day, i) in calendarDays"
          :key="i"
          :class="[
            'day',
            day.isEmpty ? 'empty' : '',
            day.isChecked ? 'checked' : '',
            day.isToday ? 'today' : '',
          ]"
          @click="day.isEmpty ? null : onDayClick(day.dateStr)"
        >
          {{ day.text }}
        </text>
      </view>
    </view>

    <view class="section-title">最近打卡</view>

    <view class="record-list">
      <view v-for="item in recordList" :key="item.id" class="record-card">
        <view class="record-top" @click="goRecipe(item.recipeId)">
          <view class="recipe-thumb" :style="{ background: item.coverUrl ? 'none' : item.thumbBg }">
            <image v-if="item.coverUrl" :src="item.coverUrl" class="cover-img" mode="aspectFill" />
            <text v-else>{{ item.recipeEmoji }}</text>
          </view>
          <view class="record-info">
            <view class="recipe-name">{{ item.recipeName }}</view>
            <view class="recipe-meta">跟着 {{ item.authorName }} 的菜谱制作</view>
            <view class="record-time">{{ item.timeText }}</view>
          </view>
        </view>

        <view v-if="item.mediaIds && item.mediaIds.length" class="record-photos">
          <image
            v-for="(mid, mi) in item.mediaIds"
            :key="mi"
            :src="mediaMap[mid]"
            class="photo"
            mode="aspectFill"
          />
        </view>

        <view v-if="item.note" class="record-note">{{ item.note }}</view>

        <view class="record-actions">
          <text class="action" @click="onEdit(item)">编辑</text>
          <text class="action" @click="onDelete(item)">删除</text>
        </view>
      </view>

      <van-empty v-if="!loading && recordList.length === 0" description="暂无打卡记录" />
    </view>
  </view>

  <view v-if="backTopVisible" class="back-top" @click="scrollToTop">↑</view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { showConfirmDialog } from "vant";
import {
  getCheckinList,
  getCheckinStats,
  getCheckinCalendar,
  deleteCheckin,
} from "@/api/checkins";
import { uploadResourceInfo } from "@/api/uploads";
import env from "@/utils/env";
import { onPageScroll } from '@dcloudio/uni-app'

const baseUrl = env.BASE_URL;

const loading = ref(false);
const totalCount = ref(0);
const monthCount = ref(0);
const consecutiveDays = ref(0);
const recordList = ref<any[]>([]);
const mediaMap = ref<Record<number, string>>({});
const recipeCoverMap = ref<Record<number, string>>({});

// 根据 mediaIds 批量解析图片 URL
const resolveMediaIds = async (records: any[]) => {
  const allIds = records.flatMap((r) => r.mediaIds || []);
  if (allIds.length === 0) return;

  for (const id of allIds) {
    if (mediaMap.value[id]) continue;
    try {
      const res = await uploadResourceInfo(id);
      const url = res.data?.url || "";
      mediaMap.value[id] = url.startsWith("http") ? url : baseUrl + url;
    } catch (e) {
      mediaMap.value[id] = "";
    }
  }
};

// 批量解析菜谱封面
const resolveRecipeCovers = async (records: any[]) => {
  const coverIds = records
    .map((r) => r.coverId)
    .filter((id: number) => id && !recipeCoverMap.value[id]);

  for (const id of coverIds) {
    try {
      const res = await uploadResourceInfo(id);
      const url = res.data?.url || "";
      recipeCoverMap.value[id] = url.startsWith("http") ? url : baseUrl + url;
    } catch (e) {
      recipeCoverMap.value[id] = "";
    }
  }

  // 回填到 recordList
  for (const r of records) {
    if (r.coverId) {
      r.coverUrl = recipeCoverMap.value[r.coverId] || "";
    }
  }
};

// 日历相关
const now = new Date();
const calendarYear = ref(now.getFullYear());
const calendarMonth = ref(now.getMonth() + 1);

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

const backTopVisible = ref(false)
const throttledPageScroll = throttle((e: any) => {
	backTopVisible.value = e.scrollTop > 500
}, 200)
onPageScroll(throttledPageScroll)
const scrollToTop = () => {
	uni.pageScrollTo({ scrollTop: 0, duration: 300 })
}

const checkedDates = ref<string[]>([]);

const calendarDays = computed(() => {
  const year = calendarYear.value;
  const month = calendarMonth.value;
  const firstDay = new Date(year, month - 1, 1);
  const lastDay = new Date(year, month, 0);
  const startDayOfWeek = firstDay.getDay(); // 0=周日
  const daysInMonth = lastDay.getDate();

  const today = new Date();
  const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, "0")}-${String(today.getDate()).padStart(2, "0")}`;

  const days: any[] = [];

  // 前置空白
  for (let i = 0; i < startDayOfWeek; i++) {
    days.push({ text: "", isEmpty: true, isChecked: false, isToday: false, dateStr: "" });
  }

  // 当月日期
  for (let d = 1; d <= daysInMonth; d++) {
    const dateStr = `${year}-${String(month).padStart(2, "0")}-${String(d).padStart(2, "0")}`;
    days.push({
      text: String(d),
      isEmpty: false,
      isChecked: checkedDates.value.includes(dateStr),
      isToday: dateStr === todayStr,
      dateStr,
    });
  }

  return days;
});

function onClickLeft() {
  uni.navigateBack();
}

function prevMonth() {
  if (calendarMonth.value === 1) {
    calendarYear.value--;
    calendarMonth.value = 12;
  } else {
    calendarMonth.value--;
  }
  fetchCalendar();
}

function nextMonth() {
  if (calendarMonth.value === 12) {
    calendarYear.value++;
    calendarMonth.value = 1;
  } else {
    calendarMonth.value++;
  }
  fetchCalendar();
}

function onDayClick(dateStr: string) {
  uni.showToast({ title: dateStr, icon: "none" });
}

// ========== 数据获取 ==========

async function fetchStats() {
  try {
    const res: any = await getCheckinStats();
    if (res.code === 200) {
      const d = res.data || {};
      totalCount.value = d.totalCheckins ?? 0;
      monthCount.value = d.currentMonthCheckins ?? 0;
      consecutiveDays.value = d.consecutiveDays ?? 0;
    }
  } catch (e) {
    console.error("获取统计失败", e);
  }
}

async function fetchCalendar() {
  const ym = `${calendarYear.value}-${String(calendarMonth.value).padStart(2, "0")}`;
  try {
    const res: any = await getCheckinCalendar(ym);
    if (res.code === 200) {
      checkedDates.value = res.data || [];
    }
  } catch (e) {
    console.error("获取日历失败", e);
  }
}

async function fetchRecords() {
  if (loading.value) return;
  loading.value = true;
  try {
    const res: any = await getCheckinList();
    if (res.code === 200) {
      const list = (res.data || []) as any[];
      recordList.value = list.map((item: any, index: number) => {
        const bgColors = [
          "linear-gradient(135deg,#ff9a9e,#fecfef)",
          "linear-gradient(135deg,#84fab0,#8fd3f4)",
          "linear-gradient(135deg,#f6d365,#fda085)",
          "linear-gradient(135deg,#a1c4fd,#c2e9fb)",
          "linear-gradient(135deg,#fccb90,#d57eeb)",
        ];
        const thumbBg = bgColors[index % bgColors.length];
        const createdAt = item.createdAt || "";
        const emojis = ["🐟", "🍲", "🥗", "🦐", "🍖"];
        const coverId = item.recipeCoverMediaId;

        return {
          id: item.id,
          postId: item.postId,
          recipeId: item.recipeId,
          recipeName: item.recipeName || "自由打卡",
          recipeEmoji: emojis[index % emojis.length],
          authorName: item.recipeAuthor || "自由烹饪",
          note: item.note || "",
          timeText: createdAt,
          thumbBg,
          coverId,
          coverUrl: coverId ? recipeCoverMap.value[coverId] || "" : "",
          mediaIds: item.mediaIds || [],
        };
      });
      resolveMediaIds(recordList.value);
      resolveRecipeCovers(recordList.value);
    }
  } catch (e) {
    console.error("获取记录失败", e);
  } finally {
    loading.value = false;
  }
}

// ========== 操作 ==========

function goRecipe(recipeId: number) {
  if (recipeId) {
    uni.navigateTo({ url: `/pages/tab-recipe/detail-recipe/detail-recipe?id=${recipeId}` });
  }
}

function onEdit(item: any) {
  uni.navigateTo({ url: `/pages/tab-feed/publish-feed/publish-feed?checkinId=${item.id}` });
}

function onDelete(item: any) {
  showConfirmDialog({
    title: "确认删除",
    message: "删除后无法恢复，确定要删除这条打卡记录吗？",
  })
    .then(async () => {
      try {
        const res: any = await deleteCheckin(item.id);
        if (res.code === 200) {
          uni.showToast({ title: "删除成功", icon: "success" });
          fetchRecords();
          fetchStats();
          fetchCalendar();
        }
      } catch (e) {
        console.error("删除失败", e);
      }
    })
    .catch(() => {});
}

// ========== 初始化 ==========
onMounted(() => {
  fetchStats();
  fetchCalendar();
  fetchRecords();
});
</script>

<style lang="scss" scoped>
* {
  box-sizing: border-box;
}

.nav-count {
  font-size: 13px;
  color: #999;
}

.stats-bar {
  background: linear-gradient(135deg, #ff6b35, #ff8f5e);
  padding: 20px 16px;
  color: #fff;
  display: flex;
  justify-content: space-around;

  .stat {
    text-align: center;

    .num {
      font-size: 28px;
      font-weight: 700;
    }

    .label {
      font-size: 12px;
      opacity: 0.9;
    }
  }
}

.calendar-section {
  background: #fff;
  margin: 12px 16px;
  border-radius: 12px;
  padding: 16px;

  .calendar-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;

    .month {
      font-size: 16px;
      font-weight: 600;
    }

    .nav {
      display: flex;
      gap: 12px;

      .nav-btn {
        width: 28px;
        height: 28px;
        border-radius: 50%;
        background: #f5f5f5;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 14px;
      }
    }
  }

  .calendar-grid {
    display: grid;
    grid-template-columns: repeat(7, 1fr);
    gap: 4px;
    text-align: center;

    .day-label {
      font-size: 11px;
      color: #999;
      padding: 4px 0;
    }

    .day {
      font-size: 13px;
      padding: 6px 0;
      border-radius: 50%;
      color: #333;

      &.checked {
        background: #ff6b35;
        color: #fff;
        font-weight: 600;
      }

      &.empty {
        color: transparent;
      }

      &.today {
        border: 2px solid #ff6b35;
        color: #ff6b35;
        font-weight: 600;

        &.checked {
          background: #ff6b35;
          color: #fff;
        }
      }
    }
  }
}

.section-title {
  padding: 16px 16px 8px;
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.record-list {
  padding: 0 16px 16px;
}

.record-card {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 12px;
  overflow: hidden;

  .record-top {
    display: flex;
    padding: 14px;
    gap: 12px;

    .recipe-thumb {
      width: 80px;
      height: 80px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 32px;
      flex-shrink: 0;
      overflow: hidden;

      .cover-img {
        width: 100%;
        height: 100%;
      }
    }

    .record-info {
      flex: 1;

      .recipe-name {
        font-size: 15px;
        font-weight: 600;
        color: #333;
        margin-bottom: 4px;
      }

      .recipe-meta {
        font-size: 12px;
        color: #999;
        margin-bottom: 6px;
      }

      .record-time {
        font-size: 11px;
        color: #bbb;
      }
    }
  }

  .record-photos {
    display: flex;
    gap: 4px;
    padding: 0 14px 14px;

    .photo {
      width: 60px;
      height: 60px;
      border-radius: 6px;
      background: #f5f5f5;
    }
  }

  .record-note {
    padding: 8px 10px;
    margin: 0 14px 10px;
    font-size: 13px;
    color: #666;
    line-height: 1.5;
    background: #fafafa;
    border-radius: 6px;
  }

  .record-actions {
    display: flex;
    border-top: 1px solid #f5f5f5;

    .action {
      flex: 1;
      text-align: center;
      padding: 10px 0;
      font-size: 13px;
      color: #666;
      border-right: 1px solid #f5f5f5;

      &:last-child {
        border-right: none;
      }

      &.primary {
        color: #ff6b35;
      }
    }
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

</style>
