<template>
	<view>
		<van-nav-bar placeholder left-arrow :fixed="true" title="问题反馈" @click-left="onClickLeft"></van-nav-bar>
		<view class="form-section">
			<!-- 反馈类型 -->
			<view class="form-group">
				<view class="form-label">
					反馈类型
					<text class="req">*</text>
				</view>
				<view class="form-select" @click="showTypePicker = true">
					<text :class="['select-text', { placeholder: !selectedTypeLabel }]">
						{{ selectedTypeLabel || '请选择反馈类型' }}
					</text>
					<text class="select-arrow">▼</text>
				</view>
			</view>
			<!-- 问题描述  -->
			<view class="form-group">
				<view class="form-label">
					问题描述
					<text class="req">*</text>
				</view>
				<textarea v-model="formData.content" class="form-textarea"
					placeholder="请详细描述您遇到的问题或建议，以便我们更好地为您解决"></textarea>
			</view>
			<!-- 上传截图 -->
			<view class="form-group">
				<view class="form-label">
					上传截图
					<text class="req">*</text>
				</view>

				<view class="upload-area" @click="triggerUpload">
					<view class="icon">📷</view>
					<text class="text">点击上传截图</text>
					<text class="hint">最多上传4张，支持JPG/PNG</text>
				</view>
				<view class="uploaded-images">
					<view class="img-item" v-for="(img, index) in uploadedImages" :key="img.id">
						<image class="preview-img" :src="img.url" mode="aspectFill" />
						<text class="del" @click.stop="removeImage(index)">×</text>
					</view>
				</view>
			</view>
			<!-- 联系方式 -->
			<view class="form-group">
				<view class="form-label">
					联系方式
				</view>
				<input v-model="formData.contact" class="form-input" placeholder="手机号/邮箱（选填，方便我们联系您）">
			</view>
		</view>
		<van-action-sheet
			v-model:show="showTypePicker"
			:actions="typeOptions"
			cancel-text="取消"
			close-on-click-action
			@select="onTypeSelect"
		/>
		<button class="submit-btn" @click="debouncedSubmitFeedback">提交反馈</button>
		<view class="history-section">
			<view class="history-title">反馈记录</view>
			<view class="history-card" v-for="item in feedbackList" :key="item.id">
				<view class="top">
					<text class="type" v-if="item.type == 'suggestion'">功能建议</text>
					<text class="type" v-if="item.type == 'bug'">功能异常</text>
					<text class="type" v-if="item.type == 'experience'">体验问题</text>
					<text class="type" v-if="item.type == 'report'">内容举报</text>
					<text class="type" v-if="item.type == 'other'">其他</text>
					<text class="status-tag processing" v-if="item.status == 'processing'">处理中</text>
					<text class="status-tag resolved" v-if="item.status == 'resolved'">已处理</text>
				</view>
				<view class="content">{{ item.content }}</view>
				<view class="time">{{ formatDate(item.createdAt) }}</view>
				<view class="reply" v-if="item.replyContent">
					<text class="label">回复：</text>
					{{ item.replyContent }}
				</view>
			</view>
		</view>
	</view>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue';
import { uploadImage } from '@/api/uploads';
import { createFeedback, feedbacks } from '@/api/feedbacks';
import { onShow } from '@dcloudio/uni-app';

onShow(() => {
	getFeedbackList();
})
//反馈类型选择器
const showTypePicker = ref(false);
const typeOptions = [
	{ name: '功能异常', value: 'bug' },
	{ name: '体验问题', value: 'experience' },
	{ name: '内容举报', value: 'report' },
	{ name: '功能建议', value: 'suggestion' },
	{ name: '其他', value: 'other' },
];
const selectedTypeLabel = computed(() => {
	const opt = typeOptions.find(o => o.value === formData.type);
	return opt ? opt.name : '';
});
const onTypeSelect = (item: { name: string; value: string }) => {
	formData.type = item.value;
	showTypePicker.value = false;
};

//格式化时间
const formatDate = (date: string) => {
	const dateObj = new Date(date);
	const year = dateObj.getFullYear();
	const month = String(dateObj.getMonth() + 1).padStart(2, '0');
	const day = String(dateObj.getDate()).padStart(2, '0');
	const hour = String(dateObj.getHours()).padStart(2, '0');
	const minute = String(dateObj.getMinutes()).padStart(2, '0');
	const second = String(dateObj.getSeconds()).padStart(2, '0');
	return `${year}-${month}-${day} ${hour}:${minute}:${second}`;
};
//返回上一页
const onClickLeft = () => history.back();

