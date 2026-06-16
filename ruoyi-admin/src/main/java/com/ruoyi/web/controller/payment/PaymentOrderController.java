package com.ruoyi.web.controller.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.alibaba.fastjson2.JSON;
import com.campuseats.business.common.dto.OrderResponse;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.domain.CeOrderItem;
import com.campuseats.business.order.mapper.CeOrderItemMapper;
import com.campuseats.business.order.service.CeOrderService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment-order")
public class PaymentOrderController extends BaseController {

    private static final String PAYMENT_ORDER_KEY_PREFIX = "payment_order:";
    private static final int PAYMENT_ORDER_TTL_MINUTES = 30;

    private final CeOrderService ceOrderService;
    private final CeOrderItemMapper orderItemMapper;
    private final StringRedisTemplate redisTemplate;

    public PaymentOrderController(CeOrderService ceOrderService, CeOrderItemMapper orderItemMapper, StringRedisTemplate redisTemplate) {
        this.ceOrderService = ceOrderService;
        this.orderItemMapper = orderItemMapper;
        this.redisTemplate = redisTemplate;
    }

    @PostMapping("/create")
    public AjaxResult create(@RequestBody Map<String, Object> body) {
        List<?> rawIds = (List<?>) body.get("orderIds");
        if (rawIds == null || rawIds.isEmpty()) {
            return error("订单ID列表不能为空");
        }
        List<Long> orderIds = rawIds.stream()
                .map(id -> Long.valueOf(id.toString()))
                .collect(Collectors.toList());

        List<CeOrder> orders = ceOrderService.listByIds(orderIds);
        if (orders.isEmpty()) {
            return error("订单不存在");
        }

        String paymentNo = generatePaymentNo();
        String key = PAYMENT_ORDER_KEY_PREFIX + paymentNo;
        redisTemplate.opsForValue().set(key, JSON.toJSONString(orderIds), PAYMENT_ORDER_TTL_MINUTES, TimeUnit.MINUTES);

        BigDecimal totalAmount = orders.stream()
                .map(order -> order.getPayAmount() != null ? order.getPayAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new HashMap<>();
        result.put("paymentNo", paymentNo);
        result.put("orderIds", orderIds);
        result.put("totalAmount", totalAmount);
        return success(result);
    }

    @GetMapping("/{paymentNo}")
    public AjaxResult getPaymentOrder(@PathVariable String paymentNo) {
        String key = PAYMENT_ORDER_KEY_PREFIX + paymentNo;
        String orderIdsJson = redisTemplate.opsForValue().get(key);
        if (orderIdsJson == null || orderIdsJson.isEmpty()) {
            return error("支付单不存在或已过期");
        }

        List<Long> orderIds = JSON.parseArray(orderIdsJson, Long.class);
        if (orderIds == null || orderIds.isEmpty()) {
            return error("支付单数据异常");
        }

        List<CeOrder> orders = ceOrderService.listByIds(orderIds);
        List<OrderResponse> orderResponses = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CeOrder order : orders) {
            List<CeOrderItem> items = orderItemMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CeOrderItem>()
                            .eq(CeOrderItem::getOrderId, order.getId()));
            OrderResponse resp = toOrderResponse(order, items);
            orderResponses.add(resp);
            if (order.getPayAmount() != null) {
                totalAmount = totalAmount.add(order.getPayAmount());
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("paymentNo", paymentNo);
        result.put("orderIds", orderIds);
        result.put("totalAmount", totalAmount);
        result.put("orders", orderResponses);
        return success(result);
    }

    private String generatePaymentNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(100000, 999999);
        return "PO" + timestamp + random;
    }

    private OrderResponse toOrderResponse(CeOrder order, List<CeOrderItem> items) {
        List<OrderResponse.OrderItemResponse> itemResponses = items.stream()
                .map(item -> OrderResponse.OrderItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .productImage(item.getProductImage())
                        .skuId(item.getSkuId())
                        .skuName(item.getSkuName())
                        .specCombination(item.getSpecCombination())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .totalPrice(item.getTotalPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .shopId(order.getShopId())
                .shopName(order.getShopName())
                .shopLogo(order.getShopLogo())
                .contactName(order.getContactName())
                .contactPhone(order.getContactPhone())
                .deliveryAddress(order.getDeliveryAddress())
                .totalAmount(order.getTotalAmount())
                .deliveryFee(order.getDeliveryFee())
                .discountAmount(order.getDiscountAmount())
                .payAmount(order.getPayAmount())
                .status(order.getStatus())
                .remark(order.getRemark())
                .expireTime(order.getExpireTime())
                .createTime(order.getCreateTime())
                .items(itemResponses)
                .build();
    }
}
