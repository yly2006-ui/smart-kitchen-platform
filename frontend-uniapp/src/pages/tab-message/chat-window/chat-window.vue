<template>
	<view class="chat-page">
		<van-nav-bar placeholder left-arrow :fixed="true" :title="chatTitle" @click-left="onClickLeft">
			<template #right>
				<text v-if="type === 'group'" class="more-btn" @click="showGroupPanel = true">⋯</text>
			</template>
		</van-nav-bar>

		<!-- 群公告 NoticeBar -->
		<van-notice-bar v-if="type === 'group' && latestNotice && !noticeBarClosed" :text="latestNotice"
			left-icon="volume-o" scrollable closeable background="#fff8f0" color="#ff6b35" mode="closeable"
			style="width: calc(100% - 32px);margin: 0 auto;flex-shrink: 0;" />

		<!-- 消息列表 -->
		<scroll-view class="chat-area" scroll-y :scroll-top="scrollTop" :scroll-with-animation="scrollAnimated" @scrolltoupper="throttledOnScrollToUpper" @scroll="throttledOnScroll" @click="closeEmojiPanel">
			<view class="chat-window">
				<view v-if="loadingMore" class="loading-more">加载中...</view>
				<van-empty v-if="messages.length === 0 && !loading" description="暂无消息，发送第一条消息吧" />
				<template v-for="msg in displayMessages" :key="msg._key">
					<view v-if="msg._type === 'timestamp'" class="time-separator">
						<text>{{ msg._text }}</text>
					</view>
					<view v-else class="chat-row" :class="{ self: msg.isSelf }">
						<view class="avatar" @click="goToProfile(msg)">
							<van-image v-if="msg.senderAvatarUrl" lazy-load round width="36" height="36"
								:src="msg.senderAvatarUrl" />
							<view v-else class="avatar-placeholder"
								:style="{ background: msg.isSelf ? 'linear-gradient(135deg,#a1c4fd,#c2e9fb)' : 'linear-gradient(135deg,#ff9a9e,#fecfef)' }">
								{{ msg.isSelf ? '😊' : '👨‍🍳' }}
							</view>
						</view>
						<view v-if="msg.messageType === 'share'" class="bubble-group">
							<!-- 分享菜谱卡片 -->
							<view class="chat-bubble share-card" v-if="msg.recipeId" @click="goToSharedPost(msg.recipeId, 'recipe')">
								<view class="share-card-label">🍳 分享了菜谱</view>
								<view class="share-card-post-content" v-if="recipeDetails[msg.recipeId]">
									<view class="share-card-author" v-if="recipeDetails[msg.recipeId].authorName">
										<van-image
											v-if="recipeDetails[msg.recipeId].authorAvatarUrl"
											round width="20" height="20"
											:src="recipeDetails[msg.recipeId].authorAvatarUrl"
											class="share-card-author-avatar"
										/>
										<text class="share-card-author-name">{{ recipeDetails[msg.recipeId].authorName }}</text>
									</view>
									<view class="recipe-card-row" v-if="recipeDetails[msg.recipeId].coverUrl">
										<image :src="recipeDetails[msg.recipeId].coverUrl" class="recipe-card-cover" mode="aspectFill" />
										<view class="recipe-card-info">
											<text class="share-card-post-text">{{ recipeDetails[msg.recipeId].title }}</text>
											<text v-if="recipeDetails[msg.recipeId].categoryName" class="share-card-recipe-tag">
												{{ recipeDetails[msg.recipeId].categoryIcon || '' }} {{ recipeDetails[msg.recipeId].categoryName }}
											</text>
										</view>
									</view>
									<text v-else class="share-card-post-text">{{ recipeDetails[msg.recipeId].title }}</text>
									<view class="share-card-footer">
										<text v-if="recipeDetails[msg.recipeId].difficulty" class="recipe-difficulty">{{ recipeDetails[msg.recipeId].difficulty }}</text>
										<view class="share-card-stats">
											<text v-if="recipeDetails[msg.recipeId].likeCount != null" class="stat">❤ {{ recipeDetails[msg.recipeId].likeCount }}</text>
											<text v-if="recipeDetails[msg.recipeId].commentCount != null" class="stat">💬 {{ recipeDetails[msg.recipeId].commentCount }}</text>
										</view>
									</view>
								</view>
								<view class="share-card-loading" v-else>
									<van-loading size="16" color="#ff6b35" />
								</view>
								<view class="share-card-action" v-if="msg.recipeId">查看菜谱详情 ›</view>
							</view>
							<!-- 分享动态卡片 -->
							<view class="chat-bubble share-card" v-else-if="msg.postId" @click="goToSharedPost(msg.postId, 'post')">
								<view class="share-card-label">📢 分享了动态</view>
								<view class="share-card-post-content" v-if="feedDetails[msg.postId]">
									<!-- 发布者 -->
									<view class="share-card-author" v-if="feedDetails[msg.postId].userNickname">
										<van-image
											v-if="feedDetails[msg.postId].userAvatar"
											round width="20" height="20"
											:src="feedDetails[msg.postId].userAvatar"
											class="share-card-author-avatar"
										/>
										<text class="share-card-author-name">{{ feedDetails[msg.postId].userNickname }}</text>
									</view>
									<!-- 正文 -->
									<text class="share-card-post-text">{{ feedDetails[msg.postId].content }}</text>
									<!-- 配图 -->
									<view class="share-card-post-images" v-if="feedDetails[msg.postId].mediaUrls && feedDetails[msg.postId].mediaUrls.length > 0">
										<image
											v-for="(url, idx) in feedDetails[msg.postId].mediaUrls.slice(0, 3)"
											:key="idx"
											:src="url"
											class="share-card-thumb"
											mode="aspectFill"
										/>
									</view>
									<!-- 菜谱标签 + 互动数据 -->
									<view class="share-card-footer">
										<text v-if="feedDetails[msg.postId].recipeTitle" class="share-card-recipe-tag">🍳 {{ feedDetails[msg.postId].recipeTitle }}</text>
										<view class="share-card-stats">
											<text v-if="feedDetails[msg.postId].likeCount != null" class="stat">❤ {{ feedDetails[msg.postId].likeCount }}</text>
											<text v-if="feedDetails[msg.postId].commentCount != null" class="stat">💬 {{ feedDetails[msg.postId].commentCount }}</text>
										</view>
									</view>
								</view>
								<view class="share-card-loading" v-else>
									<van-loading size="16" color="#ff6b35" />
								</view>
								<view class="share-card-action" v-if="msg.postId">查看动态详情 ›</view>
							</view>
						</view>
						<view v-else class="chat-bubble">{{ msg.text }}</view>
						<!-- 发送状态指示（row-reverse 下置于气泡左侧） -->
						<view v-if="msg.isSelf && msg.status === 'sending'" class="msg-status sending">
							<van-loading size="14" color="#ff6b35" />
						</view>
						<view v-else-if="msg.isSelf && msg.status === 'failed'" class="msg-status failed" @click="resendMessage(msg)">
							<view class="fail-icon">!</view>
						</view>
					</view>
				</template>
			</view>
		</scroll-view>

		<!-- 底部输入区域（输入栏 + 表情面板整体运动） -->
		<view class="bottom-area">
			<view class="emoji-panel" v-show="showEmojiPanel">
				<view class="emoji-grid">
					<view
						v-for="(emoji, idx) in emojiList"
						:key="idx"
						class="emoji-item"
						@click="insertEmoji(emoji)"
					>
						<text>{{ emoji }}</text>
					</view>
				</view>
			</view>
			<view class="input-bar">
				<view class="emoji-btn" @click="showEmojiPanel = !showEmojiPanel">
					<text>{{ showEmojiPanel ? '😊' : '😀' }}</text>
				</view>
				<input type="text" v-model="inputText" placeholder="输入消息..." @confirm="sendMessage" confirm-type="send" />
				<view class="send-btn" @click="sendMessage">发送</view>
			</view>
		</view>

		<!-- 群信息面板 -->
		<van-popup v-model:show="showGroupPanel" position="bottom" round :close-on-click-overlay="true">
			<view class="group-panel" v-if="groupDetailData">
				<!-- 群组头像与名称 -->
				<view class="panel-header">
					<view class="panel-avatar"
						:style="{ backgroundColor: (groupDetailData.color || groupColor || '#ff6b35') }">
						{{ groupDetailData.icon || groupIcon || '👥' }}
					</view>
					<view class="panel-name">{{ groupDetailData.name || chatTitle }}</view>
					<view class="panel-meta">
						<text>群号：{{ groupDetailData.groupNo || groupId }}</text>
						<text class="meta-sep">|</text>
						<text>群主：{{ groupDetailData.ownerNickname || '未知' }}</text>
					</view>
					<view class="panel-stats">
						<text>成员 {{ groupDetailData.memberCount || 0 }}</text>
						<text class="meta-sep">|</text>
						<text>消息 {{ groupDetailData.messageCount || 0 }}</text>
					</view>
				</view>

				<!-- 群公告 -->
				<view class="panel-section"
					v-if="groupDetailData.notice || (groupDetailData.notices && groupDetailData.notices.length > 0)">
					<view class="section-title">
						<van-icon name="volume-o" size="16" />
						<text>群公告</text>
					</view>
					<view class="notice-body" @click="handleGroupNotice">
						<view class="notice-text" :class="{ expanded: noticeExpanded }">
							{{ groupDetailData.notice || (groupDetailData.notices && groupDetailData.notices[0]?.content) || '暂无公告' }}
						</view>
						<text class="notice-expand-btn"
							v-if="(groupDetailData.notice || (groupDetailData.notices && groupDetailData.notices[0]?.content) || '').length > 80"
							@click.stop="noticeExpanded = !noticeExpanded">
							{{ noticeExpanded ? '收起' : '展开' }}
						</text>
						<text class="notice-more"
							v-if="groupDetailData.notices && groupDetailData.notices.length > 1">查看全部
							{{ groupDetailData.notices.length }} 条</text>
					</view>
				</view>

				<!-- 群成员 -->
				<view class="panel-section" v-if="groupDetailData.members && groupDetailData.members.length > 0">
					<view class="section-title">
						<van-icon name="friends-o" size="16" />
						<text>群成员（{{ groupDetailData.memberCount || groupDetailData.members.length }}）</text>
					</view>
					<view class="member-list">
						<view class="member-item" v-for="member in displayedMembers" :key="member.userId">
							<van-image v-if="member.avatarUrl" round width="36" height="36" :src="member.avatarUrl" />
							<view v-else class="member-avatar-placeholder">
								{{ member.nickname?.charAt(0) || '?' }}
							</view>
							<text class="member-nickname">{{ member.nickname }}</text>
							<text v-if="member.role === 'owner'" class="role-tag role-tag-owner">群主</text>
							<text v-else-if="member.role === 'admin'" class="role-tag role-tag-admin">管理员</text>
						</view>
						<view class="member-item member-more" v-if="groupDetailData.members.length > 6"
							@click="handleViewAllMembers">
							<view class="member-more-icon">></view>
							<text>查看全部 {{ groupDetailData.members.length }} 名成员</text>
						</view>
					</view>
				</view>

				<!-- 操作列表 -->
				<view class="panel-actions">
					<van-cell title="创建时间"
						:value="groupDetailData.createdAt ? formatDate(groupDetailData.createdAt) : ''" />
					<van-cell title="群公告" icon="volume-o" is-link @click="handleGroupNotice" />
					<van-cell title="邀请成员" icon="friends-o" is-link @click="handleInviteMember" />
					<van-cell v-if="isGroupOwner" title="设置管理员" icon="manager-o" is-link @click="handleSetAdmin" />
					<van-cell v-if="isGroupOwner" title="解散群聊" icon="close" title-style="color:#ff4d4f"
						@click="handleDissolveGroup" />
					<van-cell v-if="!isGroupOwner" title="退出群聊" icon="close" title-style="color:#ff4d4f"
						@click="handleLeaveGroup" />
				</view>

				<!-- 安全区域 -->
				<view class="safe-bottom" />
			</view>
		</van-popup>
	</view>
