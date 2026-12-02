import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getToken } from '@/utils/auth'
import env from '@/utils/env'
import { showNotify } from 'vant'
import { useMessageStore } from '@/stores/message'
import { useUserStore } from '@/stores/user'

export interface WsServerMessage {
  type: string
  data: {
    id?: number
    conversationId?: number
    groupId?: number
    senderId?: number
    senderNickname?: string
    senderAvatarUrl?: string
    messageType?: string
    text?: string
    content?: string
    createdAt?: string
    message?: string
    isSelf?: boolean
  }
}

type Subscriber = (msg: WsServerMessage) => boolean

export const useWebSocketStore = defineStore('websocket', () => {
  let socketTask: UniApp.SocketTask | null = null
  let heartbeatTimer: ReturnType<typeof setInterval> | null = null
  const socketReady = ref(false)
  const unreadChangeCounter = ref(0)
  const subscribers = new Map<string, Subscriber>()

  function sendSocketData(data: Record<string, any>) {
    if (!socketTask) {
      console.warn('[WS] 未连接，无法发送')
      return
    }
    socketTask.send({
      data: JSON.stringify(data),
      fail: (err: any) => console.error('[WS] 发送失败', err)
    })
  }

  function startHeartbeat() {
    stopHeartbeat()
    heartbeatTimer = setInterval(() => {
      sendSocketData({ type: 'ping' })
    }, 30000)
  }

  function stopHeartbeat() {
    if (heartbeatTimer) {
      clearInterval(heartbeatTimer)
      heartbeatTimer = null
    }
  }

  function connect() {
    const token = getToken()
    if (!token) return
    if (socketTask) return

    socketTask = uni.connectSocket({
      url: `${env.WS_URL}?token=${encodeURIComponent(token)}`,
      complete: () => {}
    })

    socketTask.onOpen(() => {
      console.log('[WS] 全局连接成功')
      socketReady.value = true
      startHeartbeat()
    })

    socketTask.onMessage((res: any) => {
      try {
        const msg: WsServerMessage = JSON.parse(res.data as string)
        handleMessage(msg)
      } catch { /* 忽略非 JSON */ }
    })

    socketTask.onError((err: any) => {
      console.error('[WS] 全局连接错误', err)
      socketReady.value = false
    })

    socketTask.onClose(() => {
      console.log('[WS] 全局连接关闭')
      socketReady.value = false
      stopHeartbeat()
      socketTask = null
    })
  }

  function disconnect() {
    stopHeartbeat()
    socketReady.value = false
    if (socketTask) {
      socketTask.close()
      socketTask = null
    }
    subscribers.clear()
  }

  function subscribe(key: string, fn: Subscriber) {
    subscribers.set(key, fn)
  }

  function unsubscribe(key: string) {
    subscribers.delete(key)
  }

  /** 通知所有订阅者 */
  function notifyAll(msg: WsServerMessage) {
    subscribers.forEach((fn) => fn(msg))
  }

  function handleMessage(msg: WsServerMessage) {
    const d = msg.data
    const messageStore = useMessageStore()
    const userStore = useUserStore()

    // 自己发送的消息不弹 Notify（后端 isSelf 仅供参考，必须本地 userId 也匹配才跳过）
    const isSelf = userStore.userId !== null && d.senderId != null && String(d.senderId) === String(userStore.userId)

    switch (msg.type) {
      case 'message': {
        if (!d.conversationId) return
        const key = `private_${d.conversationId}`
        const sub = subscribers.get(key)
        if (sub && sub(msg)) return
        if (!isSelf) {
          messageStore.totalUnreadCount++
          messageStore.privateUnreadCount++
          unreadChangeCounter.value++
          showNotify({
            type: 'warning',
            message: `${d.senderNickname || '新消息'}: ${(d.text || '').slice(0, 30)}`,
            duration: 3000,
            background: '#07C160',
            color: '#fff',
            onClick: () => {
              uni.navigateTo({
                url: `/pages/tab-message/chat-window/chat-window?conversationId=${d.conversationId}&type=private&title=${encodeURIComponent(d.senderNickname || '聊天')}`
              })
            }
          })
        }
        break
      }
      case 'group_message': {
        if (!d.groupId) return
        const key = `group_${d.groupId}`
        const sub = subscribers.get(key)
        if (sub && sub(msg)) return
        if (!isSelf) {
          messageStore.totalUnreadCount++
          messageStore.groupUnreadCount++
          unreadChangeCounter.value++
          showNotify({
            type: 'warning',
            message: `${d.senderNickname || '群消息'}: ${(d.text || '').slice(0, 30)}`,
            duration: 3000,
            background: '#07C160',
            color: '#fff',
            onClick: () => {
              uni.navigateTo({
                url: `/pages/tab-message/chat-window/chat-window?groupId=${d.groupId}&type=group&title=${encodeURIComponent('群聊')}`
              })
            }
          })
        }
        break
      }
      case 'connected':
        console.log('[WS] 认证通过')
        notifyAll(msg)
        break
      case 'pong':
        break
      case 'error': {
        notifyAll(msg)
        break
      }
      case 'group_dissolved':
        break
    }
  }

  return { socketReady, unreadChangeCounter, connect, disconnect, subscribe, unsubscribe, sendSocketData, notifyAll }
})
