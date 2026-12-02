<template>
    <div>
        <!-- 头部 -->
        <div class="page-header">
            <h2>🤖 AI模型配置</h2>
            <button class="btn btn-primary" @click="openModelDialog('add', '')">＋ 添加模型</button>
        </div>
        <!-- 模型卡片 -->
        <div class="model-cards" v-loading="tableLoading" element-loading-text="数据加载中..." element-loading-background="rgba(255,255,255,0.7)">
            <div :class="['model-card', { 'active': item.id == selectedModelId }]" v-for="item in modelList"
                :key="item.id" @click="selectModel(item)">
                <div class="model-card-header">
                    <div class="model-card-title">
                        <div>
                            <div class="model-name">{{ item.name }}</div>
                            <div class="model-provider">{{ item.provider }}</div>
                        </div>
                    </div>
                    <div v-if="item.isDefault" class="active-badge badge-active">✅ 使用中</div>
                    <div v-else class="active-badge badge-inactive">未启用</div>
                </div>
                <div class="model-info">
                    <div class="info-item">API Key：<span>{{ item.apiKey }}</span></div>
                    <div class="info-item">温度：<span>{{ item.configJson.temperature }}</span></div>
                    <div class="info-item">最大Token：<span>{{ item.configJson.maxTokens || item.configJson.max_tokens }}</span></div>
                    <div class="info-item">今日调用：<span>{{ item.todayCallCount }}</span></div>
                </div>
                <div class="model-actions">
                    <button class="btn btn-sm btn-primary" v-if="!item.isDefault"
                        @click="handleEnable(item.id)">启用</button>
                    <button class="btn btn-sm btn-default" @click="openModelDialog('edit', item.id)">编辑配置</button>
                    <button class="btn btn-sm btn-default" @click="openConnectTestDialog(item.id)">连通测试</button>
                    <button class="btn btn-sm btn-default" v-if="item.isDefault"
                        @click="openPromptDialog(item.id)">Prompt配置</button>
                </div>
            </div>
        </div>
        <!-- 当前模型参数配置 -->
        <div class="config-section" v-if="selectedModelId">
            <h3>⚙️ 当前模型参数配置（{{ selectedModelName }}）</h3>
            <div class="config-row">
                <!-- 温度 -->
                <div class="form-group">
                    <label>
                        温度 (Temperature)
                        <span class="required">*</span>
                    </label>
                    <input type="number" step="0.1" min="0" max="2" v-model="formData.configJson.temperature"
                        class="form-input" placeholder="请输入温度" />
                    <div class="hint">控制回答的随机性，值越大回答越多样化（0-2）</div>
                </div>
                <!-- 最大Token数 -->
                <div class="form-group">
                    <label>
                        最大Token数
                        <span class="required">*</span>
                    </label>
                    <input type="number" step="1" min="1" max="32768" v-model="formData.configJson.maxTokens"
                        class="form-input" placeholder="请输入最大Token数" />
                    <div class="hint">单次回答的最大Token数量</div>
                </div>

            </div>
            <div class="config-row">
                <!-- Top-P -->
                <div class="form-group">
                    <label>
                        Top-P
                    </label>
                    <input type="number" step="0.1" min="0" max="2" v-model="formData.configJson.topP"
                        class="form-input" placeholder="请输入Top-P" />
                    <div class="hint">核采样参数，控制候选词范围</div>
                </div>
                <!-- 重复惩罚 -->
                <div class="form-group">
                    <label>
                        重复惩罚
                    </label>
                    <input type="number" step="0.1" min="0" max="2" v-model="formData.configJson.repetitionPenalty"
                        class="form-input" placeholder="请输入重复惩罚" />
                    <div class="hint">值越大越避免重复内容</div>
                </div>
            </div>
            <div class="form-group">
                <!-- 系统提示词 -->
                <label for="systemPrompt">
                    系统提示词 (System Prompt)
                </label>
                <textarea style="min-height: 120px;" class="form-textarea" id="systemPrompt"
                    v-model="formData.systemPrompt" placeholder="请输入系统提示词"></textarea>
            </div>
            <!-- 按钮 -->
            <div style="display:flex;gap:10px;">
                <button class="btn btn-primary" @click="handleSave">保存配置</button>
                <button class="btn btn-default" @click="resetFormDefault">重置为默认</button>
            </div>
        </div>
        <!-- 新增/编辑模型弹窗 -->
        <AddEditModel destroy-on-close v-model="modelDialog.showDialog" :model="modelDialog.model"
            :mode="modelDialog.mode" @submit="handleSubmit" />
        <!-- 连通测试弹窗 -->
        <ConnectTestDialog destroy-on-close v-model="connectTestDialog.showDialog"
            :modelId="Number(connectTestDialog.modelId)" />
        <!-- Prompt配置弹窗 -->
        <PromptDialog destroy-on-close v-model="promptDialog.showDialog" :systemPrompt="promptDialog.systemPrompt"
            @update="getModelDetail(selectedModelId)" :systemPromptId="Number(promptDialog.systemPromptId)" />
    </div>
