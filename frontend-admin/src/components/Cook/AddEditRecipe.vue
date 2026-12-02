<template>
  <el-dialog style="border-radius: 12px;" align-center v-model="showDialog"
    :title="props.mode == 'add' ? '添加菜谱' : '编辑菜谱'" width="680px" @close="handleDialogClose">

    <!-- 弹窗内容 -->
    <div class="modal-body">
      <!-- 菜谱封面上传 -->
      <div class="form-group">
        <input ref="imageInput" type="file" accept="image/*" style="display: none" @change="handleFileChange" />
        <label>菜谱封面<span class="required">*</span></label>
        <div v-if="!coverUrl" class="upload-area" @click="triggerUpload">
          <div class="icon">📷</div>
          <p>点击上传封面图片</p>
          <div class="hint">支持 JPG、PNG 格式，建议尺寸 750×420</div>
        </div>
        <div v-else class="img-area">
          <img :src="baseUrl + coverUrl" alt="">
          <div class="preview-info">
            <button class="btn btn-link" @click.stop="triggerUpload">点击更换图片</button>
            <!-- 隐藏的文件输入 -->
            <input ref="imageInput" type="file" accept="image/*" style="display: none" @change="handleFileChange" />
          </div>
        </div>
      </div>
      <div class="form-row">
        <!-- 菜谱名称 -->
        <div class="form-group">
          <label>菜谱名称<span class="required">*</span></label>
          <input v-model="formData.title" type="text" class="form-input" placeholder="请输入菜谱名称">
        </div>
        <!-- 菜谱分类 -->
        <div class="form-group">
          <label>菜谱分类<span class="required">*</span></label>
          <select v-model="formData.categoryCode" class="form-input">
            <option value="">请选择分类</option>
            <option v-for="item in categoryList" :key="item.categoryCode" :value="item.categoryCode">{{ item.name }}
            </option>
          </select>
        </div>
      </div>
      <div class="form-row-3">
        <!-- 难度等级 -->
        <div class="form-group">
          <label>难度等级<span class="required">*</span></label>
          <select v-model="formData.difficulty" class="form-input">
            <option value="">请选择</option>
            <option value="easy">简单</option>
            <option value="medium">中等</option>
            <option value="hard">困难</option>
          </select>
        </div>
        <!-- 所需时间 -->
        <div class="form-group">
          <label>所需时间<span class="required">*</span></label>
          <input v-model="formData.cookTime" type="text" class="form-input" placeholder="如：30分钟">
        </div>
        <!-- 发布状态 -->
        <div class="form-group">
          <label>发布状态</label>
          <select v-model="formData.publishStatus" class="form-input">
            <option value="online">已上架</option>
            <option value="offline">已下架</option>
          </select>
        </div>
      </div>
      <!-- 菜品简介 -->
      <div class="form-group">
        <label>菜品简介<span class="required">*</span></label>
        <textarea v-model="formData.intro" class="form-textarea" placeholder="请输入菜品简介，描述菜品特色和口味..."></textarea>
      </div>
      <!-- 所需食材 -->
      <div class="form-group">
        <label>所需食材<span class="required">*</span></label>
        <div class="ingredients-editor">
          <div class="ingredient-item" v-for="(item, index) in formData.ingredientsJson" :key="index">
            <div class="form-row">
              <div class="ingredient-name">
                <input v-model="item.name" class="form-input" placeholder="食材名称">
              </div>
              <div class="ingredient-amount">
                <input v-model="item.amount" class="form-input" placeholder="食材数量">
              </div>
            </div>
            <!-- 删除按钮 -->
            <button class="btn btn-danger btn-sm" style="margin-top:8px;" @click="removeIngredient(index)">删除</button>
          </div>
        </div>
        <!-- 添加食材按钮 -->
        <button class="btn btn-default btn-sm" style="margin-top:8px;" @click="addIngredient">＋ 添加食材</button>
      </div>
      <!-- 烹饪小贴士 -->
      <div class="form-group">
        <label>烹饪小贴士</label>
        <div class="tips-editor">
          <div class="tips-item" v-for="(item, index) in formData.tipsJson" :key="index">
            <div class="tips-content">
              <input v-model="item.text" class="form-input" placeholder="烹饪小贴士">
            </div>
            <!-- 删除按钮 -->
            <button class="btn btn-danger btn-sm" style="margin-top:8px;" @click="removeTip(index)">删除</button>
          </div>
          <!-- 添加小贴士按钮 -->
          <button class="btn btn-default btn-sm" style="margin-top:8px;" @click="addTip">＋ 添加小贴士</button>
        </div>
      </div>
      <!-- 图文步骤 -->
      <div class="form-group">
        <label>图文步骤<span class="required">*</span></label>
        <div class="steps-editor">
          <div class="step-item" v-for="(item, index) in formData.stepsJson" :key="index">
            <div class="step-num">{{ Number(index) + 1 }}</div>
            <div class="step-content">
              <input v-model="item.content" class="form-input" placeholder="步骤描述，如：将草鱼去鳞去内脏，洗净切片">
            </div>
            <div class="step-img" @click="toggleStepImg(index)">
              <img v-if="item.imageUrl" :src="baseUrl + item.imageUrl">
              <div v-else>+ 图片</div>
              <!-- 隐藏的文件输入 -->
              <input ref="stepImageInput" index="index" type="file" accept="image/*" style="display: none"
                @change="handleStepImageChange($event, index)" />
            </div>
            <!-- 删除按钮 -->
            <button class="btn btn-danger btn-sm" style="margin-top:8px;" @click="removeStep(index)">删除</button>
          </div>
          <button class="btn btn-default btn-sm" style="margin-top:8px;" @click="addStep">＋ 添加步骤</button>
        </div>
      </div>
      <!-- 教学视频 -->
      <div class="form-group">
        <label>教学视频</label>

        <!-- 情况1: 未上传且未在上传中（videoJson 为 null 或没有有效 URL） -->
        <div v-if="(!formData.videoJson || !(formData.videoJson.url || formData.videoJson.hlsUrl)) && !videoUploadState.isUploading && videoUploadState.status !== 'completing'" class="video-upload-area" @click="triggerVideoUpload">
          <div class="upload-icon">🎬</div>
          <div class="upload-text">点击上传教学视频</div>
          <div class="upload-hint">支持 MP4 格式，建议不超过 500MB，上传后自动转码切片为 HLS(.m3u8)</div>
        </div>

        <!-- 情况2: 正在上传或处理中 -->
        <div v-else-if="videoUploadState.isUploading || videoUploadState.status === 'completing'"
          class="video-progress-container">
          <div class="video-preview-box">
            <div class="video-info">
              <div>
                <div class="v-name">{{ videoUploadState.file?.name || '视频文件' }}</div>
                <div class="v-meta">{{ formatFileSize(videoUploadState.file?.size) }}</div>
              </div>
              <!-- 取消按钮已移除 -->
            </div>
          </div>
          <div class="video-progress">
            <el-progress
              :percentage="videoUploadState.progress"
              :status="videoUploadState.status === 'error' ? 'exception' : undefined"
            />
            <div class="progress-header">
              <span>{{ videoUploadState.status === 'completing' ? '转码中...' : `上传中 ${videoUploadState.progress}%` }}</span>
            </div>
          </div>
        </div>

        <!-- 情况3: 上传成功，显示预览 -->
        <div v-else-if="formData.videoJson && (formData.videoJson.url || formData.videoJson.hlsUrl)" class="video-preview-wrapper">
          <div class="video-preview-box">
            <div class="video-player-container"
              style="position: relative; width: 100%; aspect-ratio: 16/9; background: #000;">
              <!-- 使用 video.js 播放器 -->
              <!-- 使用 video.js 播放器，优先 HLS (m3u8) -->
              <video ref="videoPlayerRef" class="video-js vjs-default-skin" controls preload="metadata"
                style="width: 100%; height: 100%;">
                <!-- 优先使用 HLS m3u8 地址 -->
                <source v-if="formData.videoJson.hlsUrl" :src="baseUrl + formData.videoJson.hlsUrl"
                  type="application/x-mpegURL" />
                <!-- 降级使用普通 MP4 地址 -->
                <source v-else-if="formData.videoJson.url" :src="formData.videoJson.url" type="video/mp4" />
                您的浏览器不支持 HTML5 视频播放。
              </video>
            </div>

            <div class="video-info">
              <div>
                <div class="v-name">视频已上传</div>
                <div class="v-meta">
                  {{ formData.videoJson.duration ? formData.videoJson.duration + 's' : '' }}
                  {{ formData.videoJson.hlsUrl ? '· HLS Ready' : '' }}
                </div>
              </div>
              <div class="v-actions">
                <button class="btn btn-default btn-sm" @click="triggerVideoUpload">更换视频</button>
                <button class="btn btn-danger btn-sm" @click="removeVideo">删除</button>
              </div>
            </div>
          </div>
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
<script setup lang="ts">
import { uploadImage } from '@/api/banner';
import {
  initVideoUpload,
  completeVideoUpload,
  createRecipe,
  updateRecipe,
  uploadMediaInfo
} from '@/api/recipes';
import { ElMessage, ElLoading } from 'element-plus';
import videojs from 'video.js';
import 'video.js/dist/video-js.css';
// 定义props
const showDialog = defineModel();
const props = defineProps({
  recipe: {
    type: Object,
  },

  mode: {
    type: String,
    default: "add",
  },
  categoryList: {
    type: Array,
    default: () => [],
  },
});
//图片路径前缀
const baseUrl = import.meta.env.VITE_APP_BASE_API
//菜谱封面路径
const coverUrl = ref('')
//提交表单数据
const formData = reactive({
  title: '',
  categoryCode: '',
  difficulty: '',//easy-简单，medium-中等，hard-困难
  cookTime: '',
  serving: '',
  intro: '',
  coverMediaId: '',
  ingredientsJson: [
    {
      name: '',
      amount: '',
    }
  ],
  stepsJson: [
    {
      stepNo: '',
      content: '',
    }
  ],
  tipsJson: [
    {
      text: '',
    }
  ],
  videoJson: {
    url: '',//视频URL
    hlsUrl: '',//HLS播放地址
    duration: '',//时长
    status: '',//视频状态
    mediaId: '',//媒体ID
    cover: '',//封面图URL
  },
  publishStatus: 'offline',//offline下架online上架

})

