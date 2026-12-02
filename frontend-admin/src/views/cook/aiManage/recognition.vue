<template>
    <div>
        <!-- 页面标题 -->
        <div class="page-header">
            <h2>📷 AI识图日志</h2>
        </div>
        <!-- 统计信息 -->
        <div class="stats-row">
            <div class="stat-card">
                <div class="stat-icon" style="background: #e6f7ff;">📷</div>
                <div class="stat-info">
                    <h4>{{ recognition.total || 0 }}</h4>
                    <p>总共识图次数</p>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon" style="background: #f6ffed;">✅</div>
                <div class="stat-info">
                    <h4>{{ recognition.success || 0 }}</h4>
                    <p>识别成功</p>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon" style="background: #fff7e6;">⚠️</div>
                <div class="stat-info">
                    <h4>{{ recognition.failed || 0 }}</h4>
                    <p>识别失败</p>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon" style="background: #fff1f0;">❌</div>
                <div class="stat-info">
                    <h4>{{ recognition.unknown || 0 }}</h4>
                    <p>无法识别</p>
                </div>
            </div>
        </div>
        <!-- 搜索框 -->
        <div class="toolbar">
            <input type="text" v-model="searchData.keyword" class="search-input" placeholder="搜索用户名、识别菜品...">
            <select v-model="searchData.status" class="select-box" placeholder="请选择状态">
                <option value="">全部状态</option>
                <option value="success">识别成功</option>
                <option value="failed">识别失败</option>
                <option value="unknown">无法识别</option>
            </select>
            <!-- 时间 -->
            <select v-model="searchData.timeRange" class="select-box" placeholder="请选择时间">
                <option value="all">全部时间</option>
                <option value="today">今日</option>
                <option value="last7days">最近7天</option>
                <option value="last30days">最近30天</option>
            </select>
            <!-- 搜索按钮 -->
            <button class="btn btn-default" @click="debouncedHandleSearch" :loading="searchLoading">🔍 搜索</button>
            <button class="btn btn-default" @click="handleReset">重置</button>
        </div>
        <!-- 识图列表 -->
        <div class="table-card">
            <el-table :data="recognitionsList" style="width: 100%" v-loading="tableLoading" element-loading-text="数据加载中..." element-loading-background="rgba(255,255,255,0.7)">
                <!-- 用户 -->
                <el-table-column prop="username" label="用户名" width="150">
                    <template #default="{ row }">
                        <div class="user-cell">
                            <el-avatar :size="32" :src="row.userAvatarUrl ? (row.userAvatarUrl.startsWith('http://') || row.userAvatarUrl.startsWith('https://') ? row.userAvatarUrl : baseUrl + row.userAvatarUrl) : undefined" :icon="UserFilled" />
                            <div class="name">{{ row.userNickname }}</div>
                        </div>
                    </template>
                </el-table-column>
                <!-- 上传图片 -->
                <el-table-column prop="imageUrl" label="上传图片" width="120">
                    <template #default="{ row }">
                        <div class="food-thumb">
                            <img v-if="mediaUrlMap[row.imageMediaId]" :src="mediaUrlMap[row.imageMediaId]" alt="">
                        </div>
                    </template>
                </el-table-column>
                <!-- 识别结果 -->
                <el-table-column label="识别结果" min-width="150">
                    <template #default="{ row }">
                        <div class="food-info">
                            <div>
                                <div class="food-name">{{ row.recognizedName || row.candidateName }}</div>
                                <div class="food-confidence">{{ formatConfidence(row.confidence) }}</div>
                            </div>
                        </div>
                    </template>
                </el-table-column>
                <!-- 预估卡路里 -->
                <el-table-column prop="calorie" label="预估卡路里" width="120">
                    <template #default="{ row }">
                        <div v-if="row.calories > 500" class="calorie-badge calorie-high">🔥 {{ row.calories }} kcal
                        </div>
                        <div v-else class="calorie-badge calorie-low">🥗 {{ row.calories }} kcal</div>
                    </template>
                </el-table-column>
                <!-- 主要营养成分 -->
                <el-table-column prop="nutrient" label="主要营养成分" width="200">
                    <template #default="{ row }">
                        <div class="nutrient-bars">
                            <div class="nutrient-bar">
                                <span>蛋白质</span>
                                <div class="bar-bg">
                                    <el-progress :percentage="row.nutrition.protein.percent">
                                        <span>{{ row.nutrition.protein.grams }}g</span>
                                    </el-progress>
                                </div>

                            </div>
                            <div class="nutrient-bar">
                                <span>脂肪</span>
                                <div class="bar-bg">
                                    <el-progress :percentage="row.nutrition.fat.percent" :color="'#fa8c16'">
                                        <span>{{ row.nutrition.fat.grams }}g</span>
                                    </el-progress>
                                </div>
                            </div>
                            <div class="nutrient-bar">
                                <span>碳水</span>
                                <div class="bar-bg">
                                    <el-progress :percentage="row.nutrition.carbohydrate.percent" :color="'#52c41a'">
                                        <span>{{ row.nutrition.carbohydrate.grams }}g</span>
                                    </el-progress>
                                </div>
                            </div>
                        </div>
                    </template>
                </el-table-column>
                <!-- 状态 -->
                <el-table-column prop="status" label="状态" width="120">
                    <template #default="{ row }">
                        <span v-if="row.status == 'success'" class="tag tag-green">识别成功</span>
                        <span v-else-if="row.status == 'failed'" class="tag tag-orange">识别失败</span>
                        <span v-else class="tag tag-red">无法识别</span>
                    </template>
                </el-table-column>
                <!-- 识别时间 -->
                <el-table-column prop="createdAt" label="识别时间" width="150">
                    <template #default="{ row }">
                        {{ formatDate(row.createdAt) }}
                    </template>
                </el-table-column>
                <!-- 操作 -->
                <el-table-column label="操作" width="120" fixed="right">
                    <template #default="{ row }">
                        <button class="btn-link" style="margin-right: 5px;" @click="handleDetail(row)">详情</button>
                        <button class="btn-link danger" @click="handleDelete(row)">删除</button>
                    </template>
                </el-table-column>
            </el-table>
            <!-- 分页 -->
            <div class="pagination">
                <el-pagination background layout="total, prev, pager, next" :total="pagination.total"
                    :page-size="pagination.pageSize" :current-page="pagination.page"
                    @current-change="handleCurrentChange"></el-pagination>
            </div>
        </div>
        <!-- 删除识图记录 对话框 -->
        <delete-dialog :content1="deleteDialog.content1" :content2="deleteDialog.content2" v-model="deleteDialog.show"
            @deleteItem="debouncedHandleDeleteItem" />
        <!-- 详情 对话框 -->
        <recognition-dialog destroy-on-close v-model="recognitionDialog.show" :recognition="recognitionDialog.recognition" @submit="deleteDialog.show = true" />
    </div>
