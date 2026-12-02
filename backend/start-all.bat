@echo off
setlocal EnableExtensions EnableDelayedExpansion

title RuoYi Cloud Local Backend Startup

set "ROOT_DIR=%~dp0"
if "%ROOT_DIR:~-1%"=="\" set "ROOT_DIR=%ROOT_DIR:~0,-1%"
set "ES_DIR=%ROOT_DIR%\elasticsearch-9.2.1"
set "NACOS_DIR=%ROOT_DIR%\nacos-server-2.2.3"
set "LOG_DIR=%ROOT_DIR%\logs\startup"
set "COOK_AI_DOCS_DIR=%ROOT_DIR%\ruoyi-modules\ruoyi-cook\storage\embeddingDocs"
set "ES_URL=http://127.0.0.1:19200"
set "NACOS_URL=http://127.0.0.1:8848/nacos"

echo.
echo ================================================
echo RuoYi Cloud local backend startup
echo Root: %ROOT_DIR%
echo Logs: %LOG_DIR%
echo Cook AI docs: %COOK_AI_DOCS_DIR%
echo ================================================
echo.

if not exist "%LOG_DIR%" mkdir "%LOG_DIR%" >nul 2>&1
if not exist "%COOK_AI_DOCS_DIR%" mkdir "%COOK_AI_DOCS_DIR%" >nul 2>&1

call :require_command java "Java"
if errorlevel 1 goto :fail

call :require_command powershell "PowerShell"
if errorlevel 1 goto :fail

if "%JAVA_HOME%"=="" (
    echo [ERROR] JAVA_HOME is not set. Nacos startup.cmd requires JAVA_HOME.
    goto :fail
)
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [ERROR] JAVA_HOME does not point to a valid JDK: %JAVA_HOME%
    goto :fail
)
echo [OK] JAVA_HOME=%JAVA_HOME%

if not exist "%ES_DIR%\bin\elasticsearch.bat" (
    echo [ERROR] Elasticsearch executable not found: %ES_DIR%\bin\elasticsearch.bat
    goto :fail
)
if not exist "%ES_DIR%\seed\init-cook-ai-vector-index.ps1" (
    echo [ERROR] Elasticsearch seed script not found: %ES_DIR%\seed\init-cook-ai-vector-index.ps1
    goto :fail
)
if not exist "%NACOS_DIR%\target\nacos-server.jar" (
    echo [ERROR] Nacos jar not found: %NACOS_DIR%\target\nacos-server.jar
    goto :fail
)

set "MISSING_JAR=0"
call :check_jar "ruoyi-gateway\target\ruoyi-gateway.jar"
call :check_jar "ruoyi-auth\target\ruoyi-auth.jar"
call :check_jar "ruoyi-modules\ruoyi-system\target\ruoyi-modules-system.jar"
call :check_jar "ruoyi-modules\ruoyi-gen\target\ruoyi-modules-gen.jar"
call :check_jar "ruoyi-modules\ruoyi-job\target\ruoyi-modules-job.jar"
call :check_jar "ruoyi-modules\ruoyi-cook\target\ruoyi-cook.jar"
call :check_jar "ruoyi-modules\ruoyi-file\target\ruoyi-modules-file.jar"
call :check_jar "ruoyi-visual\ruoyi-monitor\target\ruoyi-visual-monitor.jar"

if "%MISSING_JAR%"=="1" (
    echo.
    echo [BUILD] Some service jars are missing. Running Maven package...
    call :require_command mvn "Maven"
    if errorlevel 1 goto :fail

    pushd "%ROOT_DIR%"
    call mvn clean package -DskipTests
    if errorlevel 1 (
        popd
        echo [ERROR] Maven build failed.
        goto :fail
    )
    popd
)

echo.
echo [1/10] Starting Elasticsearch...
call :start_elasticsearch

