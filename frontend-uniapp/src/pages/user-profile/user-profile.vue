<template>
	<view v-if="!loading">
		<van-nav-bar placeholder left-arrow :fixed="true" :title="user.nickname || '用户主页'" @click-left="onClickLeft" />

		<!-- 封禁提示条 -->
		<view v-if="user.status === 'banned'" class="banned-banner">
			<text>该用户已被封禁</text>
		</view>
		<!-- 用户信息头部 -->
		<view class="profile-header">
			<view class="profile-info">
				<van-image v-if="avatarUrl" round width="72" height="72" :src="avatarUrl" />
				<view v-else class="avatar-placeholder">{{ defaultAvatar }}</view>
				<view class="profile-detail">
					<view class="name-row">
						<view class="name">{{ user.nickname || user.username || '未知用户' }}</view>
				<text v-if="user.status === 'banned'" class="banned-tag">已封禁</text>
						<view v-if="genderLabel" class="gender-tag">{{ genderLabel }}</view>
					</view>
					<view v-if="user.region" class="region">
						<van-icon name="location-o" size="12" />
						{{ user.region }}
					</view>
					<view class="bio">{{ user.introduction || user.bio || user.signature || '暂无简介' }}</view>
				</view>
			</view>
			<view class="profile-stats">
				<view class="stat-item">
					<view class="num">{{ user.workCount || user.postCount || user.recipeCount || 0 }}</view>
					<view class="label">作品</view>
				</view>
				<view class="stat-item">
					<view class="num">{{ formatCount(followerCount) }}</view>
					<view class="label">粉丝</view>
				</view>
				<view class="stat-item">
					<view class="num">{{ formatCount(followingCount) }}</view>
					<view class="label">关注</view>
				</view>
				<view class="stat-item">
					<view class="num">{{ formatCount(user.likedCount || user.likeCount || user.totalLikes || 0) }}</view>
					<view class="label">获赞</view>
				</view>
			</view>
		</view>

		<!-- 兴趣标签 -->
		<view v-if="interestTags.length" class="interest-section">
			<view class="section-title">兴趣标签</view>
			<view class="tag-list">
				<view v-for="tag in interestTags" :key="tag" class="tag-item">
					{{ tag }}
				</view>
			</view>
		</view>

		<!-- 操作按钮（自己的主页不显示） -->
		<view v-if="!isSelf" class="action-bar">
			<van-button
				round
				:type="isFollowed ? 'default' : 'primary'"
				:color="isFollowed ? '' : '#ff6b35'"
				:class="{ followed: isFollowed }"
				@click="toggleFollow"
				:loading="followLoading"
			>
				{{ isFollowed ? '已关注' : '+ 关注' }}
			</van-button>
			<van-button round color="#ff6b35" @click="goChat" icon="chat-o">发私信</van-button>
			<van-button round plain type="danger" @click="showReport = true" icon="warning-o">举报</van-button>
		</view>

		<van-action-sheet
			v-model:show="showReport"
			:actions="reportActions"
			cancel-text="取消"
			title="举报用户"
			@select="onSelectType"
		/>

		<van-dialog
			v-model:show="showReasonInput"
			title="举报原因"
			show-cancel-button
			confirm-button-text="提交举报"
			@confirm="onSubmitReport"
			@cancel="showReasonInput = false"
		>
			<van-field
				v-model="reportReason"
				type="textarea"
				placeholder="请描述具体举报原因"
				rows="3"
				autosize
			/>
		</van-dialog>
	</view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { showToast } from 'vant'
import { userPublicInfo, userProfile, checkFollowStatus, followUser, unfollowUser } from '@/api/user'
import { createConversation } from '@/api/messages'
import { createReport } from '@/api/reports'
import { useUserStore } from '@/stores/user'

const userId = ref<number | string>('')
const loading = ref(true)

// 用户信息
const user = ref<Record<string, any>>({})
// profile 接口额外数据
const profileData = ref<Record<string, any>>({})
const isFollowed = ref(false)
const followLoading = ref(false)
const isSelf = ref(false)
const showReport = ref(false)
const showReasonInput = ref(false)
const reportReason = ref('')
const selectedType = ref('')

const reportActions = [
	{ name: '垃圾广告' },
	{ name: '不实信息' },
	{ name: '涉嫌侵权' },
	{ name: '色情低俗' },
	{ name: '违法违规' },
	{ name: '人身攻击' },
	{ name: '其他' }
]

// 头像：优先 user-info 的 avatar，其次 profile 的 avatarUrl
const avatarUrl = computed(() => {
	return user.value.avatar || profileData.value.avatarUrl || ''
})

// 粉丝/关注：直接用 user-info 接口的数值字段（profile 的 ID 数组长度有 bug）
const followerCount = computed(() => {
	return user.value.fansCount || 0
})
const followingCount = computed(() => {
	return user.value.followCount || 0
})

// 兴趣标签
const interestTags = computed(() => {
	const tags = profileData.value.interestTags
	return Array.isArray(tags) ? tags : []
})

// 性别标签
const genderLabel = computed(() => {
	const g = user.value.gender
	if (g === '1' || g === 1) return '男'
	if (g === '2' || g === 2) return '女'
	return ''
})

const defaultAvatar = computed(() => {
	const name = user.value.nickname || user.value.username || '?'
	return name.charAt(0)
})

onLoad((options: any) => {
	userId.value = options.userId
	fetchUserInfo()
})

