<template>
	<view class="page">
		<van-nav-bar
			title="我的动态"
			left-arrow
			@click-left="goBack"
		>
			<template #right>
				<view class="nav-publish-btn" @click="toPublish">发布动态</view>
			</template>
		</van-nav-bar>

		<van-tabs
			v-model:active="activeTab"
			@change="onTabChange"
			color="#ff6b35"
			title-active-color="#ff6b35"
		>
			<van-tab
				v-for="tab in tabs"
				:key="tab.value"
				:title="tab.label"
				:name="tab.value"
			/>
		</van-tabs>

		<view class="list" ref="listRef" @scroll="onListScroll">
			<van-empty
				v-if="list.length === 0 && !loading && !firstLoad"
				:description="emptyText"
			>
				<van-button
					v-if="activeTab === 'all'"
					type="primary"
					round
					@click="toPublish"
				>
					发布第一条动态
				</van-button>
			</van-empty>

			<van-list
				v-model:loading="loading"
				:finished="finished"
				finished-text=""
				@load="onLoad"
			>
				<view
					v-for="item in list"
					:key="item.id"
					class="feed-card"
				>
					<!-- 状态栏 -->
					<view class="status-bar">
						<text
							class="status-tag"
							:class="statusClass(item.status)"
						>
							{{ statusLabel(item.status) }}
						</text>
						<text class="time">{{ formatTime(item.createdAt) }}</text>
					</view>

					<!-- 卡片主体 -->
					<view class="card-body">
						<view class="feed-text">{{ item.content }}</view>

						<!-- 图片网格 -->
						<view
							v-if="item.images && item.images.length > 0"
							class="feed-images"
							:class="gridClass(item.images)"
						>
							<van-image
								v-for="(img, idx) in item.images"
								:key="idx"
								:src="resolveUrl(img)"
								fit="cover"
								radius="6"
								class="img-item"
							/>
						</view>

						<!-- 关联菜谱 + 点赞评论 -->
						<view class="feed-meta">
							<text class="recipe-link">
								{{ item.recipeTitle ? '关联菜谱：' + item.recipeTitle : '无关联菜谱' }}
							</text>
							<view class="stats">
								<text>❤️ {{ item.likeCount || 0 }}</text>
								<text>💬 {{ item.commentCount || 0 }}</text>
							</view>
						</view>
					</view>

					<!-- 驳回原因 -->
					<view
						v-if="item.status === 'rejected' && item.rejectReason"
						class="reject-reason"
					>
						<view class="reason-title">驳回原因：{{ item.rejectReason }}</view>
						<view class="reason-text">{{ item.rejectMsg || '' }}</view>
					</view>

					<!-- 底部操作栏 -->
					<view class="card-actions">
						<template v-if="item.status === 'published'">
							<text class="action primary" @click="viewFeed(item.id)">查看</text>
							<text class="action disabled">编辑</text>
							<text class="action danger" @click="deleteFeed(item.id)">删除</text>
						</template>
						<template v-else-if="item.status === 'pending'">
							<text class="action disabled">预览</text>
							<text class="action disabled">编辑</text>
							<text class="action danger" @click="withdrawFeed(item.id)">撤回</text>
						</template>
						<template v-else-if="item.status === 'rejected'">
							<text class="action disabled">预览</text>
							<text class="action primary" @click="editFeed(item.id)">修改重发</text>
							<text class="action danger" @click="deleteFeed(item.id)">删除</text>
						</template>
					</view>
				</view>
			</van-list>
		</view>
	</view>

	<view v-if="backTopVisible" class="back-top" @click="scrollToTop">↑</view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { showConfirmDialog, showToast } from 'vant'
import { myFeeds } from '@/api/mine'
import { deletePost, withdrawPost } from '@/api/community'
import env from '@/utils/env'

const baseUrl = env.BASE_URL

const tabs = [
	{ label: '全部', value: 'all' },
	{ label: '审核中', value: 'pending' },
	{ label: '已通过', value: 'published' },
	{ label: '已驳回', value: 'rejected' },
]

const statusMap: Record<string, string> = {
	pending: '审核中',
	published: '已通过',
	rejected: '已驳回',
}

const statusClassMap: Record<string, string> = {
	pending: 'pending',
	published: 'approved',
	rejected: 'rejected',
}

const activeTab = ref('all')
const list = ref<any[]>([])
const loading = ref(false)
const finished = ref(false)
const firstLoad = ref(true)

const listRef = ref<any>(null)
const backTopVisible = ref(false)

function onListScroll(e: any) {
	backTopVisible.value = e.detail.scrollTop > 500
}

const scrollToTop = () => {
	if (!listRef.value) return
	const el = listRef.value.$el || listRef.value
	if (el && typeof el.scrollTo === 'function') {
		el.scrollTo({ top: 0, behavior: 'smooth' })
	} else if (el) {
		el.scrollTop = 0
	}
}

let pageNum = 1
const pageSize = 10

const emptyText = computed(() => {
	const tab = tabs.find(t => t.value === activeTab.value)
	return '暂无' + (tab?.label || '') + '动态'
})

function resolveUrl(url: string): string {
	if (!url) return ''
	if (url.startsWith('http://') || url.startsWith('https://')) return url
	return baseUrl + url
}

