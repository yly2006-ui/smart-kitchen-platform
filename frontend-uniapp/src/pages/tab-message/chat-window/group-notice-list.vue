<template>
	<view class="notice-list-page">
		<van-nav-bar title="群公告" left-arrow @click-left="goBack">
			<template #right>
				<text v-if="isOwner || isAdmin" class="publish-btn" @click="goPublish">发布</text>
			</template>
		</van-nav-bar>

		<van-list
			v-if="notices.length > 0"
			v-model:loading="loading"
			:finished="finished"
			finished-text="没有更多了"
			@load="onLoadNotices"
		>
			<view class="notice-card" v-for="notice in notices" :key="notice.id" @click="onNoticeClick(notice)">
				<view class="notice-header">
					<view class="notice-title">{{ notice.title }}</view>
					<text v-if="canDelete(notice)" class="delete-btn" @click.stop="onDeleteNotice(notice)">删除</text>
				</view>
				<view class="notice-meta">
					<text class="publisher">{{ notice.publisherName }}</text>
					<text class="time">{{ formatTime(notice.createdAt) }}</text>
				</view>
				<view class="notice-content" :class="{ expanded: notice._expanded }" v-if="notice.content">{{ notice.content }}</view>
				<text class="expand-btn" v-if="notice.content && notice.content.length > 80" @click.stop="toggleExpand(notice)">
					{{ notice._expanded ? '收起' : '展开' }}
				</text>
			</view>
		</van-list>

		<van-empty v-if="!loading && notices.length === 0" description="暂无群公告" />
	</view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { getGroupNotices, deleteGroupNotice } from '@/api/messages'
import { showToast, showConfirmDialog } from 'vant'
import { getToken } from '@/utils/auth'
import { userInfo } from '@/api/user'

const groupId = ref<number>(0)
const isOwner = ref(false)
const isAdmin = ref(false)
const notices = ref<any[]>([])
const loading = ref(false)
const finished = ref(false)
const page = ref(1)
const pageSize = 10
let isFirstShow = true

const currentUserId = ref<number | null>(null)

const fetchCurrentUser = async () => {
	try {
		const res = await userInfo()
		currentUserId.value = res.data.userId ?? res.data.id
	} catch { /* ignore */ }
}

onLoad((options: any) => {
	groupId.value = Number(options.groupId) || 0
	isOwner.value = options.isOwner === '1'
	isAdmin.value = options.isAdmin === '1'
	fetchCurrentUser()
})

onShow(() => {
	if (isFirstShow) {
		isFirstShow = false
	} else {
		page.value = 1
		notices.value = []
		finished.value = false
		loading.value = false
	}
	loadNotices()
})

const loadNotices = async () => {
	if (loading.value || finished.value) return
	loading.value = true
	try {
		const res = await getGroupNotices(groupId.value, { page: page.value, pageSize })
		const data = res.data
		const list: any[] = data.records ?? data.items ?? data.list ?? []
		if (list.length < pageSize) {
			finished.value = true
		}
		notices.value.push(...list)
		page.value++
	} catch (e) {
		showToast('加载失败')
	} finally {
		loading.value = false
	}
}

const onLoadNotices = () => {
	loadNotices()
}

const formatTime = (dateStr: string) => {
	if (!dateStr) return ''
	const d = new Date(dateStr)
	const y = d.getFullYear()
	const m = String(d.getMonth() + 1).padStart(2, '0')
	const day = String(d.getDate()).padStart(2, '0')
	const h = String(d.getHours()).padStart(2, '0')
	const min = String(d.getMinutes()).padStart(2, '0')
	return `${y}-${m}-${day} ${h}:${min}`
}

const goBack = () => {
	uni.navigateBack()
}

const goPublish = () => {
	uni.navigateTo({
		url: `/pages/tab-message/chat-window/group-notice-publish?groupId=${groupId.value}`
	})
}

const onNoticeClick = (_notice: any) => {
	// 暂不跳转
}

const toggleExpand = (notice: any) => {
	notice._expanded = !notice._expanded
}

const canDelete = (notice: any) => {
	return isOwner.value || (notice.publisherId === currentUserId.value)
}

const onDeleteNotice = (notice: any) => {
	showConfirmDialog({
		title: '删除公告',
		message: `确定要删除「${notice.title}」吗？`
	}).then(async () => {
		try {
			await deleteGroupNotice(groupId.value, notice.id)
			showToast('已删除')
			notices.value = notices.value.filter(n => n.id !== notice.id)
		} catch {
			showToast('删除失败')
		}
	}).catch(() => {})
}
</script>

<style lang="scss" scoped>
.notice-list-page {
	min-height: 100vh;
	background: #f5f5f5;
}

.publish-btn {
	font-size: 14px;
	color: #ff6b35;
	padding: 0 4px;
}

.notice-card {
	margin: 12px 16px;
	padding: 16px;
	background: #fff;
	border-radius: 12px;
	box-sizing: border-box;

	.notice-header {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
		margin-bottom: 8px;

		.notice-title {
			flex: 1;
			font-size: 16px;
			font-weight: 600;
			color: #333;
			word-break: break-all;
		}

		.delete-btn {
			font-size: 13px;
			color: #ff4d4f;
			flex-shrink: 0;
			margin-left: 12px;
			padding: 2px 0;
		}
	}

	.notice-meta {
		display: flex;
		align-items: center;
		gap: 12px;
		margin-bottom: 8px;

		.publisher {
			font-size: 12px;
			color: #999;
		}

		.time {
			font-size: 12px;
			color: #bbb;
		}
	}

	.notice-content {
		font-size: 14px;
		color: #666;
		line-height: 1.6;
		display: -webkit-box;
		-webkit-line-clamp: 3;
		-webkit-box-orient: vertical;
		overflow: hidden;
		word-break: break-all;

		&.expanded {
			display: block;
			-webkit-line-clamp: unset;
			overflow: visible;
		}
	}

	.expand-btn {
		display: block;
		font-size: 13px;
		color: #ff6b35;
		margin-top: 6px;
	}
}
</style>
