<script setup lang="ts">
	import { onLaunch, onShow, onHide } from "@dcloudio/uni-app";
	import { useWebSocketStore } from '@/stores/websocket'
	import { useUserStore } from '@/stores/user'

	const wsStore = useWebSocketStore()
	const userStore = useUserStore()

	onLaunch(() => {
		console.log("App Launch");
		// 从本地恢复 userId，确保 WS 消息能正确判断 isSelf
		const savedUserId = uni.getStorageSync('user_id')
		if (savedUserId && !userStore.userId) {
			userStore.setUserId(savedUserId)
		}
		wsStore.connect()
	});

	onShow(() => {
		console.log("App Show");
		// 从后台切回前台时确保 WS 连接
		if (!wsStore.socketReady) {
			wsStore.connect()
		}
	});

	onHide(() => {
		console.log("App Hide");
	});
</script>
<style>
	@import 'vant/lib/index.css';

	/* 全局 van-tabs 下划线颜色 */
	.van-tabs__line {
		background-color: #ff5500 !important;
	}
</style>