</template>

<script lang="ts" setup>
import { getModels, promptDetail, enableModel, modelDetailById, modelParamsById, editModel, editModelParams } from '@/api/models'
import AddEditModel from '@/components/Cook/AddEditModel.vue'
import PromptDialog from '@/components/Cook/PromptDialog.vue'
import ConnectTestDialog from '@/components/Cook/ConnectTestDialog.vue'
import { ElMessage } from 'element-plus'
onMounted(() => {
    getModelList()
})
// 模型列表
const modelList = ref([])
const tableLoading = ref(false)
// 获取模型列表
const getModelList = async () => {
    tableLoading.value = true;
    try {
        const res = await getModels()
        modelList.value = res.data.items || []
        // 无选中模型时自动选中第一条
        if (!selectedModelId.value && modelList.value.length > 0) {
            selectModel(modelList.value[0])
        }
    } finally {
        tableLoading.value = false;
    }
}
// 启用模型
const handleEnable = async (id: string) => {
    const res = await enableModel(id)
    if (res.code === 200) {
        ElMessage.success('启用成功')
        getModelList()
    }
}
//当前选中模型id
const selectedModelId = ref('')
//当前选中模型名称
const selectedModelName = ref('')
//查询模型详情
const getModelDetail = async (id: string) => {
    const [configRes, paramsRes] = await Promise.all([
        modelDetailById(id),
        modelParamsById(id)
    ])
    if (configRes.code === 200 && paramsRes.code === 200) {
        const config = configRes.data
        const params = paramsRes.data

        selectedModelName.value = config.name
        formData.name = config.name
        formData.modelCode = config.modelCode
        formData.systemPrompt = params.systemPrompt
        formData.configJson = {
            temperature: params.temperature,
            maxTokens: params.maxTokens,
            topP: params.topP,
            repetitionPenalty: params.repetitionPenalty || 1.1,
        }
    }
}
const formData = reactive({
    name: '',
    modelType: '',
    provider: '',
    modelCode: '',
    systemPrompt: '',
    configJson: {
        temperature: '',
        maxTokens: '',
        topP: '',
        repetitionPenalty: '',
    }
})
// 保存模型参数
const handleSave = async () => {
    const configData = {
        name: formData.name,
        modelCode: formData.modelCode,
    }
    const paramsData = {
        temperature: formData.configJson.temperature,
        maxTokens: formData.configJson.maxTokens,
        topP: formData.configJson.topP,
        repetitionPenalty: formData.configJson.repetitionPenalty,
        systemPrompt: formData.systemPrompt,
    }
    const [configRes, paramsRes] = await Promise.all([
        editModel(selectedModelId.value, configData),
        editModelParams(selectedModelId.value, paramsData)
    ])
    if (configRes.code === 200 && paramsRes.code === 200) {
        ElMessage.success('保存成功')
        getModelDetail(selectedModelId.value)
    }
}

//重置为默认
const resetFormDefault = async () => {
    formData.configJson = {
        temperature: '',
        maxTokens: '',
        topP: '',
        repetitionPenalty: '',
    }
    const paramsData = {
        temperature: formData.configJson.temperature,
        maxTokens: formData.configJson.maxTokens,
        topP: formData.configJson.topP,
        repetitionPenalty: formData.configJson.repetitionPenalty,
        systemPrompt: formData.systemPrompt,
    }
    const res = await editModelParams(selectedModelId.value, paramsData)
    if (res.code === 200) {
        ElMessage.success('重置成功')
        getModelDetail(selectedModelId.value)
    }
}

