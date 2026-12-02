<template>
	<view>
		<van-nav-bar placeholder left-arrow :fixed="true" title="邀请成员" @click-left="onClickLeft">
			<template #right>
				<text class="invite-btn" @click="handleInvite">完成</text>
			</template>
		</van-nav-bar>

		<!-- 搜索框 -->
		<view class="search-bar">
			<form @submit.prevent>
				<van-search
					v-model="searchKeyword"
					placeholder="搜索用户昵称"
					:show-action="false"
					@search="onSearch"
					@clear="onClearSearch"
				/>
			</form>
		</view>

		<!-- 已选择成员 -->
		<view class="selected-section" v-if="selectedMembers.length > 0">
			<view class="section-title">已选择 ({{ selectedMembers.length }})</view>
			<view class="selected-wrapper">
				<scroll-view class="selected-list" scroll-x>
					<view class="selected-flex">
						<view class="selected-item" v-for="member in selectedMembers" :key="member.userId">
							<van-image
								v-if="member.avatar"
								round
								width="48"
								height="48"
								:src="member.avatar"
								@click="removeSelected(member.userId)"
							/>
							<view v-else class="selected-avatar-placeholder" @click="removeSelected(member.userId)">
								{{ member.nickName?.charAt(0) || '?' }}
							</view>
							<text class="selected-nickname">{{ member.nickName }}</text>
							<view class="remove-icon" @click="removeSelected(member.userId)">×</view>
						</view>
					</view>
				</scroll-view>
			</view>
		</view>

		<!-- 好友列表 -->
		<view class="friend-section">
			<view class="section-title">好友列表</view>
			<van-empty v-if="filteredFriends.length === 0" description="暂无好友或搜索结果为空" />
			<view class="friend-list">
				<view class="friend-item" v-for="friend in filteredFriends" :key="friend.userId" :class="{ 'friend-disabled': isInGroup(friend.userId) }">
					<view class="friend-info" @click="toggleSelect(friend)">
						<van-image
							v-if="friend.avatar"
							round
							width="48"
							height="48"
							:src="friend.avatar"
						/>
						<view v-else class="friend-avatar-placeholder">
							{{ friend.nickName?.charAt(0) || '?' }}
						</view>
						<view class="friend-details">
							<text class="friend-nickname">{{ friend.nickName }}</text>
						</view>
					</view>
					<van-checkbox
						:value="isSelected(friend.userId)"
						@change="(e: any) => toggleSelect(friend, e.detail)"
						custom-class="friend-checkbox"
					/>
				</view>
			</view>
		</view>

		<!-- 加载中 -->
		<van-loading v-if="loading" class="loading" />
	</view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { showConfirmDialog } from 'vant'
import { groupInvite, groupInfo } from '@/api/messages'
import { friendList } from '@/api/user'

// ========== 页面参数 ==========
const groupId = ref('')
const groupName = ref('')

onLoad((options: any) => {
	groupId.value = options.groupId || ''
	groupName.value = options.groupName ? decodeURIComponent(options.groupName) : ''
})

// ========== 好友列表 ==========
interface Friend {
	userId: number
	nickName: string
	avatar: string
	followTime?: string
}

const friends = ref<Friend[]>([])
const groupMemberIds = ref<number[]>([])
const loading = ref(false)

const fetchFriends = async () => {
	loading.value = true
	try {
		const res = await friendList()
		const list: any[] = res.data?.items || res.data?.list || res.data || []
		friends.value = list.map((item: any) => ({
			userId: item.userId || item.id,
			nickName: item.nickName || item.nickname || item.name,
			avatar: item.avatar || item.avatarUrl,
			followTime: item.followTime
		}))
	} catch (e) {
		console.error('获取好友列表失败', e)
		uni.showToast({ title: '获取好友列表失败', icon: 'none' })
	} finally {
		loading.value = false
	}
}

const fetchGroupMembers = async () => {
	try {
		const res = await groupInfo(groupId.value)
		const list: any[] = res.data?.members || res.data?.items || res.data?.list || []
		groupMemberIds.value = list.map((item: any) => item.userId || item.id)
	} catch (e) {
		console.error('获取群成员列表失败', e)
	}
}

// ========== 搜索功能 ==========
const searchKeyword = ref('')

const onSearch = () => {
	// 搜索逻辑已通过 computed 实现
}

const onClearSearch = () => {
	searchKeyword.value = ''
}

const filteredFriends = computed(() => {
	if (!(searchKeyword.value || '').trim()) {
		return friends.value
	}
	const keyword = searchKeyword.value.toLowerCase()
	return friends.value.filter(friend => 
		friend.nickName?.toLowerCase().includes(keyword)
	)
})

// ========== 选择功能 ==========
const selectedMembers = ref<Friend[]>([])

const isInGroup = (userId: number) => {
	return groupMemberIds.value.includes(userId)
}

const isSelected = (userId: number) => {
	return selectedMembers.value.some(member => member.userId === userId)
}

