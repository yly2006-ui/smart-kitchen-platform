<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="驳回动态" width="600px" destroy-on-close>
        <div class="form-group">
            <label>驳回原因<span class="required">*</span></label>
            <div class="reject-reasons">
                <span v-for="r in rejectReasons" :key="r" :class="['reject-reason', { selected: blockForm.reason === r }]" @click="blockForm.reason = r">{{ r }}</span>
            </div>
        </div>
        <div class="form-group">
            <label>补充说明</label>
            <textarea class="form-textarea" v-model="blockForm.description" placeholder="请输入驳回原因的详细说明..."></textarea>
        </div>
        <div class="form-group">
            <label>处理方式</label>
            <div class="handle-options">
                <label v-for="h in handleTypes" :key="h.value" class="handle-option">
                    <input type="radio" name="handle" :value="h.value" v-model="blockForm.handleType"> {{ h.label }}
                </label>
            </div>
        </div>
        <!-- 封禁/禁言参数表单 -->
        <template v-if="showDurationForm">
            <div class="form-group" style="border-top: 1px solid #eee; padding-top: 16px; margin-top: 4px;">
                <label>时长</label>
                <select v-model="blockForm.durationType" class="form-input">
                    <option value="SEVEN_DAYS">7天</option>
                    <option value="THIRTY_DAYS">30天</option>
                    <option value="NINETY_DAYS">90天</option>
                    <option value="PERMANENT">永久</option>
                </select>
            </div>
        </template>
        <template #footer>
            <div class="dialog-footer">
                <button class="btn btn-default" style="margin-right: 10px" @click="showDialog = false">取消</button>
                <button class="btn btn-danger" @click="handleConfirm">确认驳回</button>
            </div>
        </template>
    </el-dialog>
</template>

<script lang="ts" setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'

const showDialog = defineModel<boolean>()

const emit = defineEmits<{
    confirm: [form: { reason: string; description: string; handleType: string; durationType: string }]
}>()

const rejectReasons = ['涉黄内容', '涉暴内容', '广告推广', '虚假信息', '侵权内容', '其他违规']
const handleTypes = [
    { value: '1', label: '仅驳回该动态' },
    { value: '2', label: '驳回动态 + 封禁用户' },
    { value: '3', label: '驳回动态 + 禁言用户' },
]

const blockForm = ref({ reason: '', description: '', handleType: '1', durationType: 'SEVEN_DAYS' })

const showDurationForm = computed(() => {
    return blockForm.value.handleType === '2' || blockForm.value.handleType === '3'
})

const handleConfirm = () => {
    if (!blockForm.value.reason) {
        ElMessage.warning('请选择驳回原因')
        return
    }
    emit('confirm', { ...blockForm.value })
    showDialog.value = false
}

// 打开弹窗时重置表单
watch(showDialog, (val:any) => {
    if (val) {
        blockForm.value = { reason: '', description: '', handleType: '1', durationType: 'SEVEN_DAYS' }
    }
})
</script>

<style lang="scss" scoped>
.form-group {
    margin-bottom: 20px;

    label {
        display: block;
        font-size: 14px;
        font-weight: 500;
        color: #333;
        margin-bottom: 8px;

        .required {
            color: #ff4d4f;
            margin-left: 2px;
        }
    }
}

.form-textarea {
    width: 100%;
    padding: 8px 14px;
    border: 1px solid #d9d9d9;
    border-radius: 6px;
    font-size: 14px;
    outline: none;
    resize: vertical;
    min-height: 80px;
    transition: border-color 0.3s;

    &:focus {
        border-color: #ff6b35;
    }
}

.reject-reasons {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-bottom: 12px;
}

.reject-reason {
    padding: 4px 12px;
    border: 1px solid #d9d9d9;
    border-radius: 16px;
    font-size: 13px;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
        border-color: #ff4d4f;
        color: #ff4d4f;
    }

    &.selected {
        border-color: #ff4d4f;
        background: #fff1f0;
        color: #ff4d4f;
    }
}

.handle-options {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.handle-option {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 14px;
    cursor: pointer;
}

.btn {
    padding: 8px 18px;
    border-radius: 6px;
    font-size: 14px;
    cursor: pointer;
    border: none;
    transition: all 0.3s;
}
.btn-danger { background: #ff4d4f; color: #fff; &:hover { background: #d9363e; } }
.btn-default { background: #fff; color: #333; border: 1px solid #d9d9d9; &:hover { border-color: #ff6b35; color: #ff6b35; } }

.form-input {
    width: 100%;
    padding: 8px 14px;
    border: 1px solid #d9d9d9;
    border-radius: 6px;
    font-size: 14px;
    outline: none;
    &:focus { border-color: #ff6b35; }
}
.el-dialog:not(.is-fullscreen) { margin-top: auto !important; }
</style>
