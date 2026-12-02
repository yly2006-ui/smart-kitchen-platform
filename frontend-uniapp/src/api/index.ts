import request from "@/utils/request";

// 用户端轮播图列表
export const banners = () => {
	return request({
		url: "/api/v1/banners",
		method: "GET"
	});
};

// 轮播图曝光上报（展示次数 +1）
export const bannerExposure = (id: number) => {
	return request({
		url: `/api/v1/banners/${id}/exposure`,
		method: "POST",
		isToken: true
	});
};

// 轮播图点击上报（点击次数 +1）
export const bannerClick = (id: number) => {
	return request({
		url: `/api/v1/banners/${id}/click`,
		method: "POST"
	});
};

//首页分类列表
export const categories = () => {
	return request({
		url: "/api/v1/categories",
		method: "GET"
	});
};
//全部分类列表
export const allCategories = () => {
	return request({
		url: "/api/v1/categories/groups",
		method: "GET",
		isToken: true
	});
};

// 推荐菜谱
export const recommendMenus = (data : any) => {
	let url = `/api/v1/recipes/recommended?pageNum=${data.pageNum}&pageSize=${data.pageSize}`;
	if (data.excludeIds) {
		url += `&excludeIds=${data.excludeIds}`;
	}
	return request({
		url,
		method: "GET",
		isToken: true
	});
};

//我的菜谱列表
export const myMenus = (data : any) => {
	return request({
		url: `/api/v1/recipes`,
		method: "GET",
		isToken: true,
		params: data
	});
};

