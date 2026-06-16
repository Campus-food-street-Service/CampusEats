package com.campuseats.business.delivery.event;

import org.springframework.context.ApplicationEvent;

/**
 * 订单出餐事件
 * 商家出餐后发布此事件，触发自动派单
 */
public class OrderReadyEvent extends ApplicationEvent {

    private final Long orderId;
    private final Double pickupLat;
    private final Double pickupLng;
    private final Double deliveryLat;
    private final Double deliveryLng;

    public OrderReadyEvent(Object source, Long orderId,
                           Double pickupLat, Double pickupLng,
                           Double deliveryLat, Double deliveryLng) {
        super(source);
        this.orderId = orderId;
        this.pickupLat = pickupLat;
        this.pickupLng = pickupLng;
        this.deliveryLat = deliveryLat;
        this.deliveryLng = deliveryLng;
    }

    public Long getOrderId() { return orderId; }
    public Double getPickupLat() { return pickupLat; }
    public Double getPickupLng() { return pickupLng; }
    public Double getDeliveryLat() { return deliveryLat; }
    public Double getDeliveryLng() { return deliveryLng; }
}
