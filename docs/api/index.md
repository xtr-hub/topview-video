# API 接口文档

## 接口概览

| 模块 | 基础路径 | 说明 |
|------|---------|------|
| 认证 | `/user` | 登录、验证码 |
| 用户 | `/api/user` | 用户信息、头像、收藏、关注、历史、优惠券 |
| 视频 | `/api/video` | 上传、列表、详情、推荐、点赞、收藏、评论 |
| 评论 | `/api/comment` | 评论点赞、删除 |
| 优惠券 | `/api/coupon` | 优惠券抢购 |
| 管理员 | `/api/admin` | 统计、视频审核、用户管理、评论审核 |

## 认证说明

除白名单接口外，所有接口需要在请求头中携带 JWT Token：

```
Authorization: <token>
```

**白名单接口（无需 Token）**：
- `POST /user/login` — 登录
- `POST /user/code` — 发送验证码
- `GET /api/video/{id}` — 视频详情

## 统一响应格式

```json
{
    "code": 200,
    "msg": "success",
    "data": { ... }
}
```

分页接口使用 `PageResult` 格式：

```json
{
    "code": 200,
    "msg": "success",
    "data": {
        "total": 100,
        "page": 1,
        "size": 10,
        "records": [ ... ]
    }
}
```

## 详细接口定义

完整接口定义请查看以下文档：

| 版本 | 格式 | 路径 |
|------|------|------|
| OpenAPI 3.0 | YAML | [openapi.yaml](openapi.yaml) |
| API v3 | JSON | [api_v3.json](api_v3.json) |
| API v2 | JSON | [api_v2.json](api_v2.json) |
| API v1 | JSON | [api_v1.json](api_v1.json) |
