/* 环境区分 */
interface EnvOptions {
	BASE_URL : string
	WS_URL : string
}

// 编译时常量，由 vite.config.ts 的 define 注入
declare const __PROXY_TARGET__: string

let options : EnvOptions = {} as EnvOptions

if (process.env.NODE_ENV === 'development') {
	// 开发环境 —— WS 跟随 proxy target 动态切换
	const wsHost = __PROXY_TARGET__.replace(/^https?:\/\//, '')
	options = {
		BASE_URL: '',
		WS_URL: `ws://${wsHost}/ws/chat`
	}
} else {
	// 生产环境
	options = {
		BASE_URL: 'https://crowdsourcing.mashangu.com/ms_stu_pro371',
		WS_URL: 'wss://crowdsourcing.mashangu.com/ws/chat'
	}
}

// 静态资源 host：开发环境直连后端，生产环境同 BASE_URL
export const STATIC_HOST = process.env.NODE_ENV === 'development'
	? __PROXY_TARGET__
	: options.BASE_URL

export default options