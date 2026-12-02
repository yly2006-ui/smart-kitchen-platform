<template>
	<view class="register-container">

		<!-- 返回 -->
		<view class="nav-bar">
			<van-icon name="arrow-left" size="24" color="#ff6b35" @click="goLogin" />
		</view>

		<!-- 标题 -->
		<view class="header">
			<view class="title">创建账号</view>
			<view class="sub-title">
				注册码上智厨账号
			</view>
		</view>

		<!-- 注册卡片 -->
		<view class="register-card">

			<!-- 手机号 -->
			<view class="form-item">
				<input v-model="form.phone" type="number" placeholder="请输入手机号" class="input" />
			</view>

			<!-- 验证码 -->
			<view class="form-item code-box">
				<input v-model="form.code" placeholder="请输入验证码" class="input code-input" />
				<button class="code-btn" @click="getCode" :disabled="countdown > 0">
					{{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
				</button>
			</view>

			<!-- 昵称 -->
			<view class="form-item">
				<input v-model="form.nickname" placeholder="请输入昵称" class="input" />
			</view>

			<!-- 密码 -->
			<view class="form-item">
				<input v-model="form.password" type="password" placeholder="请输入密码" class="input" />
			</view>

			<!-- 确认密码 -->
			<view class="form-item">
				<input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" class="input" />
			</view>

			<!-- 注册按钮 -->
			<view class="form-item">
				<button class="register-btn" @click="debouncedRegister">注册</button>
			</view>

		</view>

		<view class="login-box">
			<text>已有账号？</text>
			<text class="login-link" @click="goLogin">
				立即登录
			</text>
		</view>

		<view class="forget-box">
			<text class="forget-link" @click="showResetPwd = true">
				忘记密码
			</text>
		</view>

		<!-- 重置密码弹窗 -->
		<view v-if="showResetPwd" class="popup-overlay" @click="showResetPwd = false">
			<view class="popup-card" @click.stop>
				<view class="popup-title">重置密码</view>

				<view class="form-item">
					<input v-model="resetForm.phone" maxlength="11" type="number" placeholder="请输入手机号" class="input" />
				</view>

				<view class="form-item">
					<input v-model="resetForm.password" type="password" placeholder="请输入新密码" class="input" />
				</view>

				<view class="form-item">
					<input v-model="resetForm.confirmPassword" type="password" placeholder="请再次输入新密码" class="input" />
				</view>

				<view class="form-item code-box">
					<input v-model="resetForm.code" placeholder="请输入验证码" class="input code-input" />
					<button class="code-btn" @click="getResetCode" :disabled="resetCountdown > 0">
						{{ resetCountdown > 0 ? `${resetCountdown}s` : '获取验证码' }}
					</button>
				</view>

				<view class="popup-btns">
					<button class="popup-btn cancel-btn" @click="showResetPwd = false">取消</button>
					<button class="popup-btn confirm-btn" @click="handleResetPassword">确认重置</button>
				</view>
			</view>
		</view>

	</view>

</template>

<script setup lang="ts">
import { register, resetPassword, sendVerifyCode } from '@/api/loginAndRegister'
import { showToast } from 'vant'
import { reactive, ref } from 'vue'

const form = reactive({
	phone: '',
	code: '',
	nickname: '',
	password: '',
	confirmPassword: ''
})

const countdown = ref(0)
let timer: number | null = null

// 获取验证码
const getCode = () => {
	if (!form.phone) {
		uni.showToast({
			title: '请输入手机号',
			icon: 'none'
		})
		return
	}

	if (form.phone.length !== 11) {
		uni.showToast({
			title: '请输入11位手机号',
			icon: 'none'
		})
		return
	}

	countdown.value = 60

	timer = setInterval(() => {
		countdown.value--

		if (countdown.value <= 0) {
			clearInterval(timer!)
			timer = null
		}
	}, 1000)

	// 调用发送验证码接口
	sendVerifyCode({
		phone: form.phone,
		scene: "register"
	}).then(res => {
		if (res.code === 200) {
			showToast('验证码已发送')
			form.code = res.data?.code || ''
		} else {
			showToast('验证码发送失败')
		}
	}).catch(err => {
		console.log('发送验证码异常', err)
	})
}

// 注册
const handleRegister = () => {
	if (!form.phone) {
		return uni.showToast({
			title: '请输入手机号',
			icon: 'none'
		})
	}

	if (form.phone.length !== 11) {
		return uni.showToast({
			title: '请输入11位手机号',
			icon: 'none'
		})
	}

	if (!form.code) {
		return uni.showToast({
			title: '请输入验证码',
			icon: 'none'
		})
	}

	if (!form.nickname) {
		return uni.showToast({
			title: '请输入昵称',
			icon: 'none'
		})
	}

	if (!form.password) {
		return uni.showToast({
			title: '请输入密码',
			icon: 'none'
		})
	}

	if (form.password.length < 6) {
		return uni.showToast({
			title: '密码不少于6位',
			icon: 'none'
		})
	}

	if (form.password != form.confirmPassword) {
		return uni.showToast({
			title: '两次密码输入不一致',
			icon: 'none'
		})
	}

	console.log('注册参数', form)

	// 调用注册接口
	register({
		phone: form.phone,
		code: form.code,
		nickname: form.nickname,
		password: form.password,
		confirmPassword: form.confirmPassword
	}).then(res => {
		if (res.code === 200) {
			showToast('注册成功')
			uni.redirectTo({
				url: '/pages/login/login'
			})
		} else {
			showToast('注册失败')
		}
	}).catch(err => {
		console.log('注册异常', err)
	})
}

// 防抖工具函数
function debounce<T extends (...args: any[]) => any>(fn: T, delay = 1000): T {
	let timer: ReturnType<typeof setTimeout> | null = null
	return ((...args: any[]) => {
		if (timer) clearTimeout(timer)
		timer = setTimeout(() => fn(...args), delay)
	}) as unknown as T
}
const debouncedRegister = debounce(handleRegister)

// 返回登录页
const goLogin = () => {
	uni.navigateBack()
}

// ========== 重置密码 ==========
const showResetPwd = ref(false)
const resetForm = reactive({
	phone: '',
	password: '',
	confirmPassword: '',
	code: ''
})
const resetCountdown = ref(0)
let resetTimer: number | null = null

const getResetCode = () => {
	if (!resetForm.phone) {
		uni.showToast({ title: '请输入手机号', icon: 'none' })
		return
	}

	if (resetForm.phone.length !== 11) {
		uni.showToast({ title: '请输入11位手机号', icon: 'none' })
		return
	}

	resetCountdown.value = 60
	resetTimer = setInterval(() => {
		resetCountdown.value--
		if (resetCountdown.value <= 0) {
			clearInterval(resetTimer!)
			resetTimer = null
		}
	}, 1000)

	sendVerifyCode({
		phone: resetForm.phone,
		scene: 'reset_password'
	}).then(res => {
		if (res.code === 200) {
			showToast('验证码已发送')
			resetForm.code = res.data?.code || ''
		} else {
			showToast('验证码发送失败')
		}
	}).catch(err => {
		console.log('发送验证码异常', err)
	})
}

const handleResetPassword = () => {
	if (!resetForm.phone) {
		return uni.showToast({ title: '请输入手机号', icon: 'none' })
	}
	if (resetForm.phone.length !== 11) {
		return uni.showToast({ title: '请输入11位手机号', icon: 'none' })
	}
	if (!resetForm.password) {
		return uni.showToast({ title: '请输入新密码', icon: 'none' })
	}
	if (resetForm.password.length < 6) {
		return uni.showToast({ title: '密码不少于6位', icon: 'none' })
	}
	if (resetForm.password !== resetForm.confirmPassword) {
		return uni.showToast({ title: '两次密码输入不一致', icon: 'none' })
	}
	if (!resetForm.code) {
		return uni.showToast({ title: '请输入验证码', icon: 'none' })
	}

	resetPassword({
		phone: resetForm.phone,
		password: resetForm.password,
		confirmPassword: resetForm.confirmPassword,
		code: resetForm.code
	}).then(res => {
		if (res.code === 200) {
			showToast('密码重置成功')
			showResetPwd.value = false
		} else {
			showToast(res.message || '重置失败')
		}
	}).catch(err => {
		console.log('重置密码异常', err)
	})
}
</script>

<style lang="scss" scoped>
.register-container {
	min-height: 100vh;
	background: #ffffff;
	padding: 40rpx;
	box-sizing: border-box;
}

.nav-bar {
	height: 80rpx;
	display: flex;
	align-items: center;
}

.header {
	text-align: center;
	margin-top: 20rpx;
	margin-bottom: 40rpx;
}

.title {
	font-size: 42rpx;
	font-weight: 700;
	color: #333;
}

.sub-title {
	margin-top: 10rpx;
	font-size: 24rpx;
	color: #999;
}

.register-card {
	background: #fff;

	border-radius: 24rpx;

	padding: 40rpx;

	box-shadow:
		0 8rpx 20rpx rgba(0, 0, 0, 0.05);
}

.form-item {
	margin-bottom: 30rpx;
}

.input {
	width: 100%;

	height: 90rpx;

	padding: 0 24rpx;

	font-size: 28rpx;

	box-sizing: border-box;

	background: #f5f5f5;

	border-radius: 16rpx;

	border: 1rpx solid transparent;
}

.input:focus {
	background: #fff;

	border-color: #ff6b35;
}

.code-box {
	display: flex;
	gap: 20rpx;
}

.code-input {
	flex: 1;
}

.code-btn {
	width: 180rpx;

	height: 90rpx;

	line-height: 90rpx;

	margin: 0;

	font-size: 26rpx;

	border-radius: 16rpx;

	background: #fff;

	border: 1rpx solid #ff6b35;

	color: #ff6b35;
}

.code-btn[disabled] {
	background: #f5f5f5;
	color: #999;
	border-color: #ddd;
}

.register-btn {
	margin-top: 20rpx;

	height: 96rpx;

	line-height: 96rpx;

	border-radius: 48rpx;

	font-size: 32rpx;

	font-weight: 700;

	color: #fff;

	background: linear-gradient(135deg,
			#ff6b35,
			#ff8c42);

	box-shadow:
		0 8rpx 20rpx rgba(255, 107, 53, 0.25);

	border: none;
}

.register-btn:active {
	transform: scale(0.98);
}

.login-box {
	margin-top: 40rpx;

	text-align: center;

	font-size: 28rpx;

	color: #999;
}

.login-link {
	margin-left: 8rpx;

	color: #ff6b35;

	font-weight: 600;
}

.forget-box {
	margin-top: 20rpx;
	text-align: center;
}

.forget-link {
	font-size: 28rpx;
	color: #999;
}

/* ========== 重置密码弹窗 ========== */
.popup-overlay {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.5);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 999;
}

.popup-card {
	width: 600rpx;
	background: #fff;
	border-radius: 24rpx;
	padding: 40rpx;
	box-shadow: 0 8rpx 30rpx rgba(0, 0, 0, 0.12);
}

.popup-title {
	font-size: 36rpx;
	font-weight: 700;
	color: #333;
	text-align: center;
	margin-bottom: 36rpx;
}

.popup-btns {
	display: flex;
	gap: 20rpx;
	margin-top: 10rpx;
}

.popup-btn {
	flex: 1;
	height: 88rpx;
	line-height: 88rpx;
	border-radius: 44rpx;
	font-size: 28rpx;
	font-weight: 600;
	border: none;
}

.cancel-btn {
	background: #f5f5f5;
	color: #666;
}

.confirm-btn {
	background: linear-gradient(135deg, #ff6b35, #ff8c42);
	color: #fff;
	box-shadow: 0 8rpx 20rpx rgba(255, 107, 53, 0.25);
}

.confirm-btn:active {
	transform: scale(0.98);
}
</style>