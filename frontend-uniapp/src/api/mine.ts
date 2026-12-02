import  request  from "@/utils/request";

//我的点赞
// type=recipe 查点赞菜谱，type=post 查点赞动态
export const myLikes = (params?: any) => {
  return request({
    url: `/api/v1/mine/likes`,
    method: "GET",
    params,
	isToken:true
  });
};

//我的收藏列表
//type=recipe 查收藏菜谱，type=post 查收藏动态
export const myCollects = (params?: any) => {
  return request({
    url: `/api/v1/mine/favorites`,
    method: "GET",
    params,
	isToken:true
  });
};

//我的动态列表
// reviewStatus: 不传=全部, pending=审核中, published=已通过, rejected=已驳回
export const myFeeds = (params?: {
  reviewStatus?: string;
  pageNum?: number;
  pageSize?: number;
}) => {
  return request({
    url: `/api/v1/posts/my`,
    method: "GET",
    params,
    isToken: true,
  });
};