const prevRecipeId = ref<any>(undefined);

// 从 recipe 数据填充表单（提取为独立函数，dialog 打开和 props 变化共用）
const populateFormFromRecipe = (recipe: any) => {
  formData.title = recipe.title;
  formData.categoryCode = recipe.categoryCode;
  formData.difficulty = recipe.difficulty;
  formData.cookTime = recipe.cookTime;
  formData.serving = recipe.serving;
  formData.intro = recipe.intro;
  formData.coverMediaId = recipe.coverMediaId;

  // 深拷贝数组，避免引用关联
  formData.ingredientsJson = recipe.ingredientsJson ? JSON.parse(JSON.stringify(recipe.ingredientsJson)) : [];
  formData.stepsJson = recipe.stepsJson ? JSON.parse(JSON.stringify(recipe.stepsJson)) : [];
  formData.tipsJson = recipe.tipsJson ? JSON.parse(JSON.stringify(recipe.tipsJson)) : [];

  // 只有 videoJson 包含有效 url 或 hlsUrl 时才视为已上传，否则重置为空对象结构（禁止赋 null）
  const videoJson = recipe.videoJson ? JSON.parse(JSON.stringify(recipe.videoJson)) : null;
  formData.videoJson = (videoJson && (videoJson.url || videoJson.hlsUrl)) ? videoJson : {
    url: '',
    hlsUrl: '',
    duration: '',
    status: '',
    mediaId: '',
    cover: '',
  };
  formData.publishStatus = recipe.publishStatus || 'offline';
  coverUrl.value = recipe.coverUrl;
};

