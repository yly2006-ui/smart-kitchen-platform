import request from "@/utils/request";

/**
 * 新增菜谱（草稿 / 提交审核）
 * @param data  菜谱数据
 * @param action  draft=保存草稿  submit=提交审核
 */
export const createRecipe = (
  data: any,
  action: "draft" | "submit" = "submit"
) => {
  return request({
    url: `/api/v1/recipes?action=${action}`,
    method: "POST",
    data,
    isToken: true,
  });
};

/**
 * 获取菜谱详情
 * @param id 菜谱 ID
 */
export const getRecipeDetail = (id: number) => {
  return request({
    url: `/api/v1/recipes/${id}`,
    method: "GET",
    isToken: true,
  });
};

//点赞菜谱
export const likeRecipe = (id: number) => {
  return request({
    url: `/api/v1/recipes/${id}/like`,
    method: "POST",
    isToken: true,
  });
};

//取消点赞菜谱
export const unlikeRecipe = (id: number) => {
  return request({
    url: `/api/v1/recipes/${id}/like`,
    method: "DELETE",
    isToken: true,
  });
};


//发表菜谱评论 / 回复评论
export const createRecipeComment = (recipeId: number, data: any) => {
  return request({
    url: `/api/v1/recipes/${recipeId}/comments`,
    method: "POST",
    data,
    isToken: true,
  });
};

//收藏菜谱
export const collectRecipe = (id: number) => {
  return request({
    url: `/api/v1/recipes/${id}/favorite`,
    method: "POST",
    isToken: true,
  });
};

//取消收藏菜谱
export const uncollectRecipe = (id: number) => {
  return request({
    url: `/api/v1/recipes/${id}/favorite`,
    method: "DELETE",
    isToken: true,
  });
};

// 我的菜谱列表
// reviewStatus: 不传=全部, pending=审核中, published=已通过, rejected=已驳回
export const myMenus = (params?: any) => {
  return request({
    url: '/api/v1/recipes',
    method: 'GET',
    params,
    isToken: true,
  });
};

/**
 * 更新菜谱（草稿 / 提交审核）
 * @param id     菜谱 ID
 * @param data   菜谱数据
 * @param action draft=保存草稿  submit=提交审核
 */
export const updateRecipe = (
  id: number,
  data: any,
  action: "draft" | "submit" = "submit"
) => {
  return request({
    url: `/api/v1/recipes/${id}?action=${action}`,
    method: "PUT",
    data,
    isToken: true,
  });
};

/**
 * 撤回菜谱提交 —— 审核中 → 草稿
 * @param id 菜谱 ID
 */
export const withdrawRecipe = (id: number) => {
  return request({
    url: `/api/v1/recipes/${id}/withdraw`,
    method: "PUT",
    isToken: true,
  });
};

/**
 * 分享菜谱给互关用户或群聊
 * @param id 菜谱 ID
 * @param targetType 目标类型 user / group
 * @param targetId 目标用户 ID 或群组 ID
 * @param text 附言（可选）
 */
export const shareRecipe = (
  id: number,
  targetType: "user" | "group",
  targetId: number,
  text?: string
) => {
  return request({
    url: `/api/v1/recipes/${id}/share`,
    method: "POST",
    data: { targetType, targetId, text },
    isToken: true,
  });
};

/**
 * 删除菜谱（软删除）
 * @param id 菜谱 ID
 */
export const deleteRecipe = (id: number) => {
  return request({
    url: `/api/v1/recipes/${id}`,
    method: "DELETE",
    isToken: true,
  });
};


