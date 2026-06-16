package com.campuseats.business.delivery.listener;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.common.enums.OrderStatusEnum;
import com.campuseats.business.common.event.OrderStatusTransitionEvent;
import com.campuseats.business.delivery.domain.CeDeliveryTask;
import com.campuseats.business.delivery.mapper.CeDeliveryTaskMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单退款事件监听器
 * 监听OrderStatusTransitionEvent，当订单变为REFUNDED时取消配送任务
 */
@Component
public class OrderRefundListener {

    private static final Logger log = LoggerFactory.getLogger(OrderRefundListener.class);

    private final CeDeliveryTaskMapper deliveryTaskMapper;

    public OrderRefundListener(CeDeliveryTaskMapper deliveryTaskMapper) {
        this.deliveryTaskMapper = deliveryTaskMapper;
    }

    @EventListener
    @Transactional(rollbackFor = Exception.class)
    public void onOrderStatusTransition(OrderStatusTransitionEvent event) {
        if (event.getToStatus() != OrderStatusEnum.REFUNDED) {
            return;
        }

        Long orderId = event.getOrderId();
        log.info("订单退款，取消配送任务: orderId={}", orderId);

        List<CeDeliveryTask> activeTasks = deliveryTaskMapper.selectList(
                new LambdaQueryWrapper<CeDeliveryTask>()
                        .eq(CeDeliveryTask::getOrderId, orderId)
                        .notIn(CeDeliveryTask::getStatus, "COMPLETED", "CANCELLED")
        );

        if (activeTasks.isEmpty()) {
            log.info("订单无活跃配送任务，跳过: orderId={}", orderId);
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        for (CeDeliveryTask task : activeTasks) {
            log.info("取消配送任务: taskId={}, orderId={}, 原状态={}", task.getId(), orderId, task.getStatus());
            task.setStatus("CANCELLED");
            task.setUpdateTime(now);
            deliveryTaskMapper.updateById(task);
        }
    }
}
