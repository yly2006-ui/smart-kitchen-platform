<template>
  <movable-area v-if="visible" class="fb-area" :style="areaStyle">
    <movable-view
      class="fb-ball"
      direction="all"
      :x="posX"
      :y="posY"
      :animation="true"
      @change="onChange"
      @touchstart="onTouchStart"
      @touchend="onTouchEnd"
    >
      <text class="fb-icon">↑</text>
    </movable-view>
  </movable-area>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

const props = defineProps<{ visible: boolean }>()
const emit = defineEmits<{ backToTop: [] }>()

const sysInfo = uni.getSystemInfoSync()
const screenWidth = ref(sysInfo.windowWidth)
const screenHeight = ref(sysInfo.windowHeight)
const ballSize = 44 // px

const posX = ref(screenWidth.value - ballSize - 12)
const posY = ref(screenHeight.value - ballSize - 120)

const isDragging = ref(false)
const startX = ref(0)
const startY = ref(0)
const lastDragX = ref(0)

const areaStyle = computed(() => ({
  width: screenWidth.value + 'px',
  height: screenHeight.value + 'px'
}))

const onTouchStart = (e: any) => {
  startX.value = e.touches[0].clientX
  startY.value = e.touches[0].clientY
  isDragging.value = false
}

const onChange = (e: any) => {
  if (e.detail.source === 'touch') {
    lastDragX.value = e.detail.x
    isDragging.value = true
  }
}

const onTouchEnd = () => {
  if (isDragging.value) {
    // Snap to nearest vertical edge
    if (lastDragX.value < screenWidth.value / 2) {
      posX.value = 12
    } else {
      posX.value = screenWidth.value - ballSize - 12
    }
    isDragging.value = false
  } else {
    emit('backToTop')
  }
}
</script>

<style lang="scss" scoped>
.fb-area {
  position: fixed;
  top: 0;
  left: 0;
  z-index: 999;
  pointer-events: none;
}

.fb-ball {
  pointer-events: auto;
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: rgba(255, 107, 53, 0.85);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.18);
}

.fb-icon {
  font-size: 22px;
  font-weight: bold;
  line-height: 1;
}
</style>
