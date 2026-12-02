# 码上智厨（智能菜谱社区平台）

基于 Spring Cloud Alibaba 的微服务菜谱社区，包含菜谱内容、短视频、社区互动与 AI 烹饪助手，同时为管理端和小程序提供统一后端服务。

> 团队协作项目，本人负责后端开发：菜谱内容、短视频上传转码、社区互动与 AI 能力接入。

## 技术栈

| 层 | 技术 |
| --- | --- |
| 微服务 | Spring Boot 4、Spring Cloud 2025、Spring Cloud Alibaba、Nacos、Gateway、Sentinel、OpenFeign |
| AI | Spring AI、阿里云百炼 DashScope（通义千问）、Elasticsearch 向量库（RAG）、librec 推荐 |
| 存储与中间件 | MySQL、Redis、Elasticsearch、阿里云 OSS + STS、FFmpeg（HLS 转码）、WebSocket |
| 管理端 | Vue 3、Element Plus、Vite |
| 小程序 | uni-app、Vue 3 |

## 目录结构

```
.
├── backend/                 # Spring Cloud 微服务后端
│   ├── ruoyi-gateway/       # 统一网关
│   ├── ruoyi-auth/          # 认证中心
│   ├── ruoyi-api/           # 服务间接口
│   ├── ruoyi-common/        # 公共组件（缓存、日志、安全、限流等）
│   ├── ruoyi-modules/
│   │   ├── ruoyi-cook/      # ★ 菜谱 / 短视频 / 社区 / AI 业务模块
│   │   ├── ruoyi-file/      # 文件服务
│   │   ├── ruoyi-gen/       # 代码生成
│   │   ├── ruoyi-job/       # 定时任务
│   │   └── ruoyi-system/    # 系统管理
│   ├── ruoyi-visual/        # 监控中心
│   └── sql/                 # 数据库脚本
├── frontend-admin/          # 管理端（Vue 3）
└── frontend-uniapp/         # 用户端小程序（uni-app）
```

## 主要功能

- 菜谱：分类、菜谱发布与审核、步骤与食材管理、搜索
- 短视频：OSS 直传、STS 临时凭证、FFmpeg 转 HLS 分片、上传进度与播放鉴权
- 社区：帖子发布与审核、评论、关注、签到、话题小组、实时聊天（WebSocket）
- AI：菜谱知识库 RAG 问答、AI 菜谱生成、拍照识热量
- 推荐：基于用户行为的个性化菜谱推荐

## 快速开始

1. 启动 Nacos（默认 `127.0.0.1:8848`），导入 `backend/sql` 下的数据库脚本
2. 配置环境变量（见 `.env.example`），按顺序启动 gateway → auth → system → cook
3. 前端管理端：`cd frontend-admin && npm install && npm run dev`
4. 小程序端：`cd frontend-uniapp && npm install && npm run dev:mp-weixin`

## 环境变量

| 变量 | 说明 |
| --- | --- |
| `MYSQL_HOST` / `MYSQL_PASSWORD` | 数据库地址与密码 |
| `NACOS_PASSWORD` | Nacos 登录密码 |
| `ALIYUN_OSS_ACCESS_KEY_ID` / `ALIYUN_OSS_ACCESS_KEY_SECRET` | OSS 访问密钥 |
| `DASHSCOPE_API_KEY` | 百炼大模型 API Key |
| `JWT_SECRET` | 令牌签名密钥 |
