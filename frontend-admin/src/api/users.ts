// src/api/users.ts

import request from "@/utils/request";

/**
 * 获取用户列表（分页查询）
 * @param params 查询参数：status, keyword, page, pageSize
 */
export const getUsers = (params?: {
  status?: string;
  keyword?: string;
  page?: string;
  pageSize?: string;
}) => {
  return request({
    url: "/api/admin/v1/users",
    method: "get",
    params,
  });
};

/**
 * 获取用户详情
 * @param id 用户ID
 */
export const userDetail = (id: number) => {
  return request({
    url: `/api/admin/v1/users/${id}`,
    method: "get",
  });
};

//解除处罚
export const removePunishment = (id: string) => {
  return request({
    url: `/api/admin/v1/users/${id}/unblock`,
    method: "post",
  });
};

//禁言用户
export const blockUser = (id: string, data: any) => {
  return request({
    url: `/api/admin/v1/users/${id}/mute`,
    method: "post",
    data,
  });
};

// 封禁用户
export const banUser = (id: string, data: any) => {
  return request({
    url: `/api/admin/v1/users/${id}/ban`,
    method: "post",
    data,
  });
};