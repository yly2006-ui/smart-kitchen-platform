<template>
	<view class="recipe-card" @click="debouncedGoToDetail" @longpress="onLongPress" @touchstart="onTouchStart" @touchmove="onTouchMove">
		<view class="cover">
			<van-image
				width="100%"
				lazy-load
				fit="widthFix"
				show-loading
				show-error
				:src="baseUrl + card.coverUrl"
			/>
		</view>
		<view class="info">
			<h4>{{card.title}}</h4>
			<view class="meta">
				<text class="difficulty">{{card.difficultyName}}</text>
				<text style="text-wrap: nowrap;">⏱ {{card.cookTime}}</text>
				<text class="likes">❤️ {{card.likeCount}}</text>
			</view>
		</view>
	</view>

	<van-action-sheet
		v-model:show="showReport"
		:actions="reportActions"
		cancel-text="取消"
		title="举报菜谱"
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

<script setup lang="ts">
	import { ref } from 'vue'
	import { showToast } from 'vant'
	import env from '@/utils/env'
	import { createReport } from '@/api/reports'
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

	const props = defineProps({
		card: {
			type: Object
		}
	})
	const baseUrl = env.BASE_URL

	const showReport = ref(false)
	let longPressed = false
	const showReasonInput = ref(false)
	const reportReason = ref('')
	const selectedType = ref('')
	const selectedTypeValue = ref('')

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
				targetType: 'recipe',
				targetId: props.card.id,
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

	const goToDetail = () => {
		if (longPressed) return
		uni.navigateTo({
			url: `/pages/tab-recipe/recipe-detail/recipe-detail?id=${props.card.id}`
		})
	}

	// 防抖版本（300ms，防止快速双击 push 两个相同页面）
	const debouncedGoToDetail = debounce(goToDetail, 300)
</script>

<style lang="scss" scoped>
	.recipe-card {
		background: #fff;
		border-radius: 12px;
		overflow: hidden;

		.cover {
			width: 100%;
			min-height: 100px;
			background: #f0f0f0;
			display: flex;
			align-items: center;
			justify-content: center;
			color: #ccc;
			font-size: 40px;
			position: relative;
			overflow: hidden;
		}

		.info {
			padding: 10px 12px;

			h4 {
				font-size: 28rpx;
				font-weight: 500;
				color: #333;
				margin-bottom: 6px;
				line-height: 1.4;
				display: -webkit-box;
				-webkit-line-clamp: 2;
				-webkit-box-orient: vertical;
				overflow: hidden;
			}
		}

		.meta {
			display: flex;
			align-items: center;
			gap: 8px;
			font-size: 20rpx;
			color: #999;


			.difficulty {
				text-wrap: nowrap;
				background: #fff7e6;
				color: #fa8c16;
				padding: 1px 6px;
				border-radius: 4px;
				font-size: 10px;
			}

			.likes {
				text-wrap: nowrap;
				display: flex;
				align-items: center;
				gap: 2px;
			}
		}
	}
</style>
