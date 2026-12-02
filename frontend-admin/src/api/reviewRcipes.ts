import request from "@/utils/request";

//审核统计数据（待审核/已通过/已驳回/通过率）
export const reviewStatistics = () => {
  return request({
    url: "/api/admin/v1/recipes/review/stats",
    method: "get",
  });
};

//菜谱审核列表（分页）
export const reviewList = (params: any) => {
  return request({
    url: "/api/admin/v1/recipes/review",
    method: "get",
    params,
  });
};

//通过审核
export const passReview = (id: string) => {
  return request({
    url: `/api/admin/v1/recipes/${id}/review/approve`,
    method: "put",
  });
};

//驳回菜谱（审核流程）
export function rejectRecipe(id: string, data: any) {
  return request({
    url: `/api/admin/v1/recipes/${id}/review/reject`,
    method: "put",
    data,
  });
}

// 下架菜谱（举报处理）
export function blockRecipe(id: string, reason: string) {
  return request({
    url: `/api/admin/v1/recipes/${id}/block`,
    method: "post",
    data: { reason },
  });
}
