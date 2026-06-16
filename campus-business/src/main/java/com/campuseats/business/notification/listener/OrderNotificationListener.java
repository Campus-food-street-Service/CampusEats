package com.campuseats.business.notification.listener;

import com.campuseats.business.common.enums.OrderStatusEnum;
import com.campuseats.business.common.event.OrderStatusTransitionEvent;
import com.campuseats.business.notification.domain.CeNotification;
import com.campuseats.business.notification.service.NotificationService;
import com.campuseats.business.notification.ws.NotificationWebSocketHandler;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.mapper.CeOrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderNotificationListener {

    private static final String TYPE_ORDER_STATUS = "ORDER_STATUS";

    private static final Map<OrderStatusEnum, String> STATUS_TITLES = Map.of(
            OrderStatusEnum.PAID, "订单已支付",
            OrderStatusEnum.ACCEPTED, "商家已接单",
            OrderStatusEnum.DELIVERING, "订单配送中",
            OrderStatusEnum.COMPLETED, "订单已完成",
            OrderStatusEnum.CANCELLED, "订单已取消",
            OrderStatusEnum.REFUNDED, "订单已退款"
    );

    private final CeOrderMapper orderMapper;
    private final NotificationService notificationService;
    private final NotificationWebSocketHandler webSocketHandler;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderStatusTransition(OrderStatusTransitionEvent event) {
        String title = STATUS_TITLES.get(event.getToStatus());
        if (title == null) {
            return;
        }

        String content = "订单 [" + event.getOrderNo() + "] 状态已变更为: " + event.getToStatus().getDesc();
        CeOrder order = orderMapper.selectById(event.getOrderId());
        if (order == null || order.getUserId() == null) {
            log.warn("无法获取订单用户信息: orderId={}", event.getOrderId());
            return;
        }
        Long userId = order.getUserId();

        CeNotification notification = notificationService.createNotification(
                userId, event.getOrderId(), title, content, TYPE_ORDER_STATUS);

        webSocketHandler.pushToUser(userId, notification);
    }
}
