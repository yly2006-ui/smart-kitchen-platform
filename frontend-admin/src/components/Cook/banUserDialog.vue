<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog" title="封禁用户" width="520px">
        <!-- 弹窗内容 -->
        <div class="modal-body">
            <!-- 处理方式 -->
            <div class="form-group">
                <label>
                    处理方式
                    <span class="required">*</span>
                </label>
                <!-- 处理方式列表 -->
                <div class="ban-options">
                    <div :class="['ban-option', { 'selected': selectedOption.title === item.title }]"
                        v-for="item in banOptions" :key="item.title" @click="handleSelectOption(item)">
                        <div class="title">
                            {{ item.title }}
                        </div>
                        <div class="desc">
                            {{ item.desc }}
                        </div>
                    </div>
                </div>
            </div>
            <!-- 封禁时长 -->
            <div class="form-group">
                <label>
                    封禁时长
                    <span class="required">*</span>
                </label>
                <select v-model="formData.durationType" class="form-input">
                    <option value="SEVEN_DAYS">7天</option>
                    <option value="THIRTY_DAYS">30天</option>
                    <option value="NINETY_DAYS">90天</option>
                    <option value="PERMANENT">永久</option>
                </select>
            </div>
            <!-- 封禁原因 -->
            <div class="form-group">
                <label>
                    封禁原因
                    <span class="required">*</span>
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
                <textarea v-model="formData.reason" class="form-textarea" placeholder="请输入封禁原因的详细说明..."></textarea>
            </div>
        </div>
        <!-- 按钮 -->
        <template #footer>
            <div style="display:flex;gap:5px;justify-content: end;">
                <button class="btn btn-default" @click="handleClose">取消</button>
                <button class="btn btn-danger" @click="handleSubmitItem">{{ selectedOption.title.split(" ")[1]
                }}</button>
            </div>
        </template>
    </el-dialog>
</template>

<script lang="ts" setup>
import { ref, reactive, computed, watch } from 'vue';

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  restrict: { type: String as () => '' | 'mute' | 'ban', default: '' }
});

const emit = defineEmits(['update:modelValue', 'submit']);

const showDialog = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val),
});

// 处理方式列表
const allBanOptions = [
    {
        title: '🔇 禁言',
        desc: '用户无法发送消息和发布动态，但可以浏览内容',
        banType: "muting"
    },
    {
        title: '🚫 封禁账号',
        desc: '用户无法登录，所有功能不可用',
        banType: "ban"
    }
]

const banOptions = computed(() => {
  if (props.restrict === 'mute') return [allBanOptions[0]];
  if (props.restrict === 'ban') return [allBanOptions[1]];
  return allBanOptions;
});

// 选处理方式
const selectedOption = ref(banOptions.value[0]);
// 选中原因
const selectedReason = ref({});
//提交表单
const formData = reactive({
    banType: banOptions.value[0].banType,
    durationType: "",
    reason: "",
});

// 弹窗打开时自动选中对应的唯一选项
watch(showDialog, (val) => {
  if (val) {
    selectedOption.value = banOptions.value[0];
    formData.banType = banOptions.value[0].banType;
    selectedReason.value = {};
    formData.durationType = "";
    formData.reason = "";
  }
});

//原因列表
const reasonOptions = reactive([
    {
        title: '发布违规内容',
        className: 'tag-red'
    },
    {
        title: '恶意广告',
        className: 'tag-orange'
    },
    {
        title: '骚扰他人',
        className: 'tag-blue'
    },
    {
        title: '虚假信息',
        className: 'tag-green'
    }
])

// 选处理方式
const handleSelectOption = (item: any) => {
    selectedOption.value = item;
    formData.banType = item.banType;
}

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

const handleSubmitItem = () => {
    emit('submit', formData);
    showDialog.value = false;
}

// 关闭弹窗
const handleClose = () => {
    showDialog.value = false;
}



</script>

<style scoped lang="scss">
.ban-options {
    display: flex;
    flex-direction: column;
    gap: 8px;
    margin-bottom: 12px;

    .ban-option {
        padding: 10px 14px;
        border: 1px solid #d9d9d9;
        border-radius: 8px;
        cursor: pointer;
        transition: all 0.3s;

        .title {
            font-size: 14px;
            font-weight: 500;
            color: #333;
        }

        .desc {
            font-size: 12px;
            color: #999;
            margin-top: 2px;
        }
    }

    .ban-option.selected {
        border-color: #ff6b35;
        background: #fff7e6;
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