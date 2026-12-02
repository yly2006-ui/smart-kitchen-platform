<template>
	<view class="page">
		<van-nav-bar title="我的菜谱" left-arrow @click-left="goBack">
			<template #right>
				<view class="nav-publish-btn" @click="toPublish">+ 发布菜谱</view>
			</template>
		</van-nav-bar>

		<van-tabs v-model:active="activeTab" @change="onTabChange" color="#FF5500">
			<van-tab
				v-for="tab in tabs"
				:key="tab.value"
				:title="tab.label"
				:name="tab.value"
			/>
		</van-tabs>

		<view class="list" ref="listRef" @scroll="onListScroll">
			<van-empty
				v-if="list.length === 0 && !loading"
				:description="emptyText"
			>
				<van-button
					v-if="activeTab === 'all'"
					type="primary"
					round
					@click="toPublish"
				>发布第一个菜谱</van-button>
			</van-empty>

			<view v-for="item in list" :key="item.id" class="recipe-card">
				<view class="card-top">
					<van-image
						v-if="resolveUrl(item.coverUrl)"
						class="thumb"
						:src="resolveUrl(item.coverUrl)"
						fit="cover"
					/>
					<view
						v-else
						class="thumb thumb-fallback"
						:style="{ background: getThumbBg(item.id) }"
					>{{ getThumbEmoji(item.id) }}</view>
					<view class="info">
						<view class="name">{{ item.title }}</view>
						<view class="meta">
							<text class="tag">{{ item.categoryName }}</text>
							<text class="tag">{{ item.difficultyName }}</text>
							<text class="tag">{{ item.cookTime }}</text>
						</view>
						<view class="bottom">
							<view class="stats">
								<text>❤️ {{ item.likeCount || 0 }}</text>
								<text>⭐ {{ item.favoriteCount || 0 }}</text>
							</view>
							<text
								class="status-tag"
								:class="statusClass(item.reviewStatus)"
							>{{ statusLabel(item.reviewStatus) }}</text>
						</view>
					</view>
				</view>
				<view v-if="item.reviewStatus === 'rejected' && item.rejectReason" class="reject-reason">
					驳回原因：{{ item.rejectReason }}
				</view>
				<view class="card-actions">
					<template v-if="item.reviewStatus === 'published'">
						<view class="action primary" @click.stop="viewRecipe(item.id)">查看</view>
						<view class="action disabled">编辑</view>
						<view class="action danger" @click.stop="delRecipe(item.id)">删除</view>
					</template>
					<template v-else-if="item.reviewStatus === 'pending'">
						<view class="action disabled">预览</view>
						<view class="action disabled">编辑</view>
						<view class="action danger" @click.stop="withdrawRecipe(item.id)">撤回</view>
					</template>
					<template v-else-if="item.reviewStatus === 'draft'">
						<view class="action primary" @click.stop="editRecipe(item.id)">编辑</view>
						<view class="action primary" @click.stop="submitDraft(item.id)">提交审核</view>
						<view class="action danger" @click.stop="delRecipe(item.id)">删除</view>
					</template>
					<template v-else-if="item.reviewStatus === 'rejected'">
						<view class="action" @click.stop="previewRecipe(item.id)">预览</view>
						<view class="action primary" @click.stop="editRecipe(item.id)">修改重提</view>
						<view class="action danger" @click.stop="delRecipe(item.id)">删除</view>
					</template>
				</view>
			</view>
		</view>
	</view>

	<view v-if="backTopVisible" class="back-top" @click="scrollToTop">↑</view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { showConfirmDialog } from 'vant'
import { myMenus, withdrawRecipe as withdrawRecipeApi, updateRecipe, getRecipeDetail, deleteRecipe } from '@/api/recipe'
import env, { STATIC_HOST } from '@/utils/env'

const activeTab = ref('all')
const list = ref([])
const totalCount = ref(0)
const loading = ref(false)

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


const tabs = [
	{ label: '全部', value: 'all' },
	{ label: '草稿', value: 'draft' },
	{ label: '审核中', value: 'pending' },
	{ label: '已通过', value: 'published' },
	{ label: '已驳回', value: 'rejected' },
]

const emptyText = computed(() => {
	if (activeTab.value === 'all') return '暂无菜谱'
	const tab = tabs.find(t => t.value === activeTab.value)
	return '暂无' + (tab?.label || '')
})

const statusMap = {
	draft: '草稿',
	pending: '审核中',
	published: '已通过',
	rejected: '已驳回',
}

const statusClassMap = {
	draft: 'draft',
	pending: 'pending',
	published: 'approved',
	rejected: 'rejected',
}

const emojis = ['🐟', '🥗', '🌶️', '🍰', '🦐', '🍜', '🥘', '🍖', '🧁', '🍕']
const gradients = [
	'linear-gradient(135deg,#ff9a9e,#fecfef)',
	'linear-gradient(135deg,#84fab0,#8fd3f4)',
	'linear-gradient(135deg,#fccb90,#d57eeb)',
	'linear-gradient(135deg,#fbc2eb,#a6c1ee)',
	'linear-gradient(135deg,#a1c4fd,#c2e9fb)',
	'linear-gradient(135deg,#fddb92,#d1fdff)',
	'linear-gradient(135deg,#ffecd2,#fcb69f)',
	'linear-gradient(135deg,#e0c3fc,#8ec5fc)',
	'linear-gradient(135deg,#f093fb,#f5576c)',
	'linear-gradient(135deg,#4facfe,#00f2fe)',
]

