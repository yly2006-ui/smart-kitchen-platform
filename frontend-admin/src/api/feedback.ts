import request from "@/utils/request";

//反馈列表
export const feedbacks = (params?: any) => {
  return request({
    url: "/api/admin/v1/feedbacks",
    method: "get",
    params,
  });
};

//处理反馈
export const handleFeedback = (id: number, data: any) => {
  return request({
    url: `/api/admin/v1/feedbacks/${id}`,
    method: "put",
    data,
  });
};

//反馈详情
export const feedbackDetail = (id: number) => {
  return request({
    url: `/api/admin/v1/feedbacks/${id}`,
    method: "get",
  });
};  
