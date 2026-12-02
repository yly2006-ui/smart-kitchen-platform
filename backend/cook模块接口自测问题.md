# cook 模块接口自测问题

时间：2026-05-15  
范围：`ruoyi-cook` Controller 暴露接口  
方式：本地直连 `http://127.0.0.1:9204`，以实际 HTTP 调用为准  

## 结论

- 读接口里，基础查询类大部分可用
- 一批接口稳定超时
- 写接口里，新增类接口大面积超时
- 因新增接口超时，依赖新增结果的更新/删除/审核后续接口未能完整闭环验证

## 已通过接口

### 用户端读接口

- `GET /api/v1/categories`
- `GET /api/v1/categories/groups`
- `GET /api/v1/posts`
- `GET /api/v1/posts/{postId}/comments`
- `GET /api/v1/recipes/{id}`
- `GET /api/v1/recipes/{id}/comments`
- `GET /api/v1/recipes/favorites`
- `GET /api/v1/recipes/likes`
- `GET /api/v1/banners`

### 管理端读接口

- `GET /api/admin/v1/media/{id}`
- `GET /api/admin/v1/banners`
- `GET /api/admin/v1/banners/{id}`
- `GET /api/admin/v1/categories`
- `GET /api/admin/v1/categories/{id}`
- `GET /api/admin/v1/recipes`
- `GET /api/admin/v1/recipes/{id}`
- `GET /api/admin/v1/recipes/review/stats`
- `GET /api/admin/v1/recipes/review`

## 有问题的接口

### 1. 读接口超时

- `GET /api/v1/posts?type=follow&pageNum=1&pageSize=3`
  - 现象：请求超时
- `GET /api/v1/posts?type=sichuan&pageNum=1&pageSize=3`
  - 现象：请求超时
- `GET /api/v1/recipes?pageNum=1&pageSize=5`
  - 现象：请求超时
- `GET /api/v1/recipes/recommended?pageNum=1&pageSize=5`
  - 现象：请求超时
- `GET /api/v1/search?keyword=鸡&pageNum=1&pageSize=5`
  - 现象：请求超时
- `GET /api/v1/follow/following`
  - 现象：请求超时
- `GET /api/v1/follow/59/check`
  - 现象：请求超时

### 2. 写接口超时

- `POST /api/admin/v1/media/upload`
  - 现象：20 秒内无响应，上传超时
- `POST /api/admin/v1/banners`
  - 现象：请求超时
- `POST /api/admin/v1/categories`
  - 现象：请求超时
- `POST /api/admin/v1/recipes`
  - 现象：请求超时
- `POST /api/v1/recipes?action=draft`
  - 现象：请求超时
- `POST /api/v1/recipes?action=submit`
  - 现象：请求超时
- `POST /api/v1/posts/{postId}/comments`
  - 现象：请求超时
- `POST /api/v1/recipes/{recipeId}/comments`
  - 现象：请求超时
- `POST /api/v1/follow/{targetUserId}`
  - 现象：请求超时
- `DELETE /api/v1/follow/{targetUserId}`
  - 现象：请求超时

## 受阻未完成验证的接口

这些接口不是单独没测。  
是前置新增接口已经超时，拿不到安全的测试对象 ID，所以没有继续对存量真实数据做破坏性修改。

### banner

- `PUT /api/admin/v1/banners`
- `PUT /api/admin/v1/banners/{id}/move`
- `PUT /api/admin/v1/banners/{id}/status`
- `DELETE /api/admin/v1/banners/{id}`

### category

- `PUT /api/admin/v1/categories/{id}`
- `DELETE /api/admin/v1/categories/{id}`

### recipe 管理端

- `PUT /api/admin/v1/recipes/{id}`
- `DELETE /api/admin/v1/recipes/{id}`
- `DELETE /api/admin/v1/recipes/batch`

### recipe 用户端

- `PUT /api/v1/recipes/{id}`
- `DELETE /api/v1/recipes/{id}`

### review

- `PUT /api/admin/v1/recipes/{id}/review/approve`
- `PUT /api/admin/v1/recipes/{id}/review/reject`

### comment

- `DELETE /api/v1/comments/{commentId}`

## 补充说明

- 本轮没有查到新建测试数据真正落库
- 也就是说，这些超时更像是接口处理链卡住，不是“前端超时但数据库已成功写入”
- 之前日志里的 `Unknown column 'search_value'` 仍然存在旧记录
- 但本轮主要问题表现为：接口超时，而不是统一返回 500

## 本轮自测产物

- 明细结果：`D:\\ms_stu_pro371_server_cloud\\cook_selftest_results.jsonl`
- 临时脚本：`D:\\ms_stu_pro371_server_cloud\\cook_selftest.ps1`
