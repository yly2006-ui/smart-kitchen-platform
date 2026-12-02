import request from '@/utils/request'
//AI对话日志列表
export const getConversations = (params?: any) => {
  return request({
    url: "/api/admin/v1/ai/conversation-logs",
    method: "get",
    params,
  });
};

//AI对话日志顶部统计
export const conversationStatistics = () => {
  return request({
    url: "/api/admin/v1/ai/conversation-logs/stats",
    method: "get"
  });
};

//AI对话日志详情
export const detailConversation = (id: string) => {
  return request({
    url: `/api/admin/v1/ai/conversation-logs/${id}`,
    method: "get",
  });
};


//标记AI对话
export const markConversation = (id: string,data: any) => {
  return request({
    url: `/api/admin/v1/ai/conversation-logs/${id}/mark`,
    method: "post",
    data,
  });
};