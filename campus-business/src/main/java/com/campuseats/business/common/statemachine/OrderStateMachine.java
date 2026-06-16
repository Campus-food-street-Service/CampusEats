package com.campuseats.business.common.statemachine;

import com.campuseats.business.common.enums.OrderStatusEnum;
import com.campuseats.business.common.event.OrderStatusTransitionEvent;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.order.mapper.CeOrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderStateMachine {

    private static final Map<OrderStatusEnum, Set<OrderStatusEnum>> TRANSITIONS = new EnumMap<>(OrderStatusEnum.class);

    static {
        TRANSITIONS.put(OrderStatusEnum.PENDING_PAY, EnumSet.of(
                OrderStatusEnum.PAID,
                OrderStatusEnum.CANCELLED
        ));
        TRANSITIONS.put(OrderStatusEnum.PAID, EnumSet.of(
                OrderStatusEnum.ACCEPTED,
                OrderStatusEnum.CANCELLED,
                OrderStatusEnum.REFUNDED
        ));
        TRANSITIONS.put(OrderStatusEnum.ACCEPTED, EnumSet.of(
                OrderStatusEnum.DELIVERING,
                OrderStatusEnum.REFUNDED
        ));
        TRANSITIONS.put(OrderStatusEnum.DELIVERING, EnumSet.of(
                OrderStatusEnum.COMPLETED,
                OrderStatusEnum.REFUNDED
        ));
        TRANSITIONS.put(OrderStatusEnum.COMPLETED, EnumSet.of(
                OrderStatusEnum.REFUNDED
        ));
        TRANSITIONS.put(OrderStatusEnum.CANCELLED, EnumSet.noneOf(OrderStatusEnum.class));
        TRANSITIONS.put(OrderStatusEnum.REFUNDED, EnumSet.noneOf(OrderStatusEnum.class));
    }

    private final CeOrderMapper orderRepository;
    private final ApplicationEventPublisher eventPublisher;

    public void validateTransition(OrderStatusEnum from, OrderStatusEnum to) {
        Set<OrderStatusEnum> allowed = TRANSITIONS.get(from);
        if (allowed == null || !allowed.contains(to)) {
            throw new BusinessException(
                    "订单状态不允许从 [" + from.getDesc() + "] 转换为 [" + to.getDesc() + "]");
        }
    }

    @Transactional
    public void transition(Long orderId, String orderNo, OrderStatusEnum fromStatus, OrderStatusEnum toStatus) {
        validateTransition(fromStatus, toStatus);

        int updated = orderRepository.updateStatusWithOptimisticLock(
                orderId, fromStatus.getCode(), toStatus.getCode());

        if (updated == 0) {
            throw new BusinessException(
                    "订单状态变更失败，订单当前状态可能已变更（" + fromStatus.getDesc() + " → " + toStatus.getDesc() + "）");
        }

        updateTimeFields(orderId, toStatus);

        log.info("订单 [{}] 状态变更: {} -> {}", orderNo, fromStatus.getDesc(), toStatus.getDesc());

        eventPublisher.publishEvent(
                new OrderStatusTransitionEvent(this, orderId, orderNo, fromStatus, toStatus));
    }

    private void updateTimeFields(Long orderId, OrderStatusEnum toStatus) {
        LocalDateTime now = LocalDateTime.now();
        switch (toStatus) {
            case PAID -> orderRepository.updatePayTime(orderId, now);
            case ACCEPTED -> orderRepository.updateAcceptTime(orderId, now);
            case COMPLETED -> orderRepository.updateCompleteTime(orderId, now);
            case CANCELLED -> orderRepository.updateCancelTime(orderId, now);
            default -> { }
        }
    }
}
