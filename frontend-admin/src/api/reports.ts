import request from "@/utils/request";

// 举报列表
export const adminReports = (params?: any) => {
  return request({
    url: "/api/admin/v1/reports",
    method: "get",
    params,
  });
};

// 举报详情
export const adminReportDetail = (id: number) => {
  return request({
    url: `/api/admin/v1/reports/${id}`,
    method: "get",
  });
};

// 处理举报
export const handleReport = (id: number, data: any) => {
  return request({
    url: `/api/admin/v1/reports/${id}`,
    method: "put",
    data,
  });
};

// 删除评论（用户端，仅可删自己的）
export const deleteComment = (commentId: number) => {
  return request({
    url: `/api/v1/comments/${commentId}`,
    method: "delete",
  });
};

// 管理端删除评论（无归属人校验）
export const deleteCommentAdmin = (commentId: number) => {
  return request({
    url: `/api/v1/admin/comments/${commentId}`,
    method: "delete",
  });
};

// 屏蔽动态（举报处理）
export const blockPost = (id: number, reason: string) => {
  return request({
    url: `/api/admin/v1/posts/${id}/block`,
    method: "post",
    data: { reason },
  });
};
