<template>
  <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="确认删除" width="420px">
    <div class="modal-body">
      <div class="confirm-icon">⚠️</div>
      <div class="confirm-text">{{ props.content1 }}</div>
      <div class="confirm-desc">{{ props.content2 }}</div>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <button class="btn btn-default" @click="showDialog = false" style="margin-right: 10px">
          取消
        </button>
        <button class="btn btn-danger" @click="deleteData()">{{ props.confirmText? props.confirmText : '删除'  }}</button>
      </div>
    </template>
  </el-dialog>
</template>
<script setup lang="ts">
// 定义props
const showDialog = defineModel();
const props = defineProps({
  content1: {
    type: String,
  },
  content2: {
    type: String,
    default: '删除后数据将无法恢复，关联的视频资源也会被解除绑定',
  },
  confirmText: {
    type: String,
    default: '删除',
  },
});

//派发删除事件
const emit = defineEmits(["deleteItem"]);
const deleteData = () => {
  emit("deleteItem");
  showDialog.value = false;
};
</script>
<style lang="scss">
.modal-body {
  padding: 32px 24px;

  .confirm-icon {
    text-align: center;
    font-size: 48px;
    margin-bottom: 16px;
  }

  .confirm-text {
    text-align: center;
    font-size: 16px;
    color: #333;
    margin-bottom: 8px;
  }

  .confirm-desc {
    text-align: center;
    font-size: 13px;
    color: #999;
  }
}

.el-dialog:not(.is-fullscreen) {
  margin-top: auto !important;
}
</style>
