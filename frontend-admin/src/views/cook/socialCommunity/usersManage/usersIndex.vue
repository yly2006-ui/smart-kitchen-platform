<template>
    <div>
        <div class="page-header">
            <h2>👤 用户管理</h2>
        </div>
        <div class="toolbar">
            <input class="search-input" v-model="searchParams.keyword" placeholder="搜索用户名、手机号..."></input>
            <select class="select-box" v-model="searchParams.status" placeholder="请选择状态" style="width: 120px">
                <option label="全部" value=""></option>
                <option label="正常" value="normal"></option>
                <option label="已禁言" value="muted"></option>
                <option label="已封禁" value="banned"></option>
            </select>
            <button class="btn btn-default" @click="debouncedSearchUsers" :loading="searchLoading">🔍 搜索</button>
            <button class="btn btn-default" @click="resetSearch">重置</button>
        </div>
        <div class="table-card">
            <el-table :data="userList" style="width: 100%" v-loading="tableLoading" element-loading-text="数据加载中..." element-loading-background="rgba(255,255,255,0.7)">
                <el-table-column label="用户信息" min-width="150px">
                    <template #default="{ row }">
                        <div class="user-info">
                            <el-avatar :size="40" :src="row.avatarUrl || undefined" :icon="UserFilled" />
                            <div>
                                <div class="user-name">{{ row.nickname }}</div>
                                <div class="user-id">{{ row.id }}</div>
                            </div>
                        </div>
                    </template>
                </el-table-column>
                <el-table-column prop="phone" label="手机号"></el-table-column>
                <el-table-column label="作品数">
                    <template #default="{ row }">
                        {{ row.postCount + row.recipeCount }}
                    </template>
                </el-table-column>
                <el-table-column prop="followerCount" label="收藏数"></el-table-column>
                <el-table-column prop="createdAt" label="注册时间">
                    <template #default="{ row }">
                        {{ formatDate(row.createdAt) }}
                    </template>
                </el-table-column>
                <el-table-column prop="status" label="状态">
                    <template #default="{ row }">
                        <div v-if="row.status == 'normal'" class="status status-normal">
                            <div class="status-dot"></div>
                            正常
                        </div>
                        <div class="status status-muted" v-else-if="row.status == 'muted'">
                            <div class="status-dot"></div>已禁言
                        </div>
                        <div class="status status-banned" v-else>
                            <div class="status-dot"></div>
                            已封禁
                        </div>
                    </template>
                </el-table-column>
                <el-table-column label="操作" fixed="right" width="120px">
                    <template #default="{ row }">
                        <button class="btn-link" style="margin-right: 8px;" @click="handleDetailUser(row)">详情</button>
                        <button v-if="row.status == 'normal'" class="btn-link warning"
                            @click="handleBanUser(row)">封禁</button>
                        <button v-else class="btn-link" @click="handleRemovePunishment(row)">解禁</button>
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
        <!-- 通过审核弹窗 -->
        <PassDialog destroy-on-close v-model="passDialog.show" :title="passDialog.title" :content1="passDialog.content1"
            :content2="passDialog.content2" :confirmText="passDialog.confirmText"
            @passItem="debouncedHandleRemovePunishmentItem">
        </PassDialog>
        <!-- 封禁用户弹窗 -->
        <BanUserDialog destroy-on-close v-model="banUserDialog.show" @submit="debouncedHandleBanUserItem">
        </BanUserDialog>
        <!-- 详情弹窗 -->
        <DetailUser destroy-on-close v-model="detailUserDialog.show" :user="detailUserDialog.user"
            @banUser="handleDetailBanUser"
            @unbanUser="handleDetailUnbanUser">
        </DetailUser>
    </div>
</template>
<script lang="ts" setup>
import { useDebounceFn } from '@vueuse/core'
import { getUsers, removePunishment, userDetail, blockUser, banUser } from "@/api/users";
import { ElMessage } from "element-plus";
import PassDialog from "@/components/Cook/PassDialog.vue";
import BanUserDialog from "@/components/Cook/banUserDialog.vue";
import DetailUser from "@/components/Cook/DetailUser.vue";
import { UserFilled } from "@element-plus/icons-vue";

//搜索条件
const searchParams = reactive({
    keyword: "",
    status: "",
});
//分页参数
const pageParams = reactive({
    page: 1,
    pageSize: 5,
    total: 0
});
//切换页码
const handleCurrentChange = (val: number) => {
    pageParams.page = val;
    searchUsers();
};
onMounted(() => {
    searchUsers();
});


