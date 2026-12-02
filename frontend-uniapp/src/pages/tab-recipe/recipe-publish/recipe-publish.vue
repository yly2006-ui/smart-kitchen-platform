<template>
	<van-nav-bar style="background-color: #fff;" :fixed="true" title="发布菜谱" @click-left="onClickLeft"
		@click-right="handlePublish">
		<template #left>
			<van-icon name="cross" size="25" color="#333" />
		</template>
		<template #right>
			<view class="publish-btn">发布</view>
		</template>
	</van-nav-bar>

	<view class="notice-bar">
		💡 发布的菜谱需经过审核后才会公开展示，请确保内容原创且无违规信息
	</view>

	<!-- 菜谱封面 -->
	<view class="section">
		<view class="section-title">
			📸 菜谱封面
			<view class="required">*必填</view>
		</view>
		<!-- 封面预览（编辑回显/上传后） -->
		<view class="cover-preview" v-if="coverPreviewUrl && !coverUploading">
			<image :src="coverPreviewUrl" mode="aspectFill" class="cover-preview-img"></image>
			<view class="cover-preview-actions">
				<view class="delete-cover-btn" @click="handleDeleteCover">删除封面</view>
			</view>
		</view>
		<van-uploader v-else v-model="coverFiles" :max-count="1" accept="image/*" :after-read="onCoverAfterRead">
			<view class="cover-upload" v-if="coverFiles.length === 0">
				<view class="icon">📷</view>
				<text>点击上传菜谱封面</text>
			</view>
		</van-uploader>
		<view class="upload-status" v-if="coverUploading">
			封面上传中 {{ coverUploadPercent }}%
		</view>
	</view>

	<!-- 基本信息 -->
	<view class="section">
		<view class="section-title">
			📝 基本信息
			<view class="required">*必填</view>
		</view>
		<view class="form-group">
			<view class="form-label">菜谱名称 <text class="req">*</text></view>
			<input type="text" class="form-input" v-model="baseData.name" placeholder="给你的菜谱起个名字" />
		</view>
		<view class="form-row">
			<view class="form-group">
				<view class="form-label">菜谱分类 <text class="req">*</text></view>
				<view class="form-select" :class="{ 'form-select--placeholder': !baseData.category }"
					@click="goToCategorySelect">
					{{ baseData.category || '选择分类' }}
				</view>
			</view>
			<view class="form-group">
				<view class="form-label">难度等级 <text class="req">*</text></view>
				<view class="form-select" :class="{ 'form-select--placeholder': !baseData.difficulty }"
					@click="showDifficultyPicker = true">
					{{ baseData.difficulty || '选择难度' }}
				</view>
			</view>
		</view>
		<view class="form-row">
			<view class="form-group">
				<view class="form-label">所需时间 <text class="req">*</text></view>
				<input type="text" class="form-input" v-model="baseData.time" placeholder="如：30分钟" />
			</view>
			<view class="form-group">
				<view class="form-label">份量</view>
				<input type="text" class="form-input" v-model="baseData.servings" placeholder="如：2人份" />
			</view>
		</view>
		<view class="form-group">
			<view class="form-label">菜品简介 <text class="req">*</text></view>
			<textarea class="form-textarea" v-model="baseData.intro" placeholder="简单描述一下这道菜的特点、口味..."></textarea>
		</view>
	</view>

	<!-- 教学视频 -->
	<view class="section">
		<view class="section-title">🎬 教学视频</view>
		<van-uploader v-model="videoFiles" :max-count="1" accept="video/mp4" :after-read="onVideoAfterRead"
			:class="{ 'uploader-no-preview': videoPreviewUrl && !videoUploading }">
			<view class="video-upload" v-if="videoFiles.length === 0">
				<view class="icon">📹</view>
				<text>点击上传教学视频</text>
				<view class="hint">支持 MP4 格式，建议不超过 500MB</view>
			</view>
		</van-uploader>
		<view class="upload-status" v-if="videoUploading">
			视频上传中 {{ videoUploadPercent }}%
		</view>
		<!-- 视频预览播放器 + 更换按钮 -->
		<view class="video-preview" v-if="videoPreviewUrl && !videoUploading">
			<video :src="videoPreviewUrl" controls class="video-player" controlslist="nodownload" playsinline
				webkit-playsinline></video>
			<view class="change-video-btn" @click="handleChangeVideo">
				删除视频
			</view>
		</view>
	</view>

	<!-- 所需食材 -->
	<view class="section">
		<view class="section-title">
			🥬 所需食材
			<text class="required">*必填</text>
		</view>
		<view class="ingredient-list">
			<view class="ingredient-row" v-for="(item, index) in ingredients" :key="index">
				<input v-model="item.name" placeholder="食材名称" />
				<input v-model="item.amount" placeholder="用量" style="max-width:120px;" />
				<view class="remove-btn" @click="delIngredient(index)">✕</view>
			</view>
			<view class="add-btn" @click="addIngredient">＋ 添加食材</view>
		</view>
	</view>

	<!-- 图文步骤 -->
	<view class="section">
		<view class="section-title">
			📖 图文步骤
			<view class="required">*必填</view>
		</view>
		<view class="step-list">
			<view class="step-card" v-for="(step, idx) in steps" :key="idx">
				<view class="step-header">
					<view class="step-num">{{ idx + 1 }}</view>
					<view class="step-delete" @click="deleteStep(idx)">删除步骤</view>
				</view>
				<!-- 步骤图片预览（编辑回显/上传后） -->
				<view class="step-img-preview" v-if="step.previewUrl && !step.uploading">
					<image :src="step.previewUrl" mode="aspectFill" class="step-preview-img"></image>
					<view class="step-preview-change-btn" @click="handleChangeStepImage(idx)">更换图片</view>
				</view>
				<view class="step-img-upload" v-else :class="{ 'has-img': step.files.length > 0 }">
					<van-uploader v-model="step.files" :max-count="1" accept="image/*" class="full-uploader"
						:after-read="(e) => onStepAfterRead(idx, e)">
						<view class="upload-placeholder" v-if="step.files.length === 0">
							<text class="icon">📷</text> 添加步骤图片
						</view>
					</van-uploader>
				</view>
				<view class="upload-status step-upload-status" v-if="step.uploading">
					上传中 {{ step.uploadPercent }}%
				</view>
				<textarea v-model="step.desc" placeholder="描述这一步的操作..."></textarea>
			</view>
			<view class="add-btn" @click="addStep">＋ 添加步骤</view>
		</view>
	</view>

	<!-- 烹饪小贴士 -->
	<view class="section" style="padding-bottom: 70px">
		<view class="section-title">💡 烹饪小贴士</view>
		<textarea class="tips-input" v-model="tips" placeholder="分享一些烹饪技巧、注意事项..."></textarea>
	</view>

	<!-- 上传进度条 -->
	<view class="upload-progress-bar" v-if="submitting">
		<view class="progress-track">
			<view class="progress-fill" :style="{ width: (coverUploading ? coverUploadPercent : 100) + '%' }"></view>
		</view>
		<view class="progress-label">
			{{ coverUploading ? `封面上传 ${coverUploadPercent}%` : stepUploading ? `步骤图片上传 ${stepUploadPercent}%` :
				videoUploading ? `视频上传 ${videoUploadPercent}%` : '提交中...' }}
		</view>
	</view>

	<!-- 提交栏 -->
	<view class="submit-bar">
		<view class="draft-btn" @click="handleDraft">存草稿</view>
		<view class="submit-btn" @click="debouncedPublish">📤 提交审核</view>
	</view>

	<!-- 难度选择器 -->
	<van-popup v-model:show="showDifficultyPicker" position="bottom" round>
		<van-picker :columns="difficultyList" @confirm="onDifficultyConfirm" @cancel="showDifficultyPicker = false" />
	</van-popup>

	<!-- 退出弹窗：动作面板 -->
	<van-action-sheet v-model:show="showExitSheet" :actions="exitActions" cancel-text="继续编辑" close-on-click-action
		@select="onExitSelect" @cancel="showExitSheet = false" description="退出后未保存的内容将会丢失" />
