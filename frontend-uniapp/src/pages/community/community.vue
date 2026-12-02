<template>
	<van-nav-bar :fixed="true" title="社区广场" />
	<view class="container">
		<view class="content">
			<van-tabs sticky offset-top="45" v-model:active="active" color="#FF5500" background="#fff"
				line-width="60rpx" @change="onTabChange">
				<van-tab title="推荐">
					<scroll-view scroll-y="true" @scrolltolower="loadMore" @scroll="throttledOnScrollBackTop" :scroll-top="backTopScrollTop" background="#f2f2f2" style="height: calc(100vh - 90px);">
						<view class="feed-list">
							<FeedCard v-for="item in feedList" :item=item @success="getDynamicList(activeName)">
							</FeedCard>
							<view v-if="loadingMore" class="loading-tip">加载中...</view>
							<view v-else-if="noMore && feedList.length > 0" class="loading-tip">没有更多了</view>
						</view>
					</scroll-view>
				</van-tab>
				<van-tab title="关注" v-if="!!getToken()">
					<scroll-view scroll-y="true" @scrolltolower="loadMore" @scroll="throttledOnScrollBackTop" :scroll-top="backTopScrollTop" background="#f2f2f2" style="height: calc(100vh - 90px);">
						<view class="feed-list">
							<FeedCard v-for="item in feedList" :item=item @success="getDynamicList(activeName)">
							</FeedCard>
							<view v-if="loadingMore" class="loading-tip">加载中...</view>
							<view v-else-if="noMore && feedList.length > 0" class="loading-tip">没有更多了</view>
						</view>
					</scroll-view>
				</van-tab>
				<van-tab v-for="(item, index) in topicList" :key="index" :title="item.name">
					<scroll-view scroll-y="true" :scroll-top="backTopScrollTop" @scroll="throttledOnScrollBackTop" @scrolltolower="loadMore" background="#f2f2f2" style="height: calc(100vh - 90px);">
						<view class="feed-list">
							<FeedCard v-for="item in feedList" :item=item @success="getDynamicList(activeName)">
							</FeedCard>
							<view v-if="loadingMore" class="loading-tip">加载中...</view>
							<view v-else-if="noMore && feedList.length > 0" class="loading-tip">没有更多了</view>
						</view>
					</scroll-view>
				</van-tab>
			</van-tabs>

		</view>
	</view>

	<view v-if="backTopVisible" class="back-top" @click="scrollToTop">↑</view>

	<TabBar v-model="activeTab" />
</template>

<script setup lang="ts">
import { hotTopics, dynamics } from '@/api/community'
import { userInfo } from '@/api/user'
import TabBar from '@/components/ms-navbar.vue'
import FeedCard from '@/components/feed-card.vue'
import FloatingBackTop from '@/components/floating-back-top.vue'
import {  reactive, ref, nextTick } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getToken } from '@/utils/auth'
import { useUserStore } from '@/stores/user'
import { useMessageStore } from '@/stores/message'

const messageStore = useMessageStore()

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
const backTopScrollTop = ref(0)
const onScrollBackTop = (e: any) => {
	backTopVisible.value = e.detail.scrollTop > 500
}
const throttledOnScrollBackTop = throttle(onScrollBackTop, 200)
const scrollToTop = () => {
	backTopScrollTop.value = 0
	nextTick(() => { backTopScrollTop.value = -1 })
}

const userStore = useUserStore()

onShow(() => {
	messageStore.fetchUnreadCount()
	getHotTopics()
	getDynamicList()
	// 获取当前用户ID
	if (getToken()) {
		userInfo().then(res => {
			if (res.data?.userId) userStore.setUserId(res.data.userId)
		}).catch(() => {})
	}
})

const activeTab = ref(0)
const active = ref(0)
const activeName = ref('')
const topicList = ref()

//查询话题列表
const getHotTopics = () => {
	hotTopics().then(res => {
		topicList.value = res.data
	})
}
// 切换标签时的回调
const onTabChange = (index: string | number, title: string) => {
	console.log('切换到标签：', index, title)
	pagenation.pageNum = 1
	noMore.value = false

	if (index == 0) {
		getDynamicList()
		activeName.value = ''
	} else if (title == '关注') {
		getDynamicList('follow')
		activeName.value = 'follow'
	} else {
		getDynamicList(title)
		activeName.value = title
	}

}

const feedList = ref()
const loadingMore = ref(false)
const noMore = ref(false)
//查询条件
//分页参数
const pagenation = reactive({
	pageNum: 1,
	pageSize: 10,
	total: 0
})
//查询动态列表
const getDynamicList = async (searchType?: string) => {
	const res = await dynamics({
		type: searchType,
		pageNum: pagenation.pageNum,
		pageSize: pagenation.pageSize
	}, !!getToken())
	if (res.code === 200) {
		if (pagenation.pageNum === 1) {
			feedList.value = res.data.records
		} else {
			feedList.value = [...feedList.value, ...res.data.records]
		}
		pagenation.total = res.data.total
		noMore.value = feedList.value.length >= pagenation.total
	}
}

const loadMore = () => {
	if (loadingMore.value || noMore.value) return
	loadingMore.value = true
	pagenation.pageNum++
	getDynamicList(activeName.value).finally(() => {
		loadingMore.value = false
	})
}



</script>

<style lang="scss" scoped>
.content {
	padding-top: 46px;
	min-height: calc(100vh - 46px);
	box-sizing: border-box;
	background-color: #f5f5f5;
}

.feed-list {
	padding: 12px 16px 40px;
	display: flex;
	flex-direction: column;
	gap: 12px;
}

.loading-tip {
	text-align: center;
	color: #999;
	font-size: 24rpx;
	padding: 16rpx 0;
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