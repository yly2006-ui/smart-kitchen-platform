# 码上智厨（Cook）服务启动说明

## 项目简介
本项目是 MS Stud Pro 371 Server Cloud 的码上智厨业务模块，基于若依微服务架构开发。

## 服务架构
- **认证中心** (端口 9200): 负责用户认证和权限管理
- **网关服务** (端口 8080): 统一入口，路由请求
- **Cook服务** (端口 9204): 码上智厨业务模块

## 快速启动

### 方式一：快速启动（推荐）
双击运行 `quick-start-cook.bat` 文件，将自动完成以下步骤：
1. 检查Java和Maven环境
2. 检查并释放端口9204
3. 编译cook模块（如果需要）
4. 启动cook服务

### 方式二：逐步启动
1. **首先启动认证中心**
   ```bash
   cd D:\ms_stu_pro371_server_cloud
   call bin\run-auth.bat
   ```

2. **然后启动cook模块**
   ```bash
   cd D:\ms_stu_pro371_server_cloud
   call run-cook.bat
   ```

### 方式三：手动启动
```bash
# 进入cook模块目录
cd D:\ms_stu_pro371_server_cloud\ruoyi-modules\ruoyi-cook

# 编译项目（如果需要）
mvn clean package -DskipTests

# 启动服务
java -jar target/ruoyi-cook.jar --spring.profiles.active=dev
```

Cook 服务会从项目根目录的 `config/cook-oss.yml` 读取 `cook.media` OSS 配置；即使从 `ruoyi-modules/ruoyi-cook` 模块目录启动，也会通过 `../../config/cook-oss.yml` 加载同一份配置。启动日志只会打印 OSS 配置项是否存在，不会输出密钥内容。

## 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 认证中心 | http://localhost:9200 | 用户登录认证 |
| Cook服务 | http://localhost:9204 | 业务服务 |
| 接口文档 | http://localhost:9204/doc.html | Swagger文档 |
| 服务监控 | http://localhost:9200/monitor | 认证中心监控 |

## 默认账号密码

- **管理员账号**: admin / admin123
- **普通账号**: test / test123

## 日志文件位置

- Cook服务日志: `D:\ms_stu_pro371_server_cloud\cook_start.log`
- 认证中心日志: `D:\ms_stu_pro371_server_cloud\auth.log`
- 网关日志: `D:\ms_stu_pro371_server_cloud\gateway.log`

## 常见问题

### 1. 端口被占用
如果提示端口9204或9200被占用，可以使用以下命令关闭占用端口：
```bash
# 查看端口占用
netstat -ano | findstr ":9204"

# 关闭占用进程（替换PID为实际进程ID）
taskkill /f /PID [进程ID]
```

### 2. 编译失败
确保：
- Java版本为17或以上
- Maven已正确配置环境变量
- 所有依赖已下载完成

### 3. 连接数据库失败
检查配置文件中的数据库连接信息：
- 数据库地址: 127.0.0.1:3306
- 数据库名: ms_stu_pro371_cloud
- 用户名: student
- 密码: ${MYSQL_PASSWORD}

### 4. Nacos连接失败
确保Nacos服务已启动并运行在默认端口8848。

## 停止服务

直接关闭命令窗口或使用任务管理器结束Java进程。

## 开发调试

查看实时日志：
```bash
tail -f cook_start.log
```
