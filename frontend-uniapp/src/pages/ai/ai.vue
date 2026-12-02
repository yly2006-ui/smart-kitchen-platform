<template>
	<!-- 占位 -->
	<van-empty style="height: calc(100vh - 50px);" v-if="!getToken()">
		<van-button color="#ff6b35" plain round type="primary" class="bottom-button" @click="toLogin">去登录</van-button>
	</van-empty>
	
	<van-nav-bar v-if="!!getToken()" placeholder :fixed="true" title="ai营养师" />
	
	<view class="container" v-if="!!getToken()">
		<view class="content">
			<van-tabs sticky offset-top="46" v-model:active="active" color="#FF5500" background="#fff"
				@change="onTabChange">
				<van-tab title="📸 拍照识热量">
					<view class="tab-content">
						<view class="photo-section">
							<image v-if="fileList.length > 0" :src="fileList[0].content" mode="aspectFill"
								class="show-img" />
							<view class="photo-area" v-else>
								<text class="icon">📷</text>
								<p>拍照或上传美食图片<br />AI智能识别热量与营养</p>
							</view>

							<view class="photo-actions">
								<view class="photo-btn camera" @click="handleCamera">
									📸 拍照识别
								</view>
								<view class="photo-btn album" @click="handleAlbum">
									🖼️ 从相册选择
								</view>
							</view>
						</view>
						<!-- 结果 -->
						<view class="result-card" v-if="recognizeData.recognizedName">
							<view class="dish-name">
								{{recognizeData.recognizedName}}
							</view>
							<view class="calorie">
								<text class="num">{{recognizeData.calories}}</text>
								<text class="unit">千卡 / 份</text>
							</view>
							<view class="nutrition-bar">
								<view class="nutri-item">
									<text class="label">蛋白质</text>
									<van-progress :percentage="recognizeData.nutrition.protein.percent" stroke-width="8"
										:show-pivot="false" color="linear-gradient(90deg, #ff6b35, #ff8f5e)" />
									<text class="value">{{recognizeData.nutrition.protein.grams}}g</text>
								</view>
								<view class="nutri-item">
									<text class="label">脂肪</text>
									<van-progress :percentage="recognizeData.nutrition.fat.percent" stroke-width="8"
										:show-pivot="false" color="linear-gradient(90deg, #faad14, #ffd666)" />
									<text class="value">{{recognizeData.nutrition.fat.grams}}g</text>
								</view>
								<view class="nutri-item">
									<text class="label">碳水</text>
									<van-progress :percentage="recognizeData.nutrition.carbohydrate.percent"
										stroke-width="8" :show-pivot="false"
										color="linear-gradient(90deg, #1890ff, #69c0ff)" />
									<text class="value">{{recognizeData.nutrition.carbohydrate.grams}}g</text>
								</view>
							</view>

						</view>
						<view v-if="recognizeData.recognizedName"
							style="padding:0 16px 16px 16px;font-size:12px;color:#999;text-align:center;">
							识别结果仅供参考，实际热量可能因食材和份量而异
						</view>

					</view>
				</van-tab>
				<van-tab title="💬 智能问答" style="height: 100%;">
					<view class="tab-content" style="height: 100%;">
						<view class="chat-section">
							<scroll-view scroll-y :scroll-top="scrollTop" scroll-with-animation
								style="height: calc(100vh - 194px);">
								<view class="chat-messages">
									<view :class="['msg',{'user':item.type==='user'},{'ai':item.type==='ai'}]"
										v-for="(item,idx) in chatList" :key="idx">
										{{item.text}}
										<text v-if="item.type==='ai' && item.stopped" class="stopped-tip">已停止输出</text>
									</view>
								</view>
							</scroll-view>
							<view class="quick-questions">
								<view class="quick-q" v-for="item in questionList" @click="handleQuickSearch(item)">
									{{item}}
								</view>
							</view>
							<view class="chat-input-bar">
								<input v-model="inputText" type="text" placeholder="输入你的饮食问题..."
									:disabled="isStreaming" />
								<button @click="isStreaming ? stopStream() : sendMsg()" class="send-btn"
									:class="{ 'stop-btn': isStreaming }">
									{{ isStreaming ? '✕' : '➤' }}
								</button>
							</view>
						</view>
					</view>
				</van-tab>
			</van-tabs>
		</view>
	</view>

	<!-- 拍照上传器 -->
	<van-uploader ref="cameraRef" v-model="fileList" accept="image/*" capture="camera" :max-count="1"
		:after-read="afterRead" class="hide" />

	<!-- 相册上传器 -->
	<van-uploader ref="albumRef" v-model="fileList" accept="image/*" :max-count="1" :after-read="afterRead"
		class="hide" />

	<TabBar v-model="activeTab" />
