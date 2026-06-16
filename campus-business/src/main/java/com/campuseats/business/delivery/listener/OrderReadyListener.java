package com.campuseats.business.delivery.listener;

import com.campuseats.business.delivery.event.OrderReadyEvent;
import com.campuseats.business.delivery.service.DispatchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 订单出餐事件监听器
 *
 * 监听OrderReadyEvent，自动触发智能派单。
 * 不阻塞订单流程 — 若暂时无骑手，创建PENDING任务等待定时重试。
 */
@Component
public class OrderReadyListener {

    private static final Logger log = LoggerFactory.getLogger(OrderReadyListener.class);

    private final DispatchService dispatchService;

    public OrderReadyListener(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @EventListener
    public void onOrderReady(OrderReadyEvent event) {
        log.info("收到出餐事件, 触发自动派单: orderId={}, pickup=({},{}) delivery=({},{})",
                event.getOrderId(),
                event.getPickupLat(), event.getPickupLng(),
                event.getDeliveryLat(), event.getDeliveryLng());

        dispatchService.onOrderReady(
                event.getOrderId(),
                event.getPickupLat(), event.getPickupLng(),
                event.getDeliveryLat(), event.getDeliveryLng()
        );
    }
}
