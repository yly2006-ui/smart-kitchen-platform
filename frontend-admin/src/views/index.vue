<template>
  <div>
    <!-- 统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon icon-blue">👤</div>
        <div class="stat-info">
          <h3>{{ statistics.todayNewUserCount || '0' }}</h3>
          <p>今日新增用户</p>
          <div class="trend up" v-if="statistics.todayNewUserChangePercent?.includes('+')">↑ {{
            statistics.todayNewUserChangePercent?.replace('+', '') || '0' }} %较昨日</div>
          <div class="trend down" v-else-if="statistics.todayNewUserChangePercent?.includes('-')">↓ {{
            statistics.todayNewUserChangePercent?.replace('-', '') || '0' }} %较昨日</div>
          <div class="trend" v-else>无变化</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon icon-blue">📖</div>
        <div class="stat-info">
          <h3>{{ statistics.todayPublishedRecipeCount || '0' }}</h3>
          <p>今日菜谱发布</p>
          <div class="trend up" v-if="statistics.todayPublishedRecipeChangePercent?.includes('+')">↑ {{
            statistics.todayPublishedRecipeChangePercent?.replace('+', '') || '0' }} %较昨日</div>
          <div class="trend down" v-else-if="statistics.todayPublishedRecipeChangePercent?.includes('-')">↓ {{
            statistics.todayPublishedRecipeChangePercent?.replace('-', '') || '0' }} %较昨日</div>
          <div class="trend" v-else>无变化</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon icon-blue">🤖</div>
        <div class="stat-info">
          <h3>{{ statistics.todayAiCallCount || '0' }}</h3>
          <p>AI接口调用次数</p>
          <div class="trend up" v-if="statistics.todayAiCallChangePercent?.includes('+')">↑ {{
            statistics.todayAiCallChangePercent?.replace('+', '') || '0' }} %较昨日</div>
          <div class="trend down" v-else-if="statistics.todayAiCallChangePercent?.includes('-')">↓ {{
            statistics.todayAiCallChangePercent?.replace('-', '') || '0' }} %较昨日</div>
          <div class="trend" v-else>无变化</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon icon-blue">💬</div>
        <div class="stat-info">
          <h3>{{ statistics.websocketOnlineUserCount || '0' }}</h3>
          <p>WebSocket在线人数</p>
          <div class="trend up" v-if="statistics.websocketOnlinePeakChangePercent?.includes('+')">↑ {{
            statistics.websocketOnlinePeakChangePercent?.replace('+', '') || '0' }} 较昨日</div>
          <div class="trend down" v-else-if="statistics.websocketOnlinePeakChangePercent?.includes('-')">↓ {{
            statistics.websocketOnlinePeakChangePercent?.replace('-', '') || '0' }} 较昨日
          </div>
          <div class="trend" v-else>无变化</div>
        </div>
      </div>
    </div>
    <!-- 统计tumplate -->
    <div class="chart-row">
      <!-- 折线图：近7天用户增长趋势 -->
      <div class="chart-card">
        <h3>📈 近7天用户增长趋势</h3>
        <div ref="userGrowthChartRef" style="width: 100%;  min-height: 400px;"></div>
      </div>

      <!-- 饼图：菜谱分类占比 -->
      <div class="chart-card">
        <h3>📊 菜谱分类占比</h3>
        <div ref="recipeCategoryChartRef" style="width: 100%; min-height: 400px;"></div>
      </div>
    </div>
    <!-- 快捷入口 -->
    <div class="quick-actions">
      <h3>⚡ 快捷入口</h3>
      <div class="action-grid">
        <div class="quick-action" @click="handleClick('publishRecipe')">
          <span class="icon">📖</span>
          <span>发布菜谱</span>
        </div>
        <div class="quick-action" @click="handleClick('carousel')">
          <span class="icon">🖼️</span>
          <span>轮播图管理</span>
        </div>
        <div class="quick-action" @click="handleClick('dynamicAudit')">
          <span class="icon">📝</span>
          <span>动态审核</span>
        </div>
        <div class="quick-action" @click="handleClick('userManagement')">
          <span class="icon">👤</span>
          <span>用户管理</span>
        </div>
        <div class="quick-action" @click="handleClick('aiConfig')">
          <span class="icon">🤖</span>
          <span>AI配置</span>
        </div>
        <div class="quick-action" @click="handleClick('recipeCategory')">
          <span class="icon">🏷️</span>
          <span>菜谱分类</span>
        </div>
        <div class="quick-action" @click="handleClick('imageLog')">
          <span class="icon">�</span>
          <span>识图日志</span>
        </div>
        <div class="quick-action" @click="handleClick('groupManagement')">
          <span class="icon">👥</span>
          <span>群组管理</span>
        </div>
      </div>
    </div>
    <!-- 最近操作 -->
    <div class="recent-list">
      <h3>🕐 最近操作</h3>
      <div class="list-item" v-for="(item, index) in recentOperations" :key="index"
        :class="getOperationClass(item.action)">
        <div class="dot" :style="{ 'background-color': getOperationIcon(item.action) }"></div>
        <div class="info" v-html="getOperationText(item)">
        </div>
        <span class="time">{{ formatTime(item.createdAt) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import * as echarts from 'echarts'
import { dashboardSummary, dashboardUserGrowth, dashboardRecipeCategory, dashboardRecentOperations } from "@/api/index";

// 数据响应式变量
const statistics = ref<any>({})
const userGrowth = ref<any[]>([])
const recipeCategory = ref<any[]>([])
const recentOperations = ref<any[]>([])

// 图表 DOM 引用
const userGrowthChartRef = ref<HTMLElement | null>(null)
const recipeCategoryChartRef = ref<HTMLElement | null>(null)

// 图表实例
let userGrowthChartInstance: echarts.ECharts | null = null
let recipeCategoryChartInstance: echarts.ECharts | null = null

// 获取统计数据
const getStatistics = async () => {
  const res = await dashboardSummary()
  if (res.code === 200) {
    statistics.value = res.data
  }
}

// 获取用户增长数据
const getUserGrowth = async () => {
  const res = await dashboardUserGrowth()
  if (res.code === 200) {
    userGrowth.value = res.data || []
  }
}

// 获取菜谱分类数据
const getRecipeCategory = async () => {
  const res = await dashboardRecipeCategory()
  if (res.code === 200) {
    recipeCategory.value = res.data || []
  }
}

// 获取最近操作数据
const getRecentOperations = async () => {
  const res = await dashboardRecentOperations()
  console.log(res);

  if (res.code === 200) {
    recentOperations.value = res.data || []
  }
}

// 初始化折线图
const initUserGrowthChart = () => {
  if (!userGrowthChartRef.value) return
  if (userGrowthChartInstance) userGrowthChartInstance.dispose()

  userGrowthChartInstance = echarts.init(userGrowthChartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    xAxis: {
      type: 'category',
      data: userGrowth.value.map((item: any) => item.date) // 如：['周一', '周二', ...]
    },
    yAxis: {
      type: 'value',
      name: '用户数'
    },
    series: [
      {
        name: '用户增长',
        type: 'line',
        smooth: true,
        data: userGrowth.value.map((item: any) => item.value),
        areaStyle: {
          opacity: 0.3
        }
      }
    ],
    grid: {
      left: '5%',
      right: '5%',
      bottom: '10%',
      containLabel: true
    }
  }

  userGrowthChartInstance.setOption(option)
}

// 初始化饼图
const initRecipeCategoryChart = () => {
  if (!recipeCategoryChartRef.value) return
  if (recipeCategoryChartInstance) recipeCategoryChartInstance.dispose()

  recipeCategoryChartInstance = echarts.init(recipeCategoryChartRef.value)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'horizontal',
      bottom: '5%',
      left: 'center',
      itemWidth: 14,
      itemHeight: 14,
      textStyle: {
        fontSize: 11
      },
      pageTextStyle: {
        fontSize: 11
      },
      type: 'scroll'
    },
    series: [
      {
        name: '菜谱分类',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: true,
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '16',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: recipeCategory.value.map((item: any) => ({
          value: item.count,
          name: item.categoryName
        }))
      }
    ]
  }

  recipeCategoryChartInstance.setOption(option)
}
import { useRouter } from 'vue-router'
const router = useRouter()
// 快捷按钮跳转页面
const handleClick = (page: string) => {
  switch (page) {
    case 'publishRecipe':
      router.push('cook/contentManage/recipesIndex')
      break
    case 'carousel':
      router.push('cook/contentManage/bannerIndex')
      break
    case 'dynamicAudit':
      router.push('cook/socialCommunity/reviewFeed')
      break
    case 'userManagement':
      router.push('cook/socialCommunity/usersIndex')
      break
    case 'aiConfig':
      router.push('cook/aiManage/models')
      break
    case 'recipeCategory':
      router.push('cook/contentManage/categoriesIndex')
      break
    case 'imageLog':
      router.push('cook/aiManage/recognition')
      break
    case 'groupManagement':
      router.push('cook/socialCommunity/groupsIndex')
      break
  }
}

