import request from "@/utils/request";

// 动态审核列表
export const postAudits = (params?: any) => {
  return request({
    url: "/api/admin/v1/post-audits",
    method: "get",
    params,
  });
};

// 动态审核详情
export const postAuditDetail = (id: number) => {
  return request({
    url: `/api/admin/v1/post-audits/${id}`,
    method: "get",
  });
};

// 审核通过
export const approvePostAudit = (id: number) => {
  return request({
    url: `/api/admin/v1/post-audits/${id}/approve`,
    method: "post",
  });
};

// 屏蔽动态
export const blockPostAudit = (id: number, data?: any) => {
  return request({
    url: `/api/admin/v1/post-audits/${id}/block`,
    method: "post",
    data,
  });
};

// 恢复动态
export const restorePostAudit = (id: number) => {
  return request({
    url: `/api/admin/v1/post-audits/${id}/restore`,
    method: "post",
  });
};