import { defineStore } from 'pinia'
import { unRead } from '@/api/messages'
import { getToken } from '@/utils/auth'

export const useMessageStore = defineStore('message', {
  state: () => ({
    totalUnreadCount: 0,
    privateUnreadCount: 0,
    groupUnreadCount: 0
  }),
  actions: {
    async fetchUnreadCount() {
      if (!getToken()) {
        this.totalUnreadCount = 0
        this.privateUnreadCount = 0
        this.groupUnreadCount = 0
        return
      }
      try {
        const res = await unRead()
        const data = res.data
        this.totalUnreadCount = data.totalUnreadCount ?? 0
        this.privateUnreadCount = data.privateUnreadCount ?? 0
        this.groupUnreadCount = data.groupUnreadCount ?? 0
      } catch {
        // ignore
      }
    }
  }
})