</template>

<script setup lang="ts">
	import env from '@/utils/env'
	import { uploadImage } from '@/api/uploads'
	import { recognizeFood, recommendQuestion, chatHistory, dietQuestionStream } from '@/api/ai'
	import TabBar from '@/components/ms-navbar.vue'
	import { reactive, ref } from 'vue'
	import type { UploaderInstance, UploaderFileListItem } from 'vant'
	import { showLoadingToast, closeToast } from 'vant';
	import { onShow } from '@dcloudio/uni-app'
	import { createSSE } from '@/utils/sse';
	import { getToken } from '@/utils/auth'
	import { useMessageStore } from '@/stores/message'
	import { nextTick } from 'vue'
	const baseUrl = env.BASE_URL
	const messageStore = useMessageStore()
	const activeTab = ref(0)
	const active = ref(0)

	onShow(() => {
		messageStore.fetchUnreadCount()
		getRecommendQuestion()

	})

	const onTabChange = (index : number, title : string) => {
		console.log('切换到标签：', index, title)
		active.value = index
	}

	const cameraRef = ref<UploaderInstance>()
	const albumRef = ref<UploaderInstance>()
	const fileList = ref<UploaderFileListItem[]>([])

	// 拍照
	const handleCamera = () => {
		fileList.value = [] // 每次点击先清空，实现覆盖
		cameraRef.value?.$el.querySelector('input')?.click()
	}

	// 相册
	const handleAlbum = () => {
		fileList.value = [] // 每次点击先清空，实现覆盖
		albumRef.value?.$el.querySelector('input')?.click()
	}

	//识别结果
	const recognizeData = ref({
		recognizedName: '',
		calories: '',
		nutrition: {
			fiber: {
				grams: 0,
				percent: 0
			},
			protein: {
				grams: 0,
				percent: 0
			},
			fat: {
				grams: 0,
				percent: 0
			},
			carbohydrate: {
				grams: 0,
				percent: 0
			}
		}
	})

	// 选择完成
	const afterRead = (file : any) => {
		const filePath = file.file;
		uploadImage(filePath).then(res => {
			// 显示加载（常驻不自动关闭）
			showLoadingToast({
				message: 'AI识别中...',
				forbidClick: true,
				duration: 0,
			});
			// 后端根据 imageMediaId 自动查本地文件转 base64 传给千问，无需公网地址
			recognizeFood({ imageMediaId: res.data.id }).then(res => {
				// 假设 res 是接口返回的完整对象
				recognizeData.value = {
					recognizedName: res.data.recognizedName,
					calories: res.data.calories,
					nutrition: {
						fiber: {
							grams: res.data.nutrition?.fiber?.grams,
							percent: res.data.nutrition?.fiber?.percent
						},
						protein: {
							grams: res.data.nutrition?.protein?.grams,
							percent: res.data.nutrition?.protein?.percent
						},
						fat: {
							grams: res.data.nutrition?.fat?.grams,
							percent: res.data.nutrition?.fat?.percent
						},
						carbohydrate: {
							grams: res.data.nutrition?.carbohydrate?.grams,
							percent: res.data.nutrition?.carbohydrate?.percent
						}
					}
				}
				closeToast();
			})
		})
	}


	//快捷提问列表
	const questionList = ref()
	const getRecommendQuestion = () => {
		if (!!getToken()) {
			recommendQuestion().then(res => {
				questionList.value = res.data
			})
		}
	}
	// 跳转登录页面
	const toLogin = () => {
		uni.navigateTo({
			url: '/pages/login/login'
		})
	}

	//输入框内容
	const inputText = ref('')
	//聊天列表
	const chatList = ref<Array<{ type : 'user' | 'ai', text : string, stopped?: boolean }>>([])
	//聊天loading
	const loadingChat = ref(false)
	// 是否正在流式输出
	const isStreaming = ref(false)
	// SSE控制器，用于终止连接
	let sseController : AbortController | null = null
	//获取token
	const token = getToken() || ''

	//发送消息
	const sendMsg = () => {
		const text = inputText.value.trim()
		if (!text || loadingChat.value) return
		//1.用户消息推入列表
		chatList.value.push({ type: 'user', text })
		scrollToBottom()
		//清空输入框
		inputText.value = ''
		//创建一条空AI消息，后续流式拼接
		chatList.value.push({ type: 'ai', text: '' })
		scrollToBottom()
		const lastAi = chatList.value[chatList.value.length - 1]
		loadingChat.value = true
		isStreaming.value = true

		//2.SSE请求流式接口
		sseController = new AbortController()
		createSSE('/api/v1/ai/chat/stream', {
			method: 'POST',
			token,
			body: {
				question: text
			},
			signal: sseController.signal,
			//分片回来追加文字
			onMessage: (str) => {
				lastAi.text += str
				scrollToBottom()
			},
			//流结束
			onEnd: () => {
				loadingChat.value = false
				isStreaming.value = false
				sseController = null
			},
			//报错
			onError: () => {
				loadingChat.value = false
				isStreaming.value = false
				sseController = null
			}
		})
	}
	//终止流式输出
	const stopStream = () => {
		if (sseController) {
			sseController.abort()
			loadingChat.value = false
			isStreaming.value = false
			sseController = null
			// 标记最后一条AI消息为已停止
			const lastMsg = chatList.value[chatList.value.length - 1]
			if (lastMsg && lastMsg.type === 'ai') {
				lastMsg.stopped = true
			}
		}
	}
	// 新增滚动位置变量	
	const scrollTop = ref(0)

	// 每次消息变化时，让 scroll-view 滚动到底部
	const scrollToBottom = () => {
		nextTick(() => {
			// 使用 uni.createSelectorQuery 获取元素信息
			uni.createSelectorQuery()
				.select('.chat-messages')
				.boundingClientRect((rect : any) => {
					if (rect) {
						// 设置 scrollTop 为内容高度，实现滚动到底部
						scrollTop.value = rect.height
					}
				})
				.exec()
		})
	}

	//快捷搜索
	const handleQuickSearch = (item : any) => {
		inputText.value = item
		sendMsg()
	}
