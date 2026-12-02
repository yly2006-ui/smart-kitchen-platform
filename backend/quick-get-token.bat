@echo off
title 快速获取Token

echo.
echo ╔══════════════════════════════════════╗
echo ║         快速获取认证Token              ║
echo ╠══════════════════════════════════════╣
echo ═══════════════════════════════════════╝
echo.

REM 设置认证中心地址
set AUTH_URL=http://127.0.0.1:9200
set USERNAME=admin
set PASSWORD=admin123

echo 正在获取认证Token...
echo.

REM 使用curl获取token
curl -X POST "%AUTH_URL%/login" -H "Content-Type: application/json" -d "{\"username\": \"%USERNAME%\", \"password\": \"%PASSWORD%\"}" -s | powershell -Command "& { ConvertFrom-Json | Select-Object -ExpandProperty data | Format-List token_type, access_token, expires_in }"

echo.
echo ======================================
echo 如果上面的显示中 access_token 为空，请检查：
echo 1. 认证中心是否已启动 (端口 9200)
echo 2. 用户名密码是否正确
echo ======================================
echo.

echo 自动获取的Token：
curl -X POST "%AUTH_URL%/login" -H "Content-Type: application/json" -d "{\"username\": \"%USERNAME%\", \"password\": \"%PASSWORD%\"}" -s | powershell -Command "& { ConvertFrom-Json | Select-Object -ExpandProperty data | Select-Object -ExpandProperty access_token }"

echo.
pause