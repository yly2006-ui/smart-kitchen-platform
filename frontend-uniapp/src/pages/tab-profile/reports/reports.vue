<template>
	<view>
		<van-nav-bar placeholder left-arrow :fixed="true" title="我的举报" @click-left="onClickLeft"></van-nav-bar>
		<view class="list-section">
			<van-empty v-if="!loading && reportList.length === 0" description="暂无举报记录" />
			<view class="report-card" v-for="item in reportList" :key="item.id">
				<view class="top">
					<text class="target-type">
						<text class="icon">{{ targetTypeIcon(item.targetType) }}</text>
						{{ targetTypeLabel(item.targetType) }}
					</text>
					<text class="status-tag pending" v-if="item.status == 'pending'">待处理</text>
					<text class="status-tag processing" v-if="item.status == 'processing'">处理中</text>
					<text class="status-tag resolved" v-if="item.status == 'resolved'">已处理</text>
					<text class="status-tag rejected" v-if="item.status == 'rejected'">已驳回</text>
				</view>
				<view class="reason-type">
					<text class="tag">{{ reasonTypeLabel(item.reasonType) }}</text>
				</view>
				<view class="reason" v-if="item.reason">{{ item.reason }}</view>
				<view class="reporter" v-if="item.reporterNickname">
					<text class="label">举报人：</text>
					<text class="name">{{ item.reporterNickname }}</text>
				</view>
				<view class="time">{{ formatDate(item.createdAt) }}</view>
				<view class="reply" v-if="item.handleResult">
					<view class="reply-content">
						<text class="label">处理结果：</text>
						<text class="text">{{ item.handleResult }}</text>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { myReports } from '@/api/reports';
import { onShow } from '@dcloudio/uni-app';

onShow(() => {
	getReportList();
});

const loading = ref(false);
const reportList = ref<any[]>([]);

const getReportList = async () => {
	loading.value = true;
	try {
		const res = await myReports();
		if (res.code === 200) {
			reportList.value = res.data.items || [];
		}
	} catch (e) {
		console.error('获取举报列表异常', e);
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
		post: '动态',
		comment: '评论',
		user: '用户',
	};
	return map[type] || type;
};

const targetTypeIcon = (type: string) => {
	const map: Record<string, string> = {
		recipe: '📖',
		feed: '📸',
		post: '📸',
		comment: '💬',
		user: '👤',
	};
	return map[type] || '📌';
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
</script>

<style lang="scss" scoped>
.list-section {
	padding: 16px;

	.report-card {
		background: #fff;
		border-radius: 12px;
		padding: 14px;
		margin-bottom: 10px;

		.top {
			display: flex;
			justify-content: space-between;
			align-items: center;
			margin-bottom: 8px;

			.target-type {
				font-size: 13px;
				font-weight: 600;
				color: #333;

				.icon {
					margin-right: 4px;
				}
			}

			.status-tag {
				font-size: 11px;
				padding: 2px 10px;
				border-radius: 10px;
			}

			.status-tag.pending {
				background: #e6f7ff;
				color: #1890ff;
			}

			.status-tag.resolved {
				background: #f6ffed;
				color: #52c41a;
			}

			.status-tag.processing {
				background: #fff7e6;
				color: #fa8c16;
			}

			.status-tag.rejected {
				background: #fff2f0;
				color: #ff4d4f;
			}
		}

		.reason-type {
			margin-bottom: 6px;

			.tag {
				font-size: 11px;
				background: #f0f0f0;
				color: #666;
				padding: 2px 8px;
				border-radius: 4px;
			}
		}

		.reason {
			font-size: 13px;
			color: #666;
			line-height: 1.5;
			display: -webkit-box;
			-webkit-line-clamp: 2;
			-webkit-box-orient: vertical;
			overflow: hidden;
		}

		.reporter {
			font-size: 12px;
			color: #999;
			margin-top: 4px;

			.label {
				color: #999;
			}

			.name {
				color: #333;
				font-weight: 500;
			}
		}

		.time {
			font-size: 11px;
			color: #bbb;
			margin-top: 6px;
		}

		.reply {
			background: #f8f8f8;
			border-radius: 6px;
			padding: 8px 10px;
			margin-top: 8px;

			.reply-content {
				display: flex;
				flex-wrap: wrap;
				align-items: flex-start;
				gap: 4px;

				.label {
					color: #ff6b35;
					font-weight: 600;
					font-size: 12px;
					flex-shrink: 0;
				}

				.text {
					font-size: 12px;
					color: #666;
					flex: 1;
					min-width: 0;
					word-break: break-all;
					line-height: 1.5;
				}
			}
		}
	}
}
</style>