</script>

<style lang="scss" scoped>
	.content {
		height: calc(100vh - 96px);
		box-sizing: border-box;
		background-color: #f5f5f5;

		.photo-section {
			padding: 24px 16px;
			text-align: center;

			.show-img {
				width: 200px;
				height: 200px;
				margin: 0 auto 20px;
				border-radius: 16px;
				object-fit: cover;
				display: block;
			}

			.photo-area {
				width: 200px;
				height: 200px;
				margin: 0 auto 20px;
				border: 2px dashed #ddd;
				border-radius: 16px;
				display: flex;
				flex-direction: column;
				align-items: center;
				justify-content: center;
				gap: 12px;
				background: #fafafa;

				.icon {
					font-size: 48px;
				}

				p {
					font-size: 14px;
					color: #999;
				}
			}

			.photo-actions {
				display: flex;
				gap: 16px;
				justify-content: center;

				.photo-btn {
					padding: 10px 24px;
					border-radius: 22px;
					font-size: 14px;
					border: none;
					cursor: pointer;
				}

				.camera {
					background: linear-gradient(135deg, #ff6b35, #ff8f5e);
					color: #fff;
				}

				.album {
					background: #fff;
					color: #ff6b35;
					border: 1px solid #ff6b35;
				}
			}
		}

		.result-card {
			margin: 0 16px 16px;
			background: #fff;
			border-radius: 12px;
			padding: 16px;
			box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);

			.dish-name {
				font-size: 18px;
				font-weight: 600;
				color: #333;
				margin-bottom: 12px;
			}

			.calorie {
				display: flex;
				align-items: center;
				gap: 8px;
				margin-bottom: 12px;

				.num {
					font-size: 32px;
					font-weight: 700;
					color: #ff6b35;
				}

				.unit {
					font-size: 14px;
					color: #999;
				}
			}

			.nutrition-bar {
				display: flex;
				flex-direction: column;
				gap: 8px;

				.nutri-item {
					display: flex;
					align-items: center;
					gap: 8px;
					font-size: 13px;

					.label {
						width: 50px;
						color: #666;
					}

					.van-progress {
						flex: 1;
					}

					.value {
						width: 60px;
						text-align: right;
						color: #999;
						font-size: 12px;
					}
				}
			}
		}

		.chat-section {

			.chat-messages {
				flex: 1;
				padding: 16px 16px 56px 16px;
				overflow-y: auto;
				display: flex;
				flex-direction: column;
				gap: 12px;

				.msg {
					max-width: 80%;
					padding: 12px 16px;
					border-radius: 16px;
					font-size: 14px;
					line-height: 1.6;

					.ai-label {
						font-size: 11px;
						color: #999;
						margin-bottom: 4px;
					}
				}

				.msg.ai {
					background: #fff;
					color: #333;
					align-self: flex-start;
					border-bottom-left-radius: 4px;

					.stopped-tip {
						display: inline-block;
						margin-top: 6px;
						font-size: 11px;
						color: #999;
						border-top: 1px solid #eee;
						padding-top: 6px;
					}
				}

				.msg.user {
					background: linear-gradient(135deg, #ff6b35, #ff8f5e);
					color: #fff;
					align-self: flex-end;
					border-bottom-right-radius: 4px;
				}
			}

			.quick-questions {
				position: fixed;
				bottom: 104px;
				width: 100%;
				box-sizing: border-box;
				padding: 0 16px 12px;
				display: flex;
				gap: 8px;
				flex-wrap: wrap;

				.quick-q {
					padding: 6px 14px;
					background: #fff;
					border: 1px solid #ff6b35;
					color: #ff6b35;
					border-radius: 16px;
					font-size: 12px;
					white-space: nowrap;
				}
			}

			.chat-input-bar {
				height: 54px;
				position: fixed;
				bottom: 50px;
				width: 100%;
				box-sizing: border-box;
				background: #fff;
				padding: 8px 16px;
				display: flex;
				align-items: center;
				gap: 8px;
				border-top: 1px solid #f0f0f0;

				input {
					flex: 1;
					border: 1px solid #e8e8e8;
					border-radius: 20px;
					padding: 8px 16px;
					font-size: 14px;
					outline: none;
				}

				.send-btn {
					width: 36px;
					height: 36px;
					border-radius: 50%;
					background: linear-gradient(135deg, #ff6b35, #ff8f5e);
					color: #fff;
					border: none;
					font-size: 16px;
					display: flex;
					align-items: center;
					justify-content: center;
				}

				.stop-btn {
					background: linear-gradient(135deg, #ff4d4f, #ff7875);
				}
			}
		}
	}

	.hide {
		display: none;
	}
</style>