// 弹窗打开时：主动从当前 recipe 填充表单
// 弹窗打开期间 props.recipe 同 ID 变化时：守卫阻止覆盖用户编辑
// props.recipe 变为不同 ID 时：切换为新 recipe 数据
watch(showDialog, (newVal: any) => {
  if (newVal) {
    // 弹窗打开：在编辑模式下始终用当前 props.recipe 填充表单
    if (props.mode === 'edit' && props.recipe) {
      populateFormFromRecipe(props.recipe);
      prevRecipeId.value = props.recipe.id;
    }
  } else {
    // 弹窗关闭：重置表单数据，但保留 prevRecipeId（防止再次打开时被 watch(props.recipe) 误覆盖）
    resetForm();
  }
});

// 仅在弹窗打开期间，响应 props.recipe 的外部变化（如父组件切换编辑目标）
watch(() => props.recipe, (newVal: any) => {
  if (newVal && showDialog.value && props.mode === 'edit') {
    // 弹窗已打开，recipe 变为不同 ID：切换编辑目标
    if (prevRecipeId.value !== newVal.id) {
      populateFormFromRecipe(newVal);
      prevRecipeId.value = newVal.id;
    }
    // 同 ID 变化（父组件刷新列表产生新引用）：不覆盖用户编辑
  }
});
// 弹窗关闭事件（在 DOM 移除后触发）
const handleDialogClose = () => {
  // 在弹窗真正关闭后销毁播放器
  destroyPlayer();
};
// 重置表单
const resetForm = () => {
  formData.title = '';
  formData.categoryCode = '';
  formData.difficulty = '';
  formData.cookTime = '';
  formData.serving = '';
  formData.intro = '';
  formData.coverMediaId = '';
  formData.ingredientsJson = [
    {
      name: '',
      amount: '',
    }
  ];
  formData.stepsJson = [
    {
      stepNo: '',
      content: '',
      mediaId: '',
    }
  ];
  formData.tipsJson = [
    {
      text: '',
    }
  ];
  formData.videoJson = {
    url: '',
    hlsUrl: '',
    duration: '',
    status: '',
    mediaId: '',
    cover: '',
  };
  formData.publishStatus = 'offline'; //offline下架online上架
  coverUrl.value = '';
  resetVideoUploadState();
};
// 销毁播放器实例
const destroyPlayer = () => {
  if (playerInstance) {
    try {
      playerInstance.dispose();
    } catch (e) {
      console.warn('播放器销毁失败:', e);
    }
    playerInstance = null;
  }
};

