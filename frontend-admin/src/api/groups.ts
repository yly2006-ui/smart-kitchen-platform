// src/api/groups.ts

import request from "@/utils/request";

/**
 * 获取群组列表（分页查询）
 * @param params 查询参数：status, keyword, page, pageSize
 */
export const getGroups = (params?: {
  status?: string;
  keyword?: string;
  page?: string;
  pageSize?: string;
}) => {
  return request({
    url: "/api/admin/v1/groups",
    method: "get",
    params,
  });
};


//解散群组
export const deleteGroup = (id: number) => {
  return request({
    url: `/api/admin/v1/groups/${id}/dissolve`,
    method: "post",
  });
};

//群组详情
export const groupDetail = (id: number) => {
  return request({
    url: `/api/admin/v1/groups/${id}`,
    method: "get",
  });
};