const fetchUserInfo = async () => {
	loading.value = true
	try {
		await loadUserData()
	} catch {
		uni.showToast({ title: '获取用户信息失败', icon: 'none' })
	} finally {
		loading.value = false
	}
}

// 静默刷新数据（不触发 loading，避免页面闪烁）
const refreshUserInfo = async () => {
	try {
		await loadUserData()
	} catch { /* 静默失败 */ }
}

const loadUserData = async () => {
	const [infoRes, profileRes, followRes] = await Promise.all([
		userPublicInfo(userId.value),
		userProfile(userId.value).catch(() => null),
		checkFollowStatus(userId.value).catch(() => null)
	])
	const data = infoRes.data
	// 逐字段更新而非整体替换，确保响应式触发
	Object.keys(data).forEach(key => {
		user.value[key] = data[key]
	})

	// 判断是否自己（对比当前登录用户 ID）
	isSelf.value = isCurrentUser()
	if (isSelf.value) {
		uni.redirectTo({ url: '/pages/profile/profile' })
		return
	}

	if (profileRes && profileRes.data) {
		Object.keys(profileRes.data).forEach(key => {
			profileData.value[key] = profileRes.data[key]
		})
	}

	if (!isSelf.value && followRes && followRes.data != null) {
		isFollowed.value = followRes.data.following ?? false
	} else if (!isSelf.value) {
		isFollowed.value = data.isFollowed ?? data.followed ?? data.isFollowing ?? false
	}
}

const isCurrentUser = (): boolean => {
	return Number(useUserStore().userId) === Number(userId.value)
}

const toggleFollow = async () => {
	followLoading.value = true
	try {
		if (isFollowed.value) {
			await unfollowUser(userId.value)
			isFollowed.value = false
			uni.showToast({ title: '已取消关注', icon: 'none' })
		} else {
			await followUser(userId.value)
			isFollowed.value = true
			uni.showToast({ title: '关注成功', icon: 'none' })
		}
		// 关注/取关后静默刷新数据（不闪屏）
		refreshUserInfo()
	} catch {
		uni.showToast({ title: '操作失败', icon: 'none' })
	} finally {
		followLoading.value = false
	}
}

const goChat = async () => {
	try {
		const res = await createConversation(Number(userId.value))
		const conversationId = res.data.conversationId ?? res.data.id
		if (!conversationId) {
			uni.showToast({ title: '创建会话失败', icon: 'none' })
			return
		}
		uni.navigateTo({
			url: `/pages/tab-message/chat-window/chat-window?conversationId=${conversationId}&type=private`
		})
	} catch {
		uni.showToast({ title: '创建会话失败', icon: 'none' })
	}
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
			targetType: 'user',
			targetId: String(userId.value),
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

const onClickLeft = () => uni.navigateBack()

const formatCount = (n: number) => {
	if (n >= 10000) return (n / 10000).toFixed(1) + 'w'
	if (n >= 1000) return (n / 1000).toFixed(1) + 'k'
	return String(n)
}
</script>

<style lang="scss" scoped>
.banned-banner {
	background: #ff4d4f;
	color: #fff;
	text-align: center;
	padding: 10px 16px;
	font-size: 14px;
}

.banned-tag {
	font-size: 11px;
	background: rgba(255, 77, 79, 0.85);
	color: #fff;
	padding: 2px 8px;
	border-radius: 4px;
	font-weight: 500;
	line-height: 1.5;
	flex-shrink: 0;
}

.profile-header {
	background: linear-gradient(135deg, #ff6b35, #ff8f5e);
	padding: 60px 20px 24px;
	color: #fff;
}

.profile-info {
	display: flex;
	align-items: center;
	gap: 16px;
}

.avatar-placeholder {
	width: 72px;
	height: 72px;
	border-radius: 50%;
	background: rgba(255, 255, 255, 0.3);
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 36px;
	border: 3px solid rgba(255, 255, 255, 0.5);
	flex-shrink: 0;
}

.profile-detail {
	flex: 1;
	min-width: 0;

	.name-row {
		display: flex;
		align-items: center;
		gap: 8px;
		margin-bottom: 4px;
	}

	.name {
		font-size: 20px;
		font-weight: 700;
		margin-bottom: 4px;
	}

	.gender-tag {
		font-size: 11px;
		background: rgba(255, 255, 255, 0.25);
		padding: 2px 8px;
		border-radius: 10px;
		line-height: 1.5;
		flex-shrink: 0;
	}

	.region {
		font-size: 12px;
		opacity: 0.8;
		margin-bottom: 4px;
		display: flex;
		align-items: center;
		gap: 2px;
	}

	.bio {
		font-size: 13px;
		opacity: 0.9;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}
}

.profile-stats {
	display: flex;
	gap: 24px;
	margin-top: 16px;
}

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

.action-bar {
	display: flex;
	gap: 12px;
	padding: 16px 20px;
	background: #fff;
	border-bottom: 1px solid #f5f5f5;

	:deep(.van-button) {
		flex: 1;
	}

	.followed {
		:deep(.van-button) {
			border-color: #ddd;
			color: #999;
		}
	}
}

.interest-section {
	padding: 14px 16px;
	background: #fff;
	margin-top: 12px;

	.section-title {
		font-size: 14px;
		color: #333;
		margin-bottom: 10px;
	}

	.tag-list {
		display: flex;
		flex-wrap: wrap;
		gap: 8px;
	}

	.tag-item {
		padding: 4px 12px;
		border-radius: 14px;
		font-size: 13px;
		border: 1px solid #e8e8e8;
		color: #666;
	}
}
</style>
