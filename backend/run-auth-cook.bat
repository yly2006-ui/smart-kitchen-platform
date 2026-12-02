@echo off
echo ======================================
echo 启动认证中心和码上智厨业务模块
echo ======================================

REM 设置项目根目录
set ROOT_DIR=D:\ms_stu_pro371_server_cloud
cd /d %ROOT_DIR%

REM 检查端口
echo 检查端口占用...
netstat -ano | findstr ":9200" > nul
if %errorlevel% equ 0 (
    echo 端口 9200 已被占用，请先关闭占用该端口的应用程序。
    pause
    exit /b 1
)

netstat -ano | findstr ":9204" > nul
if %errorlevel% equ 0 (
    echo 端口 9204 已被占用，请先关闭占用该端口的应用程序。
    pause
    exit /b 1
)

REM 启动认证中心
echo 正在启动认证中心...
start "认证中心" cmd /c "call bin\run-auth.bat"

echo 等待认证中心启动...
timeout /t 10

REM 启动cook模块
echo 正在启动码上智厨业务模块...
start "码上智厨业务模块" cmd /c "call run-cook.bat"

echo.
echo ======================================
echo 启动成功！
echo ======================================
echo.
echo 服务地址：
echo - 认证中心: http://localhost:9200
echo - 码上智厨: http://localhost:9204
echo - 接口文档: http://localhost:9204/doc.html
echo.
echo 启动后可能需要等待1-2分钟才能访问
echo ======================================
echo.

echo 请检查各个服务的启动状态：
echo 1. 认证中心启动成功后，查看 auth.log 文件
echo 2. Cook模块启动成功后，查看 cook_start.log 文件
echo 3. 或访问 http://localhost:9204/doc.html 查看接口文档
echo.
pause