//点击模型卡片
const selectModel = (item: any) => {
    selectedModelId.value = item.id
    selectedModelName.value = item.name
    getModelDetail(item.id)
}

//添加、编辑弹窗
const modelDialog = ref({
    showDialog: false,
    mode: 'add',
    modelId: '',
    model: {},
})

//打开弹窗
const openModelDialog = (mode: string, modelId: string) => {
    modelDialog.value.showDialog = true
    modelDialog.value.mode = mode
    modelDialog.value.modelId = modelId
    if (mode === 'edit') {
        getEditModelDetail()
    } else {
        modelDialog.value.model = {}
    }
}

//查询当前选中编辑模型详情
const getEditModelDetail = async () => {
    const [configRes, paramsRes] = await Promise.all([
        modelDetailById(modelDialog.value.modelId),
        modelParamsById(modelDialog.value.modelId)
    ])
    if (configRes.code === 200) {
        const model = { ...configRes.data }
        if (paramsRes.code === 200) {
            model.temperature = paramsRes.data.temperature
            model.maxTokens = paramsRes.data.maxTokens
            model.topP = paramsRes.data.topP
            model.repetitionPenalty = paramsRes.data.repetitionPenalty
            model.systemPrompt = paramsRes.data.systemPrompt
        }
        // config 接口不返回 modelType 和 provider，从列表数据中补回
        const listItem = modelList.value.find(item => String(item.id) === String(modelDialog.value.modelId))
        if (listItem) {
            model.modelType = listItem.modelType || ''
            model.provider = listItem.provider || ''
        }
        modelDialog.value.model = model
    }
}

//保存模型后刷新列表
const handleSubmit = () => {
    getModelList()
}

// 连通测试弹窗
const connectTestDialog = ref({
    showDialog: false,
    modelId: '',
})

//打开连通测试弹窗
const openConnectTestDialog = (id: string) => {
    connectTestDialog.value.showDialog = true
    connectTestDialog.value.modelId = id
}

// Prompt配置弹窗
const promptDialog = ref({
    showDialog: false,
    systemPrompt: {},
    systemPromptId: '',
})

//打开Prompt配置弹窗
const openPromptDialog = (id: string) => {
    promptDialog.value.showDialog = true
    promptDialog.value.systemPromptId = id
    getPromptDetail(id)
}

//查询Prompt配置详情
const getPromptDetail = async (id: string) => {
    const res = await promptDetail(id)
    if (res.code === 200) {
        promptDialog.value.systemPrompt = res.data
    }
}

</script>

<style lang="scss" scoped>
.model-cards {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
    margin-bottom: 24px;

    .model-card {
        background: #fff;
        border-radius: 12px;
        padding: 24px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
        position: relative;
        box-sizing: border-box;

        .model-card-header {
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-bottom: 16px;

            .model-card-title {
                display: flex;
                align-items: center;
                gap: 10px;

                .model-name {
                    font-size: 16px;
                    font-weight: 600;
                    color: #333;
                }

                .model-provider {
                    font-size: 12px;
                    color: #999;
                }


            }

            .active-badge {
                padding: 3px 10px;
                border-radius: 12px;
                font-size: 12px;
                font-weight: 500;
            }

            .badge-inactive {
                background: #f5f5f5;
                color: #999;
            }

            .badge-active {
                background: #f6ffed;
                color: #52c41a;
            }
        }

        .model-info {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 12px;
            margin-bottom: 16px;

            .info-item {
                font-size: 13px;
                color: #666;

                span {
                    color: #333;
                    font-weight: 500;
                }
            }
        }

        .model-actions {
            display: flex;
            gap: 8px;
        }
    }

    .model-card.active {
        border: 2px solid #ff6b35;
    }
}

.config-section {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

    h3 {
        font-size: 16px;
        font-weight: 600;
        color: #333;
        margin-bottom: 20px;
    }

    .config-row {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 20px;
        margin-bottom: 20px;


    }


}
</style>