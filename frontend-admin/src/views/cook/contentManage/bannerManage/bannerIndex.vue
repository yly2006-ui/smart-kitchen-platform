<template>
  <div>
    <div class="page-header">
      <h2>🖼️ 轮播图管理</h2>
      <button class="btn btn-primary" @click="openAddDialog()">
        ＋ 新增轮播图
      </button>
    </div>
    <div class="tip-bar">
      💡 提示：轮播图将展示在用户端首页顶部，建议尺寸 750×330px，支持 JPG/PNG
      格式，单张不超过 2MB。最多可配置 8 张轮播图。
    </div>
    <div class="banner-grid" v-loading="tableLoading" element-loading-text="数据加载中..." element-loading-background="rgba(255,255,255,0.7)">
      <div class="banner-card" v-for="(item, index) in bannerList" :key="item.id">
        <div class="banner-image">
          <img :src="baseUrl + item.imageUrl" alt="" />
          <div class="sort-badge">排序：{{ item.sortNo }}</div>
          <div class="status-badge status-active" v-if="item.status == 'online'">
            已上架
          </div>
          <div class="status-badge status-inactive" v-if="item.status == 'offline'">
            已下架
          </div>
        </div>
        <div class="banner-info">
          <div class="banner-title">
            <span>{{ item.title }}</span>
          </div>
          <div class="banner-desc">
            {{ item.subtitle }}
          </div>
          <div class="banner-meta">
            <div class="meta-item">
              📅 {{ item.startAt }} ~ {{ item.endAt }}
            </div>
            <div class="meta-item">👁️ 展示 {{ item.exposureCount }} 次</div>
            <div class="meta-item">👆 点击 {{ item.clickCount }} 次</div>
          </div>
          <div class="banner-link">🔗 跳转：{{ item.jumpName || item.jumpTarget }}</div>
          <div class="banner-actions">
            <button class="btn btn-default" @click="openEditDialog(item)">✏️ 编辑</button>
            <button class="btn btn-default" v-if="index == 0" @click="debouncedMoveSort(item.id, 'down')">
              ⬇️ 下移
            </button>
            <button class="btn btn-default" v-else @click="debouncedMoveSort(item.id, 'up')">
              ⬆️ 上移
            </button>
            <button class="btn btn-default" v-if="item.status == 'online'" @click="debouncedUpdateStatus(item.id, 'offline')">
              下架
            </button>
            <button class="btn btn-primary" v-else @click="debouncedUpdateStatus(item.id, 'online')">上架</button>
            <button class="btn-link danger" @click="handleDelete(item)">
              删除
            </button>
          </div>
        </div>
      </div>
    </div>
    <!-- 添加、编辑轮播图 对话框 -->
    <add-edit-banner v-model="bannerDialog.show" :banner="bannerDialog.banner" :mode="bannerDialog.mode"
      @success="handleSuccess" />
    <!-- 删除轮播图 对话框 -->
    <delete-dialog :content1="deleteDialog.content1" :content2="deleteDialog.content2" v-model="deleteDialog.show"
      @deleteItem="debouncedHandleDeleteItem" />
  </div>
</template>
<script lang="ts" setup>
import { getBanners, deleteBanner, moveBannerSort, bannerStatus, getBanner } from "@/api/banner";
import { ElMessage } from "element-plus";
import { useDebounceFn } from "@vueuse/core";
import DeleteDialog from "@/components/Cook/DeleteDialog.vue";
import AddEditBanner from "@/components/Cook/AddEditBanner.vue";

onMounted(() => {
  getBannerList();
});
//图片路径前缀
const baseUrl = import.meta.env.VITE_APP_BASE_API
//轮播图列表
const bannerList = ref([]);
const tableLoading = ref(false);
//获取轮播图列表
const getBannerList = () => {
  tableLoading.value = true;
  getBanners().then((res: any) => {
    bannerList.value = res.data;
  }).finally(() => {
    tableLoading.value = false;
  });
};
//删除轮播图

const deleteDialog = ref({
  show: false,
  id: "",
  content1: "",
  content2: "",
});
//打开删除轮播图弹窗
const handleDelete = (row: any) => {
  deleteDialog.value.show = true;
  deleteDialog.value.id = row.id;
  deleteDialog.value.content1 = `确认删除轮播图 「${row.title}」 吗？`;
  deleteDialog.value.content2 = `删除后用户端首页将不再展示该轮播图`;
};