</template>

<script setup lang="ts">
	import { ref, computed, watch, onUnmounted, nextTick } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	import { privateDetail, groupDetail, groupInfo, setGroupAdmin, getGroupNotices, leaveGroup } from '@/api/messages'
	import { userInfo } from '@/api/user'
	import { dynamicsDetail } from '@/api/community'
	import { getRecipeDetail } from '@/api/recipe'
	import { useWebSocketStore } from '@/stores/websocket'
	import { useMessageStore } from '@/stores/message'
	import { showConfirmDialog, showToast } from 'vant'

	// ========== 页面参数 ==========
	const conversationId = ref('')
	const groupId = ref('')
	const groupIcon = ref('')
	const groupColor = ref('')
	const type = ref('')
	const chatTitle = ref('聊天')

	onLoad((options : any) => {
		conversationId.value = options.conversationId
		groupId.value = options.groupId || ''
		groupIcon.value = options.groupIcon ? decodeURIComponent(options.groupIcon) : ''
		groupColor.value = options.groupColor ? decodeURIComponent(options.groupColor) : ''
		type.value = options.type
		if (options.title) {
			chatTitle.value = decodeURIComponent(options.title)
		}
	})

	// ========== 当前用户 ==========
	const currentUserId = ref<number | null>(null)
	const currentUserAvatarUrl = ref<string>('')

	const fetchCurrentUser = async () => {
		try {
			const res = await userInfo()
			currentUserId.value = res.data.userId ?? res.data.id
			currentUserAvatarUrl.value = res.data.avatarUrl ?? res.data.avatar ?? ''
		} catch { /* 获取失败不影响聊天 */ }
	}

	// ========== 消息列表 ==========
	interface ChatMessage {
		id ?: number
		_localId ?: string
		conversationId ?: number
		groupId ?: number
		senderId ?: number
		senderNickname ?: string
		senderAvatarUrl ?: string
		messageType ?: string
		text : string
		postId ?: number
		recipeId ?: number
		mediaUrl ?: string
		createdAt ?: string
		isSelf : boolean
		status ?: 'sending' | 'sent' | 'failed'
		_sendType ?: string // 'private' | 'group'，用于重发
	}

	const messages = ref<ChatMessage[]>([])
	const feedDetails = ref<Record<number, any>>({}) // 动态详情缓存，key 为 postId
	const recipeDetails = ref<Record<number, any>>({}) // 菜谱详情缓存，key 为 recipeId
	const loading = ref(true)
	const scrollTop = ref(0)
	const historyPage = ref(1)
	const hasMore = ref(true)
	const loadingMore = ref(false)

	// 跟踪当前滚动位置，用于加载更多后恢复位置
	const currentScrollTop = ref(0)
	const scrollAnimated = ref(true)
	const onScroll = (e: any) => {
		currentScrollTop.value = e.detail.scrollTop
	}

	// 生成临时本地 ID
	let localIdCounter = 0
	const genLocalId = () => `local_${Date.now()}_${++localIdCounter}`

	// 时间格式化（聊天消息用）
	const formatTime = (dateStr?: string) => {
		if (!dateStr) return ''
		const d = new Date(dateStr)
		const h = String(d.getHours()).padStart(2, '0')
		const m = String(d.getMinutes()).padStart(2, '0')
		return `${h}:${m}`
	}

	// 在消息间插入时间分隔符，并给每条消息加唯一 _key
	const displayMessages = computed(() => {
		const result: any[] = []
		const TIME_GAP = 5 * 60 * 1000 // 5 分钟
		let lastTime = 0

		messages.value.forEach((msg, i) => {
			const t = msg.createdAt ? new Date(msg.createdAt).getTime() : Date.now()
			if (i === 0 || t - lastTime > TIME_GAP) {
				result.push({
					_type: 'timestamp',
					_key: `ts-${i}`,
					_text: formatTime(msg.createdAt)
				})
			}
			lastTime = t
			result.push({
				...msg,
				_key: msg.id ? `msg-${msg.id}` : (msg._localId || `msg-${i}`)
			})
		})
		return result
	})

	// 滚动到底部 —— 用 createSelectorQuery 获取实际内容高度
	const scrollToBottom = () => {
		nextTick(() => {
			uni.createSelectorQuery()
				.select('.chat-window')
				.boundingClientRect((rect : any) => {
					if (rect) {
						scrollTop.value = rect.height
					}
				})
				.exec()
		})
	}

	// 兼容类型，统一转为 Number 比较
	// senderId 为空时返回 false，由调用方自行回退
	const isSelfMsg = (senderId : any) : boolean => {
		if (senderId == null || currentUserId.value == null) return false
		return Number(senderId) === Number(currentUserId.value)
	}

	// 判断消息是否自己发送：优先 senderId 比较，缺失时回退到服务端 isSelf
	const resolveIsSelf = (msg : any) =>
		msg.senderId != null ? isSelfMsg(msg.senderId) : !!msg.isSelf

	// 统一的消息映射
	const mapMessage = (m : any) : ChatMessage => ({
		id: m.id,
		conversationId: m.conversationId,
		groupId: m.groupId,
		senderId: m.senderId,
		senderNickname: m.senderNickname,
		senderAvatarUrl: m.senderAvatarUrl,
		messageType: m.messageType,
		text: m.text,
		postId: m.postId,
		recipeId: m.recipeId,
		mediaUrl: m.mediaUrl,
		createdAt: m.createdAt,
		isSelf: resolveIsSelf(m)
	})

	const loadHistoryMessages = async () => {
		loading.value = true
		historyPage.value = 1
		hasMore.value = true
		try {
			if (type.value === 'private') {
				const res = await privateDetail(conversationId.value, { page: 1, pageSize: 20 })
				const data = res.data
				const list : any[] = data.items ?? data.messages ?? data.list ?? []
				if (!chatTitle.value || chatTitle.value === '聊天') {
					chatTitle.value = data.targetNickname ?? data.senderNickname ?? chatTitle.value
				}
				messages.value = list.reverse().map(mapMessage)
				hasMore.value = (data.total != null && data.total > 20) || list.length >= 20
			} else if (type.value === 'group') {
				const res = await groupDetail(groupId.value, { page: 1, pageSize: 20 })
				const data = res.data
				chatTitle.value = data.groupName ?? ''
				const list : any[] = data.messages?.items ?? data.messages ?? data.items ?? []
				messages.value = list.reverse().map(mapMessage)
				hasMore.value = (data.messages?.total != null && data.messages.total > 20) || list.length >= 20
			}
		} catch (e) {
			console.error('加载历史消息失败', e)
		} finally {
			loading.value = false
			scrollToBottom()
			sendReadReceipt()
			fetchFeedDetails()
		}
	}

	// 向上滑加载更早的消息
	const loadMoreHistory = async () => {
		if (loadingMore.value || !hasMore.value) return
		loadingMore.value = true
		const nextPage = historyPage.value + 1

		// 记录加载前的滚动位置和内容高度
		const oldScrollTopVal = currentScrollTop.value
		let oldHeight = 0
		await new Promise<void>((resolve) => {
			uni.createSelectorQuery()
				.select('.chat-window')
				.boundingClientRect((rect: any) => {
					if (rect) oldHeight = rect.height
					resolve()
				})
				.exec()
		})

		try {
			let list : any[] = []
			let totalCount = 0
			if (type.value === 'private') {
				const res = await privateDetail(conversationId.value, { page: nextPage, pageSize: 20 })
				const data = res.data
				list = data.items ?? data.messages ?? data.list ?? []
				totalCount = data.total ?? 0
			} else if (type.value === 'group') {
				const res = await groupDetail(groupId.value, { page: nextPage, pageSize: 20 })
				const data = res.data
				list = data.messages?.items ?? data.messages ?? data.items ?? []
				totalCount = data.messages?.total ?? 0
			}
			if (list.length === 0) {
				hasMore.value = false
				return
			}
			const olderMessages = list.reverse().map(mapMessage)
			messages.value = [...olderMessages, ...messages.value]
			historyPage.value = nextPage
			hasMore.value = totalCount > nextPage * 20 || list.length >= 20

			// 恢复滚动位置：旧位置 + 新增内容高度，关闭动画避免视觉跳动
			await nextTick()
			scrollAnimated.value = false
			uni.createSelectorQuery()
				.select('.chat-window')
				.boundingClientRect((rect: any) => {
					if (rect && oldHeight > 0) {
						scrollTop.value = oldScrollTopVal + (rect.height - oldHeight)
					}
					nextTick(() => { scrollAnimated.value = true })
				})
				.exec()
		} catch (e) {
			console.error('加载更多消息失败', e)
		} finally {
			loadingMore.value = false
			fetchFeedDetails()
		}
	}

	// scroll-view 滚动到顶部触发
	const onScrollToUpper = () => {
		loadMoreHistory()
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

	const throttledOnScrollToUpper = throttle(onScrollToUpper, 500)

	// ========== WebSocket（全局） ==========
	const wsStore = useWebSocketStore()
	const messageStore = useMessageStore()
	const subKey = computed(() =>
		type.value === 'private'
			? `private_${conversationId.value}`
			: `group_${groupId.value}`
	)

	// 通过 WebSocket 发送已读回执
	const sendReadReceipt = () => {
		const msgs = messages.value
		if (msgs.length === 0) return
		const lastMsg = msgs[msgs.length - 1]
		if (!lastMsg.id) return
		wsStore.sendSocketData({
			type: 'read',
			conversationId: Number(conversationId.value),
			lastReadMessageId: lastMsg.id
		})
	}

	// 将服务端消息插入列表，自动合并乐观更新的本地消息
	const upsertMessage = (serverMsg : ChatMessage) => {
		// 从后往前查找第一条 text 匹配且 status=sending 的本地乐观消息
		for (let i = messages.value.length - 1; i >= 0; i--) {
			const m = messages.value[i]
			if (m._localId && m.isSelf && m.status === 'sending' && m.text === serverMsg.text) {
				if (sendTimers.has(m._localId!)) {
					clearTimeout(sendTimers.get(m._localId!)!)
					sendTimers.delete(m._localId!)
				}
				messages.value[i] = { ...serverMsg, status: 'sent' as const }
				return
			}
		}
		messages.value.push({ ...serverMsg, status: 'sent' as const })
	}

	// 订阅全局 WS，处理当前会话消息（返回 true 表示已处理，阻止 Notify）
	const handleWsMessage = (raw : any) => {
		switch (raw.type) {
			case 'connected':
				console.log('[WS] 认证通过')
				retryPendingMessages()
				sendReadReceipt()
				messageStore.fetchUnreadCount()
				return true
			case 'message':
			case 'group_message': {
				const d = raw.data
				upsertMessage({
					id: d.id,
					groupId: d.groupId,
					senderId: d.senderId,
					senderNickname: d.senderNickname,
					senderAvatarUrl: d.senderAvatarUrl,
					messageType: d.messageType,
					text: d.text,
					postId: d.postId,
					recipeId: d.recipeId,
					mediaUrl: d.mediaUrl,
					createdAt: d.createdAt,
					isSelf: resolveIsSelf(d)
				})
				scrollToBottom()
				fetchFeedDetails()
				return true
			}
			case 'error':
				uni.showToast({ title: raw.data?.message || '发送失败', icon: 'none' })
				{
					const lastSelf = [...messages.value].reverse().find(
						m => m.isSelf && m._localId && m.status === 'sending'
					)
					if (lastSelf) {
						if (sendTimers.has(lastSelf._localId!)) {
							clearTimeout(sendTimers.get(lastSelf._localId!)!)
							sendTimers.delete(lastSelf._localId!)
						}
						lastSelf.status = 'failed'
					}
				}
				return true
			case 'group_dissolved':
				return true
		}
		return true
	}

	// ========== 发送消息 ==========
	const inputText = ref('')
	const sendTimers = new Map<string, ReturnType<typeof setTimeout>>()
	const showEmojiPanel = ref(false)

	// 常用表情列表
	const emojiList = [
		'😀','😃','😄','😁','😅','🤣','😂','🙂','😉','😊','😍','🤩','😘','😗','😚','😋',
		'😜','😝','😛','🤪','🤨','🧐','🤓','😎','🤗','😏','😶','😐','😑','😬','🙄','😯',
		'😦','😧','😮','😲','😴','🤤','😪','😵','🤐','😷','🤒','🤕','🤢','🤮','😈','👿',
		'👹','👺','💀','👻','👽','🤖','😺','😸','😹','😻','😼','😽','🙀','😿','😾','🙈',
		'🙉','🙊','💋','💌','💘','💝','💖','💗','💓','💞','💕','💟','❣️','💔','❤️','🧡',
		'💛','💚','💙','💜','🖤','💯','💢','💥','💫','💦','💨','🕳️','🎉','🎊','🎈','🎀',
		'👍','👎','👏','🙌','👐','🤲','🤝','🙏','💪','🤘','👌','🤏','✌️','🤞','🤟','🤙',
		'🍎','🍊','🍋','🍉','🍇','🍓','🍒','🍑','🥭','🍍','🥥','🥝','🍅','🌽','🥕','🍕',
		'🍔','🌭','🍟','🥪','🍜','🍝','🍰','🍩','🍪','🍫','🍬','🍭','☕','🍵','🍺','🍷',
		'🐶','🐱','🐭','🐹','🐰','🦊','🐻','🐼','🐨','🐯','🦁','🐮','🐷','🐸','🐵','🐔',
		'🌞','🌝','🌛','🌟','⭐','🌈','☀️','☁️','⛈️','❄️','☃️','🌊','🔥','✨','🎵','🎶',
	]

	const insertEmoji = (emoji: string) => {
		inputText.value += emoji
	}

	const closeEmojiPanel = () => {
		showEmojiPanel.value = false
	}

	const sendMessage = () => {
		const text = inputText.value.trim()
		if (!text) return

		if (text.length > 1000) {
			uni.showToast({ title: '消息不能超过1000字', icon: 'none' })
			return
		}

		const localId = genLocalId()

		// 乐观更新
		messages.value.push({
			_localId: localId,
			text,
			isSelf: true,
			senderAvatarUrl: currentUserAvatarUrl.value || undefined,
			status: 'sending',
			_sendType: type.value
		})
		inputText.value = ''
		scrollToBottom()

		// 15秒超时，未收到回包则标记失败
		sendTimers.set(localId, setTimeout(() => {
			const msg = messages.value.find(m => m._localId === localId)
			if (msg && msg.status === 'sending') {
				msg.status = 'failed'
			}
			sendTimers.delete(localId)
		}, 15000))

		// 仅 WebSocket 已连接时才实际发送，否则等重连后自动重发
		if (!wsStore.socketReady) return

		doSend(text, localId)
	}

	const doSend = (text: string, localId: string) => {
		if (type.value === 'private') {
			wsStore.sendSocketData({
				type: 'send',
				conversationId: Number(conversationId.value),
				content: text
			})
		} else if (type.value === 'group') {
			wsStore.sendSocketData({
				type: 'send_group',
				groupId: Number(groupId.value),
				content: text
			})
		}
	}

	// 重发所有 sending/failed 的自家消息
	const retryPendingMessages = () => {
		messages.value.forEach(msg => {
			if (msg._localId && msg.isSelf && (msg.status === 'sending' || msg.status === 'failed')) {
				// 重置超时定时器
				if (sendTimers.has(msg._localId)) {
					clearTimeout(sendTimers.get(msg._localId)!)
				}
				sendTimers.set(msg._localId, setTimeout(() => {
					const m = messages.value.find(x => x._localId === msg._localId)
					if (m && m.status === 'sending') {
						m.status = 'failed'
					}
					sendTimers.delete(msg._localId!)
				}, 15000))
				msg.status = 'sending'
				doSend(msg.text, msg._localId)
			}
		})
	}

	// 手动重发单条失败消息
	const resendMessage = (msg: ChatMessage) => {
		if (!msg._localId || msg.status !== 'failed') return
		// 重置超时定时器
		if (sendTimers.has(msg._localId)) {
			clearTimeout(sendTimers.get(msg._localId)!)
		}
		sendTimers.set(msg._localId, setTimeout(() => {
			const m = messages.value.find(x => x._localId === msg._localId)
			if (m && m.status === 'sending') {
				m.status = 'failed'
			}
			sendTimers.delete(msg._localId!)
		}, 15000))
		msg.status = 'sending'
		if (!wsStore.socketReady) {
			showToast('网络未连接，请稍后重试')
			msg.status = 'failed'
			return
		}
		doSend(msg.text, msg._localId)
	}

	// 点击分享卡片，跳转到动态详情或菜谱详情
	const goToSharedPost = (id?: number, type?: string) => {
		if (!id) return
		if (type === 'recipe') {
			uni.navigateTo({ url: `/pages/tab-recipe/recipe-detail/recipe-detail?id=${id}` })
		} else {
			uni.navigateTo({ url: `/pages/tab-feed/detail-feed/detail-feed?id=${id}` })
		}
	}

	// 点击头像跳转
	const goToProfile = (msg: ChatMessage) => {
		if (msg.isSelf) {
			uni.navigateTo({ url: '/pages/tab-profile/settings/settings' })
		} else if (msg.senderId) {
			uni.navigateTo({ url: `/pages/user-profile/user-profile?userId=${msg.senderId}` })
		}
	}

	// 自动拉取分享消息关联的动态/菜谱详情（仅拉取未缓存的）
	const fetchFeedDetails = () => {
		// 拉取动态详情
		const shareMessages = messages.value.filter(m => m.messageType === 'share' && m.postId)
		const idsToFetch = [...new Set(shareMessages.map(m => m.postId!))]
			.filter(id => !feedDetails.value[id])
		idsToFetch.forEach(id => {
			dynamicsDetail(id).then(res => {
				if (res?.data) {
					feedDetails.value[id] = res.data
				}
			}).catch(() => {})
		})
		// 拉取菜谱详情
		const recipeMessages = messages.value.filter(m => m.messageType === 'share' && m.recipeId)
		const recipeIdsToFetch = [...new Set(recipeMessages.map(m => m.recipeId!))]
			.filter(id => !recipeDetails.value[id])
		recipeIdsToFetch.forEach(id => {
			getRecipeDetail(id).then(res => {
				if (res?.data) {
					const d = res.data
					// difficulty 映射
					const diffMap: Record<string, string> = { easy: '简单', medium: '中等', hard: '困难' }
					if (d.difficulty) d.difficulty = diffMap[d.difficulty] || d.difficulty
					recipeDetails.value[id] = d
				}
			}).catch(() => {})
		})
	}

	// ========== 返回 ==========
	const onClickLeft = () => {
		// 退出前发送已读回执，清空该聊天对象的未读
		sendReadReceipt()
		messageStore.fetchUnreadCount()
		uni.navigateBack()
	}

	// ========== 群信息面板 ==========
	const showGroupPanel = ref(false)
	const noticeExpanded = ref(false)

	interface GroupMemberVo {
		userId : number
		nickname : string
		avatarUrl : string
		role : string // owner / admin / member
		joinedAt : string
	}

	interface GroupNoticeVo {
		id : number
		groupId : number
		title : string
		content : string
		publisherId : number
		publisherName : string
		publisherRole : string
		createdAt : string
	}

	interface GroupDetailData {
		groupId : number
		groupNo : string
		conversationId : number
		name : string
		icon : string
		color : string
		ownerId : number
		ownerNickname : string
		status : string
		createdAt : string
		memberCount : number
		messageCount : number
		notice : string
		members : GroupMemberVo[]
		notices : GroupNoticeVo[]
	}

	const groupDetailData = ref<GroupDetailData | null>(null)
	const showAllMembers = ref(false)

	const displayedMembers = computed(() => {
		if (!groupDetailData.value?.members) return []
		if (showAllMembers.value) return groupDetailData.value.members
		return groupDetailData.value.members.slice(0, 6)
	})

	const fetchGroupInfo = async () => {
		try {
			const res = await groupInfo(groupId.value)
			groupDetailData.value = res.data as GroupDetailData
		} catch (e) {
			console.error('获取群组详情失败', e)
		}
	}

	const isGroupOwner = computed(() => {
		if (!groupDetailData.value || !currentUserId.value) return false
		return groupDetailData.value.ownerId === currentUserId.value
	})

	const formatDate = (dateStr : string) => {
		if (!dateStr) return ''
		const d = new Date(dateStr)
		const y = d.getFullYear()
		const m = String(d.getMonth() + 1).padStart(2, '0')
		const day = String(d.getDate()).padStart(2, '0')
		return `${y}-${m}-${day}`
	}

	// 监听面板打开，加载群组详情
	watch(showGroupPanel, (val) => {
		if (val) {
			fetchGroupInfo()
		} else {
			showAllMembers.value = false
		}
	})

	// 最新公告（NoticeBar 展示用）
	const latestNotice = ref('')
	const noticeBarClosed = ref(false)

	const fetchLatestNotice = async () => {
		noticeBarClosed.value = false
		if (!groupId.value) return
		try {
			const res = await getGroupNotices(groupId.value, { page: 1, pageSize: 1 })
			const items = res.data?.items ?? res.data?.list ?? res.data ?? []
			if (Array.isArray(items) && items.length > 0) {
				latestNotice.value = items[0].content || items[0].title || ''
			}
		} catch { /* 接口不可用时静默 */ }
	}

	const handleNoticeBarClick = () => {
		uni.navigateTo({
			url: `/pages/tab-message/chat-window/group-notice-list?groupId=${groupId.value}&isOwner=${isGroupOwner.value ? '1' : '0'}&isAdmin=${(groupDetailData.value?.members || []).some((m : any) => m.userId === currentUserId.value && m.role === 'admin') ? '1' : '0'}`,
		})
	}

	const handleGroupNotice = () => {
		showGroupPanel.value = false
		handleNoticeBarClick()
	}

	const handleInviteMember = () => {
		showGroupPanel.value = false
		uni.navigateTo({
			url: `/pages/tab-message/chat-window/invite-member?groupId=${groupId.value}&groupName=${encodeURIComponent(chatTitle.value)}`
		})
	}

	const handleSetAdmin = () => {
		showGroupPanel.value = false
		uni.navigateTo({
			url: `/pages/tab-message/chat-window/set-admin?groupId=${groupId.value}&groupName=${encodeURIComponent(chatTitle.value)}`
		})
	}

	const handleLeaveGroup = () => {
		showGroupPanel.value = false
		showConfirmDialog({
			title: '退出群聊',
			message: `确定要退出「${chatTitle.value}」吗？退出后将无法查看群聊消息。`,
			confirmButtonColor: '#ff4d4f',
		})
			.then(() => {
				leaveGroup(groupId.value).then(() => {
					showToast('已退出群聊')
					wsStore.unsubscribe(subKey.value)
					uni.navigateBack()
				})
			})
			.catch(() => { })
	}

	const handleDissolveGroup = () => {
		showGroupPanel.value = false
		showConfirmDialog({
			title: '解散群聊',
			message: `确定要解散「${chatTitle.value}」吗？解散后所有成员将被移出群聊，此操作不可撤销。`,
			confirmButtonColor: '#ff4d4f',
		})
			.then(() => {
				leaveGroup(groupId.value).then(() => {
					showToast('群聊已解散')
					wsStore.unsubscribe(subKey.value)
					uni.navigateBack()
				})
			})
			.catch(() => { })
	}

	const handleViewAllMembers = () => {
		showAllMembers.value = true
	}

	// ========== 页面卸载 ==========
	onUnmounted(() => {
		wsStore.unsubscribe(subKey.value)
	})

	// ========== 初始化 ==========
	fetchCurrentUser().then(() => {
		loadHistoryMessages()
		wsStore.subscribe(subKey.value, handleWsMessage)
		messageStore.fetchUnreadCount() // 进入聊天窗后用服务器真实未读数覆盖本地 Notify 增量
		if (type.value === 'group') {
			fetchLatestNotice()
		}
	})
</script>

<style lang="scss" scoped>
	.more-btn {
		font-size: 20px;
		color: #666;
		padding: 0 4px;
	}

	.group-panel {
		max-height: 75vh;
		overflow-y: auto;
		padding: 24px 0 0;
		box-sizing: border-box;

		.panel-header {
			display: flex;
			flex-direction: column;
			align-items: center;
			padding: 0 24px 20px;
			border-bottom: 8px solid #f5f5f5;

			.panel-avatar {
				width: 64px;
				height: 64px;
				border-radius: 50%;
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 28px;
				color: #fff;
				margin-bottom: 12px;
			}

			.panel-name {
				font-size: 18px;
				font-weight: 600;
				color: #333;
				margin-bottom: 6px;
			}

			.panel-meta {
				font-size: 13px;
				color: #999;
				margin-bottom: 4px;

				.meta-sep {
					margin: 0 8px;
					color: #ddd;
				}
			}

			.panel-stats {
				font-size: 13px;
				color: #999;

				.meta-sep {
					margin: 0 8px;
					color: #ddd;
				}
			}
		}

		.panel-section {
			padding: 12px 24px;
			border-bottom: 8px solid #f5f5f5;

			.section-title {
				display: flex;
				align-items: center;
				gap: 6px;
				font-size: 14px;
				font-weight: 600;
				color: #333;
				margin-bottom: 10px;
			}

			.notice-body {
				padding: 10px 12px;
				background: #f9f9f9;
				border-radius: 8px;
				box-sizing: border-box;

				.notice-text {
					font-size: 13px;
					color: #666;
					line-height: 1.5;
					display: -webkit-box;
					-webkit-line-clamp: 2;
					-webkit-box-orient: vertical;
					overflow: hidden;

					&.expanded {
						display: block;
						-webkit-line-clamp: unset;
						overflow: visible;
					}
				}

				.notice-expand-btn {
					display: block;
					font-size: 12px;
					color: #ff6b35;
					margin-top: 4px;
				}

				.notice-more {
					display: block;
					margin-top: 6px;
					font-size: 12px;
					color: #ff6b35;
				}
			}

			.member-list {
				.member-item {
					display: flex;
					align-items: center;
					gap: 10px;
					padding: 8px 0;

					.member-avatar-placeholder {
						width: 36px;
						height: 36px;
						border-radius: 50%;
						background: linear-gradient(135deg, #a1c4fd, #c2e9fb);
						display: flex;
						align-items: center;
						justify-content: center;
						font-size: 14px;
						color: #fff;
						flex-shrink: 0;
					}

					.member-nickname {
						flex: 1;
						font-size: 14px;
						color: #333;
						overflow: hidden;
						text-overflow: ellipsis;
						white-space: nowrap;
					}

					.role-tag {
						font-size: 10px;
						padding: 2px 6px;
						border-radius: 4px;
						margin-left: 6px;
						flex-shrink: 0;

						&-owner {
							background: #fff2f0;
							color: #ff4d4f;
							border: 1px solid #ffccc7;
						}

						&-admin {
							background: #e6f7ff;
							color: #1890ff;
							border: 1px solid #91d5ff;
						}
					}
				}

				.member-more {
					color: #ff6b35;
					font-size: 14px;
					justify-content: center;
					padding: 10px 0;

					.member-more-icon {
						font-weight: bold;
						font-size: 12px;
					}
				}
			}
		}

		.panel-actions {
			padding: 8px 0;
		}

		.safe-bottom {
			height: env(safe-area-inset-bottom, 0px);
		}
	}

	.chat-page {
		display: flex;
		flex-direction: column;
		height: 100vh;
	}

	.chat-area {
		flex: 1;
		min-height: 0;
		box-sizing: border-box;
		overflow-y: auto;
		display: flex;
		flex-direction: column;
		padding-bottom: 60px;

		.chat-window {
			padding: 16px;
			box-sizing: border-box;
		}


		.chat-row {
			display: flex;
			gap: 8px;
			width: 100%;
			margin-bottom: 16px;

			.avatar {
				width: 36px;
				height: 36px;
				border-radius: 50%;
				flex-shrink: 0;
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 16px;
				overflow: hidden;
			}

			.avatar-placeholder {
				width: 36px;
				height: 36px;
				border-radius: 50%;
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 16px;
			}

			.chat-bubble {
				max-width: 75%;
				padding: 10px 14px;
				box-sizing: border-box;
				border-radius: 16px;
				font-size: 14px;
				line-height: 1.6;
				word-break: break-all;
			}

			.msg-status {
				width: 20px;
				height: 20px;
				flex-shrink: 0;
				display: flex;
				align-items: center;
				justify-content: center;
				align-self: center;

				&.failed {
					padding: 4px;
					box-sizing: content-box;

					.fail-icon {
						width: 18px;
						height: 18px;
						border-radius: 50%;
						background: #ff4d4f;
						color: #fff;
						font-size: 12px;
						font-weight: bold;
						line-height: 18px;
						text-align: center;
					}
				}
			}
		}

		.chat-row.self {
			justify-content: flex-start;
			flex-direction: row-reverse;
		}

		.chat-row:not(.self) .chat-bubble {
			background: #fff;
			color: #333;
			border-bottom-left-radius: 4px;
		}

		.chat-row.self .chat-bubble {
			background: linear-gradient(135deg, #ff6b35, #ff8f5e);
			color: #fff;
			border-bottom-right-radius: 4px;
		}

		/* 分享动态卡片 */
		.share-card {
			padding: 12px 14px !important;
			background: #fff !important;
			color: #333 !important;
			border-radius: 12px !important;
			border: 1px solid #f0f0f0;
			box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
			max-width: 80% !important;
			min-width: 260px;
		}

		.chat-row.self .share-card {
			border-bottom-right-radius: 4px !important;
		}

		.chat-row:not(.self) .share-card {
			border-bottom-left-radius: 4px !important;
		}

		.share-card-label {
			font-size: 12px;
			color: #ff6b35;
			margin-bottom: 6px;
			font-weight: 500;
		}

		.share-card-text {
			font-size: 14px;
			color: #666;
			margin-bottom: 8px;
			line-height: 1.4;
		}

		/* 动态卡片内正文预览 */
		.share-card-post-content {
			margin-bottom: 8px;
			min-height: 44px;
		}

		.share-card-author {
			display: flex;
			align-items: center;
			gap: 6px;
			margin-bottom: 8px;
		}

		.share-card-author-avatar {
			flex-shrink: 0;
		}

		.share-card-author-name {
			font-size: 12px;
			color: #999;
			flex: 1;
			overflow: hidden;
			text-overflow: ellipsis;
			white-space: nowrap;
		}

		.share-card-post-text {
			font-size: 13px;
			color: #555;
			line-height: 1.5;
			display: -webkit-box;
			-webkit-line-clamp: 2;
			-webkit-box-orient: vertical;
			overflow: hidden;
		}

		.share-card-post-images {
			display: flex;
			gap: 6px;
			margin-top: 6px;
		}

		.share-card-thumb {
			width: 60px;
			height: 60px;
			border-radius: 6px;
			object-fit: cover;
		}

		.share-card-loading {
			padding: 8px 0;
			margin-bottom: 4px;
			min-height: 44px;
			display: flex;
			align-items: center;
		}

		.share-card-footer {
			display: flex;
			align-items: center;
			justify-content: space-between;
			margin-top: 8px;
		}

		.share-card-recipe-tag {
			font-size: 11px;
			color: #ff6b35;
			background: rgba(255, 107, 53, 0.08);
			padding: 2px 8px;
			border-radius: 10px;
		}

		.share-card-stats {
			display: flex;
			gap: 8px;
			margin-left: auto;

			.stat {
				font-size: 11px;
				color: #aaa;
			}
		}

		/* 分享附带的文字评论，作为独立气泡，仅加间距 */
		.share-comment {
			margin-top: 6px;
		}

		.bubble-group {
			display: flex;
			flex-direction: column;
			align-items: flex-start;
			max-width: 80%;
		}

		.chat-row.self .bubble-group {
			align-items: flex-end;
		}

		.share-card-action {
			font-size: 12px;
			color: #ff6b35;
			text-align: right;
			font-weight: 500;
		}

		/* 菜谱卡片特有样式 */
		.recipe-card-row {
			display: flex;
			flex-direction: column;
			gap: 8px;
			margin-top: 6px;
			margin-bottom: 6px;
		}

		.recipe-card-cover {
			width: 100%;
			height: 140px;
			border-radius: 8px;
			flex-shrink: 0;
			object-fit: cover;
		}

		.recipe-card-info {
			flex: 1;
			display: flex;
			flex-direction: row;
			align-items: center;
			gap: 8px;
			min-width: 0;
		}

		.recipe-card-info .share-card-post-text {
			flex: 1;
		}

		.recipe-difficulty {
			font-size: 11px;
			color: #999;
		}
	}

	.bottom-area {
		position: fixed;
		bottom: 0;
		width: 100%;
		z-index: 10;
		background: #fff;
	}

	.input-bar {
		padding: 8px 12px;
		display: flex;
		align-items: center;
		gap: 8px;
		border-top: 1px solid #f0f0f0;
		box-sizing: border-box;

		.emoji-btn {
			width: 36px;
			height: 36px;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 24px;
			flex-shrink: 0;
		}

		input {
			flex: 1;
			border: 1px solid #e8e8e8;
			border-radius: 20px;
			padding: 8px 16px;
			font-size: 14px;
			outline: none;
			background: #f5f5f5;
		}

		.send-btn {
			padding: 6px 16px;
			box-sizing: border-box;
			background: linear-gradient(135deg, #ff6b35, #ff8f5e);
			color: #fff;
			border: none;
			border-radius: 18px;
			font-size: 13px;
			flex-shrink: 0;
		}
	}

	.loading-more {
		text-align: center;
		padding: 12px 0;
		color: #999;
		font-size: 12px;
	}

	.time-separator {
		text-align: center;
		padding: 8px 0;
		margin: 8px 0;

		text {
			font-size: 11px;
			color: #bbb;
			background: #f0f0f0;
			padding: 2px 10px;
			border-radius: 10px;
		}
	}

	.emoji-panel {
		padding: 12px 8px;
		padding-bottom: calc(12px + env(safe-area-inset-bottom, 0px));
		max-height: 320px;
		overflow-y: auto;

		.emoji-grid {
			display: flex;
			flex-wrap: wrap;

			.emoji-item {
				width: calc(100% / 8);
				aspect-ratio: 1;
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 28px;
				padding: 4px;
				box-sizing: border-box;

				&:active {
					background: #f5f5f5;
					border-radius: 8px;
				}
			}
		}
	}
</style>