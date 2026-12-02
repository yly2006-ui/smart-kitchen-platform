@echo off
color 0A
title 码上智厨快速启动

echo.
echo ╔══════════════════════════════════════╗
echo ║           码上智厨服务启动              ║
echo ╠══════════════════════════════════════╣
echo ║  MS Stud Pro 371 Server Cloud Cook    ║
echo ╚══════════════════════════════════════╝
echo.

REM 设置项目根目录
set PROJECT_ROOT=D:\ms_stu_pro371_server_cloud
cd /d %PROJECT_ROOT%

REM 检查依赖服务
echo [1/4] 检查环境...

REM 检查Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到Java，请确保Java 17+已安装
    pause
    exit /b 1
)

REM 检查Maven
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到Maven，请确保Maven已安装
    pause
    exit /b 1
)

REM 检查端口占用
netstat -ano | findstr ":9204" >nul
if %errorlevel% equ 0 (
    echo [警告] 端口9204已被占用
    echo 正在尝试释放端口...
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":9204" ^| findstr "LISTENING"') do (
        taskkill /f /pid %%a >nul 2>&1
    )
    timeout /t 2
)

REM 进入cook模块目录
cd %PROJECT_ROOT%\ruoyi-modules\ruoyi-cook

REM 检查是否已编译
if not exist "target\ruoyi-cook.jar" (
    echo.
    echo [2/4] 正在编译项目...
    call mvn clean package -DskipTests
    if %errorlevel% neq 0 (
        echo [错误] 编译失败
        pause
        exit /b 1
    )
)

echo.
echo [3/4] 启动Cook服务...
echo 启动命令: java -jar target/ruoyi-cook.jar --spring.profiles.active=dev
echo 日志位置: %PROJECT_ROOT%\cook_start.log
echo OSS配置: %PROJECT_ROOT%\config\cook-oss.yml
echo.

REM 启动服务
start "Cook Service - Port 9204" cmd /c "java -jar target/ruoyi-cook.jar --spring.profiles.active=dev > %PROJECT_ROOT%\cook_start.log 2>&1"

echo.
echo [4/4] 服务启动完成！
echo.
echo ===================================================
echo 服务信息：
echo - 服务地址: http://localhost:9204
echo - 接口文档: http://localhost:9204/doc.html
echo - 认证地址: http://localhost:9200
echo - 网关地址: http://localhost:8080
echo ===================================================
echo.
echo 提示：
echo 1. 服务启动可能需要1-2分钟
echo 2. 可以查看 cook_start.log 查看启动日志
echo 3. 如果需要停止，请在任务管理器中结束java进程
echo.

echo 正在等待服务启动...
timeout /t 5

echo 如果服务未启动，可以手动执行：
echo java -jar target/ruoyi-cook.jar --spring.profiles.active=dev

pause