//提交表单
const formData = reactive({
	type: '',//反馈类型
	content: '',//问题描述
	mediaIds: [] as (number | string)[],//图片id
	contact: '',//联系方式
})


//提交反馈
const submitFeedback = async () => { 
	// 校验表单
	if (!formData.type || !formData.content || formData.mediaIds.length === 0) {
		uni.showToast({ title: '请填写完整信息', icon: 'none' });
		return;
	}
	// 提交反馈
	const res = await createFeedback(formData);
	if (res.code === 200) {
		uni.showToast({ title: '反馈提交成功', icon: 'success' });
		// 清空表单
		formData.type = '';
		formData.content = '';
		formData.mediaIds = [];
		formData.contact = '';
		// 清空上传的图片
		uploadedImages.value = [];
		formData.mediaIds = [];
		// 刷新反馈列表
		getFeedbackList();
	} else {
		uni.showToast({ title: res.message || '反馈提交失败', icon: 'none' });
	}
};

// 上传成功后的图片列表
const uploadedImages = ref<{ id: number | string; url: string }[]>([]);

const triggerUpload = () => {
	const remain = 4 - uploadedImages.value.length;
	if (remain <= 0) {
		uni.showToast({ title: '最多上传4张图片', icon: 'none' });
		return;
	}

	uni.chooseImage({
		count: remain,
		sizeType: ['original', 'compressed'],
		sourceType: ['album', 'camera'],
		success: async (res) => {
			// 明确告诉 TS 它是数组
			const files = res.tempFiles as File[];

			for (const file of files) {
				try {
					const uploadRes = await uploadImage(file);
					if (uploadRes.code === 200) {
						uploadedImages.value.push({
							id: uploadRes.data.id,
							url: uploadRes.data.url,
						});
						formData.mediaIds.push(uploadRes.data.id);
					} else {
						uni.showToast({ title: uploadRes.message || '上传失败', icon: 'none' });
					}
				} catch (err) {
					console.error(err);
					uni.showToast({ title: '图片上传异常', icon: 'none' });
				}
			}
		},
	});
};
const removeImage = (index: number) => {
	const img = uploadedImages.value[index];

	uploadedImages.value.splice(index, 1);

	const mediaIndex = formData.mediaIds.findIndex(
		(id) => id === img.id
	);

	if (mediaIndex > -1) {
		formData.mediaIds.splice(mediaIndex, 1);
	}
};

//反馈列表
const feedbackList = ref([
	{
		contact: null,
		content: "",
		createdAt: "",
		id: 25,
		mediaIds: null,
		repliedAt: null,
		replyContent: null,
		status: "",
		type: "",
		userId: null,
		userNickname: ""
	}
]);
// 防抖工具函数
function debounce<T extends (...args: any[]) => any>(fn: T, delay = 1000): T {
	let timer: ReturnType<typeof setTimeout> | null = null
	return ((...args: any[]) => {
		if (timer) clearTimeout(timer)
		timer = setTimeout(() => fn(...args), delay)
	}) as unknown as T
}
const debouncedSubmitFeedback = debounce(submitFeedback)

//获取反馈列表
const getFeedbackList = async () => {
	const res = await feedbacks();
	if (res.code === 200) {
		feedbackList.value = res.data.items;
	}
};
</script>

