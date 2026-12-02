<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="Prompt配置" width="560px" @close="handleClose">
        <!-- 内容 -->
        <div class="modal-body">
            <!-- 系统提示词 -->
            <div class="form-group">
                <label>
                    系统提示词 (System Prompt)
                    <span class="required">*</span>
                </label>
                <textarea v-model="formData.systemPrompt" class="form-textarea" placeholder="请输入系统提示词..."></textarea>
            </div>
            <!-- 预设问答对（用于Few-shot） -->
            <div class="form-group">
                <label>
                    预设问答对（用于Few-shot）
                </label>
                <!-- 问答对 -->
                <div class="shot-box">
                    <div class="shot-item" v-for="item in formData.fewShotExamples">
                        <div class="user">👤 用户：</div>
                        <div class="user-content">{{ item.user }}</div>
                        <div class="ai">🤖 AI：</div>
                        <div class="ai-content">{{ item.assistant }}</div>
                    </div>
                </div>
                <!-- 添加容器 -->
                <div v-if="addShow" class="add-container">
                    <div class="form-row" style="margin-bottom: 10px;">
                        <input type="text" class="form-input" v-model="addFormData.user" placeholder="请输入用户问题">
                        <input type="text" class="form-input" v-model="addFormData.assistant" placeholder="请输入AI回答">
                        <button class="btn btn-danger btn-sm" @click="handleAddConfirm">确定</button>
                    </div>
                </div>
                <!-- 添加按钮 -->
                <button v-if="!addShow" class="btn btn-default btn-sm" @click="handleAddShot">＋ 添加问答对</button>
            </div>
        </div>
        <!-- 按钮 -->
        <template #footer>
            <div class="dialog-footer">
                <button class="btn btn-default" style="margin-right: 10px" @click="handleClose">
                    取消
                </button>
                <button class="btn btn-danger" @click="handleSubmit">保存Prompt</button>
            </div>
        </template>
    </el-dialog>
</template>

<script lang="ts" setup>
import { updatePrompt } from '@/api/models'
import { ElMessage } from 'element-plus'
const showDialog = defineModel();
const props = defineProps({
    systemPrompt: {
        type: Object
    },
    systemPromptId: {
        type: Number
    }
})

//提交表单
const formData = reactive({
    systemPrompt: '',
    fewShotExamples: [
        {
            user: '',
            assistant: ''
        }
    ]
})

//添加问答对表单
const addFormData = reactive({
    user: '',
    assistant: ''
})




//添加容器
const addShow = ref(false)
//添加问答对
const handleAddShot = () => {
    addShow.value = true
    addFormData.user = ''
    addFormData.assistant = ''
}
//添加确认
const handleAddConfirm = () => {
    if (addFormData.user && addFormData.assistant) {
        formData.fewShotExamples.push({
            user: addFormData.user,
            assistant: addFormData.assistant
        })
        addShow.value = false
        addFormData.user = ''
        addFormData.assistant = ''
    } else {
        ElMessage.error('请输入用户问题和AI回答')
    }
}
//关闭弹窗
const handleClose = () => {
    showDialog.value = false
    addShow.value = false
}

const emit = defineEmits(['update'])
//提交表单
const handleSubmit = () => {
    updatePrompt(props.systemPromptId, formData).then((res: any) => {
        if (res.code === 200) {
            ElMessage.success('更新成功')
            emit('update', res)
        }
    })
    showDialog.value = false
}
watch(() => props.systemPrompt, (newVal: any) => {
    if (newVal) {
        formData.systemPrompt = newVal.systemPrompt
        formData.fewShotExamples = newVal.fewShotExamples || []
    }
})
</script>

<style lang="scss" scoped>
.shot-box {
    background: #fafafa;
    border-radius: 8px;
    padding: 14px;
    margin-bottom: 8px;

    .user {
        font-size: 13px;
        color: #1890ff;
        margin-bottom: 4px;
    }



    .ai {
        font-size: 13px;
        color: #52c41a;
        margin-top: 8px;
        margin-bottom: 4px;
    }

    .user-content,
    .ai-content {
        font-size: 13px;
        color: #333;
    }
}
</style>