// 取消
const handleCancel = () => {
  showDialog.value = false;
};

const emit = defineEmits(['success']);
// 提交
const handleSubmit = () => {
  // Bug2 修复：提交前进行必填校验
  if (!formData.title || !formData.title.trim()) {
    ElMessage.warning('请输入菜谱名称');
    return;
  }
  if (!formData.categoryCode) {
    ElMessage.warning('请选择菜谱分类');
    return;
  }
  if (!formData.difficulty) {
    ElMessage.warning('请选择难度等级');
    return;
  }
  if (!formData.cookTime || !formData.cookTime.trim()) {
    ElMessage.warning('请输入所需时间');
    return;
  }
  if (!formData.intro || !formData.intro.trim()) {
    ElMessage.warning('请输入菜品简介');
    return;
  }
  // 校验食材：至少一个且名称不为空
  const validIngredients = formData.ingredientsJson.filter(
    (item: any) => item.name && item.name.trim()
  );
  if (validIngredients.length === 0) {
    ElMessage.warning('请至少添加一个食材，且食材名称不能为空');
    return;
  }
  // 校验图文步骤：至少有一个有效步骤（content 不为空）
  const validSteps = formData.stepsJson.filter(
    (item: any) => item.content && item.content.trim()
  );
  if (validSteps.length === 0) {
    ElMessage.warning('图文步骤为必填项，请至少填写一个步骤描述');
    return;
  }

  if (props.mode === 'add') {
    createRecipe(formData).then(() => {
      showDialog.value = false;
      ElMessage.success('添加成功');
      emit('success');
    });
  } else if (props.mode === 'edit') {
    updateRecipe(props.recipe.id, formData).then(() => {
      showDialog.value = false;
      ElMessage.success('修改成功');
      emit('success');
    });
  }
}

//选择菜谱封面
const imageInput = ref(null);
const triggerUpload = () => {
  imageInput.value?.click()
}

// 切换菜谱封面
const handleFileChange = (event: any) => {
  const file = event.target.files?.[0]
  if (file) {
    // 预览图片
    const reader = new FileReader()

    reader.readAsDataURL(file)
    uploadImage({ file: file }).then((res: any) => {
      console.log(res);
      coverUrl.value = res.data.url
      formData.coverMediaId = res.data.id
    })
  }
}

// 切换步骤图片
const stepImageInput = ref(null);
const toggleStepImg = (index: number) => {
  stepImageInput.value[index].click()
}
// 切换步骤图片
const handleStepImageChange = (event: any, index: number) => {
  const file = event.target.files?.[0]
  if (file) {
    // 预览图片
    const reader = new FileReader()
    reader.readAsDataURL(file)
    uploadImage({ file: file }).then((res: any) => {
      formData.stepsJson[index].mediaId = res.data.id
      formData.stepsJson[index].imageUrl = res.data.url
    })
  }
}

