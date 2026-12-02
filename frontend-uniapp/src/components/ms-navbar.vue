<template>
  <view class="tabbar">
    <van-tabbar v-model="active" active-color="#FF5500" inactive-color="#666" :border="false">
      <van-tabbar-item v-for="(item, index) in tabbarList" :key="index" :icon="item.icon" :badge="item.badge">
        {{ item.text }}
      </van-tabbar-item>
    </van-tabbar>
  </view>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, computed } from 'vue'
import { useMessageStore } from '@/stores/message'

const messageStore = useMessageStore()

// 接收父组件传来的当前选中索引
const props = defineProps<{
  modelValue?: number
}>()

// 向父组件抛出 change 事件
const emit = defineEmits(['update:modelValue', 'change'])

const active = ref(props.modelValue ?? 0)

// tabbar 列表（computed，badge 随 store 自动更新）
const tabbarList = computed(() => {
  const total = messageStore.totalUnreadCount
  const badge = total > 0 ? (total > 99 ? '99+' : String(total)) : ''
  return [
    { pagePath: "pages/index/index", text: "首页", icon: "home-o", badge: '' },
    { pagePath: "pages/community/community", text: "社区", icon: "friends-o", badge: '' },
    { pagePath: "pages/ai/ai", text: "AI营养师", icon: "chat-o", badge: '' },
    { pagePath: "pages/message/message", text: "消息", icon: "comment-o", badge },
    { pagePath: "pages/profile/profile", text: "我的", icon: "user-o", badge: '' }
  ]
})

// 页面进入时，自动根据当前页面路径匹配激活项
onMounted(() => {
  syncActiveTab()
  messageStore.fetchUnreadCount()
})

// 同步当前页面 => tabbar 激活状态
const syncActiveTab = () => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const currentPath = currentPage.route

  tabbarList.value.forEach((item, index) => {
    if (item.pagePath === currentPath) {
      active.value = index
    }
  })
}

// 监听 active 变化，执行跳转并触发事件
watch(active, (newVal) => {
  const targetPage = tabbarList.value[newVal]
  uni.switchTab({
    url: `/${targetPage.pagePath}`,
    fail: (err) => {
      console.error('tabbar 跳转失败', err)
    }
  })
  emit('update:modelValue', newVal)
  emit('change', newVal)
})
</script>

<style scoped>
.tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  width: 100vw;
  height: calc(80rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -4rpx 4rpx 0 rgba(0, 0, 0, 0.1);
  padding-bottom: env(safe-area-inset-bottom);
}
</style>