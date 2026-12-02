import request from "@/utils/request";

// 新增分类
export const createCategory = (data: any) => {
  return request({
    url: "/api/admin/v1/categories",
    method: "post",
    data,
  });
};

// 分类列表
export const getCategories = () => {
  return request({
    url: "/api/admin/v1/categories",
    method: "get",
  });
};

// 分类详情
export const getCategory = (id: string) => {
  return request({
    url: `/api/admin/v1/categories/${id}`,
    method: "get",
  });
};

// 编辑分类
export const updateCategory = (id: string, data: any) => {
  return request({
    url: `/api/admin/v1/categories/${id}`,
    method: "put",
    data,
  });
};

// 删除分类
export const deleteCategory = (id: string) => {
  return request({
    url: `/api/admin/v1/categories/${id}`,
    method: "delete",
  });
};