const toggleSelect = (friend: Friend, checked?: boolean) => {
	if (isInGroup(friend.userId)) {
		uni.showToast({ title: '该好友已在群聊中', icon: 'none' })
		return
	}
	const isCurrentlySelected = isSelected(friend.userId)
	const shouldSelect = checked !== undefined ? checked : !isCurrentlySelected
	
	if (shouldSelect && !isCurrentlySelected) {
		selectedMembers.value.push(friend)
	} else if (!shouldSelect && isCurrentlySelected) {
		selectedMembers.value = selectedMembers.value.filter(member => member.userId !== friend.userId)
	}
}

const removeSelected = (userId: number) => {
	selectedMembers.value = selectedMembers.value.filter(member => member.userId !== userId)
}

// ========== 邀请功能 ==========
const handleInvite = async () => {
	if (selectedMembers.value.length === 0) {
		uni.showToast({ title: '请选择要邀请的成员', icon: 'none' })
		return
	}

	const memberUserIds = selectedMembers.value.map(member => member.userId)
	
	try {
		await showConfirmDialog({
			title: '确认邀请',
			message: `确定要邀请 ${selectedMembers.value.length} 位成员加入群聊吗？`,
			confirmButtonText: '确定',
			cancelButtonText: '取消'
		})

		loading.value = true
		const res = await groupInvite(groupId.value, { memberUserIds })
		
		if (res.code === 200) {
			uni.showToast({ title: '邀请发送成功', icon: 'success' })
			setTimeout(() => {
				uni.navigateBack()
			}, 1500)
		} else {
			uni.showToast({ title: res.message || '邀请失败', icon: 'none' })
		}
	} catch (error: any) {
		// 用户取消确认
		if (error === 'cancel') return
		
		console.error('邀请成员失败', error)
		uni.showToast({ title: '邀请失败，请重试', icon: 'none' })
	} finally {
		loading.value = false
	}
}

// ========== 返回 ==========
const onClickLeft = () => {
	uni.navigateBack()
}

// ========== 初始化 ==========
onMounted(() => {
	fetchFriends()
	fetchGroupMembers()
})
</script>

<style lang="scss" scoped>
.invite-btn {
	color: #ff6b35;
	font-size: 14px;
	padding: 0 4px;
}

.search-bar {
	padding: 8px 12px;
	background: #fff;

	:deep(.van-search__action) {
		display: none;
	}

	:deep(.van-field__clear) {
		display: none;
	}
}

.selected-section {
	padding: 12px 16px;
	background: #fff;
	border-bottom: 8px solid #f5f5f5;

	.section-title {
		font-size: 14px;
		font-weight: 600;
		color: #333;
		margin-bottom: 12px;
	}

	.selected-wrapper {
		display: flex;
	}

	.selected-list {
		flex: 1;
		overflow-x: auto;
		padding-bottom: 4px;

		.selected-flex {
			display: flex;
			gap: 12px;
		}

		.selected-item {
			position: relative;
			display: flex;
			flex-direction: column;
			align-items: center;
			flex-shrink: 0;
			width: 60px;

			.selected-avatar-placeholder {
				width: 48px;
				height: 48px;
				border-radius: 50%;
				background: linear-gradient(135deg, #a1c4fd, #c2e9fb);
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 18px;
				color: #fff;
				margin-bottom: 4px;
			}

			.selected-nickname {
				font-size: 12px;
				color: #666;
				text-align: center;
				overflow: hidden;
				text-overflow: ellipsis;
				white-space: nowrap;
				width: 100%;
			}

			.remove-icon {
				position: absolute;
				top: -4px;
				right: 0;
				width: 20px;
				height: 20px;
				background: #ff4444;
				color: #fff;
				border-radius: 50%;
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 14px;
				font-weight: bold;
			}
		}
	}
}

.friend-section {
	padding: 12px 16px;
	background: #fff;

	.section-title {
		font-size: 14px;
		font-weight: 600;
		color: #333;
		margin-bottom: 12px;
	}

	.friend-list {
		.friend-item {
			display: flex;
			align-items: center;
			justify-content: space-between;
			padding: 12px 0;
			border-bottom: 1px solid #f0f0f0;

			&:last-child {
				border-bottom: none;
			}

			&.friend-disabled {
				opacity: 0.45;
				pointer-events: none;
			}

			.friend-info {
				display: flex;
				align-items: center;
				gap: 12px;
				flex: 1;

				.friend-avatar-placeholder {
					width: 48px;
					height: 48px;
					border-radius: 50%;
					background: linear-gradient(135deg, #a1c4fd, #c2e9fb);
					display: flex;
					align-items: center;
					justify-content: center;
					font-size: 18px;
					color: #fff;
					flex-shrink: 0;
				}

				.friend-details {
					flex: 1;
					display: flex;
					flex-direction: column;
					gap: 4px;

					.friend-nickname {
						font-size: 16px;
						color: #333;
						font-weight: 500;
					}

					.friend-remark {
						font-size: 12px;
						color: #999;
					}
				}
			}

			:deep(.friend-checkbox) {
				.van-checkbox__icon--checked .van-icon {
					background-color: #ff6b35;
					border-color: #ff6b35;
				}
			}
		}
	}
}

.loading {
	position: fixed;
	top: 50%;
	left: 50%;
	transform: translate(-50%, -50%);
}
</style>