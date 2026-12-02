<template>
	<view>
		<!-- 搜索页 -->
		<van-search :clearable="false" style="padding-right: 10px;" v-model="formData.keyword" placeholder="请输入搜索关键词"
			background="#fff" shape="round" show-action @cancel="onCancel" @update:model-value="debouncedSearch">
			<template #left>
				<van-icon style="margin-right: 10px;" name="arrow-left" @click="onClickLeft" />
			</template>
		</van-search>
		<!-- 快捷搜索 / 推荐 -->
		<scroll-view v-if="!formData.keyword" scroll-y="true" style="height: calc(100vh - 54px);" @scroll="throttledOnScrollBackTop" :scroll-top="backTopScrollTop">
			<!-- 热门搜索 -->
			<view class="hot-search">
				<h3>🔥 热门搜索</h3>
				<view class="hot-list">
					<view :class="['hot-tag', { 'top': index <= 1 }]" v-for="(item, index) in hotSearcheList"
						@click="selectKeyWord(item)">
						{{ item }}
					</view>
				</view>
			</view>
			<!-- 搜索历史 -->
			<view class="history-section" v-if="searchHistoryList.length > 0">
				<view class="history-header">
					<h3>📋 搜索历史</h3>
					<text class="clear" @click="clearHistory">🗑️ 清空</text>
				</view>
				<view class="history-list">
					<view class="history-tag" v-for="item in searchHistoryList" @click="selectKeyWord(item)">
						{{ item }}
					</view>
				</view>
			</view>

			<!-- 推荐达人 -->
			<view class="search-result-section" v-if="recommendUsers.length > 0">
				<h3>👨‍🍳 达人推荐</h3>
				<view class="result-list">
					<view class="user-result" v-for="user in recommendUsers" :key="user.id" @click="goToUserProfile(user.id)">
						<view class="avatar">
							<van-image v-if="user.avatarUrl" width="48" height="48" round lazy-load fit="cover" :src="baseUrl + user.avatarUrl" />
							<view v-else class="avatar-placeholder">{{ (user.nickname || '?').charAt(0) }}</view>
						</view>
						<view class="info">
							<h4>{{ user.nickname }}</h4>
							<p class="fans">{{ user.bio || '' }} | 粉丝 {{ user.followerCount || 0 }}</p>
						</view>
						<view class="follow-btn" @click.stop="followRecommendUser(user)" v-if="!user.isFollowed && user.id !== userStore.userId">关注</view>
						<view class="follow-btn followed" @click.stop="unfollowRecommendUser(user)" v-else-if="user.isFollowed && user.id !== userStore.userId">已关注</view>
					</view>
				</view>
			</view>

			<!-- 推荐菜谱 -->
			<view class="search-result-section" v-if="recommendRecipes.length > 0">
				<h3>📖 菜谱结果</h3>
				<view class="result-list">
					<view class="result-item" v-for="recipe in recommendRecipes" :key="recipe.id" @click="goToRecipeDetail(recipe.id)" @longpress="onLongPress(recipe.id)" @touchstart="onTouchStart" @touchmove="onTouchMove">
						<view class="thumb">
							<van-image width="100" height="70" lazy-load fit="cover" :src="baseUrl + recipe.coverUrl" />
						</view>
						<view class="info">
							<h4>{{ recipe.title }}</h4>
							<view class="desc">{{ recipe.intro }}</view>
							<view class="meta">
								<text class="difficulty" v-if="recipe.difficulty">{{ getDifficultyName(recipe.difficulty) }}</text>
								<text>⏱ {{ recipe.cookTime }}</text>
								<text>❤️ {{ recipe.likeCount }}</text>
							</view>
						</view>
					</view>
				</view>
			</view>
		</scroll-view>

		<!-- 搜索结果 -->
		<view class="result-content" v-else>
			<van-tabs v-model:active="activeTab" sticky offset-top="0" color="#FF5500" background="#fff"
				line-width="60rpx" @change="onTabChange">
				<van-tab title="📖 菜谱">
					<scroll-view scroll-y="true" @scrolltolower="throttledLoadMoreSearchRecipes" @scroll="throttledOnScrollBackTop" :scroll-top="backTopScrollTop" style="height: calc(100vh - 90px);">
						<view class="search-result-section">
							<van-empty v-if="resultList.recipes?.records.length == 0" description="没有找到相关内容" />
							<view class="result-list">
								<view class="result-item" v-for="item in resultList.recipes?.records" @click="goToRecipeDetail(item.id)" @longpress="onLongPress(item.id)" @touchstart="onTouchStart" @touchmove="onTouchMove">
									<view class="thumb">
										<van-image width="100" height="70" lazy-load fit="cover"
											:src="baseUrl + item.coverUrl"></van-image>
									</view>
									<view class="info">
										<h4>{{ item.title }}</h4>
										<view class="desc">
											{{ item.intro }}
										</view>
										<view class="meta">
											<text v-if="item.difficulty == 'easy'" class="difficulty">简单</text>
											<text v-if="item.difficulty == 'medium'" class="difficulty">中等</text>
											<text v-if="item.difficulty == 'hard'" class="difficulty">困难</text>
											<text>⏱ {{ item.cookTime }}</text>
											<text>❤️ {{ item.likeCount }}</text>
										</view>
									</view>
								</view>
							</view>
							<view v-if="recipeLoadingMore" class="loading-tip">加载中...</view>
							<view v-else-if="recipeNoMore && (resultList.recipes?.records || []).length > 0" class="loading-tip">没有更多了</view>
						</view>
					</scroll-view>
				</van-tab>
				<van-tab title="👨‍🍳 用户">
					<scroll-view scroll-y="true" @scrolltolower="loadMoreSearchUsers" @scroll="onScrollBackTop" :scroll-top="backTopScrollTop" style="height: calc(100vh - 90px);">
						<view class="search-result-section">
							<van-empty v-if="resultList.users?.records.length == 0" description="没有找到相关内容" />
							<view class="result-list">
								<view class="user-result" v-for="item in resultList.users?.records" @click="goToUserProfile(item.id)">
									<view class="avatar">
										<van-image width="48" height="48" round lazy-load fit="cover"
											:src="baseUrl + item.avatarUrl"></van-image>
									</view>
									<view class="info">
										<h4>{{ item.nickname }}</h4>
										<view class="fans">
											{{ item.bio || '' }} | 粉丝 {{ item.followerCount || 0 }}
										</view>
									</view>
									<view @click.stop="follow(item.id)" class="follow-btn" v-if="!item.isFollowed && item.id !== userStore.userId">关注</view>
									<view @click.stop="unfollow(item.id)" class="follow-btn followed" v-else-if="item.isFollowed && item.id !== userStore.userId">已关注</view>
								</view>
							</view>
							<view v-if="userLoadingMore" class="loading-tip">加载中...</view>
							<view v-else-if="userNoMore && (resultList.users?.records || []).length > 0" class="loading-tip">没有更多了</view>
						</view>
					</scroll-view>
				</van-tab>
			</van-tabs>
		</view>

		<view v-if="backTopVisible" class="back-top" @click="scrollToTop">↑</view>

		<!-- 举报菜单 -->
		<van-action-sheet v-model:show="showReport" :actions="reportActions" cancel-text="取消" @select="onSelectType" />
		<van-dialog v-model:show="showReasonInput" title="举报原因" show-cancel-button @confirm="onSubmitReport">
			<van-field
				v-model="reportReason"
				type="textarea"
				rows="3"
				autosize
				placeholder="请描述具体举报原因（选填）"
				style="padding: 12px 16px;"
			/>
		</van-dialog>
	</view>
