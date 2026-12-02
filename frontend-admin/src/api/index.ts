import request from "@/utils/request";

// 顶部统计指标列表
export const dashboardSummary = () => {
  return request({
    url: "/api/admin/v1/dashboard/summary",
    method: "get",
  });
};

//近 7 天用户增长
export const dashboardUserGrowth = () => {
  return request({
    url: "/api/admin/v1/dashboard/user-growth",
    method: "get",
  });
}

// 菜谱分类占比
export const dashboardRecipeCategory = () => {
  return request({
    url: "/api/admin/v1/dashboard/recipe-category-ratio",
    method: "get",
  });
}

// 最近操作
export const dashboardRecentOperations = () => {
  return request({
    url: "/api/admin/v1/operation-logs/recent",
    method: "get",
  });
}
