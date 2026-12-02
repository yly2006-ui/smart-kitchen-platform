# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

基于 RuoYi-Cloud v3.6.8 的菜谱社区微服务项目（Spring Boot 4.0 + Spring Cloud Alibaba）。

## 技术栈

- **核心**: Spring Boot 4.0.3, JDK 17, Spring Cloud 2025.1.0, Spring Cloud Alibaba 2025.1.0.0
- **ORM**: MyBatis-Plus 3.5.15, PageHelper
- **网关**: Spring Cloud Gateway
- **注册/配置中心**: Nacos 3.x
- **认证**: JWT (jjwt 0.9.1) + Redis
- **数据库**: MySQL + Druid + 动态数据源
- **API 文档**: Knife4j 5.0.2 / SpringDoc OpenAPI 3.0.3
- **文件**: MinIO 8.2.2
- **AI**: DashScope（阿里通义千问）
- **其他**: Sentinel, MapStruct 1.6.3, Lombok

## 模块架构

```
ruoyi-gateway (8080)     — 网关：鉴权、路由、限流、CORS
ruoyi-auth    (9200)     — 认证：登录/登出/注册/刷新Token
ruoyi-modules/
  ruoyi-cook  (9204)     — 核心业务：菜谱、AI、社区、消息、运营
  ruoyi-system (9201)    — 系统管理：用户/角色/菜单/部门/字典/日志
  ruoyi-job              — 定时任务 (Quartz)
  ruoyi-gen              — 代码生成器
  ruoyi-file             — 文件上传/删除
ruoyi-common/
  core                   — 核心工具类、统一响应 R/AjaxResult
  security               — 安全框架、Token 处理、权限注解
  redis                  — Redis 缓存
  datasource             — 多数据源
  log                    — 操作日志
  swagger                — 接口文档
  datascope              — 数据权限
ruoyi-api/ruoyi-api-system  — Feign 远程调用接口
ruoyi-visual/ruoyi-monitor  — 监控
```

## Cook 模块分包 (核心业务)

```
cook/
├── recipe/       — 菜谱 CRUD、分类、审核
├── community/    — 动态帖、评论
├── interaction/  — 点赞、收藏、关注(统一存 content_interactions 表)
├── search/       — 全局搜索(菜谱+达人)
├── message/      — 私信、群聊、通知(WebSocket)
├── ai/           — AI 问答(SSE流式)、识图、知识库
├── operation/    — 首页聚合、轮播、反馈举报、媒体上传
├── user/         — 普通用户(C端用户表 cook_users)
├── auth/         — 登录状态校验、Cook 安全助手
├── checkin/      — 打卡
├── common/       — 公共配置(CORS、异常处理、安全)
├── media/        — 媒体处理
└── group/        — 群组
```

## 启动方式

**前置条件**: 启动 Nacos (127.0.0.1:8848, namespace: e17db4cd-...)

```bash
# 各模块单独启动（在模块目录下执行）
cd ruoyi-auth    && mvn spring-boot:run -DskipTests
cd ruoyi-modules/ruoyi-system && mvn spring-boot:run -DskipTests
cd ruoyi-modules/ruoyi-cook   && mvn spring-boot:run -DskipTests
cd ruoyi-gateway  && mvn spring-boot:run -DskipTests

# 单模块编译
mvn compile -pl ruoyi-modules/ruoyi-cook -am -DskipTests
```

## API 设计规范

### 路径规范
- 用户端: `/api/v1/<resource>`
- 管理端: `/api/admin/v1/<resource>`
- 认证: 直接路径 `/login`, `/logout`
- 系统管理: 直接路径 `/user`, `/role`, `/menu`

### 统一响应
- **`R<T>`** — Cook 模块 + Feign 内部调用: `{ code, msg, data }`
- **`AjaxResult`** — System 模块: 继承 HashMap
- **`TableDataInfo`** — 分页: `{ total, rows, code, msg }`

### 认证体系
1. 网关 AuthFilter — JWT Token 校验 + 白名单
2. 服务端 HeaderInterceptor — 设置 SecurityContextHolder
3. 注解鉴权:
   - `@RequiresLogin` — 需登录（含封禁检查）
   - `@RequiresPermissions` — 需权限码
   - `@InnerAuth` — 仅内部 Feign 调用

### 异常处理
- 通用: `GlobalExceptionHandler` (ruoyi-common-security)
- Cook 模块: `CookGlobalExceptionHandler` (返回 R)

### 数据模型关键点
- 交互记录统一存 `cook_content_interactions` 表: targetType(post/recipe/user) + actionType(like/favorite/follow)
- 菜谱分主表 `cook_recipes` + 版本表 `cook_recipe_versions`（多版本管理）
- 话题存动态表 `cook_posts.topics_json` 字段（JSON 数组，存中文名）
- 用户分系统用户 `sys_user`（后台）和普通用户 `cook_users`（C端）
- 媒体资源统一存 `media_assets` 表

## 常见操作

### 获取登录 Token
```bash
curl -X POST http://localhost:9200/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### Nacos 配置
```bash
# 获取 Nacos token
curl -X POST "http://127.0.0.1:8848/nacos/v1/auth/login" \
  -d "username=371&password=123456"
# 读取配置
curl "http://127.0.0.1:8848/nacos/v1/cs/configs?dataId=xxx&group=DEFAULT_GROUP&tenant=xxx" \
  -H "accessToken: $TOKEN"
```

### 远程数据库
```bash
mysql -h 127.0.0.1 -P 3306 -u student -p'${MYSQL_PASSWORD}' ms_stu_pro371_cloud
```

### SQL 迁移
新 SQL 脚本放在 `sql/` 目录，命名: `ry_YYYYMMDD_description.sql`
