<template>
    <el-dialog style="border-radius: 12px;" align-center v-model="showDialog"
        :title="props.mode === 'add' ? '新增轮播图' : '编辑轮播图'" width="520px">
        <!-- 内容 -->
        <div class="modal-body">
            <!-- 轮播图标题 -->
            <div class="form-group">
                <label>
                    轮播图标题
                    <span class="required">*</span>
                </label>
                <input type="text" class="form-input" v-model="formData.title">
            </div>
            <!-- 轮播图图片 -->
            <div class="form-group">
                <label>
                    轮播图图片
                    <span class="required">*</span>
                </label>
                <div class="preview-banner">
                    <div class="preview-img">
                        <img :src="baseUrl + bannerImage" alt="">
                    </div>
                    <div class="preview-info">
                        <button v-if="bannerImage" class="btn btn-link" @click.stop="triggerUpload">点击更换图片</button>
                        <button v-else class="btn btn-link" @click.stop="triggerUpload">点击上传图片</button>
                    </div>
                </div>
            </div>
            <!-- 描述文案 -->
            <div class="form-group">
                <label>
                    描述文案
                </label>
                <textarea class="form-textarea" v-model="formData.subtitle" rows="2"></textarea>
            </div>
            <!-- 跳转类型  -->
            <div class="form-group">
                <label>
                    跳转类型
                    <span class="required">*</span>
                </label>
                <select class="form-input" v-model="formData.jumpType">
                    <option label="菜谱详情" value="recipe"></option>
                    <option label="菜谱分类" value="category"></option>
                    <option label="AI营养师" value="ai"></option>
                    <option label="社区广场" value="community"></option>
                    <option label="外部链接" value="link"></option>
                </select>
            </div>
            <!-- 跳转目标 -->
            <div class="form-group">
                <label>
                    跳转目标
                </label>
                <!-- 菜谱详情：远程搜索下拉 -->
                <el-select v-if="formData.jumpType === 'recipe'" 
                    v-model="formData.jumpTarget"
                    style="width:100%"
                    filterable
                    remote
                    reserve-keyword
                    placeholder="请输入菜谱名称搜索"
                    :remote-method="debouncedSearchRecipes"
                    :loading="recipeLoading"
                    clearable>
                    <el-option v-for="item in recipeOptions" :key="item.id" :label="item.title" :value="String(item.id)"/>
                </el-select>
                <!-- 菜谱分类：固定下拉 -->
                <el-select v-else-if="formData.jumpType === 'category'"
                    v-model="formData.jumpTarget"
                    style="width:100%"
                    placeholder="请选择分类"
                    clearable>
                    <el-option v-for="item in categoryOptions" :key="item.categoryCode" :label="item.name" :value="item.categoryCode"/>
                </el-select>
                <!-- 外部链接：文本输入 -->
                <input v-else-if="formData.jumpType === 'link'" type="text" class="form-input" v-model="formData.jumpTarget" placeholder="请输入链接地址">
                <!-- AI营养师/社区广场：无需填写 -->
                <input v-else type="text" class="form-input" disabled placeholder="无需填写" value="">
            </div>
            <div class="form-row">
                <!-- 排序号 -->
                <div class="form-group">
                    <label>
                        排序号
                    </label>
                    <input type="number" class="form-input" v-model="formData.sortNo">
                </div>
                <!-- 状态 -->
                <div class="form-group">
                    <label>
                        状态
                    </label>
                    <select class="form-input" v-model="formData.status">
                        <option label="上架" value="online"></option>
                        <option label="下架" value="offline"></option>
                    </select>
                </div>
            </div>
            <div class="form-row">
                <!-- 开始时间 -->
                <div class="form-group">
                    <label>
                        开始时间
                    </label>
                    <input type="datetime-local" class="form-input" v-model="formData.startAt">
                </div>
                <!-- 结束时间 -->
                <div class="form-group">
                    <label>
                        结束时间
                    </label>
                    <input type="datetime-local" class="form-input" v-model="formData.endAt">
                </div>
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
        <!-- 隐藏的文件输入 -->
        <input ref="fileInput" type="file" accept="image/*" style="display: none" @change="handleFileChange" />
    </el-dialog>
</template>
<script lang="ts" setup>
import { addBanner, updateBanner, uploadImage } from '@/api/banner';
import { getList as getRecipeList } from '@/api/recipes';
import { getCategories } from '@/api/categories';
import { dayjs } from 'element-plus';
import { ElMessage } from 'element-plus';
import { useDebounceFn } from '@vueuse/core';
// 定义props
const showDialog = defineModel();
// 定义props
const props = defineProps({
    banner: {
        type: Object,
        default: () => { },
    },
    mode: {
        type: String,
        default: 'add',
    },
});
//图片路径前缀
const baseUrl = import.meta.env.VITE_APP_BASE_API

