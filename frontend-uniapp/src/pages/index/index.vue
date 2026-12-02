<template>
	<view class="search-bar w100">
		<view class="search-input" @click="toSearchPage('')">
			<text class="icon">🔍</text>
			<text>搜索菜谱、食材或达人...</text>
		</view>
	</view>
	<view class="container">
		<view class="content">
			<scroll-view scroll-y="true" background="#f2f2f2" style="height: 100%;" @scrolltolower="throttledLoadMore"
				lower-threshold="80" @scroll="onScrollBackTop" :scroll-top="backTopScrollTop">
				<view class="box">
					<!-- 轮播图 -->
					<view class="banner">
						<van-swipe class="my-swipe" :autoplay="3000" indicator-color="white">
							<van-swipe-item v-for="item in bannerList" @click="handleBannerClick(item)">
								<van-image :src="item.imageUrl"></van-image>
							</van-swipe-item>
						</van-swipe>
					</view>
					<!-- 分类 -->
					<view class="category-nav">
						<view class="category-grid">
							<view class="category-item" v-for="category in categoryList"
								@click="toSearchPage(category.categoryName)">
								<view class="category-icon" :style="{ backgroundColor: category.color }">
									{{ category.icon }}
								</view>
								<text>{{ category.categoryName }}</text>
							</view>
							<view class="category-item" @click="toAllCategories">
								<view class="category-icon" style="background-color: #f0f0f0;">
									📋
								</view>
								<text>更多</text>
							</view>
						</view>
					</view>
					<!-- 为你推荐 -->
					<view v-if="isLogin" class="section-header">
						<h3>为你推荐</h3>
						<text class="more" @click="refreshRecommend">换一批 ↻</text>
					</view>
					<!-- 推荐列表 -->
					<view v-if="isLogin" class="recipe-waterfall">
						<view class="waterfall-col">
							<RecipeCard v-for="card in leftCards" :key="card.id" :card="card"></RecipeCard>
						</view>
						<view class="waterfall-col">
							<RecipeCard v-for="card in rightCards" :key="card.id" :card="card"></RecipeCard>
						</view>
					</view>
					<view v-if="isLogin" class="load-status">
						<text v-if="loading" class="loading-text">加载中...</text>
						<text v-else-if="!hasMore && recommeList.length > 0" class="no-more-text">没有更多了</text>
					</view>
					<van-empty v-if="!isLogin">
						<van-button color="#ff6b35" plain round type="primary" class="bottom-button"
							@click="toLogin">去登录</van-button>
					</van-empty>
				</view>
			</scroll-view>
		</view>
	</view>

	<TabBar v-model="activeTab" />

	<FloatingBackTop :visible="backTopVisible" @back-to-top="scrollToTop" />
</template>

<script setup lang="ts">
import env from '@/utils/env'
import TabBar from '@/components/ms-navbar.vue'
import RecipeCard from '@/components/recipe-card.vue'
import { getToken } from '@/utils/auth'
//是否登录
const isLogin = ref(true)
import {
	banners,
	bannerExposure,
	bannerClick,
	categories,
	recommendMenus,
} from '@/api/index'
import { ref, reactive, computed, nextTick } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { showToast, showLoadingToast } from 'vant'
import { useMessageStore } from '@/stores/message'

const messageStore = useMessageStore()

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


onShow(() => {
	isLogin.value = !!getToken()
	messageStore.fetchUnreadCount()
	getBannerList()
	getCategoriesrList()
	pagenation.pageNum = 1
	pagenation.excludeIds = ''
	getRecommendMenusList()
})
const baseUrl = env.BASE_URL
const activeTab = ref(0)
//轮播图列表
interface BannerItem {
	id: number
	imageUrl: string
	jumpTarget: string
	jumpType: string
	jumpName: string
	title: string
	subtitle: string
}
const bannerList = ref<BannerItem[]>([])
//查询轮播图
const getBannerList = () => {
	banners().then((res) => {
		const list = res.data.map((item: any) => ({
			...item,
			imageUrl: baseUrl + item.imageUrl
		}))
		bannerList.value = list
		// 上报曝光：每条轮播图展示时曝光次数 +1（失败忽略，不影响展示）
		list.forEach((item: BannerItem) => {
			bannerExposure(item.id).catch(() => {})
		})
	})
}

// 点击轮播图跳转
const handleBannerClick = (item: BannerItem) => {
	// 上报点击：点击次数 +1（失败忽略，不阻塞跳转）
	bannerClick(item.id).catch(() => {})
	const type = item.jumpType
	const target = item.jumpTarget

	switch (type) {
		case 'ai':
			uni.switchTab({ url: '/pages/ai/ai' })
			break
		case 'community':
			uni.switchTab({ url: '/pages/community/community' })
			break
		case 'recipe':
			uni.navigateTo({ url: `/pages/tab-recipe/recipe-detail/recipe-detail?id=${target}` })
			break
		case 'category':
			uni.navigateTo({ url: `/pages/all-categories/all-categories?categoryCode=${target}` })
			break
		case 'topic':
			uni.navigateTo({ url: `/pages/search-page/search-page?keyWord=${encodeURIComponent(item.title || '')}` })
			break
		case 'link':
			// #ifdef H5
			window.location.href = target
			// #endif
			// #ifndef H5
			uni.navigateTo({ url: `/pages/webview/webview?url=${encodeURIComponent(target)}` })
			// #endif
			break
		default:
			if (target) uni.navigateTo({ url: target })
	}
}
//分类列表（最多9个）
const categoryList = ref<any[]>([])

