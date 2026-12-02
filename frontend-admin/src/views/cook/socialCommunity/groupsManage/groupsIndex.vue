<template>
    <div>
        <div class="page-header">
            <h2>👥 群组管理</h2>
        </div>
        <div class="toolbar">
            <input class="search-input" placeholder="搜索群组名称..." v-model="pageParams.keyword"></input>
            <button class="btn btn-default" @click="debouncedHandleSearch" :loading="searchLoading">🔍 搜索</button>
            <button class="btn btn-default" @click="resetSearch">重置</button>
        </div>
        <div class="table-card">
            <el-table :data="groupList" style="width: 100%" v-loading="tableLoading" element-loading-text="数据加载中..." element-loading-background="rgba(255,255,255,0.7)">
                <!-- 群组信息 -->
                <el-table-column prop="name" label="群组名称" min-width="200">
                    <template #default="{ row }">
                        <div class="group-info">
                            <div class="group-avatar" :style="{ 'background-color': row.color || '#409eff' }">
                                {{ row.icon }}
                            </div>
                            <div style="min-width: 120px;">
                                <div class="group-name">{{ row.name }}</div>
                                <div class="group-id">{{ row.id }}</div>
                            </div>
                        </div>
                    </template>
                </el-table-column>
                <!-- 群主 -->
                <el-table-column prop="ownerNickname" label="群主" width="120"></el-table-column>
                <!-- 成员数 -->
                <el-table-column prop="memberCount" label="成员数" width="120"></el-table-column>
                <!-- 消息数 -->
                <el-table-column prop="messageCount" label="消息数" width="120"></el-table-column>
                <!-- 群公告 -->
                <el-table-column prop="noticeCount" label="群公告" width="120">
                    <template #default="{ row }">
                        <span class="tag tag-blue" v-if="row.noticeCount > 0"> {{ row.noticeCount }}条公告</span>
                        <span class="tag tag-orange" v-else> 无公告</span>
                    </template>
                </el-table-column>
                <!-- 状态 -->
                <el-table-column prop="status" label="状态" width="120">
                    <template #default="{ row }">
                        <div class="status status-normal" v-if="row.status == 'normal' || row.status == 'active'">
                            <div class="status-dot"></div>正常
                        </div>
                        <div class="status status-muted" v-if="row.status == 'warn'">
                            <div class="status-dot"></div>已警告
                        </div>
                    </template>
                </el-table-column>
                <!-- 创建时间 -->
                <el-table-column prop="createdAt" label="创建时间" width="200"></el-table-column>
                <!-- 操作 -->
                <el-table-column label="操作" width="120" fixed="right">
                    <template #default="{ row }">
                        <button class="btn-link" style="margin-right: 5px;" @click="handleDetail(row)">详情</button>
                        <button class="btn-link danger" @click="openDeleteDialog(row)">解散</button>
                    </template>
                </el-table-column>
            </el-table>
            <!-- 分页 -->
            <div class="pagination">
                <el-pagination background layout="total, prev, pager, next" :total="pageParams.total"
                    :page-size="pageParams.pageSize" :current-page="pageParams.page"
                    @current-change="handleCurrentChange"></el-pagination>
            </div>
        </div>
        <!-- 解散群组 对话框 -->
        <delete-dialog :content1="deleteDialog.content1" :content2="deleteDialog.content2"
            :confirmText="deleteDialog.confirmText" v-model="deleteDialog.show" @deleteItem="debouncedHandleDeleteItem" />
        <!-- 群组详情 对话框 -->
        <detail-group destroy-on-close v-model="detailDialog.show" :group="detailDialog.group" @deleteGroup="openDeleteDialog(detailDialog.group)" />
    </div>
</template>
<script lang="ts" setup>
import { useDebounceFn } from '@vueuse/core'
import DeleteDialog from "@/components/Cook/DeleteDialog.vue";
import DetailGroup from "@/components/Cook/DetailGroup.vue";
import { getGroups, deleteGroup, groupDetail } from "@/api/groups";
import { ElMessage } from "element-plus";
//挂在onMounted生命周期钩子
onMounted(() => {
    getGroupList();
});
//分页参数和搜索参数合并
const pageParams = reactive({
    page: 1,
    pageSize: 5,
    total: 0,
    keyword: "",
});
//切换页码
const handleCurrentChange = (val: number) => {
    pageParams.page = val;
    getGroupList();
};
//点击搜索按钮
const handleSearch = async () => {
    searchLoading.value = true
    try {
        await getGroupList();
    } finally {
        searchLoading.value = false
    }
};

const debouncedHandleSearch = useDebounceFn(handleSearch, 500)
//重置搜索条件
const resetSearch = () => {
    pageParams.page = 1;
    pageParams.keyword = "";
    getGroupList();
};

//定义群组列表变量
const groupList = ref([]);
const tableLoading = ref(false);
const searchLoading = ref(false);
// 获取群组列表
const getGroupList = () => {
    tableLoading.value = true;
    const { total, ...rest } = pageParams;
    return getGroups(rest).then((res: any) => {
        if (res.code === 200) {
            pageParams.total = res.data.total;
            groupList.value = res.data.items;
        } else {
            ElMessage.error(res.msg);
        }
    }).finally(() => {
        tableLoading.value = false;
    });
};

//删除群组弹窗
const deleteDialog = reactive({
    show: false,
    groupId: "",
    content1: "",
    content2: "",
    confirmText: "确认解散",
});

//解散群组
const handleDeleteItem = () => {
    deleteGroup(deleteDialog.groupId).then((res: any) => {
        if (res.code === 200) {
            ElMessage.success("解散成功");
            getGroupList();
        }
    });
};

const debouncedHandleDeleteItem = useDebounceFn(handleDeleteItem, 500)

//点击解散按钮后，打开删除群组弹窗
const openDeleteDialog = (row: any) => {
    deleteDialog.show = true;
    deleteDialog.groupId = row.id;
    deleteDialog.content1 = `确认删除群组 「${row.name}」 吗？`;
    deleteDialog.content2 = `解散后群内所有聊天记录将被清除，${row.memberCount}名成员将被移出群组，此操作不可恢复`;
};

//详情弹窗
const detailDialog = reactive({
    show: false,
    groupId: "",
    group: null,
});
//详情弹窗
const handleDetail = async (row: any) => {
    detailDialog.groupId = row.id;
    await getGroupDetail();
    detailDialog.show = true;
}
//查询群组详情
const getGroupDetail = async () => {
    const res = await groupDetail(detailDialog.groupId);
    if (res.code === 200) {
        detailDialog.group = res.data;
    } else {
        ElMessage.error(res.msg);
    }
}
</script>
<style lang="scss" scoped>
.group-info {
    display: flex;
    align-items: center;

    .group-avatar {
        flex-shrink: 0;
        margin-right: 12px;
        width: 44px;
        height: 44px;
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 22px;
        color: #fff;
    }

    .group-name {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        font-weight: 600;
        color: #333;
    }

    .group-id {
        font-size: 12px;
        color: #999;
    }
}
</style>