//提交表单数据
const formData = reactive({
    title: '',
    imageMediaId: '',
    subtitle: '',
    jumpType: '',
    jumpTarget: '',
    sortNo: '',
    status: '',
    startAt: '',
    endAt: '',
})

//轮播图图片路径
const bannerImage = ref('');

// 菜谱远程搜索
const recipeOptions = ref<any[]>([]);
const recipeLoading = ref(false);
const categoryOptions = ref<any[]>([]);

const searchRecipes = (query: string) => {
    if (!query || query.trim() === '') {
        recipeOptions.value = [];
        return;
    }
    recipeLoading.value = true;
    getRecipeList({ pageNum: 1, pageSize: 20, keyword: query }).then((res: any) => {
        recipeOptions.value = res.data?.records || [];
    }).finally(() => {
        recipeLoading.value = false;
    });
};
const debouncedSearchRecipes = useDebounceFn(searchRecipes, 300);

// 跳转目标占位提示
const jumpTargetPlaceholder = computed(() => {
    const map: Record<string, string> = {
        ai: '无需填写',
        community: '无需填写',
        link: '请输入链接地址',
    };
    return map[formData.jumpType] || '请输入跳转目标';
});

// 加载分类列表
onMounted(() => {
    getCategories().then((res: any) => {
        categoryOptions.value = res.data || [];
    });
});

// 切换跳转类型时清空目标（跳过编辑回填场景）
watch(() => formData.jumpType, (newType, oldType) => {
    if (oldType === '') return;
    if (newType !== oldType) {
        formData.jumpTarget = '';
    }
});
// 监听banner变化
watch(() => props.banner, (newVal: any) => {
    if (newVal && props.mode === 'edit') {
        formData.title = newVal.title || '';
        formData.imageMediaId = newVal.imageMediaId || '';
        formData.subtitle = newVal.subtitle || '';
        formData.jumpType = newVal.jumpType || '';
        formData.jumpTarget = newVal.jumpTarget || '';
        formData.sortNo = newVal.sortNo || '';
        formData.status = newVal.status || '';
        formData.startAt = newVal.startAt || '';
        formData.endAt = newVal.endAt || '';
        bannerImage.value = newVal.imageUrl || bannerImage.value;
        formData.imageMediaId = newVal.imageMediaId || '';
        // 预加载跳转目标的显示名称（编辑时回显）
        if (newVal.jumpType === 'recipe' && newVal.jumpTarget) {
            recipeOptions.value = [{ id: String(newVal.jumpTarget), title: newVal.jumpName || ('菜谱 #' + newVal.jumpTarget) }];
        }
    } else {
        formData.title = '';
        formData.imageMediaId = '';
        formData.subtitle = '';
        formData.jumpType = '';
        formData.jumpTarget = '';
        formData.sortNo = '';
        formData.status = '';
        formData.startAt = '';
        formData.endAt = '';
        bannerImage.value = '';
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
    formData.title = '';
    formData.imageMediaId = '';
    formData.subtitle = '';
    formData.jumpType = '';
    formData.jumpTarget = '';
    formData.sortNo = '';
    formData.status = '';
    formData.startAt = '';
    formData.endAt = '';
    bannerImage.value = '';
}
// 取消
const handleCancel = () => {
    showDialog.value = false;
};
const emit = defineEmits(['success']);
// 提交
const handleSubmit = () => {
    //格式化时间
    formData.startAt = dayjs(formData.startAt).format('YYYY-MM-DD HH:mm:ss');
    formData.endAt = dayjs(formData.endAt).format('YYYY-MM-DD HH:mm:ss');
    const payload = {
        ...formData,
        startAt: formData.startAt ? formData.startAt : null,
        endAt: formData.endAt ? formData.endAt : null,
    };

    if (props.mode === 'add') {
        addBanner(payload).then(() => {
            emit('success');
            showDialog.value = false;
            ElMessage.success('添加成功');
        })
    } else {
        updateBanner({ ...payload, id: props.banner.id }).then(() => {
            emit('success');
            showDialog.value = false;
            ElMessage.success('修改成功');
        });
    }
}

// 选择图片
const fileInput = ref(null)
const triggerUpload = () => {
    fileInput.value?.click()
}

const handleFileChange = (event: any) => {
    const file = event.target.files?.[0]
    if (file) {
        // 预览图片
        const reader = new FileReader()

        reader.readAsDataURL(file)
        uploadImage({ file: file }).then((res: any) => {
            console.log(res);
            bannerImage.value = res.data.url
            formData.imageMediaId = res.data.id
        })
    }
}
</script>
<style lang="scss" scoped>


.preview-banner {
    border-radius: 8px;
    overflow: hidden;
    margin-bottom: 16px;
    border: 1px solid #f0f0f0;

    .preview-img {
        width: 100%;

        img {
            display: block;
            width: 100%;
        }
    }

    .preview-info {
        padding: 10px 14px;
        background: #fafafa;
    }


}
</style>