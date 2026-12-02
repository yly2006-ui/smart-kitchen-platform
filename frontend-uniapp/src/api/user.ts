import request from "@/utils/request";

//获取当前用户信息
export function userInfo() {
  return request({
    url: "/api/v1/users/me",
    method: "GET",
    isToken: true
  });
}

//更新用户资料  
export function updateUserUserInfo(data?: any) {
  return request({
    url: "/api/v1/users/me",
    method: "PUT",
    data,
    isToken: true
  });
}

//更新兴趣标签
export function updateUserInterestTags(data?: any) {
  return request({
    url: "/api/v1/users/me/interests",
    method: "PUT",
    data,
    isToken: true
  });
}

//关注用户
export function followUser(targetUserId?: any) {
  return request({
    url: `/api/v1/follow/${targetUserId}`,
    method: "POST",
    isToken: true
  });
}

// 取消关注用户
export function unfollowUser(targetUserId?: any) {
  return request({
    url: `/api/v1/follow/${targetUserId}`,
    method: "DELETE",
    isToken: true
  });
}

//获取用户公开资料（用户信息接口）
export function userPublicInfo(id?: any) {
  return request({
    url: `/api/v1/auth/user-info?userId=${id}`,
    method: "GET",
  });
}

// 获取用户公开主页（Profile 接口，含兴趣标签、关注列表等）
export function userProfile(id?: any) {
  return request({
    url: `/api/v1/users/${id}/profile`,
    method: "GET",
    isToken: true,
  });
}

// 检查是否已关注目标用户
export function checkFollowStatus(targetUserId?: any) {
  return request({
    url: `/api/v1/follow/${targetUserId}/check`,
    method: "GET",
    isToken: true,
  });
}


//获取推荐用户
export function getRecommendedUsers() {
  return request({
    url: "/api/v1/users/recommended",
    method: "GET",
    // isToken: true
  });
}

//获取好友列表（互相关注）
export function friendList() {
  return request({
    url: "/api/v1/follow/mutual",
    method: "GET",
    isToken: true
  });
}
