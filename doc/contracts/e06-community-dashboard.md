# E06 社区与数据看板 API 契约

## 拼单 API

| Method | Path | Request | Response | 说明 |
|--------|------|---------|----------|------|
| POST | /api/group-order | GroupOrderCreateRequest | AjaxResult | 发起拼单 |
| GET | /api/group-order/list | shopId,status | List<GroupOrderResponse> | 拼单列表 |
| POST | /api/group-order/{id}/join | - | AjaxResult | 加入拼单 |
| PUT | /api/group-order/{id}/close | - | AjaxResult | 关闭拼单 |

## 动态帖子 API

| Method | Path | Request | Response | 说明 |
|--------|------|---------|----------|------|
| GET | /api/post/list | pageNum,pageSize,category | PageResponse<PostResponse> | 帖子列表 |
| POST | /api/post | PostCreateRequest | AjaxResult | 发帖 |
| DELETE | /api/post/{id} | - | AjaxResult | 删帖（本人或管理员） |
| POST | /api/post/{id}/like | - | AjaxResult | 点赞/取消 |
| GET | /api/post/{id}/comments | pageNum,pageSize | PageResponse<CommentResponse> | 评论列表 |
| POST | /api/post/{id}/comment | content | AjaxResult | 发表评论 |

## 管理端社区 API

| Method | Path | Request | Response | 说明 |
|--------|------|---------|----------|------|
| GET | /campus/community/post/list | pageNum,pageSize | TableDataInfo | 帖子管理 |
| DELETE | /campus/community/post/{id} | - | AjaxResult | 删帖 |
| GET | /campus/community/groupOrder/list | pageNum,pageSize | TableDataInfo | 拼单管理 |
| PUT | /campus/community/groupOrder/close/{id} | - | AjaxResult | 关闭拼单 |

## 看板统计 API

| Method | Path | Request | Response | 说明 |
|--------|------|---------|----------|------|
| GET | /campus/dashboard/stats | - | DashboardStatsResponse | 管理员全局统计 |
| GET | /merchant/dashboard/stats | - | MerchantStatsResponse | 商家销售统计 |
| GET | /merchant/report/sales | startDate,endDate | SalesReportResponse | 商家销售报表 |
| GET | /campus/report/export | type,startDate,endDate | Excel文件 | 导出报表 |

## 数据表

- `ce_group_order` — 拼单
- `ce_group_order_member` — 拼单成员
- `ce_post` — 动态帖子
- `ce_comment` — 评论
- `ce_like` — 点赞
