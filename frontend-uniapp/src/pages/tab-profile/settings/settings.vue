<template>
	<view>
		<van-nav-bar placeholder left-arrow :fixed="true" title="编辑资料" @click-left="onClickLeft">
			<template #right>
				<view class="save-btn" @click="saveInfo">
					保存
				</view>
			</template>
		</van-nav-bar>

		<!-- 头像区域 -->
		<view class="avatar-section">

			<view class="avatar-wrapper" @click="chooseAvatar">


				<view class="avatar-image">
					<van-image width="100" height="100" lazy-load round v-if="formData.avatarUrl"
						:src="formData.avatarUrl" />
					<view v-else class="avatar-placeholder">
						😊
					</view>
				</view>
				<view class="avatar-edit">
					📷
				</view>
			</view>
			<text class="avatar-hint">点击更换头像</text>
		</view>

		<!-- 表单区域 -->
		<view class="form-section">
			<van-cell title="昵称" :value="formData.nickname || '未填写'" is-link @click="openNickname" />

			<van-cell title="个性签名" :value="formData.introduction || '未填写'" is-link @click="openBio" />

			<van-cell title="性别" :value="genderText" is-link @click="showGender = true" />

			<van-cell title="生日" :value="formData.birthday || '未填写'" is-link @click="showBirthday = true" />

			<van-cell title="地区" :value="formData.region || '未填写'" is-link @click="showRegion = true" />
		</view>

		<!-- 标签区域 -->
		<view class="tag-section">
			<view class="tag-title">兴趣标签（最多5个）</view>
			<view class="tag-list">
				<view v-for="tag in tagList" :key="tag" class="tag-item" :class="{
					selected: selectedTags.includes(tag)
				}" @click="toggleTag(tag)">
					{{ tag }}
				</view>
			</view>
		</view>

		<!-- 手机号区域 -->
		<view class="form-section">
			<van-cell title="手机号" is-link :value="uInfo.phone || '未填写'" />
		</view>

		<!-- 危险操作区域 -->
		<view class="danger-section">
			<view class="danger-item" @click="handleLogout">
				退出登录
			</view>
		</view>

		<!-- 编辑昵称弹窗 -->
		<van-popup :show="showNickname" position="bottom" @close="showNickname = false">
			<view class="popup-box">
				<view class="popup-title">编辑昵称</view>

				<van-field v-model="tempValue" placeholder="请输入昵称" />

				<van-button type="primary" block @click="confirmNickname">
					确定
				</van-button>
			</view>
		</van-popup>

		<!-- 编辑个性签名弹窗 -->
		<van-popup :show="showBio" position="bottom" @close="showBio = false">
			<view class="popup-box">
				<view class="popup-title">个性签名</view>

				<van-field v-model="tempValue" type="textarea" rows="4" maxlength="100" show-word-limit
					placeholder="请输入个性签名" />

				<van-button type="primary" block @click="confirmBio">
					确定
				</van-button>
			</view>
		</van-popup>

		<!-- 编辑性别弹窗 -->
		<van-action-sheet :show="showGender" :actions="genderActions" @select="onGenderSelect"
			@close="showGender = false" />

		<!-- 编辑生日弹窗 -->
		<van-popup :show="showBirthday" position="bottom" @close="showBirthday = false">
			<van-date-picker title="选择生日" :min-date="new Date(1950, 0, 1)" :max-date="new Date()"
				@confirm="onBirthdayConfirm" @cancel="showBirthday = false" />
		</van-popup>

		<!-- 编辑地区弹窗 -->
		<van-popup :show="showRegion" position="bottom" @close="showRegion = false">
			<van-cascader title="请选择地区" :options="regionOptions" @finish="onRegionFinish" />
		</van-popup>
	</view>
</template>

<script setup lang="ts">
import env from '@/utils/env'
import { getToken, removeToken, clearAllStorage } from '@/utils/auth'
import { uploadImage } from '@/api/uploads';
import { userInfo, userPublicInfo, updateUserUserInfo, updateUserInterestTags } from '@/api/user'
import { useWebSocketStore } from '@/stores/websocket'
import { onShow } from '@dcloudio/uni-app';
import { showToast, showConfirmDialog } from 'vant';
import { computed, ref } from 'vue';
import { useCascaderAreaData } from '@vant/area-data';
//返回上一页
const onClickLeft = () => history.back();

