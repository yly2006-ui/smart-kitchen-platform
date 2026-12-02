<template>
  <div>
    <div class="page-header">
      <h2>🏷️ 菜谱分类</h2>
      <button class="btn btn-primary" @click="openAddDialog()">
        ＋ 新增分类
      </button>
    </div>
    <div class="category-grid" v-loading="tableLoading" element-loading-text="数据加载中..." element-loading-background="rgba(255,255,255,0.7)">
      <div class="category-card" v-for="item in categoryList" :key="item.id">
        <div class="category-icon" :style="{ backgroundColor: item.color }">
          {{ item.icon }}
        </div>
        <div class="category-name">{{ item.name }}</div>
        <div class="category-desc">{{ item.description }}</div>
        <div class="category-stats">
          <div class="category-count">
            <strong>{{ item.recipeCount }}</strong> 个菜谱
          </div>
          <div class="category-actions">
            <div class="btn btn-sm btn-default" @click="openEditDialog(item)">编辑</div>
            <div class="btn btn-sm btn-danger" @click="handleDelete(item)">删除</div>
          </div>
        </div>
      </div>
    </div>
    <!-- 添加、编辑分类 对话框 -->
    <add-edit-category 
    v-model="AddEditCategoryDialog.show" 
    :category="AddEditCategoryDialog.category"
      :mode="AddEditCategoryDialog.mode" 
      @success="handleSuccess" />
    <!-- 删除菜谱 对话框 -->
    <delete-dialog :content1="deleteDialog.content1" :content2="deleteDialog.content2" v-model="deleteDialog.show"
      @deleteItem="debouncedHandleDeleteItem" />
  </div>
</template>
<script setup lang="ts">
//分类列表
import { useDebounceFn } from '@vueuse/core'
import { getCategories, deleteCategory, getCategory } from "@/api/categories";
import { ElMessage } from "element-plus";
import DeleteDialog from "@/components/Cook/DeleteDialog.vue";
import AddEditCategory from "@/components/Cook/AddEditCategory.vue";

const categoryList = ref([]);
const tableLoading = ref(false);

onMounted(() => {
  getCategoryList();
});

//查询分类列表
const getCategoryList = () => {
  tableLoading.value = true;
  getCategories().then((res: any) => {
    categoryList.value = res.data;
  }).finally(() => {
    tableLoading.value = false;
  });
};

//删除分类
const deleteDialog = ref({
  show: false,
  id: '',
  content1: '',
  content2: '',
});
//打开删除分类弹窗
const handleDelete = (row: any) => {
  deleteDialog.value.show = true;
  deleteDialog.value.id = row.id;
  deleteDialog.value.content1 = `确认删除分类 「${row.name}」 吗？`;
  deleteDialog.value.content2 = `该分类下有 ${row.recipeCount} 个菜谱，删除后菜谱将变为未分类状态`;
}
//删除分类
const handleDeleteItem = () => {
  deleteCategory(deleteDialog.value.id).then((res: any) => {
    if (res.code === 200) {
      ElMessage.success("删除成功");
      getCategoryList();
    } else {
      ElMessage.error(res.msg);
    }
  });
}

const debouncedHandleDeleteItem = useDebounceFn(handleDeleteItem, 500)

//新增、编辑分类弹窗
const AddEditCategoryDialog = reactive({
  show: false,
  mode: 'add',
  categoryId: '',
  category: null,
});

// 新增分类弹窗
const openAddDialog = () => {
  AddEditCategoryDialog.mode = 'add';
  AddEditCategoryDialog.categoryId = '';
  AddEditCategoryDialog.category = {};
  AddEditCategoryDialog.show = true;
};
// 编辑分类弹窗
const openEditDialog = async (row: any) => {
  AddEditCategoryDialog.mode = 'edit';
  AddEditCategoryDialog.categoryId = row.id;
  await getCategoryDetail(row.id);
  AddEditCategoryDialog.show = true;
};
//查询分类详情
const getCategoryDetail = async (categoryId: string) => {
  const res = await getCategory(categoryId);
  AddEditCategoryDialog.category = res.data;
};

// 操作成功回调
const handleSuccess = () => {
  getCategoryList();
};
</script>
<style lang="scss" scoped>
.category-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;

  .category-card {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
    transition: all 0.3s;
    cursor: pointer;
    position: relative;
    display: flex;
    flex-direction: column;
    min-height: 220px;

    .category-icon {
      width: 64px;
      height: 64px;
      border-radius: 16px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 32px;
      margin-bottom: 14px;
      flex-shrink: 0;
    }

    .category-name {
      font-size: 16px;
      font-weight: 600;
      color: #333;
      margin-bottom: 6px;
      flex-shrink: 0;
    }

    .category-desc {
      font-size: 13px;
      color: #999;
      line-height: 1.5;
      flex: 1;
    }

    .category-stats {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-top: 12px;
      flex-shrink: 0;

      .category-count {
        font-size: 13px;
        color: #666;

        strong {
          color: #ff6b35;
          font-size: 18px;
        }
      }

      .category-actions {
        display: flex;
        gap: 8px;
        opacity: 0;
        transition: opacity 0.3s;
      }
    }

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);

      .category-actions {
        opacity: 1;
      }
    }
  }
}
</style>
