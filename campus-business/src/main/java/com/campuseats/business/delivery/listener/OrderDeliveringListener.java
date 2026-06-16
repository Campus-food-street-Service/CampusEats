package com.campuseats.business.delivery.listener;

import com.campuseats.business.common.enums.OrderStatusEnum;
import com.campuseats.business.common.event.OrderStatusTransitionEvent;
import com.campuseats.business.delivery.service.DispatchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

/**
 * 监听订单状态变为 DELIVERING 时，自动创建配送任务并派单
 * 使用 @TransactionalEventListener 在主事务提交后执行，避免回滚污染
 */
@Component
public class OrderDeliveringListener {

    private static final Logger log = LoggerFactory.getLogger(OrderDeliveringListener.class);

    private final DispatchService dispatchService;

    public OrderDeliveringListener(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderDelivering(OrderStatusTransitionEvent event) {
        if (event.getToStatus() != OrderStatusEnum.DELIVERING) {
            return;
        }

        Long orderId = event.getOrderId();
        log.info("订单进入配送状态，自动创建配送任务: orderId={}", orderId);

        try {
            double defaultLat = 23.0;
            double defaultLng = 113.0;
            dispatchService.onOrderReady(orderId, defaultLat, defaultLng, defaultLat, defaultLng);
            log.info("配送任务创建成功: orderId={}", orderId);
        } catch (Exception e) {
            log.error("配送任务创建失败: orderId={}, error={}", orderId, e.getMessage(), e);
        }
    }
}