const showNickname = ref(false)
const showBio = ref(false)
const showGender = ref(false)
const showBirthday = ref(false)
const showRegion = ref(false)
const loadFailed = ref(false)

const tempValue = ref('')

const genderText = computed(() => {
	if (formData.value.gender == 1) return '男'
	if (formData.value.gender == 2) return '女'
	return '未填写'
})

const openNickname = () => {
	tempValue.value = formData.value.nickname || ''
	showNickname.value = true
}

const confirmNickname = () => {
	formData.value.nickname = tempValue.value
	showNickname.value = false
}

const openBio = () => {
	tempValue.value = formData.value.introduction || ''
	showBio.value = true
}

const confirmBio = () => {
	formData.value.introduction = tempValue.value
	showBio.value = false
}

const genderActions = [
	{
		name: '男',
		value: 1
	},
	{
		name: '女',
		value: 2
	}
]

const onGenderSelect = (item: any) => {
	formData.value.gender = item.value
	showGender.value = false
}

const onBirthdayConfirm = (data: any) => {
	const values = data.selectedValues

	const year = String(values[0]).replace(/\D/g, '')
	const month = String(values[1]).replace(/\D/g, '').padStart(2, '0')
	const day = String(values[2]).replace(/\D/g, '').padStart(2, '0')
	formData.value.birthday = `${year}-${month}-${day}`

	showBirthday.value = false
}


const regionOptions = (() => {
	try {
		return useCascaderAreaData()
	} catch (e) {
		console.error('地区数据加载失败:', e)
		return []
	}
})()

const onRegionFinish = (data: any) => {
	formData.value.region = data.selectedOptions
		.map((item: any) => item.text)
		.join(' ')

	// 主动移除焦点（仅 H5 环境）
	// #ifdef H5
	if (document.activeElement instanceof HTMLElement) {
		document.activeElement.blur()
	}
	// #endif

	showRegion.value = false
}

// 选择头像
const chooseAvatar = () => {
	uni.chooseImage({
		count: 1,
		success: async (res: any) => {
			try {
				// H5
				const file = res.tempFiles?.[0]

				if (!file) {
					showToast('获取文件失败')
					return
				}

				// 上传
				const uploadRes = await uploadImage(file)

				if (uploadRes.code === 200) {
					formData.value.avatarUrl = uploadRes.data.url
					showToast('上传成功')
				}
			} catch (err) {
				console.error(err)
				showToast('上传失败')
			}
		}
	})
}

//选中的标签列表
const selectedTags = ref<string[]>([])

//标签列表
const tagList = ref([
	"🌶️ 川菜",
	"🥗 减脂餐",
	"🍳 家常菜",
	"🍞 烘焙",
	"🦐 海鲜",
	"🍰 甜品",
	"🍲 汤品",
	"🥘 粤菜",
	"🔥 湘菜",
	"🍝 西餐",
	"🍣 日料",
	"🥬 素食",
])

const toggleTag = (tag: string) => {
	const index = selectedTags.value.indexOf(tag)

	// 已选中 -> 取消
	if (index > -1) {
		selectedTags.value.splice(index, 1)
		return
	}

	// 最多5个
	if (selectedTags.value.length >= 5) {
		uni.showToast({
			title: '最多选择5个标签',
			icon: 'none'
		})
		return
	}

	// 选中
	selectedTags.value.push(tag)
}

//查询用户信息
onShow(() => {
	getUserInfo()
})
const baseUrl = env.BASE_URL
//用户id
const userId = ref(null)
//用户信息
const uInfo = ref({
	avatar: null,
	fansCount: 0,
	followCount: 0,
	introduction: null,
	likedCount: 0,
	nickname: "",
	phone: "",
	status: null,
	userId: null,
	workCount: 0,
	region: null,
	birthday: null,
	gender: null
})
// 获取用户信息
const getUserInfo = () => {
	userInfo().then(res => {
		if (res.code === 200) {
			userId.value = res.data.userId
			selectedTags.value = res.data.interestTags || []
			userPublicInfo(userId.value).then(res => {
				uInfo.value = res.data
				formData.value = {
					avatarUrl: res.data.avatar,
					nickname: res.data.nickname,
					introduction: res.data.introduction,
					gender: res.data.gender,
					birthday: res.data.birthday,
					region: res.data.region
				}
				loadFailed.value = false
			}).catch(err => {
				console.log('获取用户信息异常', err)
				showToast('获取用户资料失败，请刷新重试')
				loadFailed.value = true
			})
		} else {
			showToast('获取用户信息失败')
		}
	}).catch(err => {
		console.log('获取用户信息异常', err)
	})
}

