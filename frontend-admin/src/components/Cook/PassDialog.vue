<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" :title="props.title" width="420px">
        <div class="modal-body">
            <div class="confirm-icon">✅</div>
            <div class="confirm-text">{{ props.content1 }}</div>
            <div class="confirm-desc">{{ props.content2 }}</div>
        </div>
        <template #footer>
            <div class="dialog-footer">
                <button class="btn btn-default" @click="showDialog = false" style="margin-right: 10px">
                    取消
                </button>
                <button class="btn btn-success" @click="passData()">{{ props.confirmText }}</button>
            </div>
        </template>
    </el-dialog>
</template>
<script setup lang="ts">
// 定义props
const showDialog = defineModel();
const props = defineProps({
    title: {
        type: String,
    },
    content1: {
        type: String,
    },
    content2: {
        type: String,
    },
    confirmText: {
        type: String
    },
});

//派发删除事件
const emit = defineEmits(["passItem"]);
const passData = () => {
    emit("passItem");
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