//查询分类
const getCategoriesrList = () => {
	categories().then((res) => {
		categoryList.value = res.data.slice(0, 9)
	})
}


//为你推荐列表
const recommeList = ref<any[]>([])
//左右拆分为两列瀑布流
const leftCards = computed(() => recommeList.value.filter((_, i) => i % 2 === 0))
const rightCards = computed(() => recommeList.value.filter((_, i) => i % 2 === 1))
//加载状态
const loading = ref(false)
//是否还有更多数据
const hasMore = computed(() => pagenation.pageNum * pagenation.pageSize < pagenation.total)

//分页参数
const pagenation = reactive({
	pageNum: 1,
	pageSize: 10,
	total: 0,
	excludeIds: ''
})
//查询推荐列表
const getRecommendMenusList = (append = false) => {
	if (!getToken()) return Promise.resolve()
	return recommendMenus(pagenation).then((res) => {
		if (append) {
			recommeList.value = [...recommeList.value, ...res.data.records]
		} else {
			recommeList.value = res.data.records
		}
		pagenation.total = res.data.total
	})
}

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

//上拉加载更多
const loadMore = () => {
	if (loading.value || !hasMore.value) return
	loading.value = true
	pagenation.pageNum++
	recommendMenus(pagenation).then((res) => {
		recommeList.value = [...recommeList.value, ...res.data.records]
		pagenation.total = res.data.total
		loading.value = false
	}).catch(() => {
		pagenation.pageNum--
		loading.value = false
	})
}

const throttledLoadMore = throttle(loadMore, 1000)

//换一批：收集当前已展示 ID，排除后重新获取第1页
const refreshRecommend = () => {
	if (recommeList.value.length === 0) return
	const toast = showLoadingToast({ message: '加载中...', forbidClick: true, duration: 0 })
	pagenation.excludeIds = recommeList.value.map((r: any) => r.id).join(',')
	pagenation.pageNum = 1
	getRecommendMenusList().finally(() => toast.close())
}

//跳转全部分类页面
const toAllCategories = () => {
	if (!getToken()) {
		showToast({
			message: '请先登录',
			duration: 2000
		})
		uni.navigateTo({
			url: '/pages/login/login'
		})
	} else {
		uni.navigateTo({
			url: '/pages/all-categories/all-categories'
		})
	}

}

//跳转搜索页面
const toSearchPage = (keyWord?: string) => {
	uni.navigateTo({
		url: `/pages/search-page/search-page?keyWord=${encodeURIComponent(keyWord || '')}`
	})
}
//跳转登录页面
const toLogin = () => {
	uni.navigateTo({
		url: '/pages/login/login'
	})
}
</script>

<style lang="scss" scoped>
.search-bar {
	background: #fff;
	padding: 8px 16px 12px;
	box-sizing: border-box;
	position: sticky;
	top: 0;
	z-index: 100;
}

.container {
	z-index: 100;
}

.content {

	box-sizing: border-box;
	height: calc(100vh - 94px);
	overflow: hidden;

	.box {
		padding: 12px 16px 12px 16px;
	}

	.banner {

		border-radius: 12px;
		overflow: hidden;
		height: 160px;
		position: relative;
		margin-bottom: 20rpx;

		.my-swipe .van-swipe-item {
			width: 100%;
			height: 160px !important;

			image {
				width: 100%;
				object-fit: cover;
			}
		}



	}

	.category-nav {
		background: #fff;
		border-radius: 12px;
		padding: 16px;

		.category-grid {
			display: grid;
			grid-template-columns: repeat(5, 1fr);
			gap: 12px 0;
		}

		.category-item {
			display: flex;
			flex-direction: column;
			align-items: center;
			gap: 6px;

			.category-icon {
				width: 44px;
				height: 44px;
				border-radius: 12px;
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 22px;
			}

			text {
				font-size: 12px;
				color: #333;
			}
		}
	}

	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 16px 16px 8px;

		h3 {
			font-size: 18px;
			font-weight: 600;
			color: #333;
		}

		.more {
			font-size: 13px;
			color: #999;
		}
	}

	.recipe-waterfall {
		display: flex;
		gap: 10px;
		align-items: flex-start;

		.waterfall-col {
			flex: 1;
			display: flex;
			flex-direction: column;
			gap: 10px;
		}
	}

	.load-status {
		display: flex;
		justify-content: center;
		padding: 16px;

		.loading-text {
			font-size: 13px;
			color: #999;
		}

		.no-more-text {
			font-size: 13px;
			color: #ccc;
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