// 获取操作按钮样式
const getOperationClass = (action: string) => {
  const classes: any = {
    'dissolve': 'danger',
    'warn': 'warning',
    'unblock': 'success',
    'ban': 'error',
    'publish': 'info',
    'video-process': 'info',
    'update-api-key': 'info',
    'handle': 'info',
    'mute': 'warning'
  }
  return classes[action] || ''
}

// 获取操作按钮图标
const getOperationIcon = (action: string) => {
  const icons: any = {
    'dissolve': '#e94358',
    'warn': '#f7ce54',
    'unblock': '#62e99b',
    "delete": '#e24053',
    'ban': '#e24053',
    'publish': '#3e73cc',
    'video-process': '#3e73cc',
    'update-api-key': '#3e73cc',
    'mute': '#f7ce54',
    'handle': '#3e73cc'
  }
  return icons[action] || '⚪'
}


// 获取操作按钮文字（接受整个 item 对象，返回丰富描述 HTML）
const getOperationText = (item: any) => {
  const actionMap: any = {
    'handle': '处理',
    'mute': '禁言',
    'ban': '封禁',
    'dissolve': '解散群组',
    'warn': '警告群组',
    'unblock': '解除处罚',
    'publish': '发布内容',
    'video-process': '视频处理完成',
    'update-api-key': 'API Key 更新'
  }
  const bizTypeMap: any = {
    'report': '举报',
    'user': '用户'
  }

  const actionText = actionMap[item.action] || item.action || ''
  const bizTypeText = bizTypeMap[item.bizType] || ''

  // bizType 背景色标签
  const bizTypeTag = bizTypeText
    ? ` <span class="biz-type-tag biz-type-${item.bizType}">${bizTypeText}</span>`
    : ''

  // 拼接 remark
  const remarkHtml = item.remark
    ? `<span class="remark-text"> · ${item.remark}</span>`
    : ''

  return `${actionText}${bizTypeTag}${remarkHtml}`
}

