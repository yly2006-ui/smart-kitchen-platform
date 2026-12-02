<template>
	<view class="feed-card" @click="toDetailFeed" @longpress="onLongPress" @touchstart="onTouchStart" @touchmove="onTouchMove">
		<view class="feed-header">
			<view class="avatar" @click.stop="goToUserProfile">
				<van-image lazy-load round width="40" height="40" :src="baseUrl + item.userAvatar" />
			</view>
			<view class="user-info" @click.stop="goToUserProfile">
				<view class="name">
					{{ item.userNickname }}
				</view>
				<view class="time">
					{{ item.timeText }}
				</view>

			</view>
			<text class="follow-btn" v-if="!isSelf && !item.isFollowed" @click.stop="debouncedFollow(item.userId)">+ 关注</text>
			<text class="follow-btn" v-else-if="!isSelf && item.isFollowed" style="color:#999;border-color:#ddd;" @click.stop="debouncedUnfollow(item.userId)">已关注</text>
		</view>
		<view class="feed-link">
			<view class="feed-content">
				<p class="text">{{ item.content }}</p>

				<text class="recipe-tag" v-if="item.recipeTitle">{{ item.recipeTitle }}</text>


				<view class="feed-images"
					:style="item.mediaUrls.length > 2 ? style3 : item.mediaUrls.length == 2 ? style2 : style1">
					<view class="img-item" v-for="image in item.mediaUrls">
						<van-image lazy-load :src="image" />
					</view>
				</view>
			</view>
		</view>
		<view class="feed-actions">
			<view :class="['feed-action', { 'liked': item.isLiked }]">
				<text class="icon" @click.stop="debouncedLike">{{ item.isLiked ? "❤" : "🤍" }}️</text>
				{{ item.likeCount }}
			</view>
			<view :class="['feed-action', { 'liked': item.isFavorited }]">
				<text class="icon" @click.stop="debouncedFavorite">{{ item.isFavorited ? "⭐" : "★" }}️</text>
				{{ item.favoriteCount }}
			</view>
			<view class="feed-action">
				<text class="icon">💬</text>
				{{ item.commentCount }}
			</view>
			<view class="feed-action" @click.stop="openSharePanel">
				<text class="icon">🔗</text>
				分享
			</view>
		</view>
	</view>

	<!-- 分享面板 -->
	<van-popup
		v-model:show="showShareSheet"
		position="bottom"
		:overlay="true"
		:close-on-click-overlay="true"
		round
		:style="{ background: '#f5f5f5' }"
	>
		<view class="share-panel">
			<view class="share-header">
				<text class="share-title">分享至</text>
				<van-icon name="cross" size="22" color="#999" @click="showShareSheet = false" />
			</view>

			<view class="friend-section" v-if="friends.length > 0">
				<scroll-view scroll-x class="friend-scroll" :show-scrollbar="false">
					<view class="friend-list">
						<view
							class="friend-item"
							v-for="friend in friends.slice(0, 10)"
							:key="friend.userId"
							@click="shareToFriend(friend)"
						>
							<image
								v-if="friend.avatar"
								:src="friend.avatar"
								class="friend-avatar"
								mode="aspectFill"
							/>
							<view v-else class="friend-avatar-placeholder">
								<text>{{ (friend.nickName || '?').charAt(0).toUpperCase() }}</text>
							</view>
							<text class="friend-name">{{ friend.nickName || '好友' }}</text>
						</view>
					</view>
				</scroll-view>
			</view>

			<view class="channel-row">
				<view class="channel-item" @click="shareToWechat">
					<view class="channel-icon wechat-icon">
						<van-icon name="wechat" size="28" color="#fff" />
					</view>
					<text class="channel-label">微信好友</text>
				</view>

				<view class="channel-item" @click="shareCopyLink">
					<view class="channel-icon link-icon">
						<van-icon name="link-o" size="24" color="#666" />
					</view>
					<text class="channel-label">复制链接</text>
				</view>
			</view>

			<view class="share-cancel" @click="showShareSheet = false">
				<text>取消</text>
			</view>
		</view>
	</van-popup>

	<van-action-sheet
		v-model:show="showReport"
		:actions="reportActions"
		cancel-text="取消"
		title="举报动态"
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
</template>

