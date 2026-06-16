package com.campuseats.business.order.listener;

import com.campuseats.business.order.service.CeOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderExpireRedisListener extends KeyExpirationEventMessageListener {

    private static final String ORDER_EXPIRE_KEY_PREFIX = "order:expire:";

    private final CeOrderService orderService;

    public OrderExpireRedisListener(RedisMessageListenerContainer container, CeOrderService orderService) {
        super(container);
        this.orderService = orderService;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String expiredKey = message.toString();

        if (!expiredKey.startsWith(ORDER_EXPIRE_KEY_PREFIX)) {
            return;
        }

        String orderIdStr = expiredKey.substring(ORDER_EXPIRE_KEY_PREFIX.length());
        try {
            Long orderId = Long.parseLong(orderIdStr);
            orderService.cancelExpiredOrder(orderId);
        } catch (NumberFormatException e) {
            log.warn("无法解析过期Key中的订单ID: {}", expiredKey);
        } catch (Exception e) {
            log.error("自动取消订单失败, key={}", expiredKey, e);
        }
    }
}
