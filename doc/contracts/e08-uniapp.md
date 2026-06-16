# E08 学生小程序(uni-app) 契约

## 技术栈约束

- 前端代码写在 `campus-uniapp/` 目录
- 页面放 `pages/{module}/` 目录
- 组件放 `components/` 目录
- API 调用使用 `utils/request.js` 封装的请求方法

## API 路径规范（前端调用后端）

前端统一使用以下前缀，与后端 Controller 路径一致：
- 学生端: `/api/{module}/{action}`
- 不要加多余前缀（如 `/api/api/...`）

## 页面与 API 对应关系

| 页面 | 路径 | 调用的 API |
|------|------|-----------|
| 首页 | pages/home/index | GET /api/shop/list, GET /api/shop/nearby |
| 店铺详情 | pages/shop/detail | GET /api/shop/{id}, GET /api/shop/{id}/products |
| 购物车 | pages/cart/index | GET /api/cart, PUT /api/cart/{id}, DELETE /api/cart/{id} |
| 下单结算 | pages/order/checkout | POST /api/order/preview, POST /api/order |
| 支付 | pages/pay/index | POST /api/pay/create, GET /api/pay/status/{orderId} |
| 订单列表 | pages/orders/index | GET /api/order/list |
| 订单详情 | pages/order/detail | GET /api/order/{id} |
| 配送追踪 | pages/delivery/track | WS /ws/delivery/{orderId} |
| 个人中心 | pages/profile/index | GET /api/user/profile |
| 社区 | pages/community/index | GET /api/post/list, GET /api/group-order/list |
