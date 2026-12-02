@echo off
echo 正在启动认证中心...

cd /d D:\ms_stu_pro371_server_cloud\ruoyi-auth\target

start "认证中心" cmd /c "java -Dfile.encoding=utf-8 -Xms512m -Xmx1024m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=512m -jar ruoyi-auth.jar"

echo 认证中心已启动，请等待1-2分钟
echo 然后运行获取token的命令：
echo curl -X POST http://127.0.0.1:9200/login -H "Content-Type: application/json" -d "{\"username\": \"admin\", \"password\": \"admin123\"}"

pause