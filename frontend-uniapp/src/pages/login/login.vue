<template>
  <view class="login-container">
    <!-- 返回 -->
    <view class="nav-bar">
      <van-icon name="arrow-left" size="24" color="#ff6b35" @click="goBack" />
    </view>

    <!-- Logo + 欢迎语 -->
    <view class="header">
      <view class="title">欢迎回来</view>
      <view class="sub-title">登录码上智厨账号</view>
      <view class="welcome-card">🍳 发现美食 · 分享生活</view>
    </view>

    <!-- 登录卡片 -->
    <view class="login-card">
      <!-- 登录方式 Tab -->
      <view class="login-tabs">
        <view
          class="tab"
          :class="{ active: loginMode === 'password' }"
          @click="switchLoginMode('password')"
        >
          密码登录
        </view>
        <view
          class="tab"
          :class="{ active: loginMode === 'code' }"
          @click="switchLoginMode('code')"
        >
          验证码登录
        </view>
        <view class="tab-slider" :style="sliderStyle"></view>
      </view>

      <!-- 表单 -->
      <view class="form-area">
        <view class="form-item">
          <input
            v-model="form.phone"
            maxlength="11"
            type="number"
            placeholder="请输入手机号"
            class="input"
          />
        </view>

        <transition name="fade">
          <view class="form-item" v-if="loginMode === 'password'">
            <input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              class="input"
            />
          </view>
        </transition>

        <transition name="fade">
          <view class="form-item code-box" v-if="loginMode === 'code'">
            <input
              v-model="form.code"
              type="text"
              placeholder="请输入验证码"
              class="input code-input"
            />
            <button class="code-btn" @click="getCode" :disabled="countdown > 0">
              {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
            </button>
          </view>
        </transition>

        <button class="login-btn" :loading="loginLoading" @click="debouncedLogin">
          {{ loginLoading ? '登录中...' : '立即登录' }}
        </button>
      </view>
    </view>

    <!-- 注册与忘记密码 -->
    <view class="register-box">
      <text>还没有账号？</text>
      <text class="register-link" @click="goRegister">立即注册</text>
    </view>

    <view class="forget-box">
      <text class="forget-link" @click="showResetPwd = true">忘记密码</text>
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
import { login, resetPassword, sendVerifyCode } from '@/api/loginAndRegister'
import { userInfo } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { setToken } from '@/utils/auth'
import { showToast } from 'vant'
import { reactive, ref, computed } from 'vue'

const loginLoading = ref(false)
const loginMode = ref<'password' | 'code'>('password')
const form = reactive({ phone: '', password: '', code: '' })
const countdown = ref(0)
let timer: number | null = null

// 登录切换 Tab 滑块样式
const sliderStyle = computed(() => ({
  transform: loginMode.value === 'password' ? 'translateX(0%)' : 'translateX(100%)'
}))

const switchLoginMode = (mode?: 'password' | 'code') => {
  if (mode) loginMode.value = mode
  else loginMode.value = loginMode.value === 'password' ? 'code' : 'password'

  // 清空对应字段
  if (loginMode.value === 'password') form.code = ''
  else form.password = ''
}

// 获取验证码
const getCode = () => {
  if (!form.phone) return uni.showToast({ title: '请输入手机号', icon: 'none' })
  if (form.phone.length !== 11) return uni.showToast({ title: '请输入11位手机号', icon: 'none' })

  countdown.value = 60
  timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0 && timer) {
      clearInterval(timer)
      timer = null
    }
  }, 1000)

  sendVerifyCode({ phone: form.phone, scene: 'login' })
    .then(res => {
      if (res.code === 200) {
        showToast('验证码已发送')
        form.code = res.data?.code || ''
      } else showToast('验证码发送失败')
    })
    .catch(err => console.log('发送验证码异常', err))
}

// 登录
const handleLogin = () => {
  if (!form.phone) return uni.showToast({ title: '请输入手机号', icon: 'none' })
  if (form.phone.length !== 11) return uni.showToast({ title: '请输入11位手机号', icon: 'none' })
  if (loginMode.value === 'password' && !form.password) return uni.showToast({ title: '请输入密码', icon: 'none' })
  if (loginMode.value === 'code' && !form.code) return uni.showToast({ title: '请输入验证码', icon: 'none' })

  const loginData: Record<string, string> = { phone: form.phone }
  if (loginMode.value === 'password') loginData.password = form.password
  else loginData.code = form.code

  login(loginData)
    .then(res => {
      if (res.code === 200) {
        const token = res.data.accessToken
        setToken(token)

        const userStore = useUserStore()
        userStore.setToken(token)
        userInfo()
          .then(infoRes => {
            if (infoRes.code === 200 && infoRes.data?.userId) {
              userStore.setUserId(infoRes.data.userId)
              userStore.userInfo = infoRes.data
            }
          })
          .catch(err => console.log('获取用户信息异常', err))

        showToast('登录成功')
        uni.switchTab({ url: '/pages/index/index' })
      } else showToast('登录失败')
    })
    .catch(err => console.log('登录异常', err))
}

// 防抖工具函数
function debounce<T extends (...args: any[]) => any>(fn: T, delay = 1000): T {
  let timer: ReturnType<typeof setTimeout> | null = null
  return ((...args: any[]) => {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => fn(...args), delay)
  }) as unknown as T
}
const debouncedLogin = debounce(handleLogin)

