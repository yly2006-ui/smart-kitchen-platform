<template>
    <el-dialog class="add-edit-model-dialog" style="border-radius: 12px;" align-center v-model="showDialog"
        :title="props.mode === 'add' ? '新增模型' : '编辑模型'" width="520px">
        <!-- 内容 -->
        <div class="modal-body">
            <!-- 模型名称 -->
            <div class="form-group">
                <label>
                    模型名称
                    <span class="required">*</span>
                </label>
                <input type="text" class="form-input" v-model="formData.name" placeholder="请输入模型名称">
            </div>
            <!-- 模型类型 -->
             <div class="form-group">
                <label>
                    模型类型
                    <span class="required">*</span>
                </label>
                <select class="form-input" v-model="formData.modelType">
                    <option value="">请选择模型类型</option>
                    <option value="chat">聊天模型</option>
                    <option value="vision">识图模型</option>
                </select>
             </div>
            <!-- 模型供应商 -->
            <div class="form-group">
                <label>
                    模型供应商
                    <span class="required">*</span>
                </label>
                <select class="form-input" v-model="formData.provider">
                    <option value="">请选择供应商</option>
                    <option value="aliyun-qwen">阿里云（通义千问）</option>
                    <option value="baidu-qianfan">百度（文心一言）</option>
                    <option value="zhipu">智谱AI（GLM）</option>
                    <option value="deepseek">深度求索（DeepSeek）</option>
                    <option value="openai-compatible">OpenAI（GPT）</option>
                </select>
            </div>
            <!-- 模型标识 -->
            <div class="form-group">
                <label>
                    模型标识
                    <span class="required">*</span>
                </label>
                <input type="text" class="form-input" v-model="formData.modelCode"
                    placeholder="如：qwen-plus、ERNIE-Bot-4">
                <div class="hint">对应供应商的模型API标识</div>
            </div>
            <!-- API Key -->
            <div class="form-group">
                <label>
                    API Key
                    <span class="required">*</span>
                </label>
                <div class="api-key-wrapper">
                    <input :type="apiKeyVisible ? 'text' : 'password'" class="form-input" v-model="formData.encryptedApiKey"
                        placeholder="请输入API Key">
                    <button class="btn btn-default btn-sm" :disabled="apiKeyVisible" @click="showApiKey">显示</button>
                </div>
                <div v-if="props.mode == 'edit'" class="hint" style="color: #fa8c16;">⚠️ 修改API Key后需要重新进行连通测试</div>
            </div>
            <!-- API地址 -->
            <div class="form-group">
                <label>
                    API地址
                </label>
                <input type="text" class="form-input" v-model="formData.apiBaseUrl" placeholder="自定义API端点地址（可选）">
            </div>
            <div class="config-row">
                <!-- 温度 -->
                <div class="form-group">
                    <label>
                        温度
                    </label>
                    <input type="text" class="form-input" v-model="formData.configJson.temperature" placeholder="请输入温度">
                </div>
                <!-- 最大Token -->
                <div class="form-group">
                    <label>
                        最大Token
                    </label>
                    <input type="number" class="form-input" v-model="formData.configJson.max_tokens" placeholder="请输入最大Token"
                        step="256">
                </div>
            </div>
            <!-- 编辑时才显示 -->
            <div class="config-row" v-if="props.mode == 'edit'">
                <!-- Top_p -->
                <div class="form-group">
                    <label>
                        Top_p
                    </label>
                    <input type="number" class="form-input" v-model="formData.configJson.top_p" placeholder="请输入Top_p"
                        step="0.1">
                </div>
                <!-- 重复惩罚 -->
                <div class="form-group">
                    <label>
                        重复惩罚
                    </label>
                    <input type="number" class="form-input" v-model="formData.configJson.repetitionPenalty"
                        placeholder="请输入重复惩罚" step="0.1">
                </div>
            </div>
        </div>
        <!-- 按钮 -->
        <template #footer>
            <div class="dialog-footer">
                <button class="btn btn-default" style="margin-right: 10px" @click="handleCancel">
                    取消
                </button>
                <button class="btn btn-danger" @click="handleSubmit">确定</button>
            </div>
        </template>
    </el-dialog>
