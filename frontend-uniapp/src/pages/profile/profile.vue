<template class="box">
	<!-- 占位 -->
	<van-empty style="height: calc(100vh - 50px);" v-if="!isLogin">
		<van-button color="#ff6b35" plain round type="primary" class="bottom-button" @click="toLogin">去登录</van-button>
	</van-empty>
	<!-- 封禁提示条 -->
	<view class="banned-banner" v-if="isLogin && uInfo.status === 'banned'">
		<text>您的账号已被封禁，部分功能受限</text>
	</view>
	<!-- 个人中心信息 -->
	<view class="profile-header" v-if="isLogin">
		<!-- 设置按钮 -->
		<view class="settings" @click="toSettings">
			⚙️
		</view>
		<!-- 个人信息 -->
		<view class="profile-info">
			<!-- 头像 -->
			<view class="profile-avatar">
				<view v-if="!uInfo.avatar" class="avatar-placeholder">😊</view>
				<van-image v-else lazy-load round width="72" height="72" :src="baseUrl + uInfo.avatar" />
			</view>

			<!-- 个人信息 -->
			<view v-if="isLogin" class="profile-detail">
				<view class="name">
					{{ uInfo.nickname || '用户' }}
					<text class="banned-tag" v-if="uInfo.status === 'banned'">已封禁</text>
				</view>
				<view class="bio">
					{{ uInfo.introduction || '暂无简介' }}
				</view>
			</view>
			<view v-else class="profile-detail">
				未登录
			</view>
		</view>
		<view class="profile-stats" v-if="isLogin">
			<view class="stat-item">
				<view class="num">
					{{ uInfo.workCount || '0' }}
				</view>
				<view class="label">
					作品
				</view>
			</view>

			<view class="stat-item">
				<view class="num">
					{{ uInfo.fansCount || '0' }}
				</view>
				<view class="label">
					粉丝
				</view>
			</view>
			<view class="stat-item">
				<view class="num">
					{{ uInfo.followCount || '0' }}
				</view>
				<view class="label">
					关注
				</view>
			</view>
			<view class="stat-item">
				<view class="num">
					{{ uInfo.likedCount || '0' }}
				</view>
				<view class="label">
					获赞
				</view>
			</view>
		</view>
	</view>
	<!-- 个人中心菜单栏 -->
	<view class="menu-section" v-if="isLogin">
		<view class="menu-item" @click="toRecipe">
			<text class="icon">📝</text>
			<text class="label">发布菜谱</text>
			<text class="arrow">›</text>
		</view>
		<view class="menu-item" @click="toFeed">
			<text class="icon">📸</text>
			<text class="label">发布动态</text>
			<text class="arrow">›</text>
		</view>
		<view class="menu-item" @click="toMyFeed">
			<text class="icon">📋</text>
			<text class="label">我的动态</text>
			<text class="arrow">›</text>
		</view>
		<view class="menu-item" @click="toMyRecipe">
			<text class="icon">📖</text>
			<text class="label">我的菜谱</text>
			<text class="arrow">›</text>
		</view>
		<view class="menu-item" @click="toFavorites">
			<text class="icon">⭐</text>
			<text class="label">我的收藏</text>
			<text class="arrow">›</text>
		</view>
		<view class="menu-item" @click="toMyLikes">
			<text class="icon">❤️</text>
			<text class="label">我的点赞</text>
			<text class="arrow">›</text>
		</view>
		<view class="menu-item" @click="toCheckins">
			<text class="icon">🏆</text>
			<text class="label">打卡记录</text>
			<text class="arrow">›</text>
		</view>
	</view>
	<!-- 个人中心菜单栏 -->
	<view class="menu-section" v-if="isLogin">
		<view class=" menu-item" @click="toFeedbacks">
			<text class="icon">📢</text>
			<text class="label">问题反馈</text>
			<text class="arrow">›</text>
		</view>
		<view class="menu-item" @click="toReports">
			<text class="icon">🚩</text>
			<text class="label">我的举报</text>
			<text class="arrow">›</text>
		</view>
		<view class="menu-item danger" @click="logout">
			<text class="icon">🚪</text>
			<text class="label">退出登录</text>
			<text class="arrow">›</text>
		</view>
	</view>
	<TabBar v-model="activeTab" />
</template>