</template>

<script setup lang="ts">
import { followUser, unfollowUser, userInfo } from '@/api/user'
import { getToken } from '@/utils/auth'
import env from '@/utils/env'
import { onLoad, onShow } from '@dcloudio/uni-app';
import {
	globalSearch,
	hotSearches,
	searchHistory,
	clearSearchHistory
} from '@/api/search'
import { createReport } from '@/api/reports'
import { reactive, ref, watch, nextTick } from 'vue';
import { showSuccessToast, showConfirmDialog, showToast } from 'vant';
import { useUserStore } from '@/stores/user'
import { useLongPressGuard } from '@/composables/useLongPressGuard'

const baseUrl = env.BASE_URL
const userStore = useUserStore()
onLoad((options) => {
	formData.keyword = decodeURIComponent(options!.keyWord || '')
	handleSearch()
})
onShow(() => {
	getHotSearches(!!getToken())
	getSearchHistory()
	if (getToken()) {
		userInfo().then(res => {
			if (res.data?.userId) userStore.setUserId(res.data.userId)
		}).catch(() => {})
	}
	// 获取推荐数据
	fetchRecommendData()
})

const formData = reactive({
	keyword: '',
	pageNum: 1,
	pageSize: 10
})
//返回
const onClickLeft = () => history.back();
const onCancel = () => {
	history.back();
};

