<template>
	<view>
		<van-nav-bar placeholder left-arrow :fixed="true" title="动态详情" @click-left="onClickLeft"></van-nav-bar>
		<view class="feed-detail">
			<view class="feed-header">
				<view class="avatar">
					<van-image lazy-load round width="40" height="40" :src="baseUrl+feedDetail.userAvatar" />
				</view>
				<view class="user-info">
					<view class="name">
						{{feedDetail.userNickname}}
					</view>
					<view class="time">
						{{feedDetail.timeText}}
					</view>
				</view>
				<view class="follow-btn" v-if="!isSelf && !feedDetail.isFollowed" @click.stop="handleFollow">
					+ 关注
				</view>
				<view class="follow-btn" v-else-if="!isSelf && feedDetail.isFollowed" style="color:#999;border-color:#ddd;" @click.stop="handleUnfollow">
					已关注
				</view>
			</view>
			<view class="feed-text">
				{{feedDetail.content}}
			</view>
			<view class="recipe-tag" v-if="!!feedDetail.recipeTitle">
				<view class="icon">
					📖
				</view>
				<view class="text">
					{{feedDetail.recipeTitle}}
				</view>
				<view class="arrow">
					›
				</view>
			</view>
			<view class="feed-images"
				:style="feedDetail.mediaUrls.length>2?style3:feedDetail.mediaUrls.length==2?style2:style1">
				<view class="img-item" v-for="image in feedDetail.mediaUrls">
					<van-image lazy-load :src="image" />
				</view>
			</view>
			<view class="feed-stats">
				<view class="stat">
					<text class="num">
						{{feedDetail.likeCount}}
					</text>
					点赞
				</view>
				<view class="stat">
					<text class="num">
						{{feedDetail.commentCount}}
					</text>
					评论
				</view>
				<view class="stat">
					<text class="num">
						{{feedDetail.favoriteCount}}
					</text>
					收藏
				</view>
			</view>
		</view>
		<!-- 评论区 -->
		<view class="comment-section" v-if="totalComments>0">
			<view class="comment-header">
				评论
				<text class="count">({{totalComments}})</text>
			</view>
			<!-- 评论 -->
			<view class="comment-item" v-for="item in commentList" @longpress="handleLongpress(item)" @touchstart="onTouchStart" @touchmove="onTouchMove">
				<view class="comment-top">
					<view class="c-avatar" @click="goToUserProfile(item.userId)">
						<van-image lazy-load round width="32" height="32" :src="baseUrl+item.userAvatar" />
					</view>
					<view class="c-name" @click="goToUserProfile(item.userId)">
						{{item.userName}}
						<view class="author" v-if="item.isAuthor">
							作者
						</view>
					</view>

					<view class="c-like">
						<text style="color: #ff4d4f;" @click="handleLikeComment(item)">{{item.isLiked?"❤":"🤍"}}</text>
						{{item.likeCount}}
					</view>
					<view class="c-time">
						{{item.timeText}}
					</view>
				</view>
				<view v-if="item.status === 'rejected'" class="comment-text disabled">
					该评论违规已被屏蔽
				</view>
				<view v-else class="comment-text">
					{{item.content}}
				</view>
				<!-- 回复信息 -->
				<view class="reply-item" v-for="r_item in item.replies" @longpress.stop="handleLongpress(r_item)" @touchstart.stop="onTouchStart" @touchmove.stop="onTouchMove">
					<view class="reply-top">
						<view class="r-avatar" @click="goToUserProfile(r_item.userId)">
							<van-image lazy-load round width="24" height="24" :src="baseUrl+r_item.userAvatar" />
						</view>
						<view class="r-name" @click="goToUserProfile(r_item.userId)">
							{{r_item.userName}}
							<view class="author" v-if="r_item.isAuthor">
								作者
							</view>
						</view>
						<view class="c-like">
							<text style="color: #ff4d4f;" @click="handleLikeComment(r_item)">{{r_item.isLiked?"❤":"🤍"}}</text>
							{{r_item.likeCount}}
						</view>
						<view class="c-time">
							{{r_item.timeText}}
						</view>
					</view>
					<view v-if="r_item.status === 'rejected'" class="r-text disabled">
						该评论违规已被屏蔽
					</view>
					<view v-else class="r-text">
						{{r_item.content}}
					</view>
				</view>
			</view>
			<view class="load-more" v-if="hasMoreComments" @click="loadMoreComments">加载更多</view>
		</view>
		<van-empty v-else description="还没有评论哦" />
		<!-- 占位元素 -->
		<view class="placeholder"></view>
		<!-- 底部功能区 -->
		<view class="bottom-bar">
			<input @focus="showAddBtn=true" @blur="handleBlur" v-model="commentInput" type="text"
				class="input comment-input" :placeholder="commentUserName" />
			<button v-if="showAddBtn" class="publish-btn" @click="createComment">
				发送
			</button>
			<view v-else class="flex" style="gap: 12px;">
				<view :class="['action-btn',{'liked':feedDetail.isLiked} ]">
					<text class="icon" @click="handleLike">{{feedDetail.isLiked?"❤":"🤍"}}️</text>
					<text>{{feedDetail.likeCount}}</text>
				</view>
				<view class="action-btn">
					<text class="icon" @click="handleFavorite">{{feedDetail.isFavorited?"⭐":"★"}}️</text>
					<text>收藏</text>
				</view>
				<view class="action-btn" @click="openSharePanel">
					<text class="icon">🔗</text>
					<text>分享</text>
				</view>
			</view>
		</view>
		<!-- 长按显示选项 -->
		<van-action-sheet v-model:show="showSheet" :actions="sheetActions" cancel-text="取消" close-on-click-action
			@cancel="showSheet=false" @select="handleSelect" />
		<!-- 举报原因选择 -->
		<van-action-sheet v-model:show="showReportSheet" title="选择举报原因" :actions="reportActions" cancel-text="取消"
			close-on-click-action @cancel="showReportSheet=false" @select="handleReportSelect" />
	</view>

	<view v-if="backTopVisible" class="back-top" @click="scrollToTop">↑</view>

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
</template>

