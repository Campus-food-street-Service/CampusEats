# 多店铺合并支付方案

## 现状

当前 `CeOrderService.createOrder` 按 shopId 分组，每个店铺各创建一个订单。用户选了两家店的商品，结算时生成两个订单，需要分别支付。

## 目标

用户一次结算，不管选了几家店铺的商品，只支付一次。

## 方案

### 新增"支付单"概念

```
购物车(多店铺商品) → 结算 → 生成多个订单(按店铺) → 生成一个支付单(合并金额) → 一次支付
```

### 数据库

新增 `ce_payment_order` 支付单表：

```sql
CREATE TABLE ce_payment_order (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    payment_no  VARCHAR(64) NOT NULL COMMENT '支付单号',
    user_id     BIGINT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL COMMENT '合计金额(所有订单)',
    status      CHAR(1) DEFAULT '0' COMMENT '0待支付 1已支付 2已取消',
    expire_time DATETIME COMMENT '过期时间',
    pay_time    DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_payment_no (payment_no)
);

-- 支付单和订单的关联表
CREATE TABLE ce_payment_order_rel (
    id              BIGINT NOT NULL AUTO_INCREMENT,
    payment_order_id BIGINT NOT NULL,
    order_id        BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY idx_payment (payment_order_id),
    KEY idx_order (order_id)
);
```

### 后端改动

1. **CeOrderService.createOrder** — 现有逻辑不变（仍按店铺分组建单），但返回值改为返回所有订单 ID 列表
2. **新增 PaymentOrderService**：
   - `createPaymentOrder(List<Long> orderIds)` — 创建支付单，合计金额
   - `paySuccess(paymentOrderNo)` — 支付成功后，批量更新关联订单状态
   - `cancelPaymentOrder(paymentOrderNo)` — 取消支付单 + 取消所有关联订单
3. **PayController** — 支付接口入参改为 `paymentOrderNo` 而非 `orderNo`

### 前端改动

1. **checkout.vue** — 提交订单后拿到 paymentOrderNo，跳转支付页
2. **payment.vue** — 显示合计金额，调用支付接口
3. **order/list.vue** — 订单列表仍按单个订单显示（不变）

### 不变的部分

- 商家端看到的仍是自己店铺的单个订单（接单/制作/出餐不受影响）
- 配送仍按单个订单派骑手
- 退款按单个订单退

### 工作量评估

| 模块 | 内容 | 预估 |
|------|------|------|
| DB | 2 张新表 | 小 |
| PaymentOrderService | 创建/支付/取消 | 中 |
| PayController 改造 | 入参改 paymentOrderNo | 小 |
| checkout.vue | 拿 paymentOrderNo 跳支付 | 小 |
| payment.vue | 显示合计+调支付 | 小 |

总体：1 个中等任务，可以单独派一个 worker 做。
