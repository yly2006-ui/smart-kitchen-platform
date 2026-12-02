<template>
    <div>
        <!-- 页面标题 -->
        <div class="page-header">
            <h2>📋 对话日志</h2>
        </div>
        <!-- 统计信息 -->
        <div class="stats-row">
            <div class="stat-card">
                <div class="stat-icon" style="background: #e6f7ff;">💬</div>
                <div class="stat-info">
                    <h4>{{ conversation.total || 0 }}</h4>
                    <p>今日对话数</p>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon" style="background: #f6ffed;">✅</div>
                <div class="stat-info">
                    <h4>{{ conversation.normal || 0 }}</h4>
                    <p>今日正常对话</p>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon" style="background: #fff7e6;">⚠️</div>
                <div class="stat-info">
                    <h4>{{ conversation.warning || 0 }}</h4>
                    <p>今日标记警告</p>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon" style="background: #fff1f0;">🚫</div>
                <div class="stat-info">
                    <h4>{{ conversation.violation || 0 }}</h4>
                    <p>今日标记违规</p>
                </div>
            </div>
        </div>
        <!-- 搜索框 -->
        <div class="toolbar">
            <input type="text" v-model="searchData.keyword" class="search-input" placeholder="搜索对话内容、用户名...">
            <select v-model="searchData.flag" class="select-box" placeholder="请选择标记">
                <option value="">全部标记</option>
                <option value="normal">正常</option>
                <option value="warning">警告</option>
                <option value="violation">违规</option>
            </select>
            <!-- 类型：识图模型无对话功能，暂时隐藏 -->
            <!-- <select v-model="searchData.modelType" class="select-box" placeholder="请选择模型类型">
                <option value="">全部类型</option>
                <option value="chat">聊天模型</option>
                <option value="vision">识图模型</option>
            </select> -->
            <!-- 搜索按钮 -->
            <button class="btn btn-default" @click="debouncedHandleSearch" :loading="searchLoading">🔍 搜索</button>
            <button class="btn btn-default" @click="handleReset">重置</button>
        </div>
        <!-- 对话列表 -->
        <div class="table-card">
            <el-table :data="conversationsList" style="width: 100%" v-loading="tableLoading" element-loading-text="数据加载中..." element-loading-background="rgba(255,255,255,0.7)">
                <!-- 用户 -->
                <el-table-column prop="user" label="用户名" width="120">
                    <template #default="{ row }">
                        <div class="user-cell">
                            <el-avatar :size="28" :src="row.userAvatarUrl" :icon="UserFilled" />
                            <div class="name">{{ row.userNickname }}</div>
                        </div>
                    </template>
                </el-table-column>
                <!-- 提问内容 -->
                <el-table-column prop="title" label="提问内容" width="200">
                    <template #default="{ row }">
                        <div class="question-preview">
                            <div class="question">{{ row.title }}</div>
                        </div>
                    </template>
                </el-table-column>
                <!-- 对话类型 -->
                <el-table-column prop="modelType" label="模型类型" width="120">
                    <template #default="{ row }">
                        <span v-if="row.modelType === 'chat'" class="tag tag-green">聊天模型</span>
                        <span v-else-if="row.modelType === 'vision'" class="tag tag-orange">识图模型</span>
                        <span v-else class="tag" style="background: #f5f5f5; color: #999">{{ row.modelType || '-' }}</span>
                    </template>
                </el-table-column>
                <!-- 使用模型 -->
                <el-table-column prop="modelName" label="使用模型" width="150">
                    <template #default="{ row }">
                        <span class="tag tag-blue">{{ row.modelName }}</span>
                    </template>
                </el-table-column>
                <!-- Token消耗 -->
                <el-table-column prop="inputTokens" label="Token消耗" width="120"></el-table-column>
                <!-- 标记 -->
                <el-table-column label="标记" width="120">
                    <template #default="{ row }">
                        <span v-if="row.flag === 'normal'" class="flag-badge flag-normal">✅ 正常</span>
                        <span v-else-if="row.flag === 'warning'" class="flag-badge flag-warning">⚠️ 警告</span>
                        <span v-else-if="row.flag === 'violation'" class="flag-badge flag-danger">🚫 违规</span>
                        <span v-else class="flag-badge" style="background: #f5f5f5; color: #999">{{ row.flag || '-' }}</span>
                    </template>
                </el-table-column>
                <!-- 时间 -->
                <el-table-column label="时间" width="180">
                    <template #default="{ row }">
                        {{ row.createdAt ? dayjs(row.createdAt).format('YYYY-MM-DD HH:mm:ss') : '' }}
                    </template>
                </el-table-column>
                <!-- 操作 -->
                <el-table-column label="操作" width="120" fixed="right">
                    <template #default="{ row }">
                        <button class="btn-link" style="margin-right: 5px;" @click="handleDetail(row)">详情</button>
                        <button class="btn-link danger" @click="handleFlag(row)">标记</button>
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
        <!-- 对话详情弹窗 -->
        <DetailConversation destroy-on-close v-model="detailDialog.show" :conversation="detailDialog.conversation" @submit="flagDialog.show = true" />
        <!-- 标记弹窗 -->
        <FlagDialog destroy-on-close v-model="flagDialog.show" @submit="debouncedHandleSubmitFlag" />
    </div>