echo.
echo Waiting for Elasticsearch on port 19200...
call :wait_http "%ES_URL%" 180
if errorlevel 1 (
    echo [ERROR] Elasticsearch did not become available in time.
    echo [ERROR] Check %LOG_DIR%\elasticsearch.log
    goto :fail
)
echo [OK] Elasticsearch is available: %ES_URL%

echo.
echo [2/10] Initializing Elasticsearch mock vector seed...
call :init_elasticsearch_seed
if errorlevel 1 goto :fail

echo.
echo [3/10] Starting Nacos...
call :start_nacos

echo.
echo Waiting for Nacos on port 8848...
call :wait_port 8848 90
if errorlevel 1 (
    echo [WARN] Nacos port 8848 did not become available in time.
    echo [WARN] Continue starting backend services. Check %LOG_DIR%\nacos.log
) else (
    echo [OK] Nacos port 8848 is available.
)

echo.
echo [4/10] Starting Gateway...
call :start_service "Gateway" 8080 "ruoyi-gateway\target\ruoyi-gateway.jar" "gateway.log"

echo.
echo [5/10] Starting Auth...
call :start_service "Auth" 9200 "ruoyi-auth\target\ruoyi-auth.jar" "auth.log"

echo.
echo [6/10] Starting System...
call :start_service "System" 9201 "ruoyi-modules\ruoyi-system\target\ruoyi-modules-system.jar" "system.log"

echo.
echo [7/10] Starting Gen...
call :start_service "Gen" 9202 "ruoyi-modules\ruoyi-gen\target\ruoyi-modules-gen.jar" "gen.log"

echo.
echo [8/10] Starting Job...
call :start_service "Job" 9203 "ruoyi-modules\ruoyi-job\target\ruoyi-modules-job.jar" "job.log"

echo.
echo [9/10] Starting Cook...
call :start_service "Cook" 9204 "ruoyi-modules\ruoyi-cook\target\ruoyi-cook.jar" "cook.log"

echo.
echo [10/10] Starting File and Monitor...
call :start_service "File" 9300 "ruoyi-modules\ruoyi-file\target\ruoyi-modules-file.jar" "file.log"
call :start_service "Monitor" 9100 "ruoyi-visual\ruoyi-monitor\target\ruoyi-visual-monitor.jar" "monitor.log"

echo.
echo ================================================
echo Startup commands have been issued.
echo Elasticsearch: %ES_URL%
echo Nacos:         %NACOS_URL%
echo Gateway:       http://127.0.0.1:8080
echo Auth:          http://127.0.0.1:9200
echo System:        http://127.0.0.1:9201
echo Gen:           http://127.0.0.1:9202
echo Job:           http://127.0.0.1:9203
echo Cook:          http://127.0.0.1:9204
echo File:          http://127.0.0.1:9300
echo Monitor:       http://127.0.0.1:9100
echo.
echo Logs are in: %LOG_DIR%
echo MySQL and Redis are not started by this script.
echo ================================================
echo.
pause
exit /b 0

:require_command
where %~1 >nul 2>&1
if errorlevel 1 (
    echo [ERROR] %~2 was not found in PATH.
    exit /b 1
)
echo [OK] %~2 is available.
exit /b 0

:check_jar
if not exist "%ROOT_DIR%\%~1" (
    echo [MISS] %~1
    set "MISSING_JAR=1"
) else (
    echo [OK] %~1
)
exit /b 0

:is_port_open
powershell -NoProfile -ExecutionPolicy Bypass -Command "try { $c = New-Object Net.Sockets.TcpClient; $iar = $c.BeginConnect('127.0.0.1', %~1, $null, $null); if (-not $iar.AsyncWaitHandle.WaitOne(700, $false)) { $c.Close(); exit 1 }; $c.EndConnect($iar); $c.Close(); exit 0 } catch { exit 1 }" >nul 2>&1
exit /b %errorlevel%

:wait_port
set "WAIT_PORT=%~1"
set "WAIT_SECONDS=%~2"
set /a "WAIT_COUNT=0"
:wait_port_loop
call :is_port_open %WAIT_PORT%
if not errorlevel 1 exit /b 0
if !WAIT_COUNT! geq %WAIT_SECONDS% exit /b 1
timeout /t 1 /nobreak >nul
set /a "WAIT_COUNT+=1"
goto :wait_port_loop