//提交数据
const formData = ref<{
	avatarUrl: string | null;
	nickname: string | null;
	introduction: string | null;
	gender: number | null;
	birthday: string | null;
	region: string | null;
}>({
	avatarUrl: null,
	nickname: null,
	introduction: null,
	gender: null,
	birthday: null,
	region: null
})

// 保存用户信息
const saveInfo = () => {
	if (loadFailed.value) {
		showToast('用户资料未加载，请刷新重试')
		return
	}
	const { introduction, ...rest } = formData.value
	updateUserUserInfo({
		...rest,
		bio: introduction || ''
	}).then(res => {
		//保存兴趣
		updateUserInterestTags({ interestTags: selectedTags.value }).then(res => {
			if (res.code === 200) {
				showToast('保存成功')
				setTimeout(() => {
					uni.navigateBack()
				}, 1000)
			} else {
				showToast('保存失败')
			}
		}).catch(err => {
			console.log('保存兴趣异常', err)
		})
	}).catch(err => {
		console.log('保存用户信息异常', err)
	})
}

// 退出登录
const handleLogout = () => {
	showConfirmDialog({
		message: '确认退出登录？',
	}).then(() => {
		// 先断开 WebSocket 连接，避免退出后仍显示在线
		const wsStore = useWebSocketStore()
		wsStore.disconnect()
		removeToken()
		clearAllStorage()
		uni.reLaunch({ url: '/pages/login/login' })
	}).catch(() => {})
}
</script>

<style lang="scss" scoped>
.popup-box {
	padding: 30rpx;

	.popup-title {
		font-size: 32rpx;
		font-weight: 600;
		margin-bottom: 30rpx;
		text-align: center;
	}
}

.save-btn {
	font-size: 14px;
	color: #ff6b35;
	font-weight: 600;
}

.avatar-section {
	background: #fff;
	margin-top: 12px;
	padding: 24px 16px;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 10px;

	.avatar-wrapper {
		position: relative;


		.avatar-image {
			width: 100px;
			height: 100px;
			border-radius: 50%;
			overflow: hidden;
			background: rgba(255, 107, 53, 0.2);
			border: 3px solid #ff6b35;
		}

		.avatar-placeholder {
			width: 100px;
			height: 100px;
			border-radius: 50%;
			background: rgba(255, 107, 53, 0.2);
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 40px;
		}

		.avatar-edit {
			position: absolute;
			bottom: 0;
			right: -4px;
			width: 26px;
			height: 26px;
			background: #ff6b35;
			border-radius: 50%;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 13px;
			color: #fff;
			border: 2px solid #fff;
		}
	}

	.avatar-hint {
		font-size: 12px;
		color: #999;
	}
}

.form-section {
	background: #fff;
	margin-top: 12px;

}

.tag-section {
	background: #fff;
	margin-top: 12px;
	padding: 14px 16px;

	.tag-title {
		font-size: 14px;
		color: #333;
		margin-bottom: 10px;
	}

	.tag-list {
		display: flex;
		flex-wrap: wrap;
		gap: 8px;

		.tag-item {
			padding: 4px 12px;
			border-radius: 14px;
			font-size: 13px;
			border: 1px solid #e8e8e8;
			color: #666;
		}

		.tag-item.selected {
			background: #fff7e6;
			color: #fa8c16;
			border-color: #fa8c16;
		}
	}
}

.form-section {
	background: #fff;
	margin-top: 12px;
}

.danger-section {
	background: #fff;
	margin-top: 24px;

	.danger-item {
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 14px 16px;
		border-bottom: 1px solid #f5f5f5;
		font-size: 14px;
		color: #ff4d4f;
	}
}
</style>