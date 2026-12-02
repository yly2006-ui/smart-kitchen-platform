import request from "@/utils/request";

//菜谱评论列表
export const recipeComments = (recipeId?: any, params?: any) => {
  return request({
    url: `/api/v1/recipes/${recipeId}/comments`,
    method: "GET",
    params,
	isToken:true
  });
};

//发表菜谱评论 / 回复评论
export const createRecipeComment = (recipeId?: any, data?: any) => {
  return request({
    url: `/api/v1/recipes/${recipeId}/comments`,
    method: "POST",
    data,
	isToken:true
  });
};

//动态评论列表（时间倒序，回复嵌套）
export const dynamicComments = (postId?: any, params?: any) => {
  return request({
    url: `/api/v1/posts/${postId}/comments`,
    method: "GET",
    params,
	isToken:true
  });
};

//发表动态评论 / 回复评论
export const createDynamicComment = (postId?: any, data?: any) => {
  return request({
    url: `/api/v1/posts/${postId}/comments`,
    method: "POST",
    data,
	isToken:true
  });
};

//点赞评论
export const likeComment = (commentId?: any) => {
  return request({
    url: `/api/v1/comments/${commentId}/like`,
    method: "POST",
	isToken:true
  });
};

//取消点赞评论
export const cancelLikeComment = (commentId?: any) => {
  return request({
    url: `/api/v1/comments/${commentId}/like`,
    method: "DELETE",
	isToken:true
  });
};

//删除评论
export const deleteComment = (commentId?: any) => {
  return request({
    url: `/api/v1/comments/${commentId}`,
    method: "DELETE",
	isToken:true
  });
};

//举报评论
export const reportComment = (data?: any) => {
  return request({
    url: `/api/v1/reports`,
    method: "POST",
    data,
	isToken:true
  });
};