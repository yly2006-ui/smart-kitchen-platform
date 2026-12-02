import { defineStore } from 'pinia'

// 用户状态管理
export const useUserStore = defineStore('user', {
	state: () => ({
		token: '',
		userId: null as number | null,
		userInfo: {} as Record<string, any>,
		  navigationBarTitleText: ''
	}),

	actions: {
		// 设置 token
		setToken(token : string) {
			this.token = token
		},
		// 设置当前用户ID
		setUserId(id: number) {
			this.userId = id
			uni.setStorageSync('user_id', id)
		},
		// 清空信息
		clearUserInfo() {
			uni.removeStorageSync('user_id')
			this.$reset()
		},
		setNavigationBarTitleText(title : string) {
			this.navigationBarTitleText = title
		}
	}
})