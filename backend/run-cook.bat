@echo off
echo ======================================
echo 启动码上智厨业务模块 (RuoYi-Cook)
echo ======================================

REM 设置项目根目录
set ROOT_DIR=D:\ms_stu_pro371_server_cloud
cd /d %ROOT_DIR%

REM 检查端口是否被占用
netstat -ano | findstr ":9204" > nul
if %errorlevel% equ 0 (
    echo 错误：端口 9204 已被占用！
    echo 请先关闭占用该端口的应用程序。
    pause
    exit /b 1
)

REM 检查Java是否可用
java -version > nul 2>&1
if %errorlevel% neq 0 (
    echo 错误：未找到 Java，请确保 Java 17+ 已安装并配置环境变量。
    pause
    exit /b 1
)

REM 检查Maven是否可用
mvn -version > nul 2>&1
if %errorlevel% neq 0 (
    echo 错误：未找到 Maven，请确保 Maven 已安装并配置环境变量。
    pause
    exit /b 1
)

REM 检查项目是否已编译
if not exist "%ROOT_DIR%\ruoyi-modules\ruoyi-cook\target\ruoyi-cook.jar" (
    echo 正在编译项目...
    cd %ROOT_DIR%\ruoyi-modules\ruoyi-cook
    call mvn clean package -DskipTests
    if %errorlevel% neq 0 (
        echo 编译失败！
        pause
        exit /b 1
    )
)

REM 启动cook模块
echo 正在启动码上智厨业务模块...
echo 启动时间: %date% %time%
echo 日志文件: cook_start.log
echo OSS配置: %ROOT_DIR%\config\cook-oss.yml

cd %ROOT_DIR%\ruoyi-modules\ruoyi-cook

start "码上智厨业务模块" cmd /c "java -jar target/ruoyi-cook.jar --spring.profiles.active=dev > ..\cook_start.log 2>&1"

echo.
echo ======================================
echo 启动成功！
echo ======================================
echo.
echo 访问地址：
echo - 接口文档: http://localhost:9204/doc.html
echo - 服务监控: http://localhost:9200/monitor (认证中心)
echo.
echo 启动后可能需要等待1-2分钟才能访问
echo 按 Ctrl+C 退出此窗口
echo ======================================
echo.

timeout /t 5