</template>

<script lang="ts" setup>
import { editModel, editModelParams, addModel } from '@/api/models'
import { ElMessage } from "element-plus";

const showDialog = defineModel();
const props = defineProps({
    model: {
        type: Object,
        default: () => { },
    },
    mode: {
        type: String,
    },
})
const handleCancel = () => {
    showDialog.value = false;
}

// API Key 显示/隐藏控制
const apiKeyVisible = ref(false)
let apiKeyTimer: ReturnType<typeof setTimeout> | null = null

const showApiKey = () => {
    apiKeyVisible.value = true
    apiKeyTimer = setTimeout(() => {
        apiKeyVisible.value = false
        apiKeyTimer = null
    }, 5000)
}

onUnmounted(() => {
    if (apiKeyTimer) {
        clearTimeout(apiKeyTimer)
        apiKeyTimer = null
    }
})

//提交表单
const formData = reactive({
    name: '',
    modelType: '',
    provider: '',
    modelCode: '',
    encryptedApiKey: '',
    apiBaseUrl: '',
    configJson: {
        temperature: '',
        max_tokens: '',
        top_p: '',
        repetitionPenalty: '',
    },
})
const emit = defineEmits(['submit']);

const handleSubmit = async () => {
    if (props.mode == 'edit') {
        const configData = {
            name: formData.name,
            modelCode: formData.modelCode,
            encryptedApiKey: formData.encryptedApiKey,
            apiBaseUrl: formData.apiBaseUrl,
        }
        const paramsData = {
            temperature: formData.configJson.temperature,
            maxTokens: formData.configJson.max_tokens,
            topP: formData.configJson.top_p,
            repetitionPenalty: formData.configJson.repetitionPenalty,
        }
        const [configRes, paramsRes] = await Promise.all([
            editModel(props.model.modelId, configData),
            editModelParams(props.model.modelId, paramsData)
        ])
        showDialog.value = false;
        if (configRes.code !== 200 || paramsRes.code !== 200) return;
        ElMessage.success('编辑成功');
        emit('submit');
    } else {
        showDialog.value = false;
        const res = await addModel(formData)
        if (res.code !== 200) return;
        ElMessage.success('添加成功');
        emit('submit');
    }

}

//监听model变化
watch(() => props.model, (newVal: any) => {
    if (newVal && props.mode == 'edit') {
        formData.name = newVal.name || ''
        formData.modelType = newVal.modelType || ''
        formData.provider = newVal.provider || ''
        formData.modelCode = newVal.modelCode || ''
        formData.encryptedApiKey = newVal.apiKey || ''
        formData.apiBaseUrl = newVal.apiBaseUrl || newVal.apiBaseUrl1 || ''
        formData.configJson = {
            temperature: newVal.temperature ?? '',
            max_tokens: newVal.maxTokens ?? '',
            top_p: newVal.topP ?? '',
            repetitionPenalty: newVal.repetitionPenalty ?? '',
        }
    } else {
        formData.name = '';
        formData.modelType = '';
        formData.provider = '';
        formData.modelCode = '';
        formData.encryptedApiKey = '';
        formData.apiBaseUrl = '';
        formData.configJson = {
            temperature: '',
            max_tokens: '',
            top_p: '',
            repetitionPenalty: '',
        };
    }
}, { immediate: true, deep: true })


</script>

<style lang="scss" scoped>
.modal-body {
    padding-right: 20px;
}

.api-key-wrapper {
    display: flex;
    gap: 8px;
}

.config-row {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 20px;
    margin-bottom: 20px;
}
</style>

<style lang="scss">
.add-edit-model-dialog .el-dialog__body {
    padding-right: 0;
}
</style>