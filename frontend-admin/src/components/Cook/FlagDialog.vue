<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="标记对话" width="480px">
        <!-- 内容区域 -->
        <div class="modal-body">
            <!-- 标记类型选择 -->
            <div class="form-group">
                <label>
                    标记类型
                    <span class="required">*</span>
                </label>
                <div class="flag-options">
                    <label v-for="item in flagTypes" :key="item.value" :class="{ 'selected': item.value === flagType }"
                        @click="handleSelectType(item)" class="flag-option">
                        <input type="radio" name="flag" :value="item.value">
                        <span>{{ item.label }}</span>
                        <span class="text-muted">{{ item.description }}</span>
                    </label>
                </div>
            </div>
            <!-- 违规原因 -->
            <div class="form-group">
                <label>
                    违规原因
                </label>
                <div class="reason-options">
                    <span v-for="(item, index) in reasonOptions" :key="index" :class="['tag', item.className]"
                        @click="handleSelectReason(item)">
                        {{ item.title }}
                        <span v-if="selectedReason?.title == item.title" class="tag-desc">
                            √
                        </span>
                    </span>
                </div>
                <textarea v-model="formData.reason" class="form-textarea" placeholder="请输入标记原因和备注..."></textarea>
            </div>

        </div>
        <!-- 按钮 -->
        <template #footer>
            <div class="dialog-footer">
                <button class="btn btn-default" style="margin-right: 10px" @click="showDialog = false">
                    取消
                </button>
                <button class="btn btn-primary" @click="handleSubmit">确认标记</button>
            </div>
        </template>
    </el-dialog>
</template>

<script lang="ts" setup>
const showDialog = defineModel();
const props = defineProps({
    conversationId: String,
})
//标记类型
const flagType = ref('');
//标记类型列表
const flagTypes = ref([
    {
        label: '✅ 正常',
        value: 'normal',
        description: '内容合规，无需处理',
    },
    {
        label: '⚠️ 警告',
        value: 'warning',
        description: '内容敏感，需关注',

    },
    {
        label: '🚫 违规',
        value: 'violation',
        description: '内容违规，需处理',
    },
]);
//选中标记类型
const handleSelectType = (item: any) => {
    formData.flag = item.value;
    flagType.value = item.value;
}
//选中违规原因
const selectedReason = ref({});
//原因列表
const reasonOptions = reactive([
    {
        title: '涉黄内容',
        className: 'tag-red'
    },
    {
        title: '涉暴内容',
        className: 'tag-orange'
    },
    {
        title: '政治敏感',
        className: 'tag-blue'
    },
    {
        title: '诱导危险行为',
        className: 'tag-green'
    },
    {
        title: '其他违规',
        className: 'tag-purple'
    }
])

// 选中原因
const handleSelectReason = (item: any) => {
    if (selectedReason.value.title == item.title) {
        selectedReason.value = {};
        formData.reason = '';
        return;
    }
    selectedReason.value = item;
    formData.reason = item.title + ':';
}


//提交表单
const formData = reactive({
    flag: '',
    reason: ''
})
const emit = defineEmits(['submit'])
//点击提交
const handleSubmit = () => {
    showDialog.value = false
    emit('submit', formData);
}
</script>
<style lang="scss" scoped>
.flag-options {
    display: flex;
    flex-direction: column;
    gap: 8px;

    label {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 10px 14px;
        border: 1px solid #d9d9d9;
        border-radius: 8px;
        cursor: pointer;

        .text-muted {
            font-size: 12px;
            color: #999;
            margin-left: auto;
        }
    }
}

.reason-options {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-bottom: 8px;

    .tag {
        cursor: pointer;
    }

}
</style>