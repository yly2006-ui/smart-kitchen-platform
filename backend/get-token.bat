@echo off
echo ======================================
echo 获取认证Token
echo ======================================

set AUTH_URL=http://127.0.0.1:9200
set USERNAME=admin
set PASSWORD=admin123

echo 正在连接认证中心: %AUTH_URL%
echo.
echo 用户名: %USERNAME%
echo.

REM 发送登录请求获取token
curl -X POST "%AUTH_URL%/login" ^
     -H "Content-Type: application/json" ^
     -d "{\"username\": \"%USERNAME%\", \"password\": \"%PASSWORD%\"}" ^
     -s

echo.
echo ======================================
echo 如果上面的响应中包含 token，请复制 "access_token" 字段的值
echo ======================================
echo.
echo 使用方法：
echo 1. 确保认证中心已启动 (端口 9200)
echo 2. 运行此脚本获取token
echo 3. 复制返回的 access_token 值
echo 4. 在请求头中使用: Authorization: Bearer {access_token}
echo.
pause