</template>

<script lang="ts" setup>
import { useDebounceFn } from '@vueuse/core'
import { getConversations, conversationStatistics, detailConversation, markConversation } from '@/api/conversation'
import DetailConversation from '@/components/Cook/DetailConversation.vue'
import FlagDialog from '@/components/Cook/FlagDialog.vue'
import { UserFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus';
import dayjs from "dayjs";
onMounted(() => {
    getConversationsList()
    getConversationStatistics()
})
//搜索条件
const searchData = reactive({
    keyword: '',
    flag: '',
    modelType: '',
})
//搜索
const handleSearch = async () => {
    searchLoading.value = true;
    pagination.page = 1;
    try {
        await getConversationsList();
    } finally {
        searchLoading.value = false;
    }
};

const debouncedHandleSearch = useDebounceFn(handleSearch, 500)
//重置搜索
const handleReset = () => {
    pagination.page = 1;
    searchData.keyword = ''
    searchData.flag = ''
    searchData.modelType = ''
    getConversationsList();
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
    getConversationsList();
};

//对话列表
const conversationsList = ref([])
const tableLoading = ref(false)
const searchLoading = ref(false)
//获取对话列表
const getConversationsList = async () => {
    tableLoading.value = true;
    try {
        const { total, page, pageSize } = pagination
        const res = await getConversations({
            ...searchData,
            page,
            pageSize,
        })
        if (res.code === 200) {
            conversationsList.value = res.data.items || []
            pagination.total = res.data.total || 0
        }
    } finally {
        tableLoading.value = false;
    }
}

//AI对话日志顶部统计
const conversation = ref({})
//获取AI对话日志顶部统计
const getConversationStatistics = async () => {
    const res = await conversationStatistics()
    if (res.code === 200) {
        conversation.value = res.data
    }
}

//详情弹窗
const detailDialog = reactive({
    show: false,
    conversationId: '',
    conversation: null,
})
//详情弹窗打开
const handleDetail = async (row: any) => {
    detailDialog.conversationId = row.conversationId
    await getConversationDetail(row.conversationId)
    detailDialog.show = true
}
//查询详情
const getConversationDetail = async (id: string) => {
    const res = await detailConversation(id)
    if (res.code === 200) {
        detailDialog.conversation = res.data
    }
}
//标记弹窗
const flagDialog = reactive({
    show: false,
    conversationId: '',
    flag: '',
})
//标记弹窗打开
const handleFlag = (row: any) => {
    console.log(row.conversationId);
    flagDialog.show = true
    flagDialog.conversationId = row.conversationId
}
//提交标记
const handleSubmitFlag = (formData: any) => {
    markConversation(flagDialog.conversationId, formData).then((res: any) => {
        if (res.code == 200) {
            ElMessage.success('标记成功');
            getConversationsList()
        }
    })
}

const debouncedHandleSubmitFlag = useDebounceFn(handleSubmitFlag, 500)
</script>

<style lang="scss" scoped>
.table-card {

    .question-preview {
        max-width: 280px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        font-size: 13px;
        color: #666;
    }

    .flag-badge {
        display: inline-flex;
        align-items: center;
        gap: 4px;
        padding: 2px 8px;
        border-radius: 4px;
        font-size: 12px;
        cursor: pointer;
    }

    .flag-normal {
        background: #f6ffed;
        color: #52c41a;
    }

    .flag-danger {
        background: #fff1f0;
        color: #ff4d4f;
    }

    .flag-warning {
        background: #fff7e6;
        color: #fa8c16;
    }

    .user-cell {
        display: flex;
        align-items: center;
        gap: 8px;

        .name {
            font-size: 14px;
            color: #333;
        }
    }
}
</style>