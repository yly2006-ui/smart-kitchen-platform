import request from "@/utils/request";

//用户注册
export function register(data?: any) {
  return request({
    url: '/api/v1/auth/register',
    method: 'POST',
    data
  })
}

//重置密码
export function resetPassword(data?: any) {
  return request({
    url: '/api/v1/auth/password/reset',
    method: 'POST',
    data
  })
}


//用户登录
export function login(data?: any) {
  return request({
    url: '/api/v1/auth/login',
    method: 'POST',
    data
  })
}

//发送验证码
export function sendVerifyCode(data?: any) {
  return request({
    url: '/api/v1/auth/codes',
    method: 'POST',
    data
  })
}