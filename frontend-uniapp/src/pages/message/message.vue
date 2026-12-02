<template>
	<!-- 占位 -->
	<van-empty style="height: calc(100vh - 50px);" v-if="!getToken()">
		<van-button color="#ff6b35" plain round type="primary" class="bottom-button" @click="toLogin">去登录</van-button>
	</van-empty>

	<van-nav-bar v-if="!!getToken()" :fixed="true" title="消息">
		<template #right>
			<van-icon name="plus" size="22" color="#333" @click="showCreateGroup = true" />
		</template>
	</van-nav-bar>

	<view class="search-bar" v-if="!!getToken()">
		<van-search @click="toSearchPage()" shape="round" content-background-color="#4fc08d"
			placeholder="搜索用户或群聊..." />
	</view>

	<view class="container" v-if="!!getToken()">
		<view class="content">
			<van-tabs sticky offset-top="0" v-model:active="active" color="#FF5500" background="#fff" line-width="60rpx"
				@change="onTabChange">
				<!-- 私信 -->
				<van-tab>
					<template #title>
						<view class="tab-title">
							<text>私信</text>
							<view class="tab-badge" v-if="privateUnread > 0">{{ privateUnread > 99 ? '99+' : privateUnread }}</view>
						</view>
					</template>
					<van-empty v-if="messageList.length === 0" description="暂无私信" />
					<view class="msg-list" v-else>
						<view class="msg-item" v-for="item in messageList" @click="toChat(item, 'private')">
							<van-badge v-if="item.isOnline" dot position="bottom-right" color="#52c41a">
								<view class="avatar">
									<van-image lazy-load round width="48" height="48" :src="item.targetAvatarUrl" />
								</view>
							</van-badge>
							<view class="avatar" v-else>
								<van-image lazy-load round width="48" height="48" :src="item.targetAvatarUrl" />
							</view>
							<view class="info">
								<view class="top-row">
									<text class="name">
										{{ item.targetNickname }}
									</text>
									<text class="time">{{ item.relativeTime }}</text>
								</view>
								<view class="last-msg">
									{{ item.lastMessagePreview }}
								</view>
							</view>
							<view class="unread" v-if="item.unreadCount > 0">
								{{ item.unreadCount }}
							</view>
						</view>
					</view>
				</van-tab>
				<!-- 群聊 -->
				<van-tab>
					<template #title>
						<view class="tab-title">
							<text>群聊</text>
							<view class="tab-badge" v-if="groupUnread > 0">{{ groupUnread > 99 ? '99+' : groupUnread }}</view>
						</view>
					</template>
					<van-empty v-if="groupList.length === 0" description="暂无群聊" />
					<view class="msg-list" v-else>
						<view class="msg-item" v-for="item in groupList" @click="toChat(item, 'group')">
							<view class="avatar group" :style="{ backgroundColor: item.groupColor }">
								{{ item.groupIcon }}
							</view>
							<view class="info">
								<view class="top-row">
									<view class="name">{{ item.groupName }}</view>
									<text class="time">{{ item.relativeTime }}</text>
								</view>
								<view class="last-msg">
									{{ item.lastMessagePreview }}
								</view>
							</view>
							<view class="unread" v-if="item.unreadCount > 0">
								{{ item.unreadCount }}
							</view>
						</view>
					</view>
				</van-tab>
				<!-- 通知 -->
				<van-tab title="通知">
					<van-empty v-if="notificationList.length === 0" description="暂无通知" />
					<view class="msg-list" v-else>
						<view class="msg-item" v-for="item in notificationList" @click="toChat(item, 'notification')">
							<view class="info">
								<view class="top-row">
									<view class="name">{{ item.noticeTitle }}</view>
									<text class="time">{{ item.relativeTime }}</text>
								</view>
								<view class="last-msg">
									{{ item.noticeContent }}
								</view>
							</view>
						</view>
					</view>
				</van-tab>
			</van-tabs>
		</view>
	</view>
	<TabBar ref="tabBarRef" v-model="activeTab" />

	<!-- 创建群组弹窗 -->
	<CreateGroupPopup v-model="showCreateGroup" @success="onGroupCreated" />

	<view v-if="backTopVisible" class="back-top" @click="scrollToTop">↑</view>
</template>