// 注册 & 返回
const goRegister = () => uni.navigateTo({ url: '/pages/register/register' })
const goBack = () => {
  const pages = getCurrentPages()
  if (pages.length > 1) uni.navigateBack()
  else uni.switchTab({ url: '/pages/index/index' })
}

// ========== 重置密码 ==========
const showResetPwd = ref(false)
const resetForm = reactive({ phone: '', password: '', confirmPassword: '', code: '' })
const resetCountdown = ref(0)
let resetTimer: number | null = null

const getResetCode = () => {
  if (!resetForm.phone) return uni.showToast({ title: '请输入手机号', icon: 'none' })
  if (resetForm.phone.length !== 11) return uni.showToast({ title: '请输入11位手机号', icon: 'none' })

  resetCountdown.value = 60
  resetTimer = setInterval(() => {
    resetCountdown.value--
    if (resetCountdown.value <= 0 && resetTimer) {
      clearInterval(resetTimer)
      resetTimer = null
    }
  }, 1000)

  sendVerifyCode({ phone: resetForm.phone, scene: 'reset_password' })
    .then(res => {
      if (res.code === 200) {
        showToast('验证码已发送')
        resetForm.code = res.data?.code || ''
      } else showToast('验证码发送失败')
    })
    .catch(err => console.log('发送验证码异常', err))
}

const handleResetPassword = () => {
  if (!resetForm.phone) return uni.showToast({ title: '请输入手机号', icon: 'none' })
  if (resetForm.phone.length !== 11) return uni.showToast({ title: '请输入11位手机号', icon: 'none' })
  if (!resetForm.password) return uni.showToast({ title: '请输入新密码', icon: 'none' })
  if (resetForm.password.length < 6) return uni.showToast({ title: '密码不少于6位', icon: 'none' })
  if (resetForm.password !== resetForm.confirmPassword) return uni.showToast({ title: '两次密码输入不一致', icon: 'none' })
  if (!resetForm.code) return uni.showToast({ title: '请输入验证码', icon: 'none' })

  resetPassword(resetForm)
    .then(res => {
      if (res.code === 200) {
        showToast('密码重置成功')
        showResetPwd.value = false
      } else showToast(res.message || '重置失败')
    })
    .catch(err => console.log('重置密码异常', err))
}
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  background: #ffffff;
  padding: 40rpx;
  font-family: 'PingFang SC', sans-serif;
}

.nav-bar {
  height: 80rpx;
  display: flex;
  align-items: center;
}

.header {
  text-align: center;
  margin-top: 40rpx;
  margin-bottom: 40rpx;
}

.title {
  font-size: 40rpx;
  font-weight: 700;
  color: #333;
  margin-top: 20rpx;
}

.sub-title {
  font-size: 24rpx;
  color: #999;
  margin-top: 8rpx;
}

.welcome-card {
  margin-top: 24rpx;
  padding: 16rpx 0;
  font-size: 24rpx;
  color: #ff6b35;
}

.login-card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 40rpx;
  box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.05);
}

.login-tabs {
  display: flex;
  position: relative;
  border-radius: 50rpx;
  background: #f5f5f5;
  overflow: hidden;
  margin-bottom: 30rpx;

  .tab {
    flex: 1;
    text-align: center;
    padding: 20rpx 0;
    font-size: 28rpx;
    color: #999;
    cursor: pointer;
    z-index: 1;
    transition: color 0.3s;
  }

  .tab.active {
    color: #ff6b35;
    font-weight: 600;
  }

  .tab-slider {
    position: absolute;
    top: 0;
    left: 0;
    width: 50%;
    height: 100%;
    background: #fff7e6;
    border-radius: 50rpx;
    transition: transform 0.3s;
    z-index: 0;
  }
}

.form-item {
  margin-bottom: 30rpx;
}

.input {
  height: 90rpx;
  background: #f5f5f5;
  border-radius: 16rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  border: 1px solid transparent;
  box-sizing: border-box;
}

.input:focus {
  border-color: #ff6b35;
  background: #ffffff;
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
  font-size: 26rpx;
  border-radius: 16rpx;
  background: #ffffff;
  border: 1px solid #ff6b35;
  color: #ff6b35;
  transition: all 0.3s;
}

.login-btn {
  margin-top: 20rpx;
  height: 96rpx;
  line-height: 96rpx;
  border-radius: 50rpx;
  font-size: 32rpx;
  font-weight: 700;
  background: linear-gradient(135deg, #ff6b35, #ff8c42);
  color: #ffffff;
  box-shadow: 0 8rpx 20rpx rgba(255, 107, 53, 0.3);
  border: none;
  transition: all 0.2s;
}

.login-btn:active {
  transform: scale(0.97);
}

.register-box {
  margin-top: 40rpx;
  text-align: center;
  font-size: 26rpx;
  color: #999;
}

.register-link {
  margin-left: 8rpx;
  color: #ff6b35;
  font-weight: 600;
  cursor: pointer;
}

.forget-box {
  margin-top: 20rpx;
  text-align: center;
}

.forget-link {
  font-size: 28rpx;
  color: #999;
}

/* 动画效果 */
.fade-enter-active,
.fade-leave-active {
  transition: all 0.3s;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-10rpx);
}

/* 重置密码弹窗 */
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