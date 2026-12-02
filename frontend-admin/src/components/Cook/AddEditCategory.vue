<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog"
        :title="props.mode === 'add' ? '新增分类' : '编辑分类'" width="520px">
        <!-- 内容 -->
        <div class="modal-body">
            <!-- 分类名称 -->
            <div class="form-group">
                <label>
                    分类名称
                    <span class="required">*</span>
                </label>
                <input class="form-input" type="text" v-model="formData.name" placeholder="请输入分类名称">
            </div>
            <!-- 分类分组 -->
            <div class="form-group">
                <label>
                    分类分组
                    <span class="required">*</span>
                </label>
                <select class="form-input" v-model="formData.groupCode">
                    <option label="中华菜系" value="chinese"></option>
                    <option label="场景分类" value="scene"></option>
                    <option label="更多分类" value="more"></option>
                </select>
            </div>
            <!-- 分类图标 -->
            <div class="form-group">
                <label>
                    分类图标
                    <span class="required">*</span>
                </label>
                <div class="icon-selector">
                    <div :class="['icon-option', { 'selected': item === formData.icon }]" v-for="item in iconList"
                        :key="item" @click="formData.icon = item">
                        {{ item }}
                    </div>
                </div>
            </div>
            <!-- 图标颜色 -->
            <div class=form-group>
                <label>
                    图标颜色
                    <span class="required">*</span>
                </label>
                <div class="color-selector">
                    <div :class="['color-option', { 'selected': item === formData.color }]"
                        :style="{ 'backgroundColor': item }" v-for="item in colorList" :key="item"
                        @click="formData.color = item">
                    </div>
                </div>
            </div>
            <!-- 分类描述 -->
            <div class="form-group">
                <label>
                    分类描述
                </label>
                <textarea class="form-textarea" v-model="formData.description" placeholder="请输入分类描述"></textarea>
            </div>
            <!-- 排序号 -->
            <div class="form-group">
                <label>
                    排序号
                </label>
                <input class="form-input" type="number" v-model="formData.sortNo" placeholder="留空则自动递增">
            </div>
            <!-- 状态 -->
            <div class="form-group">
                <label>
                    状态
                </label>
                <select class="form-input" v-model="formData.status">
                    <option label="启用" value="enabled">启用</option>
                    <option label="禁用" value="disabled">禁用</option>
                </select>
            </div>
        </div>
        <!-- 按钮 -->
        <template #footer>
            <div class="dialog-footer">
                <button class="btn btn-default" @click="handleCancel" style="margin-right: 10px">
                    取消
                </button>
                <button class="btn btn-primary" @click="handleSubmit()">
                    {{ props.mode === 'add' ? '确认添加' : '保存修改' }}
                </button>
            </div>
        </template>
    </el-dialog>
</template>

<script lang="ts" setup>
import { createCategory, updateCategory } from "@/api/categories";
import { ElMessage } from "element-plus";
// 定义props
const showDialog = defineModel();
const props = defineProps({
    show: {
        type: Boolean,
        default: false
    },
    mode: {
        type: String,
        default: 'add'
    },
    category: {
        type: Object,
        default: () => ({})
    },
})
const emit = defineEmits(['success']);

//图标列表
const iconList = ref([
    '🌶️',
    '🍗',
    '🧁',
    '🥗',
    '🔥',
    '🍜',
    '🍰',
    '🍲',
    '🥘',
    '🍣',
    '🍖',
    '🍱',
    '🥟',
    '🍖',
    '🫕',
    '🥪',
])

//颜色图标
const colorList = ref([
    '#fff1f0',
    '#fff7e6',
    '#f9f0ff',
    '#f6ffed',
    '#e6f7ff',
    '#e6fffb',
    '#fff0f6',
    '#fffbe6',
])

//提交表单数据
const formData = reactive({
    id: '',
    categoryCode: '',
    groupCode: '',
    name: '',
    icon: '',
    color: '',
    description: '',
    sortNo: null as number | null,
    status: '',
})

// 监听category变化
watch(() => props.category, (newVal: any) => {
    if (newVal && props.mode === 'edit') {
        formData.name = newVal.name || '';
        formData.categoryCode = newVal.categoryCode || '';
        formData.groupCode = newVal.groupCode || '';
        formData.description = newVal.description || '';
        formData.icon = newVal.icon || '🍳';
        formData.color = newVal.color || '#ff6b35';
        formData.sortNo = newVal.sortNo || 0;
        formData.status = newVal.status || 'enabled';
    }else{
        formData.groupCode = 'more';
        formData.status = 'enabled';
        formData.sortNo = null;
        formData.icon = '';
        formData.color = '';
        formData.description = '';
    }
}, { immediate: true, deep: true });

// 监听弹窗关闭时重置表单
watch(showDialog, (newVal: any) => {
    if (!newVal) {
        resetForm();
    }
});

// 重置表单
const resetForm = () => {
    formData.id = '';
    formData.categoryCode = '';
    formData.groupCode = '';
    formData.name = '';
    formData.icon = '';
    formData.color = '';
    formData.description = '';
    formData.sortNo = null;
    formData.status = '';
};
// 取消
const handleCancel = () => {
    showDialog.value = false;
};
// 提交
const handleSubmit = () => {
    // 验证
    if (!formData.name.trim()) {
        ElMessage.error('请输入分类名称');
        return;
    }
    formData.categoryCode=formData.name;
    if (!formData.categoryCode.trim()) {
        ElMessage.error('请输入分类编码');
        return;
    }

    const data = formData;

    if (props.mode === 'add') {
        createCategory(data).then((res: any) => {
            if (res.code === 200) {
                ElMessage.success('添加成功');
                emit('success');
                showDialog.value = false;
            } else {
                ElMessage.error(res.msg);
            }
        });
    } else {
        updateCategory(props.category.id, data).then((res: any) => {
            if (res.code === 200) {
                ElMessage.success('编辑成功');
                emit('success');
                showDialog.value = false;
            } else {
                ElMessage.error(res.msg);
            }
        });
    }
};
</script>

<style lang="scss" scoped>
.icon-selector {
    display: grid;
    grid-template-columns: repeat(8, 1fr);
    gap: 8px;

    .icon-option.selected {
        border-color: #ff6b35;
        background: #fff7e6;
    }

    .icon-option {
        width: 44px;
        height: 44px;
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 22px;
        cursor: pointer;
        border: 2px solid transparent;
        transition: all 0.3s;
    }
}

.color-selector {
    display: flex;
    gap: 10px;

    .color-option {
        width: 36px;
        height: 36px;
        border-radius: 8px;
        cursor: pointer;
        border: 2px solid transparent;
        transition: all 0.3s;
    }

    .color-option.selected {
        border-color: #333;
        box-shadow: 0 0 0 2px #fff, 0 0 0 4px #333;
    }
}
</style>