:wait_http
set "WAIT_URL=%~1"
set "WAIT_SECONDS=%~2"
set /a "WAIT_COUNT=0"
:wait_http_loop
powershell -NoProfile -ExecutionPolicy Bypass -Command "try { Invoke-RestMethod -Uri '%WAIT_URL%' -Method Get -TimeoutSec 2 | Out-Null; exit 0 } catch { exit 1 }" >nul 2>&1
if not errorlevel 1 exit /b 0
if !WAIT_COUNT! geq %WAIT_SECONDS% exit /b 1
timeout /t 1 /nobreak >nul
set /a "WAIT_COUNT+=1"
goto :wait_http_loop

:start_elasticsearch
call :is_port_open 19200
if not errorlevel 1 (
    echo [SKIP] Port 19200 is already in use. Elasticsearch may already be running.
    exit /b 0
)

pushd "%ES_DIR%\bin"
start "Elasticsearch - 19200" cmd /c ""elasticsearch.bat" > "%LOG_DIR%\elasticsearch.log" 2>&1"
popd
echo [START] Elasticsearch log: %LOG_DIR%\elasticsearch.log
exit /b 0

:init_elasticsearch_seed
powershell -NoProfile -ExecutionPolicy Bypass -File "%ES_DIR%\seed\init-cook-ai-vector-index.ps1" -ElasticUrl "%ES_URL%" -IndexName "cook-ai-knowledge-v1" > "%LOG_DIR%\elasticsearch-seed.log" 2>&1
if errorlevel 1 (
    echo [ERROR] Elasticsearch seed initialization failed.
    echo [ERROR] Check %LOG_DIR%\elasticsearch-seed.log
    exit /b 1
)
echo [OK] Elasticsearch mock vector seed initialized. Log: %LOG_DIR%\elasticsearch-seed.log
exit /b 0

:start_nacos
call :is_port_open 8848
if not errorlevel 1 (
    echo [SKIP] Port 8848 is already in use. Nacos may already be running.
    exit /b 0
)

pushd "%NACOS_DIR%\bin"
start "Nacos - 8848" cmd /c ""startup.cmd" -m standalone > "%LOG_DIR%\nacos.log" 2>&1"
popd
echo [START] Nacos log: %LOG_DIR%\nacos.log
exit /b 0

:start_service
set "SERVICE_NAME=%~1"
set "SERVICE_PORT=%~2"
set "SERVICE_JAR=%ROOT_DIR%\%~3"
set "SERVICE_LOG=%LOG_DIR%\%~4"

call :is_port_open %SERVICE_PORT%
if not errorlevel 1 (
    echo [SKIP] %SERVICE_NAME% port %SERVICE_PORT% is already in use.
    exit /b 0
)

if not exist "%SERVICE_JAR%" (
    echo [ERROR] %SERVICE_NAME% jar not found: %SERVICE_JAR%
    exit /b 1
)

for %%I in ("%SERVICE_JAR%") do set "SERVICE_WORKDIR=%%~dpI"
pushd "%SERVICE_WORKDIR%"
start "%SERVICE_NAME% - %SERVICE_PORT%" cmd /c ""java" -Dfile.encoding=utf-8 -Xms512m -Xmx1024m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=512m -DELASTICSEARCH_URIS=%ES_URL% "-Dcook.ai.rag.docs-dir=%COOK_AI_DOCS_DIR%" -jar "%SERVICE_JAR%" --spring.profiles.active=dev > "%SERVICE_LOG%" 2>&1"
popd
echo [START] %SERVICE_NAME% on %SERVICE_PORT%, log: %SERVICE_LOG%
exit /b 0

:fail
echo.
echo Startup aborted. Fix the error above and run start-all.bat again.
echo.
pause
exit /b 1
