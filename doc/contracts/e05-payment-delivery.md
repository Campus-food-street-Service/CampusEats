# E05 支付与配送 API 契约

## 支付 API

| Method | Path | Request | Response | 说明 |
|--------|------|---------|----------|------|
| POST | /api/pay/create | orderId,payMethod | PayCreateResponse | 创建支付（支付宝沙箱） |
| POST | /api/pay/notify | (支付宝回调) | "success" | 异步通知回调 |
| GET | /api/pay/status/{orderId} | - | PayStatusResponse | 查询支付状态 |
| POST | /api/refund/{orderId} | reason | AjaxResult | 申请退款 |

## 骑手 API

| Method | Path | Request | Response | 说明 |
|--------|------|---------|----------|------|
| GET | /campus/rider/list | pageNum,pageSize | TableDataInfo | 骑手列表（管理端） |
| POST | /campus/rider | CreateRiderRequest | AjaxResult | 新增骑手 |
| PUT | /campus/rider | UpdateRiderRequest | AjaxResult | 修改骑手 |
| PUT | /campus/rider/changeStatus | riderId,status | AjaxResult | 启停骑手 |

## 配送 API

| Method | Path | Request | Response | 说明 |
|--------|------|---------|----------|------|
| POST | /api/delivery/dispatch | orderId | AjaxResult | 派单（智能选骑手） |
| GET | /api/delivery/track/{orderId} | - | DeliveryTrackResponse | 配送追踪 |
| PUT | /api/delivery/{taskId}/pickup | - | AjaxResult | 骑手取货 |
| PUT | /api/delivery/{taskId}/complete | - | AjaxResult | 确认送达 |
| WS | /ws/delivery/{orderId} | - | 实时位置推送 | WebSocket |

## 数据表

- `ce_rider` — 骑手
- `ce_delivery_task` — 配送任务
- `ce_delivery_rider` — 骑手配送记录
