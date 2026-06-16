# E04 购物车+订单系统 API 契约

## 购物车 API

| Method | Path | Request | Response | 说明 |
|--------|------|---------|----------|------|
| GET | /api/cart | - | CartListResponse | 当前用户购物车，按店铺分组 |
| POST | /api/cart | CartAddRequest | AjaxResult | 加入购物车，同SKU累加数量 |
| PUT | /api/cart/{id} | CartUpdateRequest | AjaxResult | 修改数量/勾选 |
| DELETE | /api/cart/{id} | - | AjaxResult | 删除单项 |
| DELETE | /api/cart/clear | - | AjaxResult | 清空购物车 |

## 订单 API

| Method | Path | Request | Response | 说明 |
|--------|------|---------|----------|------|
| POST | /api/order/preview | OrderPreviewRequest | OrderPreviewResponse | 结算预览（不创建订单） |
| POST | /api/order | OrderCreateRequest | OrderResponse | 创建订单，扣库存 |
| GET | /api/order/{id} | - | OrderResponse | 订单详情 |
| GET | /api/order/list | pageNum,pageSize,status | PageResponse<OrderListResponse> | 我的订单列表 |
| PUT | /api/order/{id}/cancel | - | AjaxResult | 取消订单，恢复库存 |
| PUT | /api/order/{id}/pay | paymentMethod | AjaxResult | 确认支付 |

## 商家订单 API

| Method | Path | Request | Response | 说明 |
|--------|------|---------|----------|------|
| GET | /merchant/order/list | pageNum,pageSize,status | PageResponse<OrderListResponse> | 商家订单列表 |
| PUT | /merchant/order/{id}/accept | - | AjaxResult | 接单 |
| PUT | /merchant/order/{id}/reject | reason | AjaxResult | 拒单 |

## 管理端订单 API

| Method | Path | Request | Response | 说明 |
|--------|------|---------|----------|------|
| GET | /campus/order/list | pageNum,pageSize,status | TableDataInfo | 全平台订单列表（RuoYi分页） |
| GET | /campus/order/{id} | - | AjaxResult | 订单详情 |

## 数据表

- `ce_cart` — 购物车
- `ce_order` — 订单主表
- `ce_order_item` — 订单明细