// 添加食材
const addIngredient = () => {
  formData.ingredientsJson.push({
    name: '',
    amount: '',
  })
}

// 删除食材
const removeIngredient = (index: number) => {
  formData.ingredientsJson.splice(index, 1)
}

// 添加小贴士
const addTip = () => {
  formData.tipsJson.push({
    text: '',
  })
}
// 删除小贴士
const removeTip = (index: number) => {
  formData.tipsJson.splice(index, 1)
}

// 添加步骤
const addStep = () => {
  formData.stepsJson.push({
    stepNo: '',
    content: '',
  })
}
// 删除步骤
const removeStep = (index: number) => {
  formData.stepsJson.splice(index, 1)
}

// 视频上传相关状态
const videoUploadState = reactive({
  isUploading: false,
  progress: 0,
  status: '', // 'uploading', 'completing', 'success', 'error'
  sessionId: '',
  file: null as File | null,
});
// 触发视频文件选择
const triggerVideoUpload = () => {
  const input = document.createElement('input');
  input.type = 'file';
  input.accept = 'video/mp4,video/mov,video/avi';
  input.onchange = (e: any) => {
    const selectedFile = e.target.files?.[0];
    if (selectedFile) {
      handleVideoSelect(selectedFile);
    }
  };
  input.click();
};
// 计算文件MD5指纹
const calculateFileFingerprint = async (file: File): Promise<string> => {
  const arrayBuffer = await file.arrayBuffer();
  // 使用SHA-256替代MD5，MD5在部分浏览器中不支持
  const hashBuffer = await crypto.subtle.digest('SHA-256', arrayBuffer);
  const hashArray = Array.from(new Uint8Array(hashBuffer));
  return hashArray.map(b => b.toString(16).padStart(2, '0')).join('');
};
// 处理视频文件选择
const handleVideoSelect = async (file: File) => {
  // 简单校验
  if (file.size > 500 * 1024 * 1024) {
    ElMessage.warning('视频大小不能超过 500MB');
    return;
  }

  videoUploadState.file = file;
  videoUploadState.isUploading = true;
  videoUploadState.progress = 0;
  videoUploadState.status = 'initializing';

  try {
    // 计算文件MD5指纹
    const fingerprint = await calculateFileFingerprint(file);
    // 1. 初始化上传会话
    const initRes = await initVideoUpload({
      fileName: file.name,
      fileSize: file.size,
      contentType: file.type,
      fingerprint: fingerprint
    });

    if (initRes.code !== 200 && initRes.code !== '200') {
      throw new Error(initRes.message || '初始化上传失败');
    }

    const data = initRes.data;
    // 凭证信息在 sts 对象中
    const sts = data.sts;

    const accessKeyId = sts.accessKeyId;
    const accessKeySecret = sts.accessKeySecret;
    const securityToken = sts.securityToken;
    const bucket = sts.bucket;
    const region = sts.region;
    const objectKey = data.objectKey;
    const sessionId = data.sessionId;
    videoUploadState.sessionId = sessionId;


    const { default: OSS } = await import('ali-oss');
    const client = new OSS({
      region,
      accessKeyId,
      accessKeySecret,
      stsToken: securityToken,
      bucket,
      secure: true,
      endpoint: sts.endpoint,
    });

    videoUploadState.ossClient = client;

    // 3. 开始分片上传
    await startMultipartUpload(file, objectKey);

  } catch (error: any) {
    console.error('视频上传初始化失败:', error);
    ElMessage.error('视频上传初始化失败: ' + error.message);
    resetVideoUploadState();
  }
};