<script setup lang="ts">
	import env from '@/utils/env'
	import { reactive, ref, computed } from 'vue';
	import {
		dynamicsDetail,
		likePost,
		unlikePost,
		collectPost,
		uncollectPost,
		sharePost
	} from '@/api/community'
	import {
		dynamicComments,
		createDynamicComment,
		likeComment,
		cancelLikeComment,
		deleteComment,
		reportComment
	} from '@/api/comments'
	import { onLoad, onShow, onPageScroll } from '@dcloudio/uni-app';
	import { showConfirmDialog, showLoadingToast, showToast } from 'vant'
	import { useUserStore } from '@/stores/user'
	import { followUser, unfollowUser, friendList } from '@/api/user'
import { useLongPressGuard } from '@/composables/useLongPressGuard'

	const userStore = useUserStore()

	onLoad((options : any) => {
		feedId.value = options.id
	})
	onShow(() => {
		getFeedDetail()
		getCommentList()
	})

	const baseUrl = env.BASE_URL

	const isSelf = computed(() => userStore.userId !== null && userStore.userId === feedDetail.value.userId)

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

	// 关注
	const handleFollow = async () => {
		if (!feedDetail.value.userId) return
		await followUser(feedDetail.value.userId)
		showToast('关注成功')
		getFeedDetail()
	}
	const handleUnfollow = async () => {
		if (!feedDetail.value.userId) return
		await unfollowUser(feedDetail.value.userId)
		showToast('取消关注成功')
		getFeedDetail()
	}

	//返回
	const onClickLeft = () => history.back();

	const feedId = ref(null)
	const feedDetail = ref({
		"commentCount": 4,
		"content": "codex test lowfat post",
		"favoriteCount": 1,
		"id": 57,
		"isFavorited": true,
		"isFollowed": false,
		"isLiked": true,
		"likeCount": 1,
		"mediaIdsJson": null,
		"mediaUrls": [],
		"recipeCover": "/api/v1/uploads/168/raw",
		"recipeTitle": "回锅肉",
		"timeText": "8天前",
		"userAvatar": null,
		"userId": 1,
		"userNickname": "测试用户"
	})
	//查询动态详情
	const getFeedDetail = () => {
		dynamicsDetail(feedId.value).then(res => {
			feedDetail.value = res.data
			console.log(feedDetail.value);
		})
	}

	//图片样式
	const style1 = ref({});
	const style2 = ref({
		gridTemplateColumns: 'repeat(2, 1fr)'
	});
	const style3 = ref({
		gridTemplateColumns: 'repeat(3, 1fr)'
	})

	//点赞/取消点赞动态
	const handleLike = async () => {
		if (!feedDetail.value.isLiked) {
			await likePost(feedId.value)
		} else {
			await unlikePost(feedId.value)
		}
		getFeedDetail()
	}
	//收藏、取消收藏
	const handleFavorite = async () => {
		if (!feedDetail.value.isFavorited) {
			await collectPost(feedId.value)
		} else {
			await uncollectPost(feedId.value)
		}
		getFeedDetail()
	}
	//分页参数
	const pagenation = reactive({
		pageNum: 1,
		pageSize: 10,
		total: 0
	})
	//评论数
	const totalComments = ref()
	//评论列表
	const commentList = ref()
	//查询评论列表
	const getCommentList = () => {
		dynamicComments(feedId.value, {
			pageNum: pagenation.pageNum,
			pageSize: pagenation.pageSize
		}).then(res => {
			const page = res.data.page
			if (pagenation.pageNum === 1) {
				commentList.value = page.records
			} else {
				commentList.value = [...commentList.value, ...page.records]
			}
			pagenation.total = page.total
			totalComments.value = res.data.totalComments
		})
	}

	const hasMoreComments = computed(() => {
		return (commentList.value || []).length < pagenation.total
	})

	const loadMoreComments = () => {
		if (!hasMoreComments.value) return
		pagenation.pageNum++
		getCommentList()
	}

	//点赞、取消点赞评论
	const handleLikeComment = async (item : any) => {
		if (!item.isLiked) {
			await likeComment(item.id)
		} else {
			await cancelLikeComment(item.id)
		}
		pagenation.pageNum = 1
		getCommentList()
	}

	//显示发布评论按钮
	const showAddBtn = ref(false)
	//评论内容
	const commentInput = ref<string>()
	//发布评论
	const createComment = () => {
		if (!commentInput.value) {
			showToast('有内容才能发送哦')
			return
		}
		if (!commentId.value) {
			createDynamicComment(feedId.value, {
				content: commentInput.value
			}).then(res => {
				pagenation.pageNum = 1
				getCommentList()
				commentInput.value = ''
				showAddBtn.value = false
				showToast('评论已发布')
			})
		} else {
			createDynamicComment(feedId.value, {
				content: commentInput.value,
				parentId: commentId.value
			}).then(res => {
				pagenation.pageNum = 1
				getCommentList()
				commentInput.value = ''
				showAddBtn.value = false
				showToast('你的回复已发布')
				commentId.value=null
				commentUserName.value='说点什么吧...'
			})
		}


	}

	//输入框失焦事件
	const handleBlur = () => {
		console.log(!!commentInput.value);
		if (!commentInput.value) {
			showAddBtn.value = false
			commentId.value = null
			commentUserName.value='说点什么吧...'
		} else {
			showAddBtn.value = true
		}
	}

	const showSheet = ref(false)
	const sheetActions = [
		{ name: '回复' },
		{ name: '删除' },
		{ name: '举报', color: '#ee0a24' },
	];
	const showReportSheet = ref(false)
	const reportActions = [
		{ name: '垃圾广告' },
		{ name: '不实信息' },
		{ name: '涉嫌侵权' },
		{ name: '色情低俗' },
		{ name: '违法违规' },
		{ name: '人身攻击' },
		{ name: '其他' },
	];
	//回复评论id
	const commentId = ref()
	//回复的用户
	const commentUserName=ref()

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

