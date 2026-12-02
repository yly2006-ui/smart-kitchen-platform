<template>
  <div>
    <div class="page-header">
      <h2>📖 菜谱管理</h2>
      <button class="btn btn-primary" @click="openAddDialog()">
        ＋ 新增菜谱
      </button>
    </div>
    <!-- 搜索栏 -->
    <div class="toolbar">
      <input class="search-input" v-model="searchForm.keyword" placeholder="搜索菜谱名称、食材..."
        style="max-width: 240px; min-width: 200px" />
      <select class="search-input" v-model="searchForm.categoryCode" placeholder="全部分类" style="width: 150px">
        <option value="">全部分类</option>
        <option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.categoryCode"></option>
      </select>
      <select class="search-input" v-model="searchForm.difficulty" placeholder="全部难度" style="width: 120px">
        <option value="">全部难度</option>
        <option label="简单" value="easy"></option>
        <option label="中等" value="medium"></option>
        <option label="困难" value="hard"></option>
      </select>
      <select class="search-input" v-model="searchForm.publishStatus" placeholder="全部状态" style="width: 120px">
        <option value="">全部状态</option>
        <option label="已上架" value="online"></option>
        <option label="已下架" value="offline"></option>
      </select>
      <!-- 按钮 -->
      <button class="btn btn-default" @click="debouncedHandleSearch" :loading="searchLoading">🔍 搜索</button>
      <button class="btn btn-default" @click="handleReset">重置</button>

    </div>
    <!-- 表格 -->
    <div class="table-card">
      <el-table :data="recipeList" style="width: 100%" v-loading="tableLoading" element-loading-text="数据加载中..."
        element-loading-background="rgba(255,255,255,0.7)">
        <!-- ID -->
        <el-table-column prop="id" label="ID" width="80" align="center" />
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
              <div style="width: 100px">
                <div class="recipe-name">{{ row.title }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <!-- 分类 -->
        <el-table-column label="分类" width="150">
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
        <el-table-column label="难度" width="150">
          <template #default="{ row }">
            <div class="tag" v-if="row.difficulty == 'easy'" style="background: #f6ffed; color: #52c41a">
              {{ row.difficultyName }}
            </div>
            <div class="tag" v-else-if="row.difficulty == 'medium'" style="background: #fff7e6; color: #fa8c16">
              {{ row.difficultyName }}
            </div>
            <div class="tag" v-else-if="row.difficulty == 'hard'" style="background: #fff1f0; color: #ff4d4f">
              {{ row.difficultyName }}
            </div>
            <div class="tag" v-else style="background: #f5f5f5; color: #999">{{ row.difficulty || '-' }}</div>
          </template>
        </el-table-column>
        <!-- 所需时间 -->
        <el-table-column prop="cookTime" label="所需时间" width="150">
        </el-table-column>
        <!-- 点赞数 -->
        <el-table-column prop="likeCount" label="点赞数" width="100"></el-table-column>
        <!-- 状态 -->
        <el-table-column prop="publishStatus" label="状态" width="150">
          <template #default="{ row }">
            <div v-if="row.publishStatus == 'online'" style="color: #52c41a">
              已上架
            </div>
            <div v-else style="color: #ff4d4f">已下架</div>
          </template>
        </el-table-column>
        <!-- 创建时间 -->
        <el-table-column prop="createdAt" label="创建时间" min-width="200"></el-table-column>
        <!-- 操作 -->
        <el-table-column label="操作" width="130" align="center" fixed="right">
          <template #default="scope">
            <button class="btn-link" style="margin-right: 5px;" @click="openUpdateDialog(scope.row)">
              编辑
            </button>
            <button class="btn-link" style="margin-right: 5px;" @click="openDetailDialog(scope.row)">
              详情
            </button>
            <button class="btn-link danger" @click="handleDelete(scope.row)">
              删除
            </button>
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
    <!-- 添加/编辑菜谱 对话框 -->
    <add-edit-recipe destroy-on-close v-model="addEditRecipeDialog.show" :recipe="addEditRecipeDialog.recipe"
      :mode="addEditRecipeDialog.mode" :categoryList="categoryList" @success="getRecipeList" />
    <!-- 菜谱详情 对话框 -->
    <detail-recipe destroy-on-close v-model="detailRecipeDialog.show" :recipe="detailRecipeDialog.recipe" @edit="handleEditFromDetail" />
    <!-- 删除菜谱 对话框 -->
    <delete-dialog :content1="deleteDialog.content1" :content2="deleteDialog.content2" v-model="deleteDialog.show"
      @deleteItem="debouncedHandleDeleteItem" />
  </div>
</template>
<script setup lang="ts">
import { useDebounceFn } from '@vueuse/core'
import AddEditRecipe from "@/components/Cook/AddEditRecipe.vue";
import DeleteDialog from "@/components/Cook/DeleteDialog.vue";
import DetailRecipe from "@/components/Cook/DetailRecipe.vue";
import { Picture as IconPicture } from "@element-plus/icons-vue";
import { ElMessage, ElLoading } from "element-plus";
import {
  getList,
  updateRecipe,
  detailRecipe,
  deleteRecipe,
  createRecipe,
} from "@/api/recipes";
import { getCategories } from "@/api/categories";
//图片路径前缀
const baseUrl = import.meta.env.VITE_APP_BASE_API;
// 表格加载状态
const tableLoading = ref(false);
const searchLoading = ref(false);
//搜索表单
const searchForm = reactive({
  keyword: "",
  categoryCode: "",
  difficulty: "",
  publishStatus: "",
});

//分页
const pagination = reactive({
  total: 0,
  pageNum: 1,
  pageSize: 5,
});

//菜谱列表
const recipeList = ref<any[]>([]);

//分类列表
const categoryList = ref<any[]>([]);

onMounted(() => {
  getRecipeList();
  getCategoryList();
});
//查询菜谱列表
// 查询菜谱列表
const getRecipeList = async () => {
  tableLoading.value = true;
  try {
    const res: any = await getList({
      ...searchForm,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
    });
    pagination.total = res.data.total;
    recipeList.value = res.data.records;
  } finally {
    tableLoading.value = false;
  }
};

//查询分类列表
const getCategoryList = () => {
  getCategories().then((res: any) => {
    categoryList.value = res.data;
  });
};

//搜索
const handleSearch = async () => {
  searchLoading.value = true;
  pagination.pageNum = 1;
  try {
    await getRecipeList();
  } finally {
    searchLoading.value = false;
  }
};

const debouncedHandleSearch = useDebounceFn(handleSearch, 500)

//重置搜索
const handleReset = () => {
  pagination.pageNum = 1;
  searchForm.keyword = "";
  searchForm.categoryCode = "";
  searchForm.difficulty = "";
  searchForm.publishStatus = "";
  getRecipeList();
};

//切换页码
const handleCurrentChange = (val: number) => {
  pagination.pageNum = val;
  getRecipeList();
};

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

//删除弹窗
const deleteDialog = reactive({
  show: false,
  recipeId: "",
  content1: "",
  content2: "删除后数据将无法恢复，关联的视频资源也会被解除绑定",
});

//打开删除菜谱弹窗
const handleDelete = (row: any) => {
  deleteDialog.show = true;
  deleteDialog.recipeId = row.id;
  deleteDialog.content1 = `确认删除菜谱 「${row.title}」 吗？`;
};
//删除菜谱
const handleDeleteItem = () => {
  deleteRecipe(deleteDialog.recipeId).then((res: any) => {
    if (res.code === 200) {
      ElMessage.success("删除成功");
      getRecipeList();
    }
  });
};

const debouncedHandleDeleteItem = useDebounceFn(handleDeleteItem, 500)

//添加/编辑菜谱 对话框
const addEditRecipeDialog = reactive({
  show: false,
  mode: "add",
  recipeId: "",
  recipe: {},
});


//菜谱详情 对话框
const detailRecipeDialog = reactive({
  show: false,
  recipeId: "",
  recipe: {},
});

//打开添加菜谱对话框
const openAddDialog = () => {
  addEditRecipeDialog.show = true;
  addEditRecipeDialog.mode = "add";
  addEditRecipeDialog.recipeId = "";
};

//打开编辑菜谱对话框
const openUpdateDialog = async (row: any) => {
  // 👉 打开全屏 loading
  const loading = ElLoading.service({
    lock: true,
    text: "正在加载菜谱数据...",
    background: "rgba(0, 0, 0, 0.7)",
  });

  try {
    // 先加载数据
    const res = await detailRecipe(row.id);
    addEditRecipeDialog.recipe = res.data;
    addEditRecipeDialog.mode = "edit";

    // 数据加载完 → 打开弹窗
    addEditRecipeDialog.show = true;
  } finally {
    // 关闭 loading
    loading.close();
  }
};

//打开详情对话框
const openDetailDialog = async (row: any) => {
  // 👉 打开全屏 loading
  const loading = ElLoading.service({
    lock: true,
    text: "正在加载菜谱详情...",
    background: "rgba(0, 0, 0, 0.7)",
  });

  try {
    const res = await detailRecipe(row.id);
    detailRecipeDialog.recipe = res.data;
    detailRecipeDialog.show = true;
  } finally {
    loading.close();
  }
};

// 操作成功回调
const handleSuccess = () => {
  getRecipeList();
};

// 从详情跳转到编辑
const handleEditFromDetail = () => {
  detailRecipeDialog.show = false;
  addEditRecipeDialog.recipe = detailRecipeDialog.recipe;
  addEditRecipeDialog.mode = 'edit';
  addEditRecipeDialog.show = true;
};

</script>
<style scoped lang="scss">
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

  .pagination {
    display: flex;
    align-items: center;
    justify-content: end;
    padding: 16px;
  }
}
</style>