<script setup lang="ts">
	import env from '@/utils/env'
	import { userInfo, userPublicInfo } from '@/api/user'
	import TabBar from '@/components/ms-navbar.vue'
	import { showToast, showConfirmDialog } from 'vant'
	import { getToken, removeToken } from '@/utils/auth'
	import { useMessageStore } from '@/stores/message'
	import { ref } from 'vue'
	import { onShow } from '@dcloudio/uni-app'

	const messageStore = useMessageStore()
	const activeTab = ref(0)
	const isLogin = ref(false)

	// 跳转设置页面
	const toSettings = () => {
		uni.navigateTo({
			url: "/pages/tab-profile/settings/settings"
		})
	}

	// 跳转发布菜谱
	const toRecipe = () => {
		uni.navigateTo({
			url: "/pages/tab-recipe/recipe-publish/recipe-publish"
		})
	};
	// 跳转发布动态
	const toFeed = () => {
		uni.navigateTo({
			url: "/pages/tab-feed/publish-feed/publish-feed"
		})
	}
	// 跳转问题反馈
	const toFeedbacks = () => {
		uni.navigateTo({
			url: "/pages/tab-profile/feedback/feedback"
		})
	}
	// 跳转我的举报
	const toReports = () => {
		uni.navigateTo({
			url: "/pages/tab-profile/reports/reports"
		})
	}
	// 跳转我的点赞
	const toMyLikes = () => {
		uni.navigateTo({
			url: "/pages/tab-profile/myLikes/myLikes"
		})
	}
	// 跳转我的收藏
	const toFavorites = () => {
		uni.navigateTo({
			url: "/pages/tab-profile/favorites/favorites"
		})
	}
	// 跳转我的菜谱
	const toMyRecipe = () => {
		uni.navigateTo({
			url: "/pages/tab-profile/myRecipe/myRecipe"
		})
	}
	// 跳转打卡记录
	const toCheckins = () => {
		uni.navigateTo({
			url: "/pages/tab-profile/checkins/checkins"
		})
	}
	// 跳转我的动态
	const toMyFeed = () => {
		uni.navigateTo({
			url: "/pages/tab-profile/myFeed/myFeed"
		})
	}
	// 跳转登录页面
	const toLogin = () => {
		uni.navigateTo({
			url: '/pages/login/login'
		})
	}

	// 退出登录
	const logout = () => {
		showConfirmDialog({
			title: '确认退出登录吗？',
		}).then(() => {
			removeToken()
			showToast({
				message: '退出登录成功',
				icon: 'success'
			})
			uni.redirectTo({
				url: '/pages/login/login'
			})
		})
	}

	onShow(() => {
		isLogin.value = !!getToken()
		messageStore.fetchUnreadCount()
		if (isLogin.value) {
			getUserInfo()
		}
	})
	const baseUrl = env.BASE_URL
	//用户id
	const userId = ref(null)
	//用户信息
	const uInfo = ref({
		avatar: null,
		fansCount: 0,
		followCount: 0,
		introduction: null,
		likedCount: 0,
		nickname: "",
		phone: "",
		status: null,
		userId: null,
		workCount: 0
	})
	// 获取用户信息
	const getUserInfo = () => {
		if (!getToken()) return
		userInfo().then(res => {
			if (res.code === 200) {
				userId.value = res.data.userId
				userPublicInfo(userId.value).then(res => {
					uInfo.value = res.data
				}).catch(err => {
					console.log('获取用户信息异常', err)
				})
			} else {
				showToast('获取用户信息失败')
			}
		}).catch(err => {
			console.log('获取用户信息异常', err)
		})
	}
</script>

<style lang="scss" scoped>
	.banned-banner {
		background: #ff4d4f;
		color: #fff;
		text-align: center;
		padding: 10px 16px;
		font-size: 14px;
		position: sticky;
		top: 0;
		z-index: 10;
	}

	.profile-header {
		background: linear-gradient(135deg, #ff6b35, #ff8f5e);
		padding: 60px 20px 24px;
		color: #fff;
		position: relative;

		.settings {
			position: absolute;
			top: 52px;
			right: 16px;
			font-size: 22px;
			color: #fff;
		}

		.profile-info {
			display: flex;
			align-items: center;
			gap: 16px;

			.profile-avatar {
				width: 72px;
				height: 72px;
				border-radius: 50%;
				background: rgba(255, 255, 255, 0.3);
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 36px;
				border: 3px solid rgba(255, 255, 255, 0.5);
			}

			.profile-detail {
				flex: 1;

				.name {
					font-size: 20px;
					font-weight: 700;
					margin-bottom: 4px;
					display: flex;
					align-items: center;
					gap: 8px;
				}

				.bio {
					font-size: 13px;
					opacity: 0.9;
				}

				.banned-tag {
					font-size: 11px;
					background: rgba(255, 77, 79, 0.85);
					color: #fff;
					padding: 2px 8px;
					border-radius: 4px;
					font-weight: 500;
					line-height: 1.5;
				}
			}
		}

		.profile-stats {
			display: flex;
			gap: 24px;
			margin-top: 16px;

			.stat-item {
				text-align: center;

				.num {
					font-size: 18px;
					font-weight: 700;
				}

				.label {
					font-size: 11px;
					opacity: 0.8;
				}
			}
		}
	}

	.menu-section {
		margin: 12px 16px;
		background: #fff;
		border-radius: 12px;
		overflow: hidden;

		.menu-item {
			display: flex;
			align-items: center;
			gap: 12px;
			padding: 14px 16px;
			border-bottom: 1px solid #f8f8f8;

			.icon {
				font-size: 20px;
			}

			.label {
				flex: 1;
				font-size: 14px;
				color: #333;
			}

			.arrow {
				color: #ccc;
			}
		}
	}
</style>