// 执行分片上传
const startMultipartUpload = async (file: File, objectKey: string) => {
  videoUploadState.status = 'uploading';

  try {
    // 使用 OSS SDK 的 multipartUpload
    const result = await videoUploadState.ossClient.multipartUpload(objectKey, file, {
      progress: (p: number, checkpoint: any) => {
        videoUploadState.progress = Math.floor(p * 100);
        videoUploadState.checkpoint = checkpoint;
      },
      partSize: 1024 * 1024,
      parallel: 3,
    });

    // 4. 上传成功，通知后端
    videoUploadState.status = 'completing';

    const completeRes = await completeVideoUpload({
      sessionId: videoUploadState.sessionId,
      objectKey: objectKey
    });

    if (completeRes.code == 200) {
      // 5. 轮询 hlsUrl，转码需要时间
      const info = await pollVideoHls(completeRes.data.id);
      // 清除上传中状态，模板切换回预览区域
      videoUploadState.isUploading = false;
      videoUploadState.status = '';
      formData.videoJson = {
        mediaId: info.id ?? completeRes.data.id,
        hlsUrl: info.hlsUrl ?? '',
        url: info.url ?? '',
        status: info.status ?? completeRes.data.status ?? '',
      };
      ElMessage.success('视频上传成功');
      return; // 跳过 finally 中的重复赋值
    } else {
      throw new Error(completeRes.message || '后端确认上传失败');
    }

  } catch (error: any) {
    // 如果是用户主动取消，不报错
    if (error.name === 'cancel') {
      console.log('上传已取消');
      return;
    }
    console.error('视频上传失败:', error);
    videoUploadState.status = 'error';
    ElMessage.error('视频上传失败: ' + error.message);
  } finally {
    videoUploadState.isUploading = false;
  }
};

// 轮询 hlsUrl，转码完成后返回完整信息
const pollVideoHls = async (mediaId: number, maxRetries = 30, interval = 2000): Promise<any> => {
  for (let i = 0; i < maxRetries; i++) {
    await new Promise((r) => setTimeout(r, interval));
    try {
      const res = await uploadMediaInfo(mediaId);
      if (res.code == 200 && res.data) {
        const { hlsUrl, status } = res.data;
        // 转码失败，立即终止轮询
        if (status === 'failed') {
          throw new Error('视频转码失败，请重新上传');
        }
        // hlsUrl 已就绪，或处于非上传中的终态，直接返回
        if (hlsUrl || (status && status !== 'uploaded' && status !== 'transcoding')) {
          return res.data;
        }
        // status 为 uploaded / transcoding 且 hlsUrl 为空，说明转码未完成，继续轮询
      }
    } catch (e) {
      // 转码失败等终态错误直接抛出，终止轮询
      if (e instanceof Error && e.message.includes('转码失败')) {
        throw e;
      }
      /* 其他异常继续轮询 */
    }
  }
  // 超时后最后查一次，有就返回，没有就算了
  const res = await uploadMediaInfo(mediaId);
  if (res.code == 200 && res.data) {
    const { hlsUrl, status } = res.data;
    if (status === 'failed') {
      throw new Error('视频转码失败，请重新上传');
    }
    return res.data;
  }
  return {};
};

// 重置视频上传状态
const resetVideoUploadState = () => {
  videoUploadState.isUploading = false;
  videoUploadState.progress = 0;
  videoUploadState.status = '';
  videoUploadState.sessionId = '';
  videoUploadState.checkpoint = {};
  videoUploadState.file = null;
  videoUploadState.ossClient = null;
};

// 删除视频
const removeVideo = () => {
  formData.videoJson = {
    url: '',
    hlsUrl: '',
    duration: '',
    status: '',
    mediaId: '',
    cover: '',
  };
  resetVideoUploadState();
};

const formatFileSize = (bytes?: number) => {
  if (!bytes) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
};

// 视频播放器引用
const videoPlayerRef = ref<HTMLVideoElement | null>(null);
let playerInstance: any = null;
let isMounted = false;
let isDestroying = false;
// 组件挂载标记
onMounted(() => {
  isMounted = true;
});
// 初始化播放器
const initPlayer = async () => {
  // 确保组件已挂载且 dialog 已打开
  if (!isMounted || !showDialog.value) return;

  // 等待 DOM 更新
  await nextTick();

  if (!videoPlayerRef.value) return;

  // 销毁旧实例
  if (playerInstance) {
    try {
      playerInstance.dispose();
    } catch (e) {
      console.warn('播放器清理失败:', e);
    }
    playerInstance = null;
  }
  const videoData = formData.videoJson;
  if (!videoData || (!videoData.hlsUrl && !videoData.url)) return;
  try {
    playerInstance = videojs(videoPlayerRef.value, {
      autoplay: false,
      controls: true,
      fluid: true,
      sources: [{
        src: videoData.hlsUrl ? baseUrl + videoData.hlsUrl : videoData.url,
        type: videoData.hlsUrl ? 'application/x-mpegURL' : 'video/mp4'
      }]
    });
  } catch (error) {
    console.error('Video.js 初始化失败:', error);
  }
};
// 监听视频数据变化
watch(() => formData.videoJson, (newVal: any) => {
  if (newVal && (newVal.url || newVal.hlsUrl)) {
    // 使用 nextTick 确保 DOM 已更新

    if (showDialog.value && !isDestroying) {
      initPlayer();
    }


  }
}, { deep: true });

