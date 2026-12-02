<template>
	<van-popup v-model:show="show" position="bottom" round :close-on-click-overlay="true" @closed="resetForm">
		<view class="popup-container">
			<view class="popup-header">
				<text class="cancel" @click="handleCancel">取消</text>
				<text class="title">新建群组</text>
				<text class="confirm" @click="debouncedSubmit">创建</text>
			</view>

			<view class="popup-body">
				<!-- 群组名称 -->
				<view class="form-group">
					<view class="form-label">
						群组名称
						<text class="required">*</text>
					</view>
					<van-field v-model="formData.name" placeholder="请输入群组名称" :border="true" />
				</view>

				<!-- 群组图标 -->
				<view class="form-group">
					<view class="form-label">群组图标</view>
					<view class="icon-selector">
						<view
							:class="['icon-option', { 'selected': item === formData.icon }]"
							v-for="item in iconList"
							:key="item"
							@click="formData.icon = item"
						>
							{{ item }}
						</view>
					</view>
				</view>

				<!-- 图标颜色 -->
				<view class="form-group">
					<view class="form-label">图标颜色</view>
					<view class="color-selector">
						<view
							:class="['color-option', { 'selected': item === formData.color }]"
							:style="{ backgroundColor: item }"
							v-for="item in colorList"
							:key="item"
							@click="formData.color = item"
						/>
					</view>
				</view>

				<!-- 预览 -->
				<view class="form-group">
					<view class="form-label">效果预览</view>
					<view class="preview-row">
						<view
							class="avatar group"
							:style="{ backgroundColor: formData.color || '#ff6b35' }"
						>
							{{ formData.icon || '👥' }}
						</view>
						<text class="preview-name">{{ formData.name || '群组名称' }}</text>
					</view>
				</view>
			</view>

			<!-- 安全区域占位 -->
			<view class="safe-bottom" />
		</view>
	</van-popup>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { showToast } from 'vant'
import { createGroup } from '@/api/messages'

const show = defineModel<boolean>()

const emit = defineEmits(['success'])

// 图标列表
const iconList = ref([
	'🌶️',
	'🍗',
	'🧁',
	'🥗',
	'🔥',
	'🍜',
	'🍰',
	'🍲',
	'🍣',
	'🍖',
	'🍱',
	'🥟',
	'🫕',
	'🥪',
	'🍕',
	'🍔',
])

// 颜色列表
const colorList = ref([
	'#fff1f0',
	'#fff7e6',
	'#f9f0ff',
	'#f6ffed',
	'#e6f7ff',
	'#e6fffb',
	'#fff0f6',
	'#fffbe6',
])

// 表单数据
const formData = reactive({
	name: '',
	icon: '👥',
	color: '#ff6b35',
})

// 重置表单
const resetForm = () => {
	formData.name = ''
	formData.icon = '👥'
	formData.color = '#ff6b35'
}

// 取消
const handleCancel = () => {
	show.value = false
}

// 提交
const handleSubmit = async () => {
	if (!formData.name.trim()) {
		showToast({ message: '请输入群组名称', icon: 'none' })
		return
	}
	try {
		await createGroup({
			name: formData.name.trim(),
			icon: formData.icon,
			color: formData.color,
		})
		showToast({ message: '群组创建成功', icon: 'success' })
		emit('success')
		show.value = false
	} catch {
		// request 内部已 toast 错误信息
	}
}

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
.popup-container {
	padding: 0 16px;
	box-sizing: border-box;
	max-height: 75vh;
	overflow-y: auto;
	overflow-x: hidden;
}

.popup-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 16px 0;

	.cancel {
		font-size: 15px;
		color: #999;
	}

	.title {
		font-size: 16px;
		font-weight: 600;
		color: #333;
	}

	.confirm {
		font-size: 15px;
		color: #ff6b35;
		font-weight: 600;
	}
}

.popup-body {
	display: flex;
	flex-direction: column;
	gap: 20px;
}

.form-group {
	.form-label {
		font-size: 14px;
		color: #333;
		margin-bottom: 10px;
		display: flex;
		align-items: center;
		gap: 4px;
		font-weight: 500;

		.required {
			color: #ff4d4f;
		}
	}
}

.icon-selector {
	display: grid;
	grid-template-columns: repeat(8, 1fr);
	gap: 6px;

	.icon-option {
		aspect-ratio: 1;
		border-radius: 10px;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 20px;
		border: 2px solid transparent;
		transition: all 0.2s;
	}

	.icon-option.selected {
		border-color: #ff6b35;
		background: #fff7e6;
	}
}

.color-selector {
	display: flex;
	gap: 10px;
	flex-wrap: wrap;

	.color-option {
		width: 36px;
		height: 36px;
		border-radius: 8px;
		border: 2px solid transparent;
		transition: all 0.2s;
	}

	.color-option.selected {
		border-color: #333;
		box-shadow: 0 0 0 2px #fff, 0 0 0 4px #333;
	}
}

.preview-row {
	display: flex;
	align-items: center;
	gap: 12px;
	padding: 14px 16px;
	background: #f8f8f8;
	border-radius: 10px;

	.avatar {
		width: 48px;
		height: 48px;
		border-radius: 12px;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 22px;
		flex-shrink: 0;
	}

	.preview-name {
		font-size: 15px;
		font-weight: 500;
		color: #333;
	}
}

.safe-bottom {
	height: 34px;
}
</style>
