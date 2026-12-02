import { createSSRApp } from 'vue'
import * as Pinia from 'pinia'
import App from './App.vue'
import { registerVant } from './utils/vant'

export function createApp() {
	const app = createSSRApp(App)

	// 挂载 Pinia
	app.use(Pinia.createPinia())
	registerVant(app)

	return {
		app,
		Pinia
	}
}