// ========== 分享面板 ==========
const showShareSheet = ref(false);

const { hasMoved, onTouchStart, onTouchMove } = useLongPressGuard()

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
	if (!feedId.value) return;
	showShareSheet.value = false;
	try {
		const res: any = await sharePost(
			feedId.value,
			"user",
			friend.userId,
			feedDetail.value.content || "分享了一个动态"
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
	const shareText = feedDetail.value.content || "动态";
	const shareUrl = `${env.BASE_URL}/#/pages/tab-feed/detail-feed/detail-feed?id=${feedId.value}`;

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
	const shareUrl = `${env.BASE_URL}/#/pages/tab-feed/detail-feed/detail-feed?id=${feedId.value}`;
	uni.setClipboardData({
		data: shareUrl,
		success: () => {
			uni.showToast({ title: "链接已复制", icon: "success" });
		},
	});
}

	//长按评论
	const handleLongpress = (item : any) => {
		if (hasMoved.value) return
		commentId.value = item.id
		commentUserName.value='回复：'+item.userName
		showSheet.value = true
	}
	//选择操作选项
	const handleSelect = (action : any, index : number) => {
		console.log(action);
		switch (action.name) {
			case '回复':
				uni.createSelectorQuery()
					.select('.comment-input')
					.fields({ node: true, size: true }, (res : any) => {
						const dom = res?.node
						if (dom) dom.focus()
					})
					.exec()
				break
			case '删除':
				showConfirmDialog({
					message:
						'确认删除此评论',
				})
					.then(() => {
						deleteComment(commentId.value).then(res => {
							pagenation.pageNum = 1
							getCommentList()
						})

					})
					.catch(() => { });

				break
			case '举报':
				showReportSheet.value = true
				break
		}
	}

	//选择举报原因
	const handleReportSelect = (action: any) => {
		reportComment({
			targetType: 'comment',
			targetId: commentId.value,
			reasonType: action.name,
		}).then(() => {
			showToast('举报成功')
		})
	}
</script>

<style lang="scss" scoped>
	.feed-detail {
		background: #fff;
		padding: 16px;
		box-sizing: border-box;

		.feed-header {
			display: flex;
			align-items: center;
			gap: 10px;
			margin-bottom: 14px;

			.avatar {
				width: 44px;
				height: 44px;
				border-radius: 50%;
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 20px;
			}

			.user-info {
				flex: 1;

				.name {
					font-size: 15px;
					font-weight: 600;
					color: #333;
				}

				.time {
					font-size: 12px;
					color: #bbb;
				}
			}

			.follow-btn {
				padding: 5px 14px;
				box-sizing: border-box;
				border: 1px solid #ff6b35;
				color: #ff6b35;
				border-radius: 14px;
				font-size: 12px;
			}
		}

		.feed-text {
			font-size: 15px;
			color: #333;
			line-height: 1.7;
			margin-bottom: 12px;

		}

		.recipe-tag {
			display: inline-flex;
			align-items: center;
			gap: 4px;
			padding: 6px 12px;
			box-sizing: border-box;
			background: #fff7e6;
			border-radius: 8px;
			margin-bottom: 12px;

			.icon {
				font-size: 14px;
			}

			.text {
				font-size: 13px;
				color: #fa8c16;
				font-weight: 500;
			}

			.arrow {
				font-size: 12px;
				color: #fa8c16;
			}
		}

		.feed-images {
			display: grid;
			gap: 4px;
			border-radius: 10px;
			overflow: hidden;
			margin-bottom: 14px;

			.img-item {
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 32px;
				border-radius: 6px;
				overflow: hidden;
			}
		}

		.feed-stats {
			display: flex;
			gap: 20px;
			padding: 12px 0;
			box-sizing: border-box;
			border-top: 1px solid #f5f5f5;
			border-bottom: 1px solid #f5f5f5;

			.stat {
				font-size: 13px;
				color: #999;

				.num {
					color: #333;
					font-weight: 600;
				}
			}
		}
	}

	.comment-section {
		background: #fff;
		margin-top: 10px;

		.comment-header {
			padding: 14px 16px;
			box-sizing: border-box;
			font-size: 15px;
			font-weight: 600;
			color: #333;
			border-bottom: 1px solid #f5f5f5;

			.count {
				color: #999;
				font-weight: 400;
				font-size: 13px;
			}
		}

		.comment-item {
			padding: 14px 16px;
			box-sizing: border-box;
			border-bottom: 1px solid #f8f8f8;

			.comment-top {
				display: flex;
				align-items: center;
				gap: 8px;
				margin-bottom: 8px;

				.c-avatar {
					width: 32px;
					height: 32px;
					border-radius: 50%;
					display: flex;
					align-items: center;
					justify-content: center;
					font-size: 14px;
				}

				.c-name {
					display: flex;
					font-size: 13px;
					font-weight: 600;
					color: #333;
					flex: 1;

					.author {
						height: 18px;
						line-height: 18px;
						padding: 0 5px;
						border-radius: 9px;
						background-color: #ffecf2;
						color: #ff4d4f;
						margin-left: 5px;
						font-size: 12px;
						font-weight: 500;
					}

				}

				.c-like {
					font-size: 12px;
					color: #999;
					display: flex;
					align-items: center;
					gap: 2px;
				}

				.c-time {
					font-size: 11px;
					color: #bbb;
				}
			}

			.comment-text {
				font-size: 14px;
				color: #333;
				line-height: 1.6;
				padding-left: 40px;
				box-sizing: border-box;
			}

			.reply-item {
				padding: 10px 0 0 40px;
				box-sizing: border-box;

				.reply-top {
					display: flex;
					align-items: center;
					gap: 6px;
					margin-bottom: 4px;

					.r-avatar {
						flex-shrink: 0;
						width: 24px;
						height: 24px;
						border-radius: 50%;
						display: flex;
						align-items: center;
						justify-content: center;
						font-size: 10px;
					}

					.r-name {
						display: flex;
						align-items: center;
						gap: 4px;
						flex: 1;
						font-size: 12px;
						font-weight: 600;
						color: #333;

						.author {
							height: 18px;
							line-height: 18px;
							padding: 0 5px;
							border-radius: 9px;
							background-color: #ffecf2;
							color: #ff4d4f;
							font-size: 12px;
							font-weight: 500;
						}
					}

					.c-like {
						font-size: 12px;
						color: #999;
						display: flex;
						align-items: center;
						gap: 2px;
					}

					.c-time {
						font-size: 11px;
						color: #bbb;
					}
				}

				.r-text {
					font-size: 13px;
					color: #666;
					line-height: 1.5;

					.reply-to {
						color: #ff6b35;
					}
				}

				.r-time {
					font-size: 11px;
					color: #bbb;
					margin-top: 2px;
				}
			}
		}
	}

	.placeholder {
		height: 60px;
	}

	.bottom-bar {
		height: 60px;
		position: fixed;
		bottom: 0;
		left: 50%;
		transform: translateX(-50%);
		width: 100%;
		max-width: 430px;
		background: #fff;
		border-top: 1px solid #eee;
		display: flex;
		align-items: center;
		padding: 8px 16px;
		box-sizing: border-box;
		gap: 12px;
		z-index: 200;

		.input {
			flex: 1;
			padding: 8px 14px;
			background: #f5f5f5;
			border-radius: 20px;
			border: none;
			font-size: 14px;
			outline: none;
			color: #333;
		}

		.publish-btn {
			padding: 0 20px;
			background: linear-gradient(135deg, #ff6b35, #ff8f5e);
			color: #fff;
			border: none;
			border-radius: 18px;
			font-size: 14px;
			font-weight: 600;
		}

		.action-btn.liked {
			color: #ff4d4f;
		}

		.action-btn {
			display: flex;
			flex-direction: column;
			align-items: center;
			gap: 2px;
			font-size: 10px;
			color: #999;

			.icon {
				font-size: 22px;
			}
		}
	}

	.load-more {
		text-align: center;
		padding: 12px 0;
		color: #ff6b35;
		font-size: 13px;
		margin-top: 8px;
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