</template>

<script setup lang="ts">
	import {
		uploadImage,
		initVideoMultipart,
		completeVideoMultipart,
		uploadResourceInfo,
	} from "@/api/uploads";
	import { multipartUploadVideo } from "@/utils/oss-multipart";
	import {
		ref,
		onMounted,
		computed,
		watch
	} from "vue";
	import {
		showToast,
		showLoadingToast,
		closeToast
	} from "vant";
	import {
		createRecipe,
		getRecipeDetail,
		updateRecipe,
	} from "@/api/recipe";

	import env, { STATIC_HOST } from "@/utils/env";

	const editId = ref(null);
	const categoryCode = ref("");

	// ====================== 表单数据 ======================
	const coverFiles = ref([]);
	const videoFiles = ref([]);
	const submitting = ref(false);
	const showExitSheet = ref(false);
	const coverPreviewUrl = ref(null);

	// ====================== 上传状态 ======================
	const videoMediaId = ref(null);
	const videoUploadPercent = ref(0);
	const videoUploading = ref(false);
	const videoPreviewUrl = ref(null);
	let videoUploadPromise = null;
	let videoObjectUrl = null;
	const coverMediaId = ref(null);
	const coverUploadPercent = ref(0);
	const coverUploading = ref(false);
	let coverUploadPromise = null;
	const stepUploadPercent = ref(0);
	const stepUploading = ref(false);
	const uploadStatusText = ref("");
	const storedVideoJson = ref(null); // 编辑回显时缓存完整 videoJson（含 hlsUrl）

	// 退出时的三个选项
	const exitActions = [{
			name: "保存草稿",
			color: "#ff6b35"
		},
		{
			name: "不保存"
		},
	];

	// 基本信息
	const baseData = ref({
		name: "",
		category: "",
		difficulty: "",
		time: "",
		servings: "",
		intro: "",
	});

	// 食材
	const ingredients = ref([{
		name: "",
		amount: ""
	}]);

	// 步骤
	const steps = ref([{
		files: [],
		desc: "",
		mediaId: null,
		previewUrl: null,
		uploading: false,
		uploadPercent: 0
	}]);

	// 小贴士
	const tips = ref("");

	// 难度列表
	const difficultyList = [{
			text: "简单",
			value: "1"
		},
		{
			text: "中等",
			value: "2"
		},
		{
			text: "困难",
			value: "3"
		},
	];

	const showDifficultyPicker = ref(false);

	// ====================== 编辑回显 & 草稿恢复 ======================
	const difficultyReverseMap = {
		easy: "简单",
		medium: "中等",
		hard: "困难",
	};

	const populateForm = (detail) => {
		baseData.value.name = detail.title || "";
		baseData.value.category = detail.categoryName || "";
		categoryCode.value = detail.categoryCode || "";
		baseData.value.difficulty = difficultyReverseMap[detail.difficulty] || "";
		baseData.value.time = detail.cookTime || "";
		baseData.value.servings = detail.serving || "";
		baseData.value.intro = detail.intro || "";

		// 封面预览
		if (detail.coverUrl) {
			const fullUrl = detail.coverUrl.startsWith("http")
				? detail.coverUrl
				: STATIC_HOST + detail.coverUrl;
			coverPreviewUrl.value = fullUrl;
			coverFiles.value = [{ url: fullUrl }];
			coverMediaId.value = detail.coverMediaId || null;
		}

		// 视频预览 + 缓存完整 videoJson
		if (detail.videoJson && (detail.videoJson.url || detail.videoJson.hlsUrl)) {
			storedVideoJson.value = detail.videoJson;
			const rawUrl = detail.videoJson.url || detail.videoJson.hlsUrl;
			const fullUrl = rawUrl.startsWith("http") ? rawUrl : STATIC_HOST + rawUrl;
			videoPreviewUrl.value = fullUrl;
			videoFiles.value = [{ url: fullUrl }];
			videoMediaId.value = detail.videoJson.mediaId || null;
		} else if (detail.videoUrl) {
			const fullUrl = detail.videoUrl.startsWith("http")
				? detail.videoUrl
				: STATIC_HOST + detail.videoUrl;
			videoPreviewUrl.value = fullUrl;
			videoFiles.value = [{ url: fullUrl }];
			videoMediaId.value = detail.videoMediaId || null;
		}

		// 食材
		if (detail.ingredientsJson && detail.ingredientsJson.length > 0) {
			ingredients.value = detail.ingredientsJson.map((i) => ({
				name: i.name || "",
				amount: i.amount || "",
			}));
		}

		// 步骤
		if (detail.stepsJson && detail.stepsJson.length > 0) {
			steps.value = detail.stepsJson.map((s) => {
				const fullImageUrl = s.imageUrl
					? (s.imageUrl.startsWith("http") ? s.imageUrl : STATIC_HOST + s.imageUrl)
					: null;
				return {
					files: fullImageUrl ? [{ url: fullImageUrl }] : [],
					desc: s.content || "",
					mediaId: s.mediaId ?? null,
					previewUrl: fullImageUrl,
					uploading: false,
					uploadPercent: 0,
				};
			});
		}

		// 小贴士
		if (detail.tipsJson && detail.tipsJson.length > 0) {
			tips.value = detail.tipsJson.map((t) => t.text || t).join("\n");
		}
	};

	const loadRecipeDetail = async (id) => {
		try {
			const res = await getRecipeDetail(id);
			populateForm(res.data);

			// 兜底：videoJson 只有 mediaId 没有 url/hlsUrl 时，主动获取资源信息
			const vj = res.data?.videoJson;
			if (vj?.mediaId && !videoPreviewUrl.value) {
				try {
					const infoRes = await uploadResourceInfo(vj.mediaId);
					const info = infoRes?.data;
					if (info && (info.hlsUrl || info.url)) {
						const fullVideoJson = {
							mediaId: vj.mediaId,
							hlsUrl: info.hlsUrl,
							url: info.url,
						};
						storedVideoJson.value = fullVideoJson;
						const rawUrl = info.hlsUrl || info.url;
						const fullUrl = rawUrl.startsWith("http") ? rawUrl : STATIC_HOST + rawUrl;
						videoPreviewUrl.value = fullUrl;
						videoFiles.value = [{ url: fullUrl }];
						videoMediaId.value = vj.mediaId;
					}
				} catch (e) {
					console.error("获取视频资源信息失败", e);
				}
			}
		} catch (e) {
			console.error(e);
			showToast("加载菜谱失败");
		}
	};

	onMounted(() => {
		const pages = getCurrentPages();
		const page = pages[pages.length - 1];
		const id = page?.options?.id;
		if (id) {
			editId.value = Number(id);
			loadRecipeDetail(editId.value);
			return;
		}

		try {
			const draft = uni.getStorageSync("recipe_draft");
			if (draft) {
				if (draft.baseData) baseData.value = draft.baseData;
				if (draft.ingredients) ingredients.value = draft.ingredients;
				if (draft.steps) {
					steps.value = draft.steps.map((s) => ({
						files: s.files || [],
						desc: s.desc || "",
						mediaId: s.mediaId ?? null,
						previewUrl: s.previewUrl ?? null,
						uploading: false,
						uploadPercent: 0,
					}));
					if (steps.value.length === 0) {
						steps.value = [{
							files: [],
							desc: "",
							mediaId: null,
							previewUrl: null,
							uploading: false,
							uploadPercent: 0
						}];
					}
				}
				if (draft.tips) tips.value = draft.tips;
			}
		} catch (_) {}
	});

	// ====================== 导航栏返回 ======================
	const onClickLeft = () => {
		if (hasUnsavedChanges()) {
			showExitSheet.value = true;
		} else {
			history.back();
		}
	};

	// ====================== 退出弹窗选项 ======================
	const onExitSelect = async (item) => {
		showExitSheet.value = false;
		if (item.name === "保存草稿") {
			showLoadingToast({
				message: "保存中...",
				forbidClick: true
			});
			try {
				await saveDraftToServer();
				closeToast();
				showToast({
					message: "已保存草稿",
					icon: "success"
				});
				setTimeout(() => history.back(), 500);
			} catch {
				closeToast();
				saveDraftToLocal();
				showToast({
					message: "已保存到本地",
					icon: "success"
				});
				setTimeout(() => history.back(), 500);
			}
		} else if (item.name === "不保存") {
			clearLocalDraft();
			history.back();
		}
	};

	// ====================== 判断是否有未保存的修改 ======================
	const hasUnsavedChanges = () => {
		if (baseData.value.name) return true;
		if (baseData.value.category) return true;
		if (baseData.value.intro) return true;
		if (coverFiles.value.length > 0) return true;
		if (videoFiles.value.length > 0) return true;
		if (ingredients.value.some((i) => i.name || i.amount)) return true;
		if (steps.value.some((s) => s.desc || s.files.length > 0)) return true;
		if (tips.value) return true;
		return false;
	};

	// ====================== 表单验证 ======================
	const validateForm = () => {
		if (!baseData.value.name.trim()) {
			showToast("请输入菜谱名称");
			return false;
		}
		if (!baseData.value.category) {
			showToast("请选择菜谱分类");
			return false;
		}
		if (!baseData.value.difficulty) {
			showToast("请选择难度等级");
			return false;
		}
		if (!baseData.value.time.trim()) {
			showToast("请输入所需时间");
			return false;
		}
		if (!baseData.value.intro.trim()) {
			showToast("请输入菜品简介");
			return false;
		}
		// 食材至少一项完整填写
		const validIngredients = ingredients.value.filter(
			(i) => i.name.trim() && i.amount.trim()
		);
		if (validIngredients.length === 0) {
			showToast("请至少填写一项食材");
			return false;
		}
		// 步骤至少一项有描述
		const validSteps = steps.value.filter((s) => s.desc.trim());
		if (validSteps.length === 0) {
			showToast("请至少填写一个步骤");
			return false;
		}
		return true;
	};

	// ====================== 带重试的上传辅助 ======================
	const uploadWithRetry = async (uploadFn, label = "上传", maxRetries = 2) => {
		let lastError;
		for (let attempt = 0; attempt <= maxRetries; attempt++) {
			try {
				return await uploadFn();
			} catch (err) {
				lastError = err;
				if (attempt < maxRetries) {
					uploadStatusText.value = `${label}失败，重试中 (${attempt + 1}/${maxRetries})...`;
					await new Promise((r) => setTimeout(r, 1500 * (attempt + 1)));
				}
			}
		}
		throw lastError;
	};

	// ====================== van-uploader after-read 即时上传 ======================
	const extractFilePath = (fileObj) => {
		// fileObj.file 可能是：
		// 1. 字符串（小程序临时路径）
		// 2. File/Blob 对象（H5 环境，需直接返回供 FormData 使用）
		// 3. 对象（小程序 { path: '...' } 或 { url: '...' }）
		if (fileObj.file) {
			if (typeof fileObj.file === 'string') return fileObj.file;
			if (fileObj.file instanceof File || fileObj.file instanceof Blob) return fileObj.file;
			if (fileObj.file.url) return fileObj.file.url;
			if (fileObj.file.path) return fileObj.file.path;
			if (fileObj.file.tempFilePath) return fileObj.file.tempFilePath;
		}
		// Vant 4 H5 after-read 有时 fileObj 本身就是 File
		if (fileObj instanceof File || fileObj instanceof Blob) return fileObj;
		return fileObj.url || fileObj.path || fileObj.tempFilePath || null;
	};

	const onCoverAfterRead = (event) => {
		const fileObj = (event && event.detail) ? event.detail : event;
		const path = extractFilePath(fileObj);
		if (!path) return;

		// 设置本地预览 URL
		if (fileObj.file instanceof File || fileObj.file instanceof Blob) {
			coverPreviewUrl.value = URL.createObjectURL(fileObj.file);
		} else if (fileObj instanceof File || fileObj instanceof Blob) {
			coverPreviewUrl.value = URL.createObjectURL(fileObj);
		} else if (fileObj.url) {
			coverPreviewUrl.value = fileObj.url;
		} else if (fileObj.file?.url) {
			coverPreviewUrl.value = fileObj.file.url;
		} else {
			coverPreviewUrl.value = typeof path === 'string' ? path : null;
		}

		coverMediaId.value = null;
		coverUploading.value = true;
		coverUploadPercent.value = 0;

		coverUploadPromise = uploadWithRetry(
				() => uploadImage(path, (p) => {
					coverUploadPercent.value = p;
				}, true),
				"封面上传",
			)
			.then((res) => {
				coverMediaId.value = res.data?.mediaId ?? res.data?.id ?? res.mediaId ?? res.id ?? null;
				return coverMediaId.value;
			})
			.catch(() => {
				coverMediaId.value = null;
				showToast("封面上传失败");
				return null;
			})
			.finally(() => {
				coverUploading.value = false;
				coverUploadPromise = null;
			});
	};

	const onStepAfterRead = (idx, event) => {
		const fileObj = (event && event.detail) ? event.detail : event;
		const path = extractFilePath(fileObj);
		if (!path) return;

		const step = steps.value[idx];
		if (!step) return;

		// 设置本地预览 URL
		if (fileObj.file instanceof File || fileObj.file instanceof Blob) {
			step.previewUrl = URL.createObjectURL(fileObj.file);
		} else if (fileObj instanceof File || fileObj instanceof Blob) {
			step.previewUrl = URL.createObjectURL(fileObj);
		} else if (fileObj.url) {
			step.previewUrl = fileObj.url;
		} else if (fileObj.file?.url) {
			step.previewUrl = fileObj.file.url;
		} else {
			step.previewUrl = typeof path === 'string' ? path : null;
		}

		step.mediaId = null;
		step.uploading = true;
		step.uploadPercent = 0;

		uploadWithRetry(
				() => uploadImage(path, (p) => {
					step.uploadPercent = p;
				}, true),
				`步骤${idx + 1}图片上传`,
			)
			.then((res) => {
				step.mediaId = res.data?.mediaId ?? res.data?.id ?? res.mediaId ?? res.id ?? null;
			})
			.catch(() => {
				step.mediaId = null;
				showToast(`步骤${idx + 1}图片上传失败`);
			})
			.finally(() => {
				step.uploading = false;
			});
	};

	// ====================== 轮询 hlsUrl ======================
	const pollResourceInfo = async (mediaId, maxRetries = 30, interval = 2000) => {
		for (let i = 0; i < maxRetries; i++) {
			await new Promise((r) => setTimeout(r, interval));
			try {
				const res = await uploadResourceInfo(mediaId);
				const info = res.data;
				if (!info) continue;

				// status === 'failed' → 立即终止轮询
				if (info.status === 'failed') {
					throw new Error("视频转码失败");
				}

				// hlsUrl 有值 → 返回归一化数据
				if (info.hlsUrl) {
					return {
						mediaId: info.id ?? mediaId,
						hlsUrl: info.hlsUrl,
						url: info.url ?? undefined,
					};
				}

				// status 为 uploaded / transcoding 且 hlsUrl 为空 → 继续轮询
			} catch (e) {
				if (e.message === "视频转码失败") throw e;
				/* 网络异常等继续轮询 */
			}
		}
		throw new Error("获取视频 hlsUrl 超时");
	};

	const onVideoAfterRead = (event) => {
		const fileObj = (event && event.detail) ? event.detail : event;
		const file = extractFilePath(fileObj);
		if (!file || typeof file === "string") return;

		setupVideoPreview(fileObj);
		videoMediaId.value = null;
		videoUploading.value = true;
		videoUploadPercent.value = 0;

		videoUploadPromise = (async () => {
			try {
				const result = await multipartUploadVideo(
					file,
					(p) => { videoUploadPercent.value = p; },
					initVideoMultipart,
					completeVideoMultipart,
				);
				videoMediaId.value = result.mediaId;
				const info = await pollResourceInfo(result.mediaId);
				storedVideoJson.value = info;
				return videoMediaId.value;
			} catch {
				videoMediaId.value = null;
				showToast("视频上传失败");
				return null;
			} finally {
				videoUploading.value = false;
				videoUploadPromise = null;
			}
		})();
	};

	/**
	 * 从 van-uploader 选择视频后，提取本地预览 URL（H5 用 blob URL，小程序用临时路径）
	 */
	const setupVideoPreview = (fileObj) => {
		// 清理旧 URL
		revokeVideoPreviewUrl();

		if (fileObj.file instanceof File || fileObj.file instanceof Blob) {
			videoObjectUrl = URL.createObjectURL(fileObj.file);
			videoPreviewUrl.value = videoObjectUrl;
		} else if (fileObj instanceof File || fileObj instanceof Blob) {
			videoObjectUrl = URL.createObjectURL(fileObj);
			videoPreviewUrl.value = videoObjectUrl;
		} else if (fileObj.url && fileObj.url.startsWith('blob:')) {
			videoPreviewUrl.value = fileObj.url;
		} else if (fileObj.file && fileObj.file.url && fileObj.file.url.startsWith('blob:')) {
			videoPreviewUrl.value = fileObj.file.url;
		} else {
			// 小程序临时路径兜底
			videoPreviewUrl.value = fileObj.url || fileObj.file?.url || fileObj.file?.path || fileObj.path || null;
		}

		// 终极兜底：以上都失败时，使用 van-uploader 模型里自带的可预览 URL
		if (!videoPreviewUrl.value && videoFiles.value.length > 0) {
			const vantUrl = videoFiles.value[0]?.url;
			if (vantUrl) {
				videoPreviewUrl.value = vantUrl;
			}
		}
	};

	const revokeVideoPreviewUrl = () => {
		if (videoObjectUrl) {
			URL.revokeObjectURL(videoObjectUrl);
			videoObjectUrl = null;
		}
		videoPreviewUrl.value = null;
	};

	// 监听 videoFiles 变化：用户删除视频时清理预览
	watch(videoFiles, (newVal, oldVal) => {
		if (newVal.length === 0 && oldVal && oldVal.length > 0) {
			revokeVideoPreviewUrl();
			videoMediaId.value = null;
		}
	});

	/**
	 * 更换视频：清空当前选择，让 van-uploader 回到初始状态
	 */
	const handleChangeVideo = () => {
		videoFiles.value = [];
		// watch 会自动清理 videoPreviewUrl / videoMediaId
	};

	/**
	 * 删除封面：清空预览、mediaId 和 files
	 */
	const handleDeleteCover = () => {
		coverPreviewUrl.value = null;
		coverMediaId.value = null;
		coverFiles.value = [];
	};

	/**
	 * 更换步骤图片：清空当前步骤的预览和 files，显示 van-uploader
	 */
	const handleChangeStepImage = (idx) => {
		const step = steps.value[idx];
		if (!step) return;
		step.previewUrl = null;
		step.mediaId = null;
		step.files = [];
	};

	// ====================== 媒体上传 ======================
	const uploadCover = async () => {
		if (coverFiles.value.length === 0) return null;

		// 已经通过 after-read 上传成功，直接返回
		if (coverMediaId.value) return coverMediaId.value;

		// after-read 正在上传中，等待完成
		if (coverUploadPromise) {
			return await coverUploadPromise;
		}

		// 兜底：after-read 未触发或已失败，手动上传
		const file = coverFiles.value[0];
		const path = extractFilePath(file);
		if (!path) return null;

		coverUploading.value = true;
		coverUploadPercent.value = 0;

		try {
			const res = await uploadWithRetry(
				() => uploadImage(path, (p) => {
					coverUploadPercent.value = p;
				}, true),
				"封面上传",
			);
			coverMediaId.value = res.data?.mediaId ?? res.data?.id ?? res.mediaId ?? res.id ?? null;
			return coverMediaId.value;
		} catch {
			coverMediaId.value = null;
			return null;
		} finally {
			coverUploading.value = false;
		}
	};

	const uploadStepImages = async () => {
		const ids = [];
		let failedCount = 0;

		for (let i = 0; i < steps.value.length; i++) {
			const step = steps.value[i];
			if (step.files.length === 0) {
				ids.push(null);
				continue;
			}

			// 已经通过 after-read 上传成功，直接使用
			if (step.mediaId) {
				ids.push(step.mediaId);
				continue;
			}

			const file = step.files[0];
			const path = extractFilePath(file);
			if (!path) {
				ids.push(null);
				continue;
			}

			step.uploading = true;
			step.uploadPercent = 0;
			stepUploading.value = true;

			try {
				const res = await uploadWithRetry(
					() => uploadImage(path, (p) => {
						step.uploadPercent = p;
						stepUploadPercent.value = p;
					}, true),
					`步骤${i + 1}图片上传`,
				);
				const mid = res.data?.mediaId ?? res.data?.id ?? res.mediaId ?? res.id ?? null;
				step.mediaId = mid;
				ids.push(mid);
			} catch {
				ids.push(null);
				failedCount++;
			} finally {
				step.uploading = false;
				stepUploading.value = false;
			}
		}

		if (failedCount > 0) {
			showToast(`${failedCount} 张步骤图片上传失败`);
		}
		return ids;
	};

	const uploadVideoMedia = async () => {
		if (videoFiles.value.length === 0) return null;
		if (videoMediaId.value) return videoMediaId.value;
		if (videoUploadPromise) return await videoUploadPromise;

		const file = videoFiles.value[0];
		// 优先获取 File/Blob（H5），字符串路径兜底（小程序）
		const raw = extractFilePath(file);
		if (!raw) return null;

		videoUploading.value = true;
		videoUploadPercent.value = 0;

		try {
			let mediaId: number | null = null;
			if (raw instanceof File || raw instanceof Blob) {
				const result = await multipartUploadVideo(
					raw, (p) => { videoUploadPercent.value = p; },
					initVideoMultipart, completeVideoMultipart,
				);
				mediaId = result.mediaId;
				const info = await pollResourceInfo(result.mediaId);
				storedVideoJson.value = info;
			} else {
				// 小程序路径兜底：用单文件上传（暂不支持分片）
				const { uploadVideoFile } = await import("@/api/uploads");
				const res = await uploadWithRetry(
					() => uploadVideoFile(raw, (p) => { videoUploadPercent.value = p; }, true),
					"视频上传",
				);
				mediaId = res.data?.mediaId ?? res.data?.id ?? res.mediaId ?? res.id ?? null;
			}
			videoMediaId.value = mediaId;
			return mediaId;
		} catch {
			videoMediaId.value = null;
			return null;
		} finally {
			videoUploading.value = false;
			videoUploadPromise = null;
		}
	};

	// ====================== 构建提交数据 ======================
	const difficultyMap = {
		"简单": "easy",
		"中等": "medium",
		"困难": "hard",
	};

	const buildRecipeData = (coverMediaId, stepMediaIds, videoMediaId) => {
		return {
			title: baseData.value.name.trim(),
			categoryCode: categoryCode.value || baseData.value.category,
			difficulty: difficultyMap[baseData.value.difficulty] || "",
			cookTime: baseData.value.time.trim(),
			serving: baseData.value.servings.trim() || undefined,
			intro: baseData.value.intro.trim(),
			coverMediaId: coverMediaId ?? undefined,
			ingredientsJson: ingredients.value
				.filter((i) => i.name.trim() && i.amount.trim())
				.map((i) => ({
					name: i.name.trim(),
					amount: i.amount.trim()
				})),
			stepsJson: steps.value
				.filter((s) => s.desc.trim())
				.map((s, idx) => ({
					stepNo: idx + 1,
					content: s.desc.trim(),
					mediaId: stepMediaIds[idx] ?? undefined,
				})),
			tipsJson: tips.value.trim() ?
				tips.value
				.trim()
				.split("\n")
				.filter((t) => t.trim())
				.map((t) => ({
					text: t.trim()
				})) :
				undefined,
			videoJson: (() => {
				if (!videoMediaId && !storedVideoJson.value) return undefined;
				// 换了新视频：只传 mediaId，让服务端生成新的 hlsUrl
				if (videoMediaId && storedVideoJson.value && videoMediaId !== storedVideoJson.value.mediaId) {
					return { mediaId: videoMediaId };
				}
				// 未换视频或新建：保留完整 videoJson（含 hlsUrl）
				return { ...(storedVideoJson.value || {}), mediaId: videoMediaId ?? storedVideoJson.value?.mediaId };
			})(),
		};
	};

	// ====================== 发布菜谱 ======================
	const handlePublish = async () => {
		if (submitting.value) return;
		if (!validateForm()) return;

		submitting.value = true;
		showLoadingToast({
			message: "封面上传中...",
			forbidClick: true
		});

		try {
			// 上传封面
			const coverMediaId = await uploadCover();
			if (coverFiles.value.length > 0 && !coverMediaId) {
				closeToast();
				showToast({
					message: "封面上传失败",
					icon: "none"
				});
				return;
			}

			// 上传步骤图片
			closeToast();
			showLoadingToast({
				message: "步骤图片上传中...",
				forbidClick: true
			});
			const stepMediaIds = await uploadStepImages();

			// 上传视频
			const videoMediaId = await uploadVideoMedia();
			if (videoFiles.value.length > 0 && !videoMediaId) {
				closeToast();
				showToast({
					message: "视频上传失败",
					icon: "none"
				});
				return;
			}

			// 提交
			closeToast();
			showLoadingToast({
				message: "提交中...",
				forbidClick: true
			});
			const data = buildRecipeData(coverMediaId, stepMediaIds, videoMediaId);
			if (editId.value) {
				await updateRecipe(editId.value, data, "submit");
			} else {
				await createRecipe(data, "submit");
			}

			closeToast();
			clearLocalDraft();
			showToast({
				message: "发布成功，等待审核",
				icon: "success"
			});
			setTimeout(() => history.back(), 800);
		} catch (err) {
			closeToast();
			const msg = err?.msg || "发布失败，请稍后重试";
			showToast({
				message: msg,
				icon: "none"
			});
		} finally {
			submitting.value = false;
		}
	};

	// 防抖工具函数
	function debounce<T extends (...args: any[]) => any>(fn: T, delay = 1000): T {
		let timer: ReturnType<typeof setTimeout> | null = null
		return ((...args: any[]) => {
			if (timer) clearTimeout(timer)
			timer = setTimeout(() => fn(...args), delay)
		}) as unknown as T
	}
	const debouncedPublish = debounce(handlePublish)

	// ====================== 保存草稿 ======================
	const saveDraftToServer = async () => {
		const coverMediaId = await uploadCover();
		const stepMediaIds = await uploadStepImages();
		const videoMediaId = await uploadVideoMedia();
		const data = buildRecipeData(coverMediaId, stepMediaIds, videoMediaId);
		if (editId.value) {
			await updateRecipe(editId.value, data, "draft");
		} else {
			await createRecipe(data, "draft");
		}
	};

	const saveDraftToLocal = () => {
		const draft = {
			baseData: baseData.value,
			ingredients: ingredients.value,
			steps: steps.value,
			tips: tips.value,
			savedAt: Date.now(),
		};
		uni.setStorageSync("recipe_draft", JSON.stringify(draft));
	};

	const clearLocalDraft = () => {
		try {
			uni.removeStorageSync("recipe_draft");
		} catch (_) {}
	};

	const handleDraft = async () => {
		if (submitting.value) return;

		// 草稿允许空标题，但至少有内容
		if (
			!baseData.value.name.trim() &&
			!baseData.value.intro.trim() &&
			!ingredients.value.some((i) => i.name.trim())
		) {
			showToast("请至少填写菜谱名称");
			return;
		}

		submitting.value = true;
		showLoadingToast({
			message: "保存中...",
			forbidClick: true
		});

		try {
			const coverMediaId = await uploadCover();
			const stepMediaIds = await uploadStepImages();
			const videoMediaId = await uploadVideoMedia();
			const data = buildRecipeData(coverMediaId, stepMediaIds, videoMediaId);

			if (editId.value) {
				await updateRecipe(editId.value, data, "draft");
			} else {
				await createRecipe(data, "draft");
			}
			closeToast();
			clearLocalDraft();
			showToast({
				message: "草稿已保存",
				icon: "success"
			});
			setTimeout(() => uni.navigateBack(), 500);
		} catch {
			closeToast();
			saveDraftToLocal();
			showToast({
				message: "网络异常，已保存到本地",
				icon: "none"
			});
			setTimeout(() => uni.navigateBack(), 500);
		} finally {
			submitting.value = false;
		}
	};

	// ====================== 分类选择 ======================
	const goToCategorySelect = () => {
		uni.navigateTo({
			url: '/pages/all-categories/all-categories?from=recipe-publish',
			events: {
				onCategorySelected: (data) => {
					baseData.value.category = data.categoryName;
					categoryCode.value = data.categoryCode || "";
				},
			},
		});
	};

	// ====================== 难度选择 ======================
	const onDifficultyConfirm = (value) => {
		baseData.value.difficulty = value.selectedOptions[0].text;
		showDifficultyPicker.value = false;
	};

	// ====================== 食材操作 ======================
	const addIngredient = () => {
		ingredients.value.push({
			name: "",
			amount: ""
		});
	};
	const delIngredient = (idx) => {
		if (ingredients.value.length <= 1) return;
		ingredients.value.splice(idx, 1);
	};

	// ====================== 步骤操作 ======================
	const addStep = () => {
		steps.value.push({
			files: [],
			desc: "",
			mediaId: null,
			previewUrl: null,
			uploading: false,
			uploadPercent: 0
		});
	};
	const deleteStep = (idx) => {
		if (steps.value.length <= 1) return;
		steps.value.splice(idx, 1);
	};