// 格式化时间为相对时间
const formatTime = (timestamp: string) => {
  const now = Date.now()
  const past = new Date(timestamp).getTime()
  const diff = now - past

  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return `${Math.floor(diff / minute)}分钟前`
  } else if (diff < day) {
    return `${Math.floor(diff / hour)}小时前`
  } else if (diff < 7 * day) {
    return `${Math.floor(diff / day)}天前`
  } else {
    return new Date(timestamp).toLocaleDateString('zh-CN')
  }
}


// 页面挂载后加载数据并渲染图表
onMounted(() => {
  getRecentOperations()
  getStatistics()
  getUserGrowth().then(() => {
    nextTick(() => {
      initUserGrowthChart()
    })
  })
  getRecipeCategory().then(() => {
    nextTick(() => {
      initRecipeCategoryChart()
    })
  })
})



// 窗口大小变化时重绘图表
window.addEventListener('resize', () => {
  userGrowthChartInstance?.resize()
  recipeCategoryChartInstance?.resize()
})
</script>

<style scoped lang="scss">
.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;

  .stat-card {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

    .stat-icon {
      width: 56px;
      height: 56px;
      border-radius: 14px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
    }

    .stat-info {
      h3 {
        font-size: 24px;
        font-weight: 700;
        color: #333;
        margin: 0;
      }

      p {
        margin: 0;
        font-size: 13px;
        color: #999;
        margin-top: 2px;
      }

      .trend {
        font-size: 12px;
        margin-top: 4px;
        color: #999;
      }

      .trend.up {
        color: #52c41a;
      }

      .trend.down {
        color: #ff4d4f;
      }
    }
  }
}

.chart-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 16px;
  margin-bottom: 24px;

  .chart-card {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #333;
      margin-bottom: 16px;
    }
  }
}

.quick-actions {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  margin-bottom: 24px;



  h3 {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 16px;
  }

  .action-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 12px;

    .quick-action {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;
      padding: 16px;
      border-radius: 10px;
      background: #fafafa;
      transition: all 0.3s;
      cursor: pointer;

      &:hover {
        background: #fff7e6;
        transform: translateY(-2px);
      }

      .icon {
        font-size: 28px;
      }

      span {
        font-size: 13px;
        color: #333;
      }
    }
  }
}

.recent-list {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

  h3 {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 16px;
  }

  .list-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 0;
    border-bottom: 1px solid #f5f5f5;

    .dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      flex-shrink: 0;
    }

    .info {
      flex: 1;
      font-size: 14px;
      color: #333;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;

      .biz-type-tag {
        display: inline-block;
        padding: 1px 8px;
        border-radius: 3px;
        font-size: 12px;
      }

      .biz-type-report {
        color: #e24053;
        background: #fef0f0;
      }

      .biz-type-user {
        color: #3e73cc;
        background: #eef3fb;
      }

      .remark-text {
        color: #aaa;
      }
    }

    .time {
      font-size: 12px;
      color: #ccc;
    }
  }
}
</style>