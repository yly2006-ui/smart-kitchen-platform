<template>
	<view class="publish-page">
		<van-nav-bar title="发布公告" left-arrow fixed placeholder @click-left="goBack">
			<template #right>
				<text :class="['submit-btn', { disabled: !title.trim() }]" @click="submitNotice">发布</text>
			</template>
		</van-nav-bar>

		<view class="form-area">
			<view class="form-item">
				<input
					v-model="title"
					class="title-input"
					type="text"
					placeholder="请输入公告标题"
					:maxlength="30"
				/>
			</view>
			<view class="form-item">
				<textarea
					v-model="content"
					class="content-textarea"
					placeholder="请输入公告内容"
					:maxlength="500"
				/>
			</view>
		</view>
	</view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { createGroupNotice } from '@/api/messages'
import { showToast } from 'vant'

const groupId = ref<number>(0)
const title = ref('')
const content = ref('')

onLoad((options: any) => {
	groupId.value = Number(options.groupId) || 0
})

const goBack = () => {
	uni.navigateBack()
}

const submitNotice = async () => {
	if (!title.value.trim()) return
	try {
		await createGroupNotice(groupId.value, {
			title: title.value.trim(),
			content: content.value.trim() || undefined
		})
		showToast('发布成功')
		setTimeout(() => {
			uni.navigateBack()
		}, 500)
	} catch (e: any) {
		showToast(e?.message || '发布失败，请稍后重试')
	}
}
</script>

<style lang="scss" scoped>
.publish-page {
	min-height: 100vh;
	background: #f5f5f5;
}

.submit-btn {
	font-size: 14px;
	color: #ff6b35;
	padding: 0 4px;

	&.disabled {
		color: #ccc;
	}
}

.form-area {
	padding: 16px;

	.form-item {
		margin-bottom: 16px;

		.title-input {
			width: 100%;
			height: 48px;
			padding: 0 16px;
			font-size: 15px;
			background: #fafafa;
			border: 1px solid #eee;
			border-radius: 10px;
			box-sizing: border-box;
			outline: none;

			&:focus {
				border-color: #ff8957;
			}
		}

		.content-textarea {
			width: 100%;
			min-height: 160px;
			padding: 14px 16px;
			font-size: 14px;
			background: #fafafa;
			border: 1px solid #eee;
			border-radius: 10px;
			box-sizing: border-box;
			outline: none;
			line-height: 1.6;

			&:focus {
				border-color: #ff8957;
			}
		}
	}
}
</style>