//删除轮播图
const handleDeleteItem = () => {
  deleteBanner(deleteDialog.value.id).then((res: any) => {
    if (res.code === 200) {
      ElMessage.success("删除成功");
      getBannerList();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const debouncedHandleDeleteItem = useDebounceFn(handleDeleteItem, 500)

//移动轮播图排序
const moveSort = (id: string, dir: string) => {
  moveBannerSort(id, { direction: dir }).then((res: any) => {
    if (res.code === 200) {
      ElMessage.success("排序成功");
      getBannerList();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

//上架、下架轮播图
const updateStatus = (id: string, status: string) => {
  bannerStatus(id, status).then((res: any) => {
    if (res.code === 200) {
      ElMessage.success(`成功${status == 'online' ? '上架' : '下架'}`);
      getBannerList();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

// 防抖版本（500ms）
const debouncedMoveSort = useDebounceFn((id: string, dir: string) => {
  moveSort(id, dir);
}, 500);

const debouncedUpdateStatus = useDebounceFn((id: string, status: string) => {
  updateStatus(id, status);
}, 500);

//添加、编辑轮播图弹窗
const bannerDialog = reactive({
  show: false,
  mode: 'add',
  bannerId: '',
  banner: {},
});
// 操作成功回调
const handleSuccess = () => {
  getBannerList();
};
//打开添加轮播图弹窗
const openAddDialog = () => {
  bannerDialog.show = true;
  bannerDialog.mode = 'add';
  bannerDialog.bannerId = '';
  bannerDialog.banner = {};
};

//打开编辑轮播图弹窗
const openEditDialog = (row: any) => {
  bannerDialog.show = true;
  bannerDialog.mode = 'edit';
  bannerDialog.bannerId = row.id;
  getBannerDetail(row.id);
};

//查询轮播图详情
const getBannerDetail = (id: string) => {
  getBanner(id).then((res: any) => {
    bannerDialog.banner = res.data;
  });
};
</script>
<style scoped lang="scss">
.tip-bar {
  background: #e6f7ff;
  border: 1px solid #91d5ff;
  border-radius: 8px;
  padding: 12px 16px;
  margin-bottom: 20px;
  font-size: 13px;
  color: #1890ff;
  display: flex;
  align-items: center;
  gap: 8px;
}

.banner-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;

  .banner-card {
    background: #fff;
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
    overflow: hidden;
    transition: all 0.3s;

    .banner-image {
      width: 100%;
      aspect-ratio: 16 / 7;
      position: relative;
      overflow: hidden;

      img {
        width: 100%;
      }

      .sort-badge {
        position: absolute;
        top: 10px;
        left: 10px;
        background: rgba(0, 0, 0, 0.6);
        color: #fff;
        padding: 4px 10px;
        border-radius: 16px;
        font-size: 12px;
        font-weight: 600;
      }

      .status-badge {
        position: absolute;
        top: 10px;
        right: 10px;
        padding: 4px 10px;
        border-radius: 16px;
        font-size: 12px;
        font-weight: 600;
      }

      .status-active {
        background: rgba(82, 196, 26, 0.9);
        color: #fff;
      }

      .status-inactive {
        background: rgba(0, 0, 0, 0.5);
        color: #fff;
      }
    }

    .banner-info {
      padding: 16px;

      .banner-title {
        font-size: 15px;
        font-weight: 600;
        color: #333;
        margin-bottom: 6px;
        display: flex;
        align-items: center;
        justify-content: space-between;
      }

      .banner-desc {
        font-size: 13px;
        color: #999;
        margin-bottom: 10px;
        line-height: 1.5;
      }

      .banner-meta {
        display: flex;
        align-items: center;
        gap: 16px;
        font-size: 12px;
        color: #999;
        margin-bottom: 12px;

        .meta-item {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }

      .banner-link {
        font-size: 12px;
        color: #1890ff;
        background: #e6f7ff;
        padding: 2px 8px;
        border-radius: 4px;
        display: inline-block;
        margin-bottom: 12px;
      }

      .banner-actions {
        display: flex;
        align-items: center;
        gap: 8px;
        padding-top: 12px;
        border-top: 1px solid #f5f5f5;
      }
    }
  }
}
</style>