// ========== 推荐达人 & 菜谱 ==========
const recommendUsers = ref<any[]>([])
const recommendRecipes = ref<any[]>([])

const fetchRecommendData = async () => {
	try {
		const res = await globalSearch({ keyword: '', pageNum: 1, pageSize: 2 }, !!getToken())
		if (res.code === 200 && res.data) {
			recommendUsers.value = (res.data.users?.records || []).slice(0, 2)
			recommendRecipes.value = (res.data.recipes?.records || []).slice(0, 2)
		}
	} catch {}
}

function getDifficultyName(difficulty: string) {
	const map: Record<string, string> = { easy: '简单', medium: '中等', hard: '困难' }
	return map[difficulty] || difficulty
}

const followRecommendUser = async (user: any) => {
	try {
		const res = await followUser(user.id)
		if (res.code === 200) {
			user.isFollowed = true
			showToast('关注成功')
		}
	} catch {}
}
const unfollowRecommendUser = async (user: any) => {
	try {
		const res = await unfollowUser(user.id)
		if (res.code === 200) {
			user.isFollowed = false
			showToast('取消关注成功')
		}
	} catch {}
}

//热门搜索列表
const hotSearcheList = ref([])
//查询热门搜索列表
const getHotSearches = (isToken = false) => {
	hotSearches(isToken).then(res => {
		hotSearcheList.value = res.data
	})
}
//搜索历史
const searchHistoryList = ref([])
//查询搜索历史
const getSearchHistory = () => {
	if (!getToken()) {
		searchHistoryList.value = getLocalSearchHistory();
	} else {
		searchHistory(true).then(res => {
			console.log(res.data);
			searchHistoryList.value = res.data;
		});
	}
}

const backTopVisible = ref(false)
const backTopScrollTop = ref(0)
const currentScrollTopValue = ref(0)
const onScrollBackTop = (e: any) => {
	currentScrollTopValue.value = e.detail.scrollTop
	backTopVisible.value = e.detail.scrollTop > 500
}
const throttledOnScrollBackTop = throttle(onScrollBackTop, 200)

const scrollToTop = () => {
	const start = currentScrollTopValue.value
	if (start <= 0) return
	const duration = 300
	const startTime = Date.now()
	const step = () => {
		const elapsed = Date.now() - startTime
		const progress = Math.min(elapsed / duration, 1)
		const eased = 1 - Math.pow(1 - progress, 3)
		const current = Math.round(start * (1 - eased))
		backTopScrollTop.value = current
		if (progress < 1) {
			requestAnimationFrame(step)
		} else {
			backTopScrollTop.value = 0
			nextTick(() => { backTopScrollTop.value = -1 })
		}
	}
	requestAnimationFrame(step)
}

watch(() => formData.keyword, (newVal) => {
	if (!newVal) {
		getSearchHistory();
	}
});
//清空搜索历史
const clearHistory = () => {
	showConfirmDialog({
		message: '清空全部搜索历史',
	})
		.then(() => {
			if (!getToken()) {
				clearLocalSearchHistory();
				showSuccessToast('清空成功');
				return;
			}
			clearSearchHistory().then(() => {
				searchHistoryList.value = [];
				showSuccessToast('清空成功');
			});
		});

}


//搜索结果列表
const resultList = ref<any>({})
//分页加载状态
const recipeLoadingMore = ref(false)
const userLoadingMore = ref(false)
const recipeNoMore = ref(false)
const userNoMore = ref(false)
const recipePageNum = ref(1)
const userPageNum = ref(1)

