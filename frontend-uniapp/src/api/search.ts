// src/api/search.ts
import request from "@/utils/request";

/**
 * 全局搜索（菜谱 + 用户）
 * @param params { keyword: string; pageNum: number; pageSize: number }
 */
export const globalSearch = (data : any, isToken=false) => {
	return request({
		url: "/api/v1/search",
		method: "GET",
		data,
		isToken: isToken
	});
};

/**
 * 获取热门搜索列表
 */
export const hotSearches = (isToken=false) => {
	return request({
		url: "/api/v1/search/hot",
		method: "GET",
		isToken: isToken
	});
};

/**
 * 获取搜索历史
 */
export const searchHistory = (isToken=false) => {
	return request({
		url: "/api/v1/search/history",
		method: "GET",
		isToken: isToken
	});
};

/**
 * 清空搜索历史
 */
export const clearSearchHistory = () => {
	return request({
		url: "/api/v1/search/history",
		method: "DELETE",
		isToken: true,
	});
};