</script>

<style lang="scss" scoped>
	.publish-btn {
		padding: 5px 20px;
		background: linear-gradient(135deg, #ff6b35, #ff8f5e);
		color: #fff;
		border: none;
		border-radius: 18px;
		font-size: 14px;
		font-weight: 600;
	}

	.notice-bar {
		background: #fff7e6;
		padding: 56px 16px 10px 16px;
		font-size: 12px;
		color: #fa8c16;
	}

	.section {
		background: #fff;
		margin: 10px 0;
		padding: 16px;

		.section-title {
			font-size: 15px;
			font-weight: 600;
			color: #333;
			margin-bottom: 12px;
			display: flex;
			align-items: center;
			gap: 6px;

			.required {
				color: #ff4d4f;
				font-size: 12px;
			}
		}
	}

	/* 菜谱封面上传 */
	.cover-upload {
		width: 100%;
		aspect-ratio: 16/9;
		border: 2px dashed #ddd;
		border-radius: 10px;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		color: #999;
		font-size: 14px;

		.icon {
			font-size: 36px;
			margin-bottom: 8px;
		}
	}

	/* 视频上传 */
	.video-upload {
		width: 100%;
		aspect-ratio: 16/9;
		border: 2px dashed #ddd;
		border-radius: 10px;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		color: #999;

		.icon {
			font-size: 36px;
			margin-bottom: 6px;
		}

		.hint {
			font-size: 11px;
			color: #ccc;
		}
	}

	/* 视频预览播放器 */
	.video-preview {
		width: 100%;
		margin-top: 12px;
		overflow: hidden;
		z-index: 1;

		.video-player {
			width: 100%;
			min-height: 200px;
			background-color: #000;
			box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
			display: block;
			border-radius: 10px;
			z-index: 1;
		}
	}

	.change-video-btn {
		margin-top: 10px;
		padding: 8px 0;
		box-sizing: border-box;
		text-align: center;
		color: #ff6b35;
		font-size: 13px;
		border: 1px solid #ff6b35;
		border-radius: 8px;
		background: #fff;
	}

	/* 封面预览 */
	.cover-preview {
		width: 100%;
	}

	.cover-preview-img {
		width: 100%;
		aspect-ratio: 16/9;
		object-fit: cover;
		border-radius: 10px;
		display: block;
	}

	.cover-preview-actions {
		display: flex;
		gap: 10px;
		margin-top: 10px;
	}

	.delete-cover-btn {
		flex: 1;
		padding: 8px 0;
		box-sizing: border-box;
		text-align: center;
		color: #ff4d4f;
		font-size: 13px;
		border: 1px solid #ff4d4f;
		border-radius: 8px;
		background: #fff;
	}

	/* 步骤图片预览 */
	.step-img-preview {
		width: 100%;
		margin-bottom: 10px;
	}

	.step-preview-img {
		width: 100%;
		height: 120px;
		object-fit: cover;
		border-radius: 8px;
		display: block;
	}

	.step-preview-change-btn {
		margin-top: 8px;
		padding: 6px 0;
		box-sizing: border-box;
		text-align: center;
		color: #ff6b35;
		font-size: 12px;
		border: 1px solid #ff6b35;
		border-radius: 8px;
		background: #fff;
	}

	/* 上传完成后隐藏 van-uploader 的自带预览卡片 */
	.uploader-no-preview {
		min-height: auto !important;

		::v-deep .van-uploader__preview {
			display: none !important;
		}

		::v-deep .van-uploader__preview-delete {
			display: none !important;
		}
	}

	.van-uploader {
		width: 100%;
		min-height: 160px;

		::v-deep .van-uploader__wrapper {
			width: 100%;
			display: inline-block;
		}

		::v-deep .van-uploader__preview {
			width: 100%;
			height: 160px;
			margin: 0;

			.van-image {
				width: 100%;
				height: 100%;
				border-radius: 10px;
				overflow: hidden;

				img {
					width: 100%;
					height: 100%;
					object-fit: cover;
				}
			}
		}

		::v-deep .van-uploader__preview-delete {
			top: 6px;
			right: 6px;
			width: 20px;
			height: 20px;
			background: rgba(0, 0, 0, 0.6);
			border-radius: 50%;
			z-index: 10;
			display: flex;
			align-items: center;
			justify-content: center;
		}

		::v-deep .van-uploader__preview-delete-icon {
			position: static;
			transform: none;
			font-size: 12px;
			line-height: 1;
		}
	}

	/* 步骤上传 */
	.step-img-upload {
		width: 100%;
		height: 120px;
		border: 1px dashed #ddd;
		border-radius: 8px;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 4px;
		color: #ccc;
		font-size: 13px;
		margin-bottom: 10px;
		cursor: pointer;
		position: relative;
		overflow: hidden;

		&.has-img {
			border-style: solid;
		}
	}

	.full-uploader {
		width: 100%;
		height: 100%;

		:deep(.upload-placeholder) {
			height: 100%;
		}

		:deep(.van-uploader__wrapper) {
			width: 100%;
			height: 100%;
			display: inline-block;
		}

		:deep(.van-uploader__input-wrapper) {
			height: 100%;
		}

		:deep(.van-uploader__upload) {
			width: 100%;
			height: 100%;
			border: 1px dashed #dcdfe6;
			border-radius: 8px;
			background: #fff;
			display: flex;
			align-items: center;
			justify-content: center;
		}

		:deep(.van-uploader__preview) {
			position: absolute;
			top: 0;
			width: 100%;
			height: 100%;
			border-radius: 8px;
			margin: 0;

			.van-image {
				width: 100%;
				height: 100%;
				overflow: hidden;
				border-radius: 8px;
			}

			img {
				width: 100%;
				height: 100%;
				object-fit: cover;
			}
		}

		:deep(.van-uploader__preview-delete) {
			top: 6px;
			right: 6px;
			width: 20px;
			height: 20px;
			background: rgba(0, 0, 0, 0.6);
			border-radius: 50%;
			z-index: 10;
			display: flex;
			align-items: center;
			justify-content: center;
		}

		:deep(.van-uploader__preview-delete-icon) {
			position: static;
			transform: none;
			font-size: 12px;
			line-height: 1;
		}

		:deep(.van-uploader__preview-cover) {
			z-index: 1;
		}
	}

	.upload-placeholder {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 4px;
		color: #ccc;
		font-size: 13px;

		.icon {
			font-size: 24px;
		}
	}

	/* ========== 基本信息表单 ========== */
	.form-group {
		margin-bottom: 12px;
	}

	.form-label {
		font-size: 13px;
		color: #666;
		margin-bottom: 6px;
		display: flex;
		align-items: center;
		gap: 4px;

		.req {
			color: #ff4d4f;
		}
	}

	.form-input {
		width: calc(100% - 28px);
		// box-sizing: border-box;
		padding: 10px 14px;
		border: 1px solid #eee;
		border-radius: 8px;
		font-size: 14px;
		outline: none;
		background: #fafafa;
		transition: border-color 0.3s;

		&:focus {
			border-color: #ff6b35;
			background: #fff;
		}
	}

	.form-textarea {
		width: 100%;
		box-sizing: border-box;
		padding: 10px 14px;
		border: 1px solid #eee;
		border-radius: 8px;
		font-size: 14px;
		outline: none;
		resize: none;
		min-height: 80px;
		background: #fafafa;
		transition: border-color 0.3s;
		line-height: 1.6;

		&:focus {
			border-color: #ff6b35;
			background: #fff;
		}
	}

	.form-select {
		width: 100%;
		box-sizing: border-box;
		padding: 10px 14px;
		border: 1px solid #eee;
		border-radius: 8px;
		font-size: 14px;
		outline: none;
		background: #fafafa;
		background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%23999' d='M6 8L1 3h10z'/%3E%3C/svg%3E");
		background-repeat: no-repeat;
		background-position: right 12px center;
		color: #333;
		line-height: normal;
		display: flex;
		align-items: center;
		transition: border-color 0.3s;

		&:focus {
			border-color: #ff6b35;
			background-color: #fff;
		}
	}

	.form-select--placeholder {
		color: #ccc;
	}

	.form-row {
		display: flex;
		gap: 10px;
		margin-bottom: 12px;

		.form-group {
			flex: 1;
			margin-bottom: 0;
		}
	}

	/* 食材 */
	.ingredient-list {
		display: flex;
		flex-direction: column;
		gap: 8px;
	}

	.ingredient-row {
		display: flex;
		gap: 8px;
		align-items: center;

		input {
			flex: 1;
			padding: 8px 12px;
			border: 1px solid #eee;
			border-radius: 8px;
			font-size: 13px;
			outline: none;
			background: #fafafa;
		}

		input:focus {
			border-color: #ff6b35;
		}
	}

	.remove-btn {
		width: 28px;
		height: 28px;
		border-radius: 50%;
		background: #fff1f0;
		color: #ff4d4f;
		border: none;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 14px;
		flex-shrink: 0;
	}

	.add-btn {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 4px;
		padding: 8px;
		border: 1px dashed #ddd;
		border-radius: 8px;
		color: #ff6b35;
		font-size: 13px;
		margin-top: 8px;
		background: none;
		width: 100%;
	}

	/* 步骤 */
	.step-list {
		display: flex;
		flex-direction: column;
		gap: 16px;
	}

	.step-card {
		border: 1px solid #f0f0f0;
		border-radius: 10px;
		padding: 14px;
		position: relative;
	}

	.step-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 10px;
	}

	.step-num {
		width: 24px;
		height: 24px;
		border-radius: 50%;
		background: linear-gradient(135deg, #ff6b35, #ff8f5e);
		color: #fff;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 12px;
		font-weight: 600;
	}

	.step-delete {
		font-size: 12px;
		color: #ff4d4f;
		background: none;
		border: none;
	}

	.step-card textarea {
		width: 100%;
		border: 1px solid #eee;
		border-radius: 8px;
		padding: 8px 12px;
		font-size: 13px;
		outline: none;
		resize: none;
		height: 52px;
		background: #fafafa;
		line-height: 1.5;
		box-sizing: border-box;

		&:focus {
			border-color: #ff6b35;
		}
	}

	.tips-input {
		width: 100%;
		padding: 10px 14px;
		border: 1px solid #eee;
		border-radius: 8px;
		font-size: 13px;
		outline: none;
		resize: none;
		min-height: 60px;
		background: #fafafa;
		line-height: 1.6;
		box-sizing: border-box;

		&:focus {
			border-color: #ff6b35;
			background: #fff;
		}

		&::placeholder {
			color: #ccc;
		}
	}

	/* 上传进度条 */
	.upload-progress-bar {
		position: fixed;
		bottom: 70px;
		left: 50%;
		transform: translateX(-50%);
		width: calc(100% - 32px);
		max-width: 500px;
		background: #fff;
		border-radius: 12px;
		padding: 12px 16px;
		box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
		z-index: 201;
	}

	.progress-track {
		width: 100%;
		height: 6px;
		background: #f0f0f0;
		border-radius: 3px;
		overflow: hidden;
		margin-bottom: 6px;
	}

	.progress-fill {
		height: 100%;
		background: linear-gradient(135deg, #ff6b35, #ff8f5e);
		border-radius: 3px;
		transition: width 0.3s ease;
	}

	.progress-label {
		font-size: 12px;
		color: #999;
		text-align: center;
	}

	/* 提交栏 */
	.submit-bar {
		position: fixed;
		bottom: 0;
		left: 50%;
		transform: translateX(-50%);
		width: 100%;
		background: #fff;
		border-top: 1px solid #f0f0f0;
		padding: 12px 16px;
		box-sizing: border-box;
		display: flex;
		gap: 12px;
		z-index: 200;
	}

	.draft-btn {
		padding: 10px 20px;
		border: 1px solid #ddd;
		border-radius: 22px;
		font-size: 14px;
		color: #666;
		background: #fff;
	}

	.submit-btn {
		flex: 1;
		padding: 10px 0;
		text-align: center;
		background: linear-gradient(135deg, #ff6b35, #ff8f5e);
		color: #fff;
		border-radius: 22px;
		font-size: 15px;
		font-weight: 600;
	}

	/* after-read 即时上传状态 */
	.upload-status {
		margin-top: 8px;
		padding: 6px 12px;
		background: #fff7e6;
		border-radius: 6px;
		font-size: 12px;
		color: #fa8c16;
		text-align: center;
	}

	.step-upload-status {
		margin-top: 0;
		margin-bottom: 8px;
	}
</style>