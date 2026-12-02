<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="连通测试" width="560px"
        @close="handleClose">
        <!-- 内容 -->
        <div class="modal-body">
            <button v-loading="loading" class="btn btn-primary" @click="handleTestClick">🚀 发送测试</button>
            <div v-if="showTestResult" class="test-result">
                <div class="result">✅ 连通成功 · 响应时间：{{(responseTime/1000).toFixed(1)}}s</div>
                <div class="result-content">{{ testResult }}</div>
            </div>
        </div>
        <!-- 按钮 -->
        <template #footer>
            <div class="dialog-footer">
                <button class="btn btn-default" style="margin-right: 10px" @click="handleClose">
                    关闭
                </button>
            </div>
        </template>
    </el-dialog>
</template>

<script lang="ts" setup>
import { testModel } from "@/api/models";
const showDialog = defineModel();
const showTestResult = ref(false);
const props = defineProps({
    modelId: {
        type: Number ,
    }
})
//测试结果
const testResult = ref('');

//响应时间
const responseTime = ref('');

//加载中
const loading = ref(false);
//点击测试按钮
const handleTestClick = () => {
    loading.value = true;
    testModel(props.modelId).then((res: any) => {
        loading.value = false;
        responseTime.value = res.data.latencyMs;
        testResult.value = res.data.message;
        showTestResult.value = true;
    }).finally(()=>{
        loading.value = false;
    })
}
//关闭弹窗
const handleClose = () => {
    showTestResult.value = false;
    showDialog.value = false;
    testResult.value = '';
}
</script>

<style lang="scss" scoped>
.form-group {
    margin-bottom: 20px;
}

.test-result {
    background: #f6ffed;
    border-radius: 8px;
    padding: 12px 16px;
    margin-top: 12px;
    font-size: 13px;
    color: #52c41a;

    .result {
        font-weight: 600;
        margin-bottom: 6px;

    }

    .result-content {
        color: #333;
        margin-top: 8px;
        padding: 10px;
        background: #fff;
        border-radius: 6px;
        font-size: 13px;
    }
}
</style>