<style lang="scss" scoped>
.form-section {
	background: #fff;
	margin: 12px 16px;
	border-radius: 12px;
	padding: 16px;

	.form-group {
		margin-bottom: 16px;

		.form-label {
			font-size: 14px;
			font-weight: 600;
			color: #333;
			margin-bottom: 8px;
			display: flex;
			align-items: center;
			gap: 4px;

			.req {
				color: #ff4d4f;
			}
		}

		.upload-area {
			border: 2px dashed #e0e0e0;
			border-radius: 8px;
			padding: 20px;
			text-align: center;
			color: #999;

			.icon {
				font-size: 32px;
				margin-bottom: 6px;
			}

			.text {
				font-size: 13px;
			}

			.hint {
				font-size: 11px;
				color: #bbb;
				margin-top: 4px;
			}
		}

		.uploaded-images {
			display: flex;
			gap: 8px;
			margin-top: 10px;
			flex-wrap: wrap;

			.preview-img {
				width: 100%;
				height: 100%;
				display: block;
			}

			.img-item {
				width: 70px;
				height: 70px;
				position: relative;
				border-radius: 6px;
				display: flex;
				align-items: center;
				justify-content: center;
				font-size: 24px;

				.del {
					position: absolute;
					top: -4px;
					right: -4px;
					width: 18px;
					height: 18px;
					background: #ff4d4f;
					color: #fff;
					border-radius:
						50%;
					font-size: 10px;
					display: flex;
					align-items: center;
					justify-content: center;
				}
			}
		}

		.form-input {
			width: 100%;
			box-sizing: border-box;
			height: 44px;
			padding: 0 12px;
			border: 1px solid #e8e8e8;
			border-radius: 8px;
			font-size: 14px;
			outline: none;
			line-height: 44px;
			transition: border-color 0.2s;

			&:focus {
				border-color: #ff6b35;
			}
		}

		.form-textarea {
			width: 100%;
			padding: 10px 12px;
			border: 1px solid #e8e8e8;
			border-radius: 8px;
			font-size: 14px;
			outline: none;
			resize: none;
			height: 120px;
			transition: border-color 0.2s;

			&:focus {
				border-color: #ff6b35;
			}
		}

		.form-select {
			display: flex;
			align-items: center;
			justify-content: space-between;
			width: 100%;
			height: 44px;
			padding: 0 12px;
			border: 1px solid #e8e8e8;
			border-radius: 8px;
			font-size: 14px;
			box-sizing: border-box;
			transition: border-color 0.2s;

			&:active {
				border-color: #ff6b35;
			}

			.select-text {
				color: #333;

				&.placeholder {
					color: #999;
				}
			}

			.select-arrow {
				font-size: 10px;
				color: #999;
				margin-left: 8px;
			}
		}
	}


}

.submit-btn {
	display: block;
	text-wrap: nowrap;
	width: calc(100% - 32px);
	margin: 20px 16px;
	padding: 0 14px;
	height: 50px;
	line-height: 50px;
	box-sizing: border-box;
	background: linear-gradient(135deg, #ff6b35, #ff8f5e);
	color: #fff;
	border: none;
	border-radius: 24px;
	font-size: 16px;
	font-weight: 600;
	text-align: center;
	cursor: pointer;
}

.history-section {
	padding: 0 16px 16px;

	.history-title {
		font-size: 15px;
		font-weight: 600;
		color: #333;
		margin-bottom: 12px;
	}

	.history-card {
		background: #fff;
		border-radius: 12px;
		padding: 14px;
		margin-bottom: 10px;

		.top {
			display: flex;
			justify-content: space-between;
			align-items: center;
			margin-bottom: 8px;

			.type {
				font-size: 13px;
				font-weight: 600;
				color: #333;
			}

			.status-tag {
				font-size: 11px;
				padding: 2px 10px;
				border-radius: 10px;
			}

			.status-tag.resolved {
				background: #f6ffed;
				color: #52c41a;
			}

			.status-tag.processing {
				background: #fff7e6;
				color: #fa8c16;
			}
		}

		.content {
			background-color: #fff;
			font-size: 13px;
			color: #666;
			line-height: 1.5;
			display: -webkit-box;
			-webkit-line-clamp: 2;
			-webkit-box-orient: vertical;
			overflow: hidden;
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
			font-size: 12px;
			color: #666;

			.label {
				color: #ff6b35;
				font-weight: 600;
				margin-right: 4px;
			}
		}
	}
}
</style>

<style lang="scss">
/* 反馈类型 action-sheet 弹层样式 — 与表单输入框视觉统一 */
.van-action-sheet {
	.van-action-sheet__content {
		border-radius: 12px 12px 0 0 !important;
	}

	.van-action-sheet__item {
		height: 48px !important;
		line-height: 48px !important;
		font-size: 15px !important;
		color: #333 !important;
	}

	.van-action-sheet__cancel {
		font-size: 15px !important;
		color: #666 !important;
		height: 48px !important;
		line-height: 48px !important;
	}

	/* 选中状态高亮 */
	.van-action-sheet__item--active {
		color: #ff6b35 !important;
		font-weight: 500 !important;
	}
}
</style>