</template>

<script lang="ts" setup>
import { useDebounceFn } from '@vueuse/core'
import { getRecognitions, recognitionStatistics, deleteRecognition, detailRecognition, getUploadResource, getUploadBlob } from '@/api/recognition'
import { ElMessage } from "element-plus";
import { UserFilled } from "@element-plus/icons-vue";
import DeleteDialog from "@/components/Cook/DeleteDialog.vue";
import RecognitionDialog from "@/components/Cook/RecognitionDialog.vue";

const baseUrl = import.meta.env.VITE_APP_BASE_API;

onMounted(() => {
    getRecognitionsList()
    getRecognitionStatistics()
})
//搜索条件
const searchData = reactive({
    keyword: '',
    status: '',
    timeRange: 'all',
})
//搜索
const handleSearch = async () => {
    searchLoading.value = true;
    pagination.page = 1;
    try {
        await getRecognitionsList();
    } finally {
        searchLoading.value = false;
    }
};

const debouncedHandleSearch = useDebounceFn(handleSearch, 500)
//重置搜索
const handleReset = () => {
    pagination.page = 1;
    searchData.keyword = ''
    searchData.status = ''
    searchData.timeRange = 'all'
    getRecognitionsList();
};
//分页参数
const pagination = reactive({
    page: 1,
    pageSize: 5,
    total: 0,
})
//切换页码
const handleCurrentChange = (val: number) => {
    pagination.page = val;
    getRecognitionsList();
};

//识图列表
const recognitionsList = ref([])
const tableLoading = ref(false)
const searchLoading = ref(false)
const mediaUrlMap = ref<Record<number, string>>({})

// 根据 mediaId 解析图片 blob URL
const resolveMediaUrls = async (items: any[]) => {
  const mediaIds = [...new Set(items.map((i: any) => i.imageMediaId).filter(Boolean))] as number[]
  for (const id of mediaIds) {
    if (mediaUrlMap.value[id]) continue
    try {
      const res = await getUploadResource(id)
      const imageUrl = res?.data?.url
      if (imageUrl) {
        const blob = await getUploadBlob(imageUrl)
        mediaUrlMap.value[id] = URL.createObjectURL(blob)
      }
    } catch (e) {
      console.error('Failed to load media', id, e)
    }
  }
}

