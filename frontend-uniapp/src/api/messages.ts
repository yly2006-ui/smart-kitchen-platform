import request from "@/utils/request";

//消息未读汇总
export const unRead = () => {
  return request({
    url: "/api/v1/messages/unread-summary",
    method: "GET",
    isToken: true,
  });
};

//消息中心统一搜索
export const search = (params?: any) => {
  return request({
    url: "/api/v1/messages/search",
    method: "GET",
    params,
    isToken: true,
  });
};

//消息中心-私信列表
export const privateList = (params?: any) => {
  return request({
    url: "/api/v1/messages/private",
    method: "GET",
    params,
    isToken: true,
  });
};
//消息中心-通知列表
export const notifications = (params?: any) => {
  return request({
    url: "/api/v1/messages/notices",
    method: "GET",
    params,
    isToken: true,
  });
};

//消息中心-群聊列表
export const groups = (params?: any) => {
  return request({
    url: "/api/v1/messages/groups",
    method: "GET",
    params,
    isToken: true,
  });
};

//群聊详情（群信息 + 消息列表）
export const groupDetail = (groupId: string, params?: any) => {
  return request({
    url: `/api/v1/messages/groups/${groupId}/messages`,
    method: "GET",
    isToken: true,
    params,
  });
};
//私信消息详情
export const privateDetail = (conversationId: string, params?: any) => {
  return request({
    url: `/api/v1/messages/conversations/${conversationId}/messages`,
    method: "GET",
    isToken: true,
    params,
  });
};

//创建或获取单聊会话
export const createConversation = (targetUserId: number) => {
  return request({
    url: "/api/v1/messages/conversations/single",
    method: "POST",
    data: { targetUserId },
    isToken: true,
  });
};

//创建群组
export const createGroup = (data: { name: string; icon?: string; color?: string }) => {
  return request({
    url: "/api/v1/groups",
    method: "POST",
    data,
    isToken: true,
  });
};

//群组详情
export const groupInfo = (groupId: string) => {
  return request({
    url: `/api/v1/groups/${groupId}`,
    method: "GET",
    isToken: true,
  });
};

//邀请群成员
export const groupInvite = (groupId: string, data: { memberUserIds: number[] }) => {
  return request({
    url: `/api/v1/groups/${groupId}/invite`,
    method: "POST",
    data,
    isToken: true,
  });
};

//设置群管理员（仅群主）
export const setGroupAdmin = (groupId: string, userId: number) => {
  return request({
    url: `/api/v1/messages/groups/${groupId}/admins/${userId}`,
    method: "POST",
    isToken: true,
  });
};

//群公告列表
export const getGroupNotices = (groupId: number | string, params?: { page?: number; pageSize?: number }) => {
  return request({
    url: `/api/v1/groups/${groupId}/notices`,
    method: 'GET',
    params,
    isToken: true,
  })
}

//发布群公告
export const createGroupNotice = (groupId: number | string, data: { title: string; content?: string }) => {
  return request({
    url: `/api/v1/groups/${groupId}/notices`,
    method: 'POST',
    data,
    isToken: true,
  })
}

//删除群公告
export const deleteGroupNotice = (groupId: number | string, noticeId: number | string) => {
  return request({
    url: `/api/v1/groups/${groupId}/notices/${noticeId}`,
    method: 'DELETE',
    isToken: true,
  })
}

//退出群聊（群主调用则解散）
export const leaveGroup = (groupId: number | string) => {
  return request({
    url: `/api/v1/groups/${groupId}/members/me`,
    method: 'DELETE',
    isToken: true,
  })
}
