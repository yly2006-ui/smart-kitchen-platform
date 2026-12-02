<template>
	<view class="scroll-wrapper">
		<van-nav-bar placeholder left-arrow :fixed="true" title="举报详情" @click-left="onClickLeft"></van-nav-bar>

		<view class="scroll-inner">
			<view v-if="loading" class="loading-wrap">
				<van-loading size="24px" vertical>加载中...</van-loading>
			</view>

			<view v-else-if="error" class="error-wrap">
				<text class="error-text">加载失败</text>
				<button class="retry-btn" @click="fetchDetail">点击重试</button>
			</view>

			<view v-else class="detail-section">
				<view class="detail-card">
					<view class="row">
						<text class="label">举报编号</text>
						<text class="value">{{ detail.id }}</text>
					</view>
					<view class="row">
						<text class="label">举报对象</text>
						<text class="value">{{ targetTypeLabel(detail.targetType) }}</text>
					</view>
					<view class="row">
						<text class="label">对象ID</text>
						<text class="value">{{ detail.targetId }}</text>
					</view>
					<view class="row">
						<text class="label">举报原因</text>
						<view class="value-col">
							<text class="tag">{{ reasonTypeLabel(detail.reasonType) }}</text>
							<text class="reason-text" v-if="detail.reason">{{ detail.reason }}</text>
						</view>
					</view>
					<view class="row">
						<text class="label">处理状态</text>
						<text class="status-tag" :class="detail.status">{{ statusLabel(detail.status) }}</text>
					</view>
					<view class="row" v-if="detail.handleResult">
						<text class="label">处理结果</text>
						<text class="value result-text">{{ detail.handleResult }}</text>
					</view>
					<view class="row">
						<text class="label">提交时间</text>
						<text class="value">{{ formatDate(detail.createdAt) }}</text>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { reportDetail } from '@/api/reports';

const loading = ref(true);
const error = ref(false);
const detail = ref<any>({});

onLoad((options: any) => {
	const id = Number(options.id);
	if (id) {
		fetchDetail(id);
	}
});

const fetchDetail = async (id?: number) => {
	const targetId = id || detail.value.id;
	if (!targetId) return;

	loading.value = true;
	error.value = false;
	try {
		const res = await reportDetail(targetId);
		if (res.code === 200) {
			detail.value = res.data || {};
		} else {
			error.value = true;
		}
	} catch (e) {
		console.error('获取举报详情异常', e);
		error.value = true;
	} finally {
		loading.value = false;
	}
};

const onClickLeft = () => history.back();

const formatDate = (date: string) => {
	const d = new Date(date);
	const year = d.getFullYear();
	const month = String(d.getMonth() + 1).padStart(2, '0');
	const day = String(d.getDate()).padStart(2, '0');
	const hour = String(d.getHours()).padStart(2, '0');
	const minute = String(d.getMinutes()).padStart(2, '0');
	return `${year}-${month}-${day} ${hour}:${minute}`;
};

const targetTypeLabel = (type: string) => {
	const map: Record<string, string> = {
		recipe: '菜谱',
		feed: '动态',
		comment: '评论',
		user: '用户',
	};
	return map[type] || type;
};

const reasonTypeLabel = (type: string) => {
	const map: Record<string, string> = {
		spam: '垃圾广告',
		harassment: '人身攻击',
		fake: '不实信息',
		porn: '色情低俗',
		violence: '违法违规',
		copyright: '涉嫌侵权',
		other: '其他',
	};
	return map[type] || type;
};

const statusLabel = (status: string) => {
	const map: Record<string, string> = {
		pending: '待处理',
		processing: '处理中',
		resolved: '已处理',
		rejected: '已驳回',
	};
	return map[status] || status;
};
</script>

<style lang="scss" scoped>
.scroll-wrapper {
	height: 100vh;
	overflow-y: auto;
}

.scroll-inner {
	padding-right: 24rpx;
}

.loading-wrap {
	display: flex;
	justify-content: center;
	padding: 60px 0;
}

.error-wrap {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 60px 0;

	.error-text {
		font-size: 14px;
		color: #999;
		margin-bottom: 16px;
	}

	.retry-btn {
		padding: 8px 24px;
		font-size: 14px;
		color: #1989fa;
		background: #e6f7ff;
		border: none;
		border-radius: 16px;
	}
}

.detail-section {
	padding: 16px;
	padding-right: 16px;

	.detail-card {
		background: #fff;
		border-radius: 12px;
		padding: 16px;

		.row {
			display: flex;
			justify-content: space-between;
			align-items: flex-start;
			padding: 12px 0;
			border-bottom: 1px solid #f5f5f5;

			&:last-child {
				border-bottom: none;
			}

			.label {
				font-size: 13px;
				color: #999;
				flex-shrink: 0;
				margin-right: 12px;
			}

			.value {
				font-size: 14px;
				color: #333;
				text-align: right;
				word-break: break-all;
			}

			.value-col {
				flex: 1;
				text-align: right;

				.tag {
					display: inline-block;
					font-size: 11px;
					background: #f0f0f0;
					color: #666;
					padding: 2px 8px;
					border-radius: 4px;
				}

				.reason-text {
					display: block;
					font-size: 13px;
					color: #666;
					margin-top: 6px;
					line-height: 1.5;
				}
			}

			.result-text {
				flex: 1;
				text-align: right;
				line-height: 1.5;
			}

			.status-tag {
				font-size: 12px;
				padding: 4px 12px;
				border-radius: 10px;

				&.pending {
					background: #e6f7ff;
					color: #1890ff;
				}

				&.processing {
					background: #fff7e6;
					color: #fa8c16;
				}

				&.resolved {
					background: #f6ffed;
					color: #52c41a;
				}

				&.rejected {
					background: #fff2f0;
					color: #ff4d4f;
				}
			}
		}
	}
}
</style>
