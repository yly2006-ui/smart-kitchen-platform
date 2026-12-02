<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="驳回菜谱" width="520px">
        <!-- 弹窗内容 -->
        <div class="modal-body">
            <div class="reject-form">
                <div class="form-group">
                    <label>选择驳回原因</label>
                    <div class="reject-reasons">
                        <div :class="['reject-reason', { 'active': reason === formData.rejectReason }]"
                            v-for="reason in rejectReasonList" :key="reason" @click="formData.rejectReason = reason">{{
                            reason }}</div>
                    </div>
                </div>
                <div class="form-group">
                    <label>补充说明</label>
                    <textarea v-model="formData.supplementaryNote" placeholder="请输入驳回的具体原因，方便用户修改后重新提交..."></textarea>
                </div>

            </div>
        </div>
        <!-- 按钮 -->
        <template #footer>
            <div style="display:flex;gap:5px;justify-content: end;">
                <button class="btn btn-default" @click="handleClose">取消</button>
                <button class="btn btn-danger" @click="handleSubmitItem">确认驳回</button>
            </div>
        </template>
    </el-dialog>
</template>

<script lang="ts" setup>
const showDialog = defineModel();
const emit = defineEmits(['rejectItem']);

//原因列表
const rejectReasonList = ref([
    '内容不完整',
    '图片不清晰',
    '视频质量差',
    '涉嫌抄袭',
    '食材信息有误',
    '步骤描述不清',
    '违规内容',
    '其他原因',
]);

// 关闭弹窗
const handleClose = () => {
    showDialog.value = false;
};

//提交表单
const formData = reactive({
    rejectReason: '',
    supplementaryNote: '',
});

// 提交驳回菜谱
const handleSubmitItem = () => {
    showDialog.value = false;
    emit('rejectItem', formData);
};
</script>

<style scoped lang="scss">
.reject-reasons {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-bottom: 12px;

    .reject-reason {
        padding: 6px 14px;
        border: 1px solid #d9d9d9;
        border-radius: 16px;
        font-size: 13px;
        cursor: pointer;
        transition: all 0.3s;
        background: #fff;
        color: #666;
    }

    .reject-reason.active {
        border-color: #ff4d4f;
        color: #ff4d4f;
    }
}

textarea {
    width: 100%;
    padding: 10px 14px;
    border: 1px solid #d9d9d9;
    border-radius: 6px;
    font-size: 14px;
    outline: none;
    resize: vertical;
    min-height: 80px;
}
</style>