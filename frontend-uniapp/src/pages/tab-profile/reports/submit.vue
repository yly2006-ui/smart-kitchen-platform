<template>
	<view>
		<van-nav-bar placeholder left-arrow :fixed="true" title="提交举报" @click-left="onClickLeft"></van-nav-bar>
		<view class="form-section">
			<view class="form-card">
				<view class="field">
					<text class="label">举报对象</text>
					<text class="value">{{ targetTypeLabel(targetType) }}</text>
				</view>
				<view class="field">
					<text class="label">对象ID</text>
					<text class="value">{{ targetId }}</text>
				</view>
			</view>

			<view class="form-card">
				<view class="field-title">举报原因类型</view>
				<view class="reason-list">
					<view
						class="reason-item"
						:class="{ active: selectedReason === item.value }"
						v-for="item in reasonOptions"
						:key="item.value"
						@click="selectedReason = item.value"
					>
						<text class="radio-dot" :class="{ checked: selectedReason === item.value }"></text>
						<text class="reason-text">{{ item.label }}</text>
					</view>
				</view>
			</view>

			<view class="form-card">
				<view class="field-title">举报描述（选填）</view>
				<textarea
					class="reason-textarea"
					v-model="reason"
					placeholder="请详细描述举报原因..."
					:maxlength="500"
				/>
				<text class="char-count">{{ reason.length }}/500</text>
			</view>

			<view class="submit-wrap">
				<button class="submit-btn" :disabled="submitting" @click="debouncedSubmit">
					{{ submitting ? '提交中...' : '提交举报' }}
				</button>
			</view>
		</view>
	</view>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { createReport } from '@/api/reports';

const targetType = ref('');
const targetId = ref('');

onLoad((options: any) => {
	targetType.value = options.targetType || '';
	targetId.value = options.targetId || '';
});

const reasonOptions = [
	{ label: '垃圾广告', value: 'spam' },
	{ label: '人身攻击', value: 'harassment' },
	{ label: '不实信息', value: 'fake' },
	{ label: '色情低俗', value: 'porn' },
	{ label: '违法违规', value: 'violence' },
	{ label: '涉嫌侵权', value: 'copyright' },
	{ label: '其他', value: 'other' },
];

const selectedReason = ref('');
const reason = ref('');
const submitting = ref(false);

const targetTypeLabel = (type: string) => {
	const map: Record<string, string> = {
		recipe: '菜谱',
		feed: '动态',
		comment: '评论',
		user: '用户',
	};
	return map[type] || type;
};

const onClickLeft = () => history.back();

const handleSubmit = async () => {
	if (!selectedReason.value) {
		uni.showToast({ title: '请选择举报原因', icon: 'none' });
		return;
	}
	submitting.value = true;
	try {
		await createReport({
			targetType: targetType.value,
			targetId: Number(targetId.value),
			reasonType: selectedReason.value,
			reason: reason.value || undefined,
		}, true);
		uni.showToast({ title: '举报成功', icon: 'success' });
		setTimeout(() => history.back(), 1500);
	} catch (e) {
		console.error('提交举报异常', e);
	} finally {
		submitting.value = false;
	}
};

// 防抖工具函数
function debounce<T extends (...args: any[]) => any>(fn: T, delay = 1000): T {
	let timer: ReturnType<typeof setTimeout> | null = null
	return ((...args: any[]) => {
		if (timer) clearTimeout(timer)
		timer = setTimeout(() => fn(...args), delay)
	}) as unknown as T
}
const debouncedSubmit = debounce(handleSubmit)
</script>

<style lang="scss" scoped>
.form-section {
	padding: 16px;

	.form-card {
		background: #fff;
		border-radius: 12px;
		padding: 16px;
		margin-bottom: 10px;

		.field {
			display: flex;
			justify-content: space-between;
			align-items: center;
			padding: 8px 0;

			& + .field {
				border-top: 1px solid #f5f5f5;
			}

			.label {
				font-size: 14px;
				color: #666;
			}

			.value {
				font-size: 14px;
				color: #333;
				font-weight: 500;
			}
		}

		.field-title {
			font-size: 14px;
			color: #333;
			font-weight: 600;
			margin-bottom: 12px;
		}

		.reason-list {
			.reason-item {
				display: flex;
				align-items: center;
				padding: 10px 0;
				border-bottom: 1px solid #f5f5f5;

				&:last-child {
					border-bottom: none;
				}

				.radio-dot {
					width: 18px;
					height: 18px;
					border: 2px solid #ddd;
					border-radius: 50%;
					margin-right: 10px;
					flex-shrink: 0;

					&.checked {
						border-color: #1989fa;
						background: #1989fa;
						box-shadow: inset 0 0 0 3px #fff;
					}
				}

				.reason-text {
					font-size: 14px;
					color: #333;
				}
			}
		}

		.reason-textarea {
			width: 100%;
			min-height: 120px;
			font-size: 14px;
			color: #333;
			padding: 10px;
			border: 1px solid #eee;
			border-radius: 8px;
			background: #fafafa;
			box-sizing: border-box;
		}

		.char-count {
			text-align: right;
			font-size: 11px;
			color: #bbb;
			margin-top: 4px;
			display: block;
		}
	}

	.submit-wrap {
		margin-top: 24px;

		.submit-btn {
			width: 100%;
			height: 44px;
			line-height: 44px;
			background: #ff6b35;
			color: #fff;
			font-size: 16px;
			border-radius: 22px;
			border: none;
			text-align: center;

			&[disabled] {
				background: #ccc;
			}
		}
	}
}
</style>
