<template>
	<view>
		<van-nav-bar placeholder left-arrow :fixed="true" title="我的收藏" @click-left="onClickLeft">
			<template #right>
				<text class="nav-count">共{{ displayCount }}个</text>
			</template>
		</van-nav-bar>

		<van-tabs v-model:active="activeTab" sticky offset-top="46" @change="onTabChange">
			<van-tab title="菜谱" name="recipe"></van-tab>
			<van-tab title="动态" name="post"></van-tab>
		</van-tabs>

		<view class="list">
			<!-- 菜谱卡片 -->
			<view v-show="activeTab === 'recipe'">
			<view
				v-for="item in recipeList"
				:key="item.typeId"
				class="recipe-card"
				@click="goRecipeDetail(item)"
			>
				<view class="thumb">
					<van-image
						v-if="item.typeAvatar"
						width="120"
						height="120"
						fit="cover"
						radius="8"
						:src="resolveUrl(item.typeAvatar)"
					/>
					<text v-else class="thumb-emoji">🍽️</text>
				</view>
				<view class="info">
					<view>
						<view class="name">{{ item.typeName }}</view>
						<view class="desc">{{ item.typeIntro }}</view>
					</view>
					<view class="bottom">
						<view class="author">
							<van-image
								v-if="item.authorAvatar && item.authorAvatar.startsWith('http')"
								round
								width="18"
								height="18"
								class="author-avatar"
								:src="item.authorAvatar"
							/>
							{{ item.authorName }}
						</view>
						<view class="unfav-btn" @click.stop="handleUncollect(item)">取消收藏</view>
					</view>
				</view>
			</view>
			</view>

			<!-- 动态卡片 -->
			<view v-show="activeTab === 'post'">
			<view
				v-for="item in postList"
				:key="item.id"
				class="feed-card"
				@click="goPostDetail(item)"
			>
				<view class="feed-header">
					<van-image
						round
						width="36"
						height="36"
						:src="resolveUrl(item.userAvatar)"
					/>
					<view style="flex:1">
						<view class="feed-user">{{ item.userNickname }}</view>
						<view class="feed-time">{{ item.timeText }}</view>
					</view>
				</view>
				<view class="feed-text">{{ item.content }}</view>
				<view v-if="item.recipeTitle" class="feed-recipe">
					<van-image
						width="48"
						height="48"
						fit="cover"
						radius="6"
						:src="resolveUrl(item.recipeCover)"
					/>
					<text class="feed-recipe-name">{{ item.recipeTitle }}</text>
				</view>
				<view class="feed-footer">
					<view class="feed-action liked">❤️ {{ item.likeCount || 0 }}</view>
					<view class="feed-action">💬 {{ item.commentCount || 0 }}</view>
					<text class="feed-unfav" @click.stop="handleUncollect(item)">取消收藏</text>
				</view>
			</view>
			</view>

			<!-- 空状态 -->
			<van-empty v-if="loading===false && currentList.length===0" description="暂无收藏内容" />
		</view>
	</view>

	<view v-if="backTopVisible" class="back-top" @click="scrollToTop">↑</view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { myCollects } from '@/api/mine'
import { uncollectRecipe } from '@/api/recipe'
import { uncollectPost } from '@/api/community'
import { showToast } from 'vant'
import env from '@/utils/env'
import { onPageScroll } from '@dcloudio/uni-app'

const baseUrl = env.BASE_URL

function resolveUrl(url: string): string {
	if (!url) return ''
	if (url.startsWith('http://') || url.startsWith('https://')) return url
	return baseUrl + url
}

const activeTab = ref('recipe')
const loading = ref(false)
const recipeCount = ref(0)
const postCount = ref(0)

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


const recipeList = ref<any[]>([])
const postList = ref<any[]>([])

const currentList = computed(() => {
	return activeTab.value === 'recipe' ? recipeList.value : postList.value
})

const displayCount = computed(() => {
	return activeTab.value === 'recipe' ? recipeCount.value : postCount.value
})

function onClickLeft() {
	uni.navigateBack()
}

async function onTabChange(name: string | number) {
	await fetchList(name as string)
}

async function fetchList(type: string) {
	if (loading.value) return
	loading.value = true
	try {
		const res: any = await myCollects({ type })
		if (res.code === 200) {
			const data = res.data
			if (type === 'recipe') {
				recipeList.value = data.list || []
				recipeCount.value = data.recipeCount || data.totalCount || 0
			} else {
				postList.value = data.list || []
				postCount.value = data.postCount || data.totalCount || 0
			}
		}
	} catch (e) {
		console.error('获取收藏列表失败', e)
	} finally {
		loading.value = false
	}
}

async function handleUncollect(item: any) {
	try {
		const isRecipe = activeTab.value === 'recipe'
		const id = isRecipe ? item.typeId : item.id
		const res = isRecipe ? await uncollectRecipe(id) : await uncollectPost(id)
		if (res.code === 200) {
			if (isRecipe) {
				recipeList.value = recipeList.value.filter(i => i.typeId !== item.typeId)
				recipeCount.value = Math.max(0, recipeCount.value - 1)
			} else {
				postList.value = postList.value.filter(i => i.id !== item.id)
				postCount.value = Math.max(0, postCount.value - 1)
			}
			showToast('已取消收藏')
		}
	} catch (e) {
		console.error('取消收藏失败', e)
	}
}

function goRecipeDetail(item: any) {
	uni.navigateTo({ url: `/pages/tab-recipe/detail-recipe/detail-recipe?id=${item.typeId}` })
}

function goPostDetail(item: any) {
	uni.navigateTo({ url: `/pages/tab-feed/detail-feed/detail-feed?id=${item.id}` })
}

fetchList('recipe')
</script>

<style lang="scss" scoped>
* { box-sizing: border-box; }

.nav-count {
	font-size: 13px;
	color: #999;
}

.list {
	padding: 12px 16px;
}

.recipe-card {
	background: #fff;
	border-radius: 12px;
	overflow: hidden;
	margin-bottom: 12px;
	display: flex;

	.thumb {
		width: 120px;
		height: 120px;
		flex-shrink: 0;
		display: flex;
		align-items: center;
		justify-content: center;

		.thumb-emoji {
			font-size: 36px;
		}
	}

	.info {
		flex: 1;
		padding: 12px;
		display: flex;
		flex-direction: column;
		justify-content: space-between;

		.name {
			font-size: 15px;
			font-weight: 600;
			color: #333;
		}

		.desc {
			font-size: 12px;
			color: #999;
			margin-top: 4px;
			display: -webkit-box;
			-webkit-line-clamp: 2;
			-webkit-box-orient: vertical;
			overflow: hidden;
		}

		.bottom {
			display: flex;
			justify-content: space-between;
			align-items: center;
			margin-top: 6px;

			.author {
				font-size: 12px;
				color: #666;
				display: flex;
				align-items: center;
				gap: 4px;

				.author-avatar {
					flex-shrink: 0;
				}
			}

			.unfav-btn {
				font-size: 12px;
				color: #ff6b35;
				padding: 2px 10px;
				border: 1px solid #ff6b35;
				border-radius: 12px;
			}
		}
	}
}

.feed-card {
	background: #fff;
	border-radius: 12px;
	padding: 16px;
	margin-bottom: 12px;

	.feed-header {
		display: flex;
		align-items: center;
		gap: 10px;
		margin-bottom: 10px;
	}

	.feed-user {
		font-size: 14px;
		font-weight: 600;
	}

	.feed-time {
		font-size: 11px;
		color: #999;
	}

	.feed-text {
		font-size: 14px;
		color: #333;
		line-height: 1.6;
		margin-bottom: 10px;
	}

	.feed-recipe {
		display: flex;
		align-items: center;
		gap: 8px;
		padding: 8px;
		background: #f8f8f8;
		border-radius: 8px;
		margin-bottom: 10px;

		.feed-recipe-name {
			font-size: 13px;
			color: #666;
		}
	}

	.feed-footer {
		display: flex;
		align-items: center;
		gap: 16px;

		.feed-action {
			font-size: 13px;
			color: #999;
			display: flex;
			align-items: center;
			gap: 4px;

			&.liked {
				color: #ff4d4f;
			}
		}

		.feed-unfav {
			margin-left: auto;
			font-size: 12px;
			color: #ff6b35;
			padding: 2px 10px;
			border: 1px solid #ff6b35;
			border-radius: 12px;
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
