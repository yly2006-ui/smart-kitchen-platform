import request from "@/utils/request";

//菜谱列表（分页）
interface RecipeListParams {
  pageNum: number;
  pageSize: number;
  keyword?: string;
  categoryCode?: string;
  difficulty?: string;
  publishStatus?: string;
}
export function getList(params: RecipeListParams) {
  return request({
    url: "/api/admin/v1/recipes",
    method: "get",
    params,
  });
}
//新增菜谱
interface CreateRecipeParams {
  title: string;
  categoryCode: string;
  difficulty: string; // easy, medium, hard
  cookTime: string;
  serving?: string;
  intro: string;
  coverMediaId?: number; // integer / int64
  ingredientsJson: string;
  stepsJson: string;
  tipsJson?: string;
  videoJson?: string;
  publishStatus?: string; // offline, online
}

export function createRecipe(data: CreateRecipeParams) {
  return request({
    url: '/api/admin/v1/recipes',
    method: 'post',
    data,
  });
}

// 编辑菜谱
interface UpdateRecipeParams {
  title: string;
  categoryCode: string;
  difficulty: string; // easy, medium, hard
  cookTime: string;
  serving?: string;
  intro: string;
  coverMediaId?: number; // integer / int64
  ingredientsJson: string;
  stepsJson: string;
  tipsJson?: string;
  videoJson?: string;
  publishStatus?: string; // offline, online
}

export function updateRecipe(id: string, data: UpdateRecipeParams) {
  return request({
    url: `/api/admin/v1/recipes/${id}`,
    method: 'put',
    data,
  });
}

// 删除菜谱（软删除）
export function deleteRecipe(id: string) {
  return request({
    url: `/api/admin/v1/recipes/${id}`,
    method: 'delete',
  });
}

// 获取菜谱详情
export function detailRecipe(id: string) {
  return request({
    url: `/api/admin/v1/recipes/${id}`,
    method: 'get',
  });
}



/**
 * 上传视频
 * @param file
 * @returns 
 */
export function uploadVideo(file: File) {
  return request({
    url: '/api/v1/uploads/videos',
    method: 'post',
    data: {
      file: file,
    },
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  });
}

/**
 * 取消视频分片上传会话
 * 取消当前用户尚未完成的 OSS 直传业务会话
 * @param sessionId 
 * @returns 
 */
export function cancelVideoUpload(sessionId: string) {
  return request({
    url: `/api/v1/uploads/videos/multipart/${sessionId}/cancel`,
    method: 'POST',
  });
}

/**
 * 初始化视频分片直传
 * 返回 OSS 临时凭证、对象 Key 和断点续传 checkpointKey
 * @param data 
 * @returns 
 */
export function initVideoUpload(data: any) {
  return request({
    url: '/api/v1/uploads/videos/multipart/init',
    method: 'POST',
    data
  });
}

/**
 * 完成视频分片直传
 * 前端完成 OSS multipartUpload 后调用，后端校验对象并创建资源记录
 * @param data 
 * @returns 
 */
export function completeVideoUpload(data: any) {
  return request({
    url: '/api/v1/uploads/videos/multipart/complete',
    method: 'POST',
    data
  });
}
/**
 * 查询视频分片上传会话
 * 用于断点续传和上传状态恢复
 * @param sessionId 
 * @returns 
 */
export function queryVideoUpload(sessionId: string) {
  return request({
    url: `/api/v1/uploads/videos/multipart/${sessionId}`,
    method: 'GET',
  });
}

//上传资源信息
export function uploadMediaInfo( mediaId: any) {
  return request({
    url: `/api/v1/uploads/${mediaId}`,
    method: 'GET',
  });
}