</script>
<style scoped lang="scss">


.form-row-3 {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 16px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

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

  .upload-area {
    border: 2px dashed #d9d9d9;
    border-radius: 8px;
    padding: 30px;
    text-align: center;
    cursor: pointer;
    transition: border-color 0.3s;

  }

  .img-area {
    border-radius: 8px;
    width: 100%;
    overflow: hidden;

    img {
      display: block;
      width: 100%;
    }

    .preview-info {
      padding: 10px 14px;
      background: #fafafa;
    }
  }



  .form-input {
    width: 100%;
    padding: 8px 14px;
    border: 1px solid #d9d9d9;
    border-radius: 6px;
    font-size: 14px;
    outline: none;
    transition: border-color 0.3s;
  }

  .form-input {
    width: 100%;
    padding: 8px 14px;
    border: 1px solid #d9d9d9;
    border-radius: 6px;
    font-size: 14px;
    outline: none;
    transition: border-color 0.3s;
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
  }

  .steps-editor {
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    padding: 16px;

    .step-item {
      display: flex;
      gap: 12px;
      margin-bottom: 12px;
      align-items: flex-start;

      .step-num {
        width: 28px;
        height: 28px;
        border-radius: 50%;
        background: #ff6b35;
        color: #fff;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 13px;
        flex-shrink: 0;
        margin-top: 6px;
      }

      .step-content {
        flex: 1;
      }

      .step-img {
        width: 80px;
        height: 60px;
        border: 1px dashed #d9d9d9;
        border-radius: 6px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 12px;
        color: #ccc;
        cursor: pointer;
        overflow: hidden;

        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
      }


    }
  }


}

.video-preview-box {
  border: 1px solid #f0f0f0;
  border-radius: 10px;
  overflow: hidden;

  .video-player {
    width: 100%;
    aspect-ratio: 16 / 9;
    background: #000;
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;

    .play-icon {
      width: 50px;
      height: 50px;
      border-radius: 50%;
      background: rgba(255, 255, 255, 0.25);
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 24px;
      color: #fff;
      backdrop-filter: blur(4px);
      cursor: pointer;
    }

    .hls-badge {
      position: absolute;
      top: 8px;
      left: 10px;
      background: rgba(255, 107, 53, 0.85);
      color: #fff;
      padding: 2px 8px;
      border-radius: 4px;
      font-size: 11px;
    }

    .duration {
      position: absolute;
      bottom: 8px;
      right: 10px;
      background: rgba(0, 0, 0, 0.6);
      color: #fff;
      padding: 2px 8px;
      border-radius: 4px;
      font-size: 11px;
    }
  }

  .video-info {
    padding: 12px 14px;
    background: #fafafa;
    display: flex;
    align-items: center;
    justify-content: space-between;

    .v-name {
      font-size: 13px;
      color: #333;
      font-weight: 500;
    }

    .v-meta {
      font-size: 12px;
      color: #999;
    }

    .v-actions {
      display: flex;
      gap: 8px;
    }
  }
}

.ingredients-editor {
  .ingredient-item {
    display: flex;
    gap: 12px;
    align-items: center;
    margin-bottom: 12px;
  }
}

.tips-editor {
  .tips-item {
    display: flex;
    gap: 12px;
    align-items: center;
    margin-bottom: 12px;

    .tips-content {
      flex: 1;

    }
  }
}

.video-upload-area {
  border: 2px dashed #d9d9d9;
  border-radius: 10px;
  padding: 28px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;

  .upload-icon {
    font-size: 40px;
    margin-bottom: 8px;
  }

  .upload-text {
    font-size: 14px;
    color: #666;
  }

  .upload-hint {
    font-size: 12px;
    color: #bbb;
    margin-top: 4px;
  }
}
</style>
