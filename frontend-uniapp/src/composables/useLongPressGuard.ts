import { ref } from 'vue'

export function useLongPressGuard(threshold = 10) {
  let startX = 0
  let startY = 0
  const hasMoved = ref(false)

  const onTouchStart = (e: any) => {
    const t = e.touches[0]
    startX = t.clientX
    startY = t.clientY
    hasMoved.value = false
  }

  const onTouchMove = (e: any) => {
    if (hasMoved.value) return
    const t = e.touches[0]
    if (
      Math.abs(t.clientX - startX) > threshold ||
      Math.abs(t.clientY - startY) > threshold
    ) {
      hasMoved.value = true
    }
  }

  return { hasMoved, onTouchStart, onTouchMove }
}
