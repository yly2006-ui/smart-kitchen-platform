import request from "@/utils/request";

//动态列表
export const dynamics = (data : { type ?: string; pageNum : number; pageSize : number },isToken?:boolean) => {
	return request({
		url: '/api/v1/posts',
		method: 'GET',
		params: {
			type: data.type,
			pageNum: data.pageNum,
			pageSize: data.pageSize
		},
		isToken:true
	});
};

//点赞帖子
export const likePost = (id : any) => {
	return request({
		url: `/api/v1/posts/${id}/like`,
		method: "POST",
		isToken:true
	});
};

//取消点赞帖子
export const unlikePost = (id : any) => {
	return request({
		url: `/api/v1/posts/${id}/like`,
		method: "DELETE",
		isToken:true
	});
};

//收藏帖子
export const collectPost = (id : any) => {
	return request({
		url: `/api/v1/posts/${id}/favorite`,
		method: "POST",
		isToken:true
	});
};

//取消收藏帖子
export const uncollectPost = (id : any) => {
	return request({
		url: `/api/v1/posts/${id}/favorite`,
		method: "DELETE",
		isToken:true
	});
};
//热门话题 TOP 5
export const hotTopics = () => {
	return request({
		url: "/api/v1/posts/hot-topics",
		method: "GET"
	});
};

// 动态详情
export const dynamicsDetail = (id:any) => {
	return request({
		url: `/api/v1/posts/${id}`,
		method: "GET",
		isToken:true
	});
};

// 删除动态
export const deletePost = (id: number) => {
	return request({
		url: `/api/v1/posts/${id}`,
		method: "DELETE",
		isToken: true,
	});
};

// 撤回动态（审核中的动态撤回）
export const withdrawPost = (id: number) => {
	return request({
		url: `/api/v1/posts/${id}/withdraw`,
		method: "PUT",
		isToken: true,
	});
};

// 修改重发动态（修改已驳回的动态并重新提交审核）
export const resubmitPost = (id: number, data: {
  content?: string;
  mediaIds?: number[];
  relatedRecipeId?: number;
  topics?: string[];
  location?: string;
  visibility?: string;
}) => {
  return request({
    url: `/api/v1/posts/${id}/resubmit`,
    method: 'PUT',
    data,
    isToken: true,
  });
};

/**
 * 分享动态
 * @param id 动态ID
 * @param targetType 目标类型 user|group
 * @param targetId 目标ID
 * @param text 附言（可选）
 */
export const sharePost = (
  id: number,
  targetType: "user" | "group",
  targetId: number,
  text?: string
) => {
  return request({
    url: `/api/v1/posts/${id}/share`,
    method: "POST",
    data: { targetType, targetId, text },
    isToken: true,
  });
};