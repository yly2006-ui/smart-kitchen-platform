import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'

const proxyTarget = 'http://localhost:8080'

export default defineConfig({
	plugins: [uni()],
	server: {
		proxy: {
			'/api': {
				target: proxyTarget,
				// target: 'http://192.168.157.1:8080',//校园网WIFI分配IP
				// target: 'http://192.168.162.214:8080',//手机热点分配IP
				// target: 'http://192.168.31.215:8080' //宿舍WIFI分配IP
				// target: 'http://localhost:8080',//本地
				changeOrigin: true
			}
		}
	},
	define: {
		__PROXY_TARGET__: JSON.stringify(proxyTarget)
	}
})