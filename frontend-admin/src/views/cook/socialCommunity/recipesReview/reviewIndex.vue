<template>
  <div>
    <div class="page-header">
      <h2>📋 菜谱审核</h2>
    </div>
    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon" style="background-color: #fff7e6;">⏳</div>
        <div class="stat-info">
          <h4>{{ statInfo.pendingCount }}</h4>
          <p>待审核</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background-color: #f6ffed;">✅</div>
        <div class="stat-info">
          <h4>{{ statInfo.approvedCount }}</h4>
          <p>已通过</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background-color: #fff1f0;">❌</div>
        <div class="stat-info">
          <h4>{{ statInfo.rejectedCount }}</h4>
          <p>已驳回</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background-color: #e6f7ff;">📊</div>
        <div class="stat-info">
          <h4>{{ statInfo.passRate }}</h4>
          <p>通过率</p>
        </div>
      </div>
    </div>
    <div class="toolbar">
      <input type="text" v-model="searchInfo.keyword" class="search-input" placeholder="搜索菜谱名称、提交用户...">
      <select v-model="searchInfo.reviewStatus" style="width: 120px;" class="select-box" placeholder="请选择状态">
        <option label="全部状态" value=""></option>
        <option label="待审核" value="pending"></option>
        <option label="已通过" value="published"></option>
        <option label="已驳回" value="rejected"></option>
      </select>
      <select v-model="searchInfo.categoryCode" style="width: 120px;" class="select-box" placeholder="请选择分类">
        <option label="全部分类" value=""></option>
        <option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.categoryCode"></option>
      </select>
      <button class="btn btn-default" @click="debouncedHandleSearch" :loading="searchLoading">🔍 搜索</button>
      <button class="btn btn-default" @click="handleReset">重置</button>
    </div>
    <!-- 审核列表表格 -->
    <div class="table-card">
      <el-table :data="reviews" style="width: 100%" v-loading="tableLoading" element-loading-text="数据加载中..." element-loading-background="rgba(255,255,255,0.7)">
        <!-- 菜谱信息 -->
        <el-table-column prop="title" label="菜谱信息" width="250">
          <template #default="{ row }">
            <div class="recipe-info">
              <div class="recipe-thumb">
                <el-image :src="baseUrl + row.coverUrl" fit="cover">
                  <template #error>
                    <div class="image-slot">
                      <el-icon><icon-picture /></el-icon>
                    </div>
                  </template>
                </el-image>
              </div>
              <div style="width: 120px">
                <div class="recipe-name">{{ row.title }}</div>
                <div class="recipe-id">含{{ row.stepCount }}个步骤 · {{ row.hasVideo ? '有视频' : '无视频' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <!-- 提交用户 -->
        <el-table-column prop="authorName" label="提交用户" width="140">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="36" :src="row.authorAvatar ? baseUrl + row.authorAvatar : ''" :icon="UserFilled" />
              <div class="name">{{ row.authorName }}</div>
            </div>
          </template>
        </el-table-column>
        <!-- 分类 -->
        <el-table-column prop="categoryName" label="分类">
          <template #default="{ row }">
            <div class="tag" :style="{
              background: row.categoryName === '未分类' ? '#f5f5f5' : row.categoryColor,
              color: row.categoryName === '未分类' ? '#999' : getDarkPureColor(row.categoryColor),
            }">
              {{ row.categoryName }}
            </div>
          </template>
        </el-table-column>
        <!-- 难度 -->
        <el-table-column prop="difficulty" label="难度">
          <template #default="{ row }">
            <div class="tag" v-if="row.difficulty == 'easy'" style="background: #f6ffed; color: #52c41a">简单</div>
            <div class="tag" v-else-if="row.difficulty == 'medium'" style="background: #fff7e6; color: #fa8c16">中等</div>
            <div class="tag" v-else-if="row.difficulty == 'hard'" style="background: #fff1f0; color: #ff4d4f">困难</div>
            <div class="tag" v-else style="background: #f5f5f5; color: #999">{{ row.difficulty || '-' }}</div>
          </template>


        </el-table-column>
        <!-- 提交时间 -->
        <el-table-column prop="createdAt" label="提交时间" min-width="180"></el-table-column>
        <!-- 审核状态 -->
        <el-table-column prop="reviewStatus" label="审核状态">
          <template #default="{ row }">
            <div v-if="row.reviewStatus == 'pending'" class="status status-pending">
              <span class="status-dot"></span>待审核
            </div>
            <div v-else-if="row.reviewStatus == 'published'" class="status status-published">
              <span class="status-dot"></span>已通过
            </div>
            <div v-else class="status status-rejected">
              <span class="status-dot"></span>已驳回
            </div>
          </template>
        </el-table-column>
        <!-- 操作 -->
        <el-table-column prop="operation" label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <button class="btn-link" style="margin-right: 5px;" @click="handleDetailReview(row)">详情</button>
            <button v-if="row.reviewStatus == 'pending'" class="btn-link success" style="margin-right: 5px;" @click="handlePassReview(row)">通过</button>
            <button v-if="row.reviewStatus == 'pending'" class="btn-link danger" @click="handleRejectReview(row)">驳回</button>
          </template>
        </el-table-column>
      </el-table>
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination background layout="total, prev, pager, next" :total="pagination.total"
          :page-size="pagination.pageSize" :current-page="pagination.pageNum"
          @current-change="handleCurrentChange"></el-pagination>
      </div>
    </div>
    <!-- 审核详情弹窗 -->
    <DetailReviewRecipe destroy-on-close v-model="detailReviewDialog.show" :recipe="detailReviewDialog.recipe"
      @pass="handlePassReviewFromDetail" @reject="handleRejectReviewFromDetail" />
    <!-- 通过审核弹窗 -->
    <PassDialog destroy-on-close v-model="passDialog.show" :title="passDialog.title" :content1="passDialog.content1"
      :content2="passDialog.content2" :confirmText="passDialog.confirmText" @passItem="debouncedHandlePassItem" />
    <!-- 驳回审核弹窗 -->
    <RejectDialog destroy-on-close v-model="rejectDialog.show" @rejectItem="debouncedHandleRejectItem" />
  </div>
</template>
<script setup lang="ts">
import { useDebounceFn } from '@vueuse/core'
import { reviewStatistics, reviewList, passReview, rejectRecipe } from "@/api/reviewRcipes";
import { getCategories } from "@/api/categories";
import { detailRecipe } from "@/api/recipes";
import { Picture as IconPicture } from "@element-plus/icons-vue";
import { UserFilled } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import DetailReviewRecipe from "@/components/Cook/DetailReviewRecipe.vue";
import PassDialog from "@/components/Cook/PassDialog.vue";
import RejectDialog from "@/components/Cook/RejectDialog.vue";
onMounted(() => {
  getReviewStatistics();
  getReviewList();
  getCategoryList();
});
//图片路径前缀
const baseUrl = import.meta.env.VITE_APP_BASE_API;
//颜色转换
const getDarkPureColor = (hex: any) => {
  switch (hex) {
    case "#fff1f0":
      return "#ff4d4f";
    case "#fff7e6":
      return "#fa8c16";
    case "#f9f0ff":
      return "#722ed1";
    case "#f6ffed":
      return "#52c41a";
    case "#e6f7ff":
      return "#1890ff";
    case "#e6fffb":
      return "#1890ff";
    case "#fff0f6":
      return "#ff4d4f";
    case "#fffbe6":
      return "#fa8c16";
    default:
      return "#333";
  }
};
const statInfo = ref({});
// 获取审核统计数据
const getReviewStatistics = () => {
  reviewStatistics().then((res: any) => {
    if (res.code === 200) {
      statInfo.value = res.data;
    } else {
      ElMessage.error(res.msg);
    }
  });
};

// 分页参数
const pagination = ref({
  pageNum: 1,
  pageSize: 5,
  total: 0
});
//搜索条件
const searchInfo = ref({
  keyword: "",
  categoryCode: "",
  reviewStatus: ""
});

//搜索
const handleSearch = async () => {
  searchLoading.value = true;
  pagination.value.pageNum = 1;
  try {
    await getReviewList();
  } finally {
    searchLoading.value = false;
  }
};

const debouncedHandleSearch = useDebounceFn(handleSearch, 500)

//重置搜索
const handleReset = () => {
  pagination.value.pageNum = 1;
  searchInfo.value.keyword = "";
  searchInfo.value.categoryCode = "";
  searchInfo.value.reviewStatus = "";
  getReviewList();
};

//切换页码
const handleCurrentChange = (val: number) => {
  pagination.value.pageNum = val;
  getReviewList();
};

//审核列表
const reviews = ref([]);
const tableLoading = ref(false);
const searchLoading = ref(false);

// 获取审核列表
const getReviewList = () => {
  tableLoading.value = true;
  const { total, pageNum, pageSize } = pagination.value;
  return reviewList({
    pageNum, pageSize, ...searchInfo.value
  }).then((res: any) => {
    if (res.code === 200) {
      reviews.value = res.data.records;
      pagination.value.total = res.data.total;
    } else {
      ElMessage.error(res.msg);
    }
  }).finally(() => {
    tableLoading.value = false;
  });
};

//分类列表
const categoryList = ref<any[]>([]);
//查询分类列表
const getCategoryList = () => {
  getCategories().then((res: any) => {
    categoryList.value = res.data;
  });
};
// 审核详情弹窗
const detailReviewDialog = ref({
  show: false,
  recipe: {}
});
// 审核详情弹窗打开
const handleDetailReview = (recipe: any) => {
  detailReviewDialog.value.show = true;
  detailReviewDialog.value.recipe = recipe;
  getDetailReview(recipe.id);
};
//查询弹窗详情
const getDetailReview = (id: string) => {
  detailRecipe(id).then((res: any) => {
    if (res.code === 200) {
      detailReviewDialog.value.recipe = res.data;
    } else {
      ElMessage.error(res.msg);
    }
  });
};

// 通过审核弹窗
const passDialog = ref({
  show: false,
  recipeId: '',
  title: '',
  content1: '',
  content2: '',
  confirmText: '通过',
});

// 通过审核
const handlePassReview = (recipe: any) => {
  passDialog.value.show = true;
  passDialog.value.recipeId = recipe.id;
  passDialog.value.title = '确认通过';
  passDialog.value.content1 = `确定通过菜谱「${recipe.title}」的审核吗？`;
  passDialog.value.content2 = '通过后菜谱将公开展示在用户端';
  passDialog.value.confirmText = '确认通过';
};
// 通过审核确认
const handlePassItem = () => {
  passDialog.value.show = false;
  passReview(passDialog.value.recipeId).then((res: any) => {
    if (res.code === 200) {
      ElMessage.success('通过审核成功');
      getReviewList();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const debouncedHandlePassItem = useDebounceFn(handlePassItem, 500)
// 驳回审核弹窗
const rejectDialog = ref({
  show: false,
  recipeId: '',
});
const handleRejectReview = (row: any) => {
  rejectDialog.value.show = true;
  rejectDialog.value.recipeId = row.id;
}

// 从详情弹窗点击「通过审核」
const handlePassReviewFromDetail = () => {
  const recipe = detailReviewDialog.recipe;
  passDialog.value.show = true;
  passDialog.value.recipeId = recipe.id;
  passDialog.value.title = '确认通过';
  passDialog.value.content1 = `确定通过菜谱「${recipe.title}」的审核吗？`;
  passDialog.value.content2 = '通过后菜谱将公开展示在用户端';
  passDialog.value.confirmText = '确认通过';
}

// 从详情弹窗点击「驳回」
const handleRejectReviewFromDetail = () => {
  rejectDialog.value.show = true;
  rejectDialog.value.recipeId = detailReviewDialog.recipe.id;
}

// TODO:等用户端添加待审核菜谱功能后测试
// 驳回审核确认
const handleRejectItem = (formData: any) => {
  console.log(formData);
  rejectRecipe(rejectDialog.value.recipeId, formData).then((res: any) => {
    if (res.code === 200) {
      ElMessage.success('驳回审核成功');
      getReviewList();
      getReviewStatistics();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const debouncedHandleRejectItem = useDebounceFn(handleRejectItem, 500)

</script>
<style lang="scss" scoped>
.el-image {
  width: 100%;
  height: 100%;
  border-radius: 6px;
  overflow: hidden;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: var(--el-fill-color-light);
  color: var(--el-text-color-secondary);
  font-size: 30px;
}

.table-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  overflow: hidden;

  .recipe-info {
    width: 176px;
    display: flex;
    justify-content: space-between;
    align-items: center;

    .recipe-thumb {
      width: 60px;
      height: 45px;
      border-radius: 6px;
      object-fit: cover;
      background: #f0f0f0;
      margin-right: 12px;
    }

    .recipe-name {
      font-weight: 600;
      color: #333;
    }

    .recipe-id {
      font-size: 12px;
      color: #999;
    }
  }

  .tag {
    display: inline-block;
    padding: 2px 8px;
    border-radius: 4px;
    font-size: 12px;
  }



  .name {
    font-size: 14px;
    color: #333;
  }
}

.status {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;

  .status-dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
  }
}

.status-pending {
  color: #fa8c16;

  .status-dot {
    background: #fa8c16;
  }
}

.status-published {
  color: #52c41a;

  .status-dot {
    background: #52c41a;
  }
}

.status-rejected {
  color: #ff4d4f;

  .status-dot {
    background: #ff4d4f;
  }
}
</style>