//全局搜索
const handleSearch = () => {
	if (!formData.keyword.trim()) return;
	if (!getToken()) {
		saveLocalSearchHistory(formData.keyword);
	}
	recipePageNum.value = 1
	userPageNum.value = 1
	recipeNoMore.value = false
	userNoMore.value = false
	formData.pageNum = 1
	globalSearch(formData, true).then(res => {
		resultList.value = res.data;
	});
}

// 防抖工具函数（uni-app 全端兼容，仅用 setTimeout/clearTimeout）
function debounce<T extends (...args: any[]) => void>(fn: T, delay = 500): (...args: Parameters<T>) => void {
	let timer: ReturnType<typeof setTimeout> | null = null
	return (...args: Parameters<T>) => {
		if (timer) clearTimeout(timer)
		timer = setTimeout(() => {
			fn(...args)
			timer = null
		}, delay)
	}
}

const debouncedSearch = debounce(handleSearch)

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

//搜索菜谱加载更多
const loadMoreSearchRecipes = () => {
	if (recipeLoadingMore.value || recipeNoMore.value) return
	recipeLoadingMore.value = true
	recipePageNum.value++
	const params = { keyword: formData.keyword, pageNum: recipePageNum.value, pageSize: 10 }
	globalSearch(params, true).then(res => {
		if (res.data?.recipes?.records?.length > 0) {
			resultList.value.recipes.records = [...resultList.value.recipes.records, ...res.data.recipes.records]
		} else {
			recipeNoMore.value = true
		}
	}).catch(() => {
		recipeNoMore.value = true
	}).finally(() => {
		recipeLoadingMore.value = false
	})
}

const throttledLoadMoreSearchRecipes = throttle(loadMoreSearchRecipes, 1000)

//搜索用户加载更多
const loadMoreSearchUsers = () => {
	if (userLoadingMore.value || userNoMore.value) return
	userLoadingMore.value = true
	userPageNum.value++
	const params = { keyword: formData.keyword, pageNum: userPageNum.value, pageSize: 10 }
	globalSearch(params, true).then(res => {
		if (res.data?.users?.records?.length > 0) {
			resultList.value.users.records = [...resultList.value.users.records, ...res.data.users.records]
		} else {
			userNoMore.value = true
		}
	}).catch(() => {
		userNoMore.value = true
	}).finally(() => {
		userLoadingMore.value = false
	})
}

const throttledLoadMoreSearchUsers = throttle(loadMoreSearchUsers, 1000)

//选择关键词
const selectKeyWord = (item: string) => {
	formData.keyword = item
	handleSearch()
}

//当前激活的导航类型
const activeTab = ref(0)
// 切换标签时的回调
const onTabChange = (index: number, title: string) => {
	activeTab.value = index;
	handleSearch()
}

const HISTORY_KEY = 'search_history';

const getLocalSearchHistory = () => {
	return uni.getStorageSync(HISTORY_KEY) || [];
};

const saveLocalSearchHistory = (keyword: string) => {
	if (!keyword.trim()) return;
	let history = getLocalSearchHistory();
	history = history.filter((item: string) => item !== keyword);
	history.unshift(keyword);
	history = history.slice(0, 10);
	uni.setStorageSync(HISTORY_KEY, history);
	searchHistoryList.value = history;
};

const clearLocalSearchHistory = () => {
	uni.removeStorageSync(HISTORY_KEY);
	searchHistoryList.value = [];
};

//跳转菜谱详情
const goToRecipeDetail = (id: number) => {
	if (longPressed) return
	uni.navigateTo({
		url: `/pages/tab-recipe/recipe-detail/recipe-detail?id=${id}`
	})
}

// 举报
const showReport = ref(false)
const showReasonInput = ref(false)
const reportReason = ref('')
const selectedType = ref('')
const reportingRecipeId = ref<number | string>('')
let longPressed = false

const { hasMoved, onTouchStart, onTouchMove } = useLongPressGuard()

const reportActions = [
	{ name: '垃圾广告' },
	{ name: '不实信息' },
	{ name: '涉嫌侵权' },
	{ name: '色情低俗' },
	{ name: '违法违规' },
	{ name: '人身攻击' },
	{ name: '其他' }
]

