import request from '@/utils/request'
//AI识图日志列表
export const getRecognitions = (params?: any) => {
  return request({
    url: "/api/admin/v1/ai/recognition-logs",
    method: "get",
    params,
  });
};

//AI识图日志顶部统计
export const recognitionStatistics = () => {
  return request({
    url: "/api/admin/v1/ai/recognition-logs/stats",
    method: "get",
  });
};

//删除AI识图日志
export const deleteRecognition = (id: number) => {
  return request({
    url: `/api/admin/v1/ai/recognition-logs/${id}`,
    method: "delete",
  });
};

//AI识图日志详情
export const detailRecognition = (id: string) => {
  return request({
    url: `/api/admin/v1/ai/recognition-logs/${id}`,
    method: "get",
  });
};

// 根据 mediaId 获取上传资源信息
export const getUploadResource = (mediaId: number) => {
  return request({
    url: `/api/v1/uploads/${mediaId}`,
    method: "get",
  });
};

// 根据资源路径获取图片 blob
export const getUploadBlob = (url: string) => {
  return request({
    url,
    method: "get",
    responseType: "blob",
  });
};