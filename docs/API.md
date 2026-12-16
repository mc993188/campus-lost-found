# RESTful 接口清单（A 档要求 ≥8，实际 22 个）

统一返回体：`{"code":0,"message":"success","data":...}`；失败时 `code` 非 0。
写操作需带会话 Cookie 与 CSRF Token（表单隐藏域 `_csrf` 或请求头 `X-CSRF-TOKEN`）。

## 认证与用户（4）

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| POST | `/api/auth/login` | 账号密码登录，写入 Session | 公开 |
| POST | `/api/auth/register` | 注册普通用户，BCrypt 加密 | 公开 |
| POST | `/api/auth/logout` | 退出并失效 Session | 登录 |
| GET | `/api/users/me` | 当前用户信息（不含密码） | 登录 |

## 失物（5）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/lost` | 多条件分页列表：`keyword,category,status,startDate,endDate,pageNum,pageSize` |
| GET | `/api/lost/{id}` | 详情 |
| POST | `/api/lost` | 新增 |
| PUT | `/api/lost/{id}` | 修改（仅发布人或管理员） |
| DELETE | `/api/lost/{id}` | 逻辑删除（仅发布人或管理员） |

## 招领（5）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/found` | 多条件分页列表，参数同上 |
| GET | `/api/found/{id}` | 详情 |
| POST | `/api/found` | 新增 |
| PUT | `/api/found/{id}` | 修改 |
| DELETE | `/api/found/{id}` | 逻辑删除 |

## 认领（6）

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| GET | `/api/claims` | 分页列表：普通用户仅本人，管理员全部 | 登录 |
| GET | `/api/claims/{id}` | 详情 | 相关人/管理员 |
| POST | `/api/claims` | 提交认领申请 | 登录 |
| POST | `/api/claims/{id}/approve` | 通过申请并更新物品状态 | 发布人/管理员 |
| POST | `/api/claims/{id}/reject` | 拒绝申请 | 发布人/管理员 |
| DELETE | `/api/claims/{id}` | 删除申请 | 申请人/管理员 |

## 导出（2）

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| GET | `/api/lost/export` | 按当前筛选条件导出失物列表（xlsx），不分页，导出全部命中记录 | 管理员 |
| GET | `/api/found/export` | 按当前筛选条件导出招领列表（xlsx），不分页，导出全部命中记录 | 管理员 |

导出接口支持与列表接口完全相同的筛选参数：`keyword,category,status,startDate,endDate`，
保证"列表上看到什么就导出什么"。页面上的导出按钮走 `/lost/export`、`/found/export`，逻辑相同。

## 页面路由

`/lost`、`/found`、`/lost/{id}`、`/found/{id}`、`/lost/new`、`/found/new`、
`/lost/{id}/edit`、`/found/{id}/edit`、`/claims`、`/claims/{id}`、`/profile`、`/login`、`/register`。

## 请求示例

```bash
# 登录（先访问 /login 获取会话与 CSRF Token）
curl -c cookies.txt -b cookies.txt -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' -H "X-CSRF-TOKEN: <token>" \
  -d '{"username":"zhangsan","password":"123456"}'

# 三条件组合分页查询
curl 'http://localhost:8080/api/lost?keyword=保温杯&category=生活用品&status=0&pageNum=1&pageSize=8'
```