function resolveUrl(url) {
	if (!url) return ''
	if (/^https?:\/\//.test(url)) return url
	return STATIC_HOST + url
}

function getThumbBg(id) {
	const idx = (id || 0) % gradients.length
	return gradients[idx]
}

function getThumbEmoji(id) {
	const idx = (id || 0) % emojis.length
	return emojis[idx]
}

function statusLabel(status) {
	return statusMap[status] || '未知'
}

function statusClass(status) {
	return statusClassMap[status] || ''
}

function goBack() {
	uni.navigateBack()
}

function toPublish() {
	uni.navigateTo({
		url: '/pages/tab-recipe/recipe-publish/recipe-publish'
	})
}

function onTabChange() {
	fetchList()
}

async function fetchList() {
	loading.value = true
	try {
		const params = {
			pageNum: 1,
			pageSize: 100,
		}
		if (activeTab.value !== 'all') {
			params.reviewStatus = activeTab.value
		}
		const res = await myMenus(params)
		list.value = res.data.records || []
		totalCount.value = res.data.total || 0
	} catch (e) {
		console.error(e)
		uni.showToast({ title: '加载失败', icon: 'none' })
	} finally {
		loading.value = false
	}
}

function viewRecipe(id) {
	uni.navigateTo({
		url: `/pages/tab-recipe/recipe-detail/recipe-detail?id=${id}`
	})
}

function editRecipe(id) {
	uni.navigateTo({
		url: `/pages/tab-recipe/recipe-publish/recipe-publish?id=${id}`
	})
}

function previewRecipe(id) {
	uni.navigateTo({
		url: `/pages/tab-recipe/recipe-detail/recipe-detail?id=${id}`
	})
}

async function delRecipe(id) {
	try {
		await showConfirmDialog({
			title: '确认删除',
			message: '确定要删除这个菜谱吗？',
		})
		await deleteRecipe(id)
		uni.showToast({ title: '已删除', icon: 'success' })
		list.value = list.value.filter(item => item.id !== id)
		totalCount.value--
	} catch (e) {
		// 用户取消确认不提示错误
		if (e !== 'cancel') {
			console.error('删除菜谱失败', e)
		}
	}
}

function withdrawRecipe(id) {
	showConfirmDialog({
		title: '确认撤回',
		message: '确定要撤回这个菜谱吗？撤回后将变为草稿状态。',
	}).then(async () => {
		try {
			await withdrawRecipeApi(id)
			uni.showToast({ title: '已撤回', icon: 'success' })
			const idx = list.value.findIndex(item => item.id === id)
			if (idx !== -1) list.value[idx].reviewStatus = 'draft'
		} catch (e) {
			uni.showToast({ title: '撤回失败', icon: 'none' })
		}
	}).catch(() => {})
}

function submitDraft(id) {
	showConfirmDialog({
		title: '提交审核',
		message: '确定要将此草稿提交审核吗？',
	}).then(async () => {
		try {
			const detail = await getRecipeDetail(id)
			await updateRecipe(id, detail.data, 'submit')
			uni.showToast({ title: '已提交审核', icon: 'success' })
			const idx = list.value.findIndex(item => item.id === id)
			if (idx !== -1) list.value[idx].reviewStatus = 'pending'
		} catch (e) {
			uni.showToast({ title: '提交失败', icon: 'none' })
		}
	}).catch(() => {})
}

onMounted(() => {
	fetchList()
})

onShow(() => {
	fetchList()
})
</script>

<style>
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

.recipe-card {
	background: #fff;
	border-radius: 12px;
	overflow: hidden;
	margin-bottom: 12px;
}

.card-top {
	display: flex;
}

.thumb {
	width: 110px;
	height: 110px;
	flex-shrink: 0;
}

.thumb-fallback {
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 36px;
}

.info {
	flex: 1;
	padding: 12px;
	display: flex;
	flex-direction: column;
	justify-content: space-between;
}

.name {
	font-size: 15px;
	font-weight: 600;
	color: #333;
}

.meta {
	display: flex;
	gap: 8px;
	margin-top: 6px;
	flex-wrap: wrap;
}

.tag {
	font-size: 11px;
	color: #999;
	background: #f5f5f5;
	padding: 2px 8px;
	border-radius: 10px;
}

.bottom {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-top: 8px;
}

.stats {
	font-size: 12px;
	color: #999;
	display: flex;
	gap: 10px;
}

.status-tag {
	font-size: 11px;
	padding: 2px 10px;
	border-radius: 10px;
	font-weight: 500;
}

.status-tag.pending {
	background: #fff7e6;
	color: #fa8c16;
}

.status-tag.approved {
	background: #f6ffed;
	color: #52c41a;
}

.status-tag.rejected {
	background: #fff2f0;
	color: #ff4d4f;
}

.status-tag.draft {
	background: #f5f5f5;
	color: #999;
}

.reject-reason {
	margin: 0 12px 8px;
	padding: 8px 10px;
	font-size: 12px;
	color: #ff4d4f;
	background: #fff2f0;
	border-radius: 6px;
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
}

.action:last-child {
	border-right: none;
}

.action.primary {
	color: #ff6b35;
}

.action.danger {
	color: #ff4d4f;
}

.action.disabled {
	color: #ccc;
	pointer-events: none;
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
