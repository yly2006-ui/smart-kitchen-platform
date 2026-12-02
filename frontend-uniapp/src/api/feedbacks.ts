import request from "@/utils/request";

// 我的反馈记录
export const feedbacks = (params?: any) => {
  return request({
    url: `/api/v1/feedbacks`,
    method: "GET",
    params,
	isToken:true
  });
};

//提交反馈
export const createFeedback = (data?: any) => {
  return request({
    url: `/api/v1/feedbacks`,
    method: "POST",
    data,
	isToken:true
  });
};