function formatTime(iso: string): string {
	if (!iso) return ''
	const d = new Date(iso)
	if (isNaN(d.getTime())) return iso
	const pad = (n: number) => String(n).padStart(2, '0')
	return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function statusLabel(status: string): string {
	return statusMap[status] || '未知'
}

function statusClass(status: string): string {
	return statusClassMap[status] || ''
}

function gridClass(images: string[]): string {
	const len = images.length
	if (len === 1) return 'cols-1'
	if (len === 2) return 'cols-2'
	return 'cols-3'
}

function goBack() {
	uni.navigateBack()
}

function toPublish() {
	uni.navigateTo({
		url: '/pages/tab-feed/publish-feed/publish-feed',
	})
}

function viewFeed(id: number) {
	uni.navigateTo({
		url: `/pages/tab-feed/detail-feed/detail-feed?id=${id}`,
	})
}

function editFeed(id: number) {
	uni.navigateTo({
		url: `/pages/tab-feed/publish-feed/publish-feed?id=${id}`,
	})
}

async function onLoad() {
	pageNum = 1
	await fetchList(false)
}

async function onTabChange() {
	pageNum = 1
	list.value = []
	finished.value = false
	loading.value = true
	await fetchList(true)
}

async function fetchList(reset = false) {
	try {
		const params: any = {
			pageNum,
			pageSize,
		}
		if (activeTab.value !== 'all') {
			params.reviewStatus = activeTab.value
		}

		const res: any = await myFeeds(params)

		if (res.code === 200) {
			const data = res.data
			const records = data.records || data.list || []
			const total = data.total || 0

			if (reset) {
				list.value = records
			} else {
				list.value = [...list.value, ...records]
			}

			if (list.value.length >= total || records.length < pageSize) {
				finished.value = true
			} else {
				pageNum++
			}
		}
	} catch (e) {
		console.error('获取动态列表失败', e)
		if (!reset) {
			finished.value = true
		}
	} finally {
		loading.value = false
		firstLoad.value = false
	}
}

function deleteFeed(id: number) {
	showConfirmDialog({
		title: '确认删除',
		message: '删除后无法恢复，确定要删除这条动态吗？',
	})
		.then(async () => {
			try {
				const res: any = await deletePost(id)
				if (res.code === 200) {
					list.value = list.value.filter(item => item.id !== id)
					showToast('已删除')
				}
			} catch (e) {
				console.error('删除失败', e)
			}
		})
		.catch(() => {})
}

function withdrawFeed(id: number) {
	showConfirmDialog({
		title: '确认撤回',
		message: '确定要撤回这条动态吗？',
	})
		.then(async () => {
			try {
				const res: any = await withdrawPost(id)
				if (res.code === 200) {
					list.value = list.value.filter(item => item.id !== id)
					showToast('已撤回')
				}
			} catch (e) {
				console.error('撤回失败', e)
			}
		})
		.catch(() => {})
}

</script>

<style lang="scss" scoped>
.page {
	height: 100vh;
	display: flex;
	flex-direction: column;
	overflow: hidden;
	background: #f5f5f5;
}

.nav-publish-btn {
	font-size: 13px;
	color: #fff;
	background: linear-gradient(135deg, #ff6b35, #ff8f5e);
	padding: 4px 14px;
	border-radius: 16px;
}

.list {
	flex: 1;
	overflow-y: auto;
	padding: 12px 16px;
}

.feed-card {
	background: #fff;
	border-radius: 12px;
	overflow: hidden;
	margin-bottom: 12px;
}

.status-bar {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 10px 14px;

	.time {
		font-size: 11px;
		color: #bbb;
	}
}

.status-tag {
	font-size: 11px;
	padding: 2px 10px;
	border-radius: 10px;
	font-weight: 500;

	&.approved {
		background: #f6ffed;
		color: #52c41a;
	}

	&.pending {
		background: #fff7e6;
		color: #fa8c16;
	}

	&.rejected {
		background: #fff2f0;
		color: #ff4d4f;
	}
}

.card-body {
	padding: 0 14px 14px;
}

.feed-text {
	font-size: 14px;
	color: #333;
	line-height: 1.6;
	margin-bottom: 10px;
}

.feed-images {
	display: grid;
	gap: 4px;
	border-radius: 8px;
	overflow: hidden;
	margin-bottom: 10px;

	&.cols-1 {
		grid-template-columns: 1fr;

		.img-item {
			aspect-ratio: 16 / 9;
		}
	}

	&.cols-2 {
		grid-template-columns: 1fr 1fr;

		.img-item {
			aspect-ratio: 1;
		}
	}

	&.cols-3 {
		grid-template-columns: 1fr 1fr 1fr;

		.img-item {
			aspect-ratio: 1;
		}
	}
}

.img-item {
	width: 100%;
	height: 100%;
}

.feed-meta {
	display: flex;
	justify-content: space-between;
	align-items: center;

	.recipe-link {
		font-size: 12px;
		color: #bbb;
		flex: 1;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.stats {
		display: flex;
		gap: 12px;
		font-size: 12px;
		color: #999;
		flex-shrink: 0;
	}
}

.reject-reason {
	background: #fff2f0;
	margin: 0 14px 10px;
	border-radius: 8px;
	padding: 10px 12px;

	.reason-title {
		font-size: 12px;
		color: #ff4d4f;
		font-weight: 600;
		margin-bottom: 4px;
	}

	.reason-text {
		font-size: 12px;
		color: #666;
		line-height: 1.5;
	}
}

.card-actions {
	display: flex;
	border-top: 1px solid #f5f5f5;
}

.action {
	flex: 1;
	text-align: center;
	padding: 10px 0;
	font-size: 13px;
	color: #666;
	border-right: 1px solid #f5f5f5;

	&:last-child {
		border-right: none;
	}

	&.primary {
		color: #ff6b35;
	}

	&.danger {
		color: #ff4d4f;
	}

	&.disabled {
		color: #ccc;
		pointer-events: none;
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