<script setup lang="ts">
	import { privateList, groups, notifications } from '@/api/messages'
	import { useMessageStore } from '@/stores/message'
	import { useWebSocketStore } from '@/stores/websocket'
	import TabBar from '@/components/ms-navbar.vue'
	import CreateGroupPopup from '@/components/create-group-popup.vue'
	import { onShow, onPageScroll } from '@dcloudio/uni-app'
	import { getToken } from '@/utils/auth'
	import { ref, computed, watch } from 'vue'
	import { storeToRefs } from 'pinia'

	const messageStore = useMessageStore()
	const wsStore = useWebSocketStore()
	const { unreadChangeCounter } = storeToRefs(wsStore)

	const activeTab = ref(0)
	const active = ref(0)

	const backTopVisible = ref(false)
	onPageScroll((e: any) => {
		backTopVisible.value = e.scrollTop > 500
	})
	const scrollToTop = () => {
		uni.pageScrollTo({ scrollTop: 0, duration: 300 })
	}

	const value = ref('')
	const showCreateGroup = ref(false)
	const privateUnread = computed(() => messageStore.privateUnreadCount)
	const groupUnread = computed(() => messageStore.groupUnreadCount)
	const totalUnread = computed(() => messageStore.totalUnreadCount)
	const tabBarRef = ref()

	// 切换标签时的回调
	const onTabChange = (index : number, title : string) => {
		console.log('切换到标签：', index, title)
		active.value = index
		if (index === 0) {
			getPrivateList()
		} else if (index === 1) {
			getGroupList()
		} else if (index === 2) {
			getNotificationList()
		}
	}

	onShow(() => {
		fetchUnreadSummary()
		if (active.value === 0) {
			getPrivateList()
		} else if (active.value === 1) {
			getGroupList()
		} else if (active.value === 2) {
			getNotificationList()
		}
	})

	// 获取未读汇总（统一走 store）
	const fetchUnreadSummary = async () => {
		await messageStore.fetchUnreadCount()
	}

	// 私信列表
	const messageList = ref([])

	// 获取私信列表
	const getPrivateList = async () => {
		if (!getToken()) return
		const res = await privateList()
		messageList.value = res.data.items
	}

	//群聊列表
	const groupList = ref([])

	// 获取群聊列表
	const getGroupList = async () => {
		if (!getToken()) return
		const res = await groups()
		groupList.value = res.data.items
	}

	//通知列表
	const notificationList = ref([])




	// 获取通知列表
	const getNotificationList = async () => {
		if (!getToken()) return
		const res = await notifications()
		notificationList.value = res.data.items
	}

	//跳转聊天窗

	const toChat = (item : any, type : string) => {
		const title = type === 'group' ? item.groupName : item.targetNickname
		let url = `/pages/tab-message/chat-window/chat-window?conversationId=${item.conversationId}&type=${type}&title=${encodeURIComponent(title || '')}`
		if (type === 'group' && item.groupId) {
			url += `&groupId=${item.groupId}`
			if (item.groupIcon) url += `&groupIcon=${encodeURIComponent(item.groupIcon)}`
			if (item.groupColor) url += `&groupColor=${encodeURIComponent(item.groupColor)}`
		}
		uni.navigateTo({ url })
	}

	// 跳转搜索页
	const toSearchPage = () => {
		uni.navigateTo({
			url: `/pages/search-mesage/search-mesage`
		})
	}

	// 跳转登录页面
	const toLogin = () => {
		uni.navigateTo({
			url: '/pages/login/login'
		})
	}

	// 群组创建成功后刷新列表
	const onGroupCreated = () => {
		getGroupList()
	}

	// 监听未读数变化，自动刷新当前激活的列表
	watch(unreadChangeCounter, () => {
		if (active.value === 0) {
			getPrivateList()
		} else if (active.value === 1) {
			getGroupList()
		}
	})
</script>

<style lang="scss" scoped>
	.search-bar {
		padding-top: 46px;
	}

	.tab-title {
		display: flex;
		align-items: center;
		gap: 6px;

		.tab-badge {
			min-width: 18px;
			height: 18px;
			border-radius: 9px;
			background: #ff4d4f;
			color: #fff;
			font-size: 11px;
			display: flex;
			align-items: center;
			justify-content: center;
			padding: 0 5px;
			box-sizing: border-box;
		}
	}

	.content {
		min-height: calc(100vh - 150px);
		box-sizing: border-box;
		background-color: #f5f5f5;

		.msg-list {
			padding: 0;
			padding-bottom: 70px;

			.msg-item {
				display: flex;
				align-items: center;
				gap: 12px;
				padding: 14px 16px;
				background: #fff;
				border-bottom: 1px solid #f8f8f8;

				.info {
					flex: 1;
					min-width: 0;

					.top-row {
						display: flex;
						justify-content: space-between;
						align-items: center;
						margin-bottom: 4px;

						.name {
							font-size: 15px;
							font-weight: 500;
							color: #333;
						}

						.time {
							font-size: 11px;
							color: #ccc;
						}
					}

					.last-msg {
						font-size: 13px;
						color: #999;
						white-space: nowrap;
						overflow: hidden;
						text-overflow: ellipsis;
					}
				}

				.unread {
					width: 20px;
					height: 20px;
					border-radius: 50%;
					background: #ff4d4f;
					color: #fff;
					font-size: 10px;
					display: flex;
					align-items: center;
					justify-content: center;
					flex-shrink: 0;
				}

				.avatar {
					width: 48px;
					height: 48px;
					border-radius: 50%;
					flex-shrink: 0;
					display: flex;
					align-items: center;
					justify-content: center;
					font-size: 20px;
					position: relative;
				}

				.group {
					border-radius: 12px;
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