<script lang="ts" setup>
import { likePost, unlikePost, collectPost, uncollectPost, sharePost } from '@/api/community'
import { showToast } from 'vant'
import { followUser, unfollowUser, friendList } from '@/api/user'
import { createReport } from '@/api/reports'
import env from '@/utils/env'
import { ref, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { useLongPressGuard } from '@/composables/useLongPressGuard'

// 手写 debounce 工具函数（uni-app 全端兼容）
function debounce<T extends (...args: any[]) => any>(fn: T, delay: number): (...args: Parameters<T>) => void {
	let timer: ReturnType<typeof setTimeout> | null = null
	return function (this: any, ...args: Parameters<T>) {
		if (timer) clearTimeout(timer)
		timer = setTimeout(() => {
			fn.apply(this, args)
			timer = null
		}, delay)
	}
}

const userStore = useUserStore()
const isSelf = computed(() => userStore.userId !== null && userStore.userId === props.item.userId)
const props = defineProps({
	item: {
		type: Object,
		required: true, // 必须传
	},
});

const baseUrl = env.BASE_URL
//图片样式
const style1 = ref({});
const style2 = ref({
	gridTemplateColumns: 'repeat(2, 1fr)'
});
const style3 = ref({
	gridTemplateColumns: 'repeat(3, 1fr)'
})
const emit = defineEmits(['success']);
//点赞/取消点赞动态
const handleLike = async () => {
	if (!props.item.isLiked) {
		await likePost(props.item.id)
		emit('success')
	} else {
		await unlikePost(props.item.id)
		emit('success')
	}
}
//收藏、取消收藏
const handleFavorite = async () => {
	if (!props.item.isFavorited) {
		await collectPost(props.item.id)
		emit('success')
	} else {
		await uncollectPost(props.item.id)
		emit('success')
	}
}

//关注用户
const follow = async (id: any) => {
	const res = await followUser(id)
	if (res.code === 200) {
		emit('success')
		showToast('关注成功')
	}
}
//取消关注用户
const unfollow = async (id: any) => {
	const res = await unfollowUser(id)
	if (res.code === 200) {
		emit('success')
		showToast('取消关注成功')
	}
}

// 防抖版本（500ms）
const debouncedLike = debounce(handleLike, 500)
const debouncedFavorite = debounce(handleFavorite, 500)
const debouncedFollow = debounce(follow, 500)
const debouncedUnfollow = debounce(unfollow, 500)

// 分享面板
const showShareSheet = ref(false);

interface Friend {
	userId: number;
	nickName: string;
	avatar: string;
}

const friends = ref<Friend[]>([]);

function openSharePanel() {
	showShareSheet.value = true;
	if (friends.value.length === 0) {
		fetchFriends();
	}
}

async function fetchFriends() {
	try {
		const res = await friendList();
		const list: any[] = res.data?.items || res.data?.list || res.data || [];
		friends.value = list
			.map((item: any) => ({
				userId: item.userId || item.id,
				nickName: item.nickName || item.nickname || item.name || "好友",
				avatar: item.avatar || item.avatarUrl || "",
			}))
			.filter((f: Friend) => f.userId && f.userId !== userStore.userId);
	} catch {
		// 好友列表加载失败不阻塞分享面板
	}
}

async function shareToFriend(friend: Friend) {
	if (!props.item.id) return;
	showShareSheet.value = false;
	try {
		const res: any = await sharePost(
			props.item.id,
			"user",
			friend.userId,
			props.item.content || "分享了一个动态"
		);
		if (res.code === 200) {
			uni.showToast({ title: `已分享给 ${friend.nickName}`, icon: "success" });
		} else {
			uni.showToast({ title: res.msg || "分享失败", icon: "none" });
		}
	} catch {
		uni.showToast({ title: "分享失败", icon: "none" });
	}
}

function shareToWechat() {
	showShareSheet.value = false;
	const shareText = props.item.content || "动态";
	const shareUrl = `${env.BASE_URL}/#/pages/tab-feed/detail-feed/detail-feed?id=${props.item.id}`;

	// #ifdef H5
	uni.setClipboardData({
		data: `${shareText}\n${shareUrl}`,
		success: () => {
			uni.showToast({ title: "已复制链接，请打开微信粘贴", icon: "none", duration: 2500 });
			setTimeout(() => {
				const link = document.createElement("a");
				link.href = "weixin://";
				link.click();
			}, 300);
		},
	});
	// #endif
}

function shareCopyLink() {
	showShareSheet.value = false;
	const shareUrl = `${env.BASE_URL}/#/pages/tab-feed/detail-feed/detail-feed?id=${props.item.id}`;
	uni.setClipboardData({
		data: shareUrl,
		success: () => {
			uni.showToast({ title: "链接已复制", icon: "success" });
		},
	});
}

//跳转用户主页
const goToUserProfile = () => {
	if (!props.item.userId) return
	if (isSelf.value) {
		uni.switchTab({ url: '/pages/profile/profile' })
		return
	}
	uni.navigateTo({
		url: '/pages/user-profile/user-profile?userId=' + props.item.userId
	})
}

//跳转详情页
const toDetailFeed = () => {
	if (longPressed) return
	uni.navigateTo({
		url: '/pages/tab-feed/detail-feed/detail-feed?id=' + props.item.id
	})
}

// 举报
const showReport = ref(false)
const showReasonInput = ref(false)
const reportReason = ref('')
const selectedType = ref('')
const selectedTypeValue = ref('')
let longPressed = false

const { hasMoved, onTouchStart, onTouchMove } = useLongPressGuard()

const reportActions = [
	{ name: '垃圾广告', value: 'spam' },
	{ name: '不实信息', value: 'fake' },
	{ name: '涉嫌侵权', value: 'copyright' },
	{ name: '色情低俗', value: 'porn' },
	{ name: '违法违规', value: 'violence' },
	{ name: '人身攻击', value: 'harassment' },
	{ name: '其他', value: 'other' }
]

const onLongPress = () => {
	if (hasMoved.value) return
	longPressed = true
	showReport.value = true
	setTimeout(() => { longPressed = false }, 300)
}

const onSelectType = ({ name, value }: { name: string; value: string }) => {
	showReport.value = false
	selectedType.value = name
	selectedTypeValue.value = value
	reportReason.value = ''
	showReasonInput.value = true
}

const onSubmitReport = async () => {
	try {
		const result: any = await createReport({
			targetType: 'post',
			targetId: props.item.id,
			reasonType: selectedTypeValue.value,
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
</script>

<style lang="scss" scoped>
.feed-card {
	background: #fff;
	border-radius: 12px;
	padding: 16px;

	.feed-header {
		display: flex;
		align-items: center;
		gap: 10px;
		margin-bottom: 10px;
		justify-content: space-between;

		.avatar {
			width: 40px;
			height: 40px;
			border-radius: 50%;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 18px;
			flex-shrink: 0;
		}

		.user-info {
			flex: 1;

			.name {
				font-size: 14px;
				font-weight: 600;
				color: #333;
			}

			.time {
				font-size: 11px;
				color: #bbb;
			}
		}

		.follow-btn {
			padding: 4px 12px;
			border: 1px solid #ff6b35;
			color: #ff6b35;
			border-radius: 14px;
			font-size: 11px;
			flex-shrink: 0;
		}
	}

	.feed-link {
		display: block;
		color: inherit;

		.feed-content {
			.text {
				font-size: 14px;
				color: #333;
				line-height: 1.6;
				margin-bottom: 8px;
			}

			.recipe-tag {
				display: inline-block;
				padding: 2px 8px;
				background: #fff7e6;
				color: #fa8c16;
				border-radius: 4px;
				font-size: 11px;
				margin-bottom: 8px;
			}

			.feed-images {
				display: grid;

				gap: 4px;
				border-radius: 8px;
				overflow: hidden;

				.img-item {
					background: #eee;
					display: flex;
					align-items: center;
					justify-content: center;
					font-size: 28px;
					border-radius: 4px;
				}
			}
		}
	}

	.feed-actions {
		display: flex;
		align-items: center;
		gap: 10px;
		font-size: 13px;
		color: #999;
		margin-top: 20rpx;

		.icon {
			font-size: 18px;
		}
	}

	.liked {
		color: #ff4d4f;
	}
}

/* ========== 分享面板 ========== */
.share-panel {
	padding: 0 16px 20px;
	background: #f5f5f5;
	border-radius: 16px 16px 0 0;
}

.share-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 18px 4px 12px;
}

.share-title {
	font-size: 17px;
	font-weight: 600;
	color: #333;
}

.friend-section {
	margin-bottom: 16px;
}

.friend-scroll {
	width: 100%;
	white-space: nowrap;
}

.friend-list {
	display: inline-flex;
	gap: 16px;
}

.friend-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 6px;
	min-width: 60px;
}

.friend-avatar {
	width: 52px;
	height: 52px;
	border-radius: 50%;
	background: #e8e8e8;
}

.friend-avatar-placeholder {
	width: 52px;
	height: 52px;
	border-radius: 50%;
	background: linear-gradient(135deg, #ff9a9e, #fecfef);
	display: flex;
	align-items: center;
	justify-content: center;
}

.friend-avatar-placeholder text {
	font-size: 18px;
	color: #fff;
	font-weight: 600;
}

.friend-name {
	font-size: 11px;
	color: #666;
	max-width: 60px;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
	text-align: center;
}

.channel-row {
	display: flex;
	justify-content: center;
	gap: 48px;
	padding: 8px 0 16px;
	background: #fff;
	border-radius: 12px;
	margin-bottom: 12px;
}

.channel-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 8px;
}

.channel-icon {
	width: 56px;
	height: 56px;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.wechat-icon {
	background: #07c160;
}

.link-icon {
	background: #f0f0f0;
	border: 1px solid #e0e0e0;
}

.channel-label {
	font-size: 12px;
	color: #666;
}

.share-cancel {
	background: #fff;
	border-radius: 12px;
	padding: 14px 0;
	text-align: center;
	font-size: 16px;
	color: #333;
}
</style>