//定义用户列表变量
const userList = ref([]);
const tableLoading = ref(false);
const searchLoading = ref(false);
// 获取用户列表
const searchUsers = () => {
    searchLoading.value = true;
    tableLoading.value = true;
    return getUsers({
        ...pageParams,
        ...searchParams
    }).then((res: any) => {
        console.log(res);

        if (res.code === 200) {
            pageParams.total = res.data.total;
            userList.value = res.data.items;
        } else {
            ElMessage.error(res.msg);
        }
    }).finally(() => {
        searchLoading.value = false;
        tableLoading.value = false;
    });
};

const debouncedSearchUsers = useDebounceFn(searchUsers, 500)

//重置搜索条件
const resetSearch = () => {
    pageParams.page = 1;
    searchParams.keyword = "";
    searchParams.status = "";
    searchUsers();
};

// 格式化日期的函数
const formatDate = (dateStr: string): string => {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
};

// 通过审核弹窗
const passDialog = ref({
    show: false,
    userId: '',
    title: '',
    content1: '',
    content2: '',
    confirmText: '通过',
});

// 通过审核
const handleRemovePunishment = (user: any) => {
    passDialog.value.show = true;
    passDialog.value.userId = user.id;
    passDialog.value.title = '解除封禁';
    passDialog.value.content1 = `确定要解除该用户的封禁状态吗？`;
    passDialog.value.content2 = '解封后用户将恢复正常使用权限';
    passDialog.value.confirmText = '确认解封';
};
// 通过审核确认
const handleRemovePunishmentItem = () => {
    passDialog.value.show = false;
    removePunishment(passDialog.value.userId).then((res: any) => {
        if (res.code === 200) {
            ElMessage.success('解封成功');
            searchUsers();
        } else {
            ElMessage.error(res.msg);
        }
    });
};

const debouncedHandleRemovePunishmentItem = useDebounceFn(handleRemovePunishmentItem, 500)

// 封禁用户弹窗
const banUserDialog = ref({
    show: false,
    userId: '',
});

// 封禁用户
const handleBanUser = (user: any) => {
    banUserDialog.value.show = true;
    banUserDialog.value.userId = user.id;
}

// 封禁用户确认
const handleBanUserItem = (formData: any) => {
    const { banType, durationType, reason } = formData;
    if (banType == 'muting') {
        blockUser(banUserDialog.value.userId, {
            durationType,
            reason,
        }).then((res: any) => {
            if (res.code === 200) {
                ElMessage.success('禁言成功');
                searchUsers();
            } else {
                ElMessage.error(res.msg);
            }
        });
    }else{
        banUser(banUserDialog.value.userId, {
            durationType,
            reason,
        }).then((res: any) => {
            if (res.code === 200) {
                ElMessage.success('封禁成功');
                searchUsers();
            } else {
                ElMessage.error(res.msg);
            }
        });
    }
}

const debouncedHandleBanUserItem = useDebounceFn(handleBanUserItem, 500)


// 详情弹窗
const detailUserDialog = ref({
    show: false,
    userId: '',
    user: null as any,

});
const handleDetailUser = async (user: any) => {
    detailUserDialog.value.userId = user.id;
    detailUserDialog.value.user = null;
    try {
        const res: any = await userDetail(Number(user.id));
        if (res.code === 200) {
            detailUserDialog.value.user = res.data;
        } else {
            ElMessage.error(res.msg);
            return;
        }
    } catch {
        ElMessage.error('获取用户详情失败');
        return;
    }
    detailUserDialog.value.show = true;
}

// 从详情弹窗发起封禁
const handleDetailBanUser = (userId: string | number) => {
    banUserDialog.value.show = true;
    banUserDialog.value.userId = userId;
};

// 从详情弹窗发起解禁
const handleDetailUnbanUser = (userId: string | number) => {
    removePunishment(userId).then((res: any) => {
        if (res.code === 200) {
            ElMessage.success('解封成功');
            searchUsers();
        } else {
            ElMessage.error(res.msg);
        }
    });
};
</script>
<style lang="scss" scoped>
.user-info {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .user-name {
    font-weight: 600;
    color: #333;
  }

  .user-id {
    font-size: 12px;
    color: #999;
  }
</style>