//获取识图列表
const getRecognitionsList = async () => {
    tableLoading.value = true;
    try {
        const res = await getRecognitions({
            page: pagination.page,
            pageSize: pagination.pageSize,
            keyword: searchData.keyword,
            status: searchData.status,
            timeRange: searchData.timeRange,
        })
        if (res.code === 200) {
            recognitionsList.value = res.data.items.map((item: any) => {
                return {
                    ...item,
                    candidateName: item.candidates[0]?.name || '',
                    nutrition: {
                        protein: {
                            grams: item.nutrition?.protein?.grams || 0,
                            percent: item.nutrition?.protein?.percent || 0,
                        },
                        fat: {
                            grams: item.nutrition?.fat?.grams || 0,
                            percent: item.nutrition?.fat?.percent || 0,
                        },
                        carbohydrate: {
                            grams: item.nutrition?.carbohydrate?.grams || 0,
                            percent: item.nutrition?.carbohydrate?.percent || 0,
                        },
                    },
                }
            })
            pagination.total = res.data.total
            resolveMediaUrls(recognitionsList.value)
        }
    } finally {
        tableLoading.value = false;
    }
}

//AI识图日志顶部统计
const recognition = ref({})
//获取AI识图日志顶部统计
const getRecognitionStatistics = async () => {
    const res = await recognitionStatistics()
    if (res.code === 200) {
        recognition.value = res.data

    }
}


// 格式化置信度：>1 视为百分比值，≤1 视为小数
const formatConfidence = (val: number) => {
  if (val == null) return '-'
  if (val > 1) return `${Math.round(val)}%`
  return `${Math.round(val * 100)}%`
}

// 格式化日期的函数
const formatDate = (dateStr: string): string => {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}`;
};

//删除弹窗
const deleteDialog = reactive({
    show: false,
    recognitionId: "",
    content1: "确定要删除该识图记录吗？",
    content2: "删除后用户的识图历史中也将移除该记录",
});

//打开删除识图记录弹窗
const handleDelete = (row: any) => {
    deleteDialog.show = true;
    deleteDialog.recognitionId = row.id;
};

//删除识图记录
const handleDeleteItem = () => {
    deleteRecognition(deleteDialog.recognitionId).then((res: any) => {
        if (res.code === 200) {
            ElMessage.success("删除成功");
            getRecognitionsList();
        }
    });
};

const debouncedHandleDeleteItem = useDebounceFn(handleDeleteItem, 500)

//识图详情弹窗
const recognitionDialog = reactive({
    show: false,
    recognitionId: "",
    recognition: {},
});

//打开识图详情弹窗
const handleDetail = (row: any) => {
    recognitionDialog.show = true;
    recognitionDialog.recognitionId = row.id;
    deleteDialog.recognitionId = row.id;
    getRecognitionDetail(row.id);
};

//查询识图详情
const getRecognitionDetail = async (id: string) => {
    const res = await detailRecognition(id);
    if (res.code === 200) {
        recognitionDialog.recognition = res.data;
    }
};



</script>

<style lang="scss" scoped>
.table-card {
    .food-thumb {
        width: fit-content;
        height: 50px;
        border-radius: 8px;
        background: #f0f0f0;
        overflow: hidden;

        img {
            height: 100%;
            margin: 0 auto;
        }
    }

    .food-info {
        display: flex;
        align-items: center;
        gap: 10px;

        .food-name {
            font-weight: 600;
            color: #333;
        }

        .food-confidence {
            font-size: 12px;
            color: #999;
        }
    }

    .calorie-badge {
        display: inline-flex;
        align-items: center;
        gap: 4px;
        padding: 4px 10px;
        border-radius: 16px;
        font-size: 13px;
        font-weight: 600;
    }

    .calorie-high {
        background: #fff1f0;
        color: #ff4d4f;
    }

    .calorie-low {
        background: #f6ffed;
        color: #52c41a;
    }


    .nutrient-bars {
        display: flex;
        flex-direction: column;
        gap: 3px;

        .nutrient-bar {
            display: flex;
            align-items: center;
            gap: 6px;
            font-size: 11px;
            color: #666;

            .bar-bg {
                flex: 1;
            }
        }
    }
}
</style>