package com.campuseats.business.common.event;

import com.campuseats.business.common.enums.OrderStatusEnum;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class OrderStatusTransitionEvent extends ApplicationEvent {

    private final Long orderId;
    private final String orderNo;
    private final OrderStatusEnum fromStatus;
    private final OrderStatusEnum toStatus;

    public OrderStatusTransitionEvent(Object source, Long orderId, String orderNo,
                                      OrderStatusEnum fromStatus, OrderStatusEnum toStatus) {
        super(source);
        this.orderId = orderId;
        this.orderNo = orderNo;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
    }
}