const onLongPress = (id: number) => {
	if (hasMoved.value) return
	longPressed = true
	reportingRecipeId.value = id
	showReport.value = true
	setTimeout(() => { longPressed = false }, 300)
}

const onSelectType = ({ name }: { name: string }) => {
	showReport.value = false
	selectedType.value = name
	reportReason.value = ''
	showReasonInput.value = true
}

const onSubmitReport = async () => {
	try {
		const result: any = await createReport({
			targetType: 'recipe',
			targetId: reportingRecipeId.value,
			reasonType: selectedType.value,
			reason: reportReason.value
		})
		if (result.code === 200) {
			showToast('举报已提交')
		} else {
			showToast(result.msg || '举报失败')
		}
	} catch {
		// showToast('举报失败')
	}
}
//跳转用户主页
const goToUserProfile = (userId: number) => {
	if (!userId) return
	if (userId === userStore.userId) {
		uni.switchTab({ url: '/pages/profile/profile' })
		return
	}
	uni.navigateTo({
		url: '/pages/user-profile/user-profile?userId=' + userId
	})
}
const follow = async (id: any) => {
	const res = await followUser(id)
	if (res.code === 200) {
		handleSearch()
		showToast('关注成功')
	}
}
const unfollow = async (id: any) => {
	const res = await unfollowUser(id)
	if (res.code === 200) {
		handleSearch()
		showToast('取消关注成功')
	}
}
</script>

<style lang="scss" scoped>
.hot-search {
	margin: 16px;
	background: #fff;
	border-radius: 12px;
	padding: 16px;

	h3 {
		font-size: 15px;
		font-weight: 600;
		margin-bottom: 12px;
		color: #333;
	}

	.hot-list {
		display: flex;
		flex-wrap: wrap;
		gap: 8px;

		.hot-tag {
			padding: 6px 14px;
			background: #f5f5f5;
			border-radius: 16px;
			font-size: 13px;
			color: #666;
		}

		.hot-tag.top {
			background: #fff1f0;
			color: #ff4d4f;
		}
	}
}

.history-section {
	margin: 12px 16px;
	background: #fff;
	border-radius: 12px;
	padding: 16px;

	.history-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 12px;

		h3 {
			font-size: 15px;
			font-weight: 600;
			color: #333;
		}

		.clear {
			font-size: 13px;
			color: #999;
		}
	}

	.history-list {
		display: flex;
		flex-wrap: wrap;
		gap: 8px;

		.history-tag {
			padding: 6px 14px;
			background: #f5f5f5;
			border-radius: 16px;
			font-size: 13px;
			color: #666;
		}
	}
}

.search-result-section {
	margin: 12px 16px;

	h3 {
		font-size: 15px;
		font-weight: 600;
		color: #333;
		margin-bottom: 14px;
	}

	.result-list {
		display: flex;
		flex-direction: column;
		gap: 12px;

		.result-item {
			display: flex;
			gap: 12px;
			background: #fff;
			border-radius: 12px;
			padding: 12px;
			overflow: hidden;

			.thumb {
				width: 100px;
				border-radius: 8px;
				background: #eee;
				flex-shrink: 0;
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 30px;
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

		.user-result {
			display: flex;
			align-items: center;
			gap: 12px;
			background: #fff;
			border-radius: 12px;
			padding: 12px;

			.avatar {
				width: 48px;
				height: 48px;
				border-radius: 50%;
				flex-shrink: 0;
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 20px;

				.avatar-placeholder {
					width: 48px;
					height: 48px;
					border-radius: 50%;
					background: linear-gradient(135deg, #ff9a9e, #fecfef);
					display: flex;
					align-items: center;
					justify-content: center;
					font-size: 20px;
					color: #fff;
				}
			}

			.fans {
				font-size: 12px;
				color: #999;
				margin-top: 2px;
			}

			.info {
				flex: 1;
			}

			.follow-btn {
				padding: 4px 16px;
				border: 1px solid #ff6b35;
				color: #ff6b35;
				border-radius: 16px;
				font-size: 12px;

				&.followed {
					border-color: #ddd;
					color: #999;
					background: #f5f5f5;
				}
			}
		}
	}
}

.loading-tip {
	text-align: center;
	color: #999;
	font-size: 12px;
	padding: 12px 0;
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