import request from "@/utils/request";

/**
 * 获取 AI 模型列表（分页查询）
 * 支持按模型类型、状态和关键词筛选
 * @param params 查询参数：modelType, status, keyword, page, pageSize
 */
export const getModels = (params?: any) => {
  return request({
    url: "/api/admin/v1/ai/models",
    method: "get",
    params,
  });
};

// 启用模型
export const enableModel = (id: string) => {
  return request({
    url: `/api/admin/v1/ai/models/${id}/enable`,
    method: "post",
  });
};

//查询AI模型配置详情
export const modelDetailById = (id: string) => {
  return request({
    url: `/api/admin/v1/ai/models/${id}/config`,
    method: "get",
  });
};

//查询AI模型参数配置
export const modelParamsById = (id: string) => {
  return request({
    url: `/api/admin/v1/ai/models/${id}/params`,
    method: "get",
  });
};

//编辑AI模型配置
export const editModel = (id: string, data: any) => {
  return request({
    url: `/api/admin/v1/ai/models/${id}/config`,
    method: "put",
    data,
  });
};

//编辑AI模型参数配置
export const editModelParams = (id: string, data: any) => {
  return request({
    url: `/api/admin/v1/ai/models/${id}/params`,
    method: "put",
    data,
  });
};

//添加AI模型
export const addModel = (data: any) => {
  return request({
    url: `/api/admin/v1/ai/models`,
    method: "post",
    data,
  });
};

//模型连通测试
export const testModel = (id: string) => {
  return request({
    url: `/api/admin/v1/ai/models/${id}/test`,
    method: "post",
  });
};

//查询Prompt配置详情
export const promptDetail = (id: string) => {
  return request({
    url: `/api/admin/v1/ai/models/${id}/prompt`,
    method: "get",
  });
};

//更新Prompt配置
export const updatePrompt = (id: string, data: any) => {
  return request({
    url: `/api/admin/v1/ai/models/${id}/prompt`,
    method: "put",
    data,
  });
};
