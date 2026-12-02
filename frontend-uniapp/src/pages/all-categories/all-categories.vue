<template>
	<view>
		<van-nav-bar placeholder left-arrow :fixed="true" :title="pageTitle" @click-left="onClickLeft"></van-nav-bar>
		<view class="category-grid">
			<view class="category-group" v-for="item in categorieList">
				<view class="group-title">
					<text class="dot"></text>
					{{item.groupName}}
				</view>
				<view class="items">
					<view class="category-item" v-for="category in item.items" @click="toSearchPage(category.categoryName)">
						<view class="category-icon">
							{{category.icon}}
						</view>
						<view class="name">
							{{category.categoryName}}
						</view>
						<view class="count">
							{{category.recipeCount}}道
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup lang="ts">
	import {
		ref,
		getCurrentInstance,
	} from 'vue';
	import {
		allCategories,
	} from '@/api/index'
	import {
		useRouter,
		useRoute,
	} from 'vue-router'
	import { onShow } from '@dcloudio/uni-app';

	onShow(() => {
		getAllCategories()
	})
	const router = useRouter()
	const route = useRoute()
	const instance = getCurrentInstance()

	// 通过路由参数判断来源：发布页跳转会传 ?from=recipe-publish
	const isFromPublish = route.query?.from === 'recipe-publish'
	const pageTitle = isFromPublish ? '选择分类' : '全部分类'
	//返回
	const onClickLeft = () => {
		router.back()
	}
	// 分类列表
	const categorieList = ref([])
	//查询分类列表
	const getAllCategories = () => {
		allCategories().then(res => {
			categorieList.value = res.data
		})
	}
	// 点击分类
	const toSearchPage = (keyWord ?: string) => {
		uni.showToast({
			title: `已选择：${keyWord || ''}`,
			icon: 'none',
			duration: 1500
		})
		// 如果是从发布页面跳转过来的，通过事件通道回传选中的分类
		if (isFromPublish) {
			const eventChannel = instance?.proxy?.getOpenerEventChannel?.()
			eventChannel?.emit('onCategorySelected', { categoryName: keyWord || '' })
			uni.navigateBack()
			return
		}
		// 否则跳转搜索页面
		uni.navigateTo({
			url: `/pages/search-page/search-page?keyWord=${encodeURIComponent(keyWord || '')}`
		})
	}
</script>

<style lang="scss" scoped>
	.category-grid {
		padding: 16px;

		.category-group {
			margin-bottom: 20px;

			.group-title {
				font-size: 15px;
				font-weight: 600;
				color: #333;
				margin-bottom: 12px;
				padding-left: 4px;
				display: flex;
				align-items: center;
				gap: 6px;

				.dot {
					width: 4px;
					height: 16px;
					background: #ff6b35;
					border-radius: 2px;
				}
			}

			.items {
				display: grid;
				grid-template-columns: repeat(4, 1fr);
				gap: 10px;

				.category-item {
					display: flex;
					flex-direction: column;
					align-items: center;
					gap: 8px;
					background: #fff;
					border-radius: 12px;
					padding: 14px 8px;
					transition: transform 0.2s;

					.category-icon {
						width: 48px;
						height: 48px;
						border-radius: 14px;
						display: flex;
						align-items: center;
						justify-content: center;
						font-size: 24px;
					}

					.name {
						font-size: 13px;
						color: #333;
						font-weight: 500;
					}

					.count {
						font-size: 11px;
						color: #999;
					}
				}
			}
		}
	}
</style>
