const tokenKey: string = 'uni-token'

export function setToken(token: string): void {
  uni.setStorageSync(tokenKey, token)
}

export function getToken(): string | null {
	// TODO:等待后端用户的登录接口
  return uni.getStorageSync(tokenKey) || ''
}

export function removeToken(): void {
  uni.removeStorageSync(tokenKey)
}

export function clearAllStorage(): void {
  uni.clearStorageSync()
}