package com.campuseats.business.delivery.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.delivery.domain.CeDeliveryRider;
import com.campuseats.business.delivery.domain.CeDeliveryTask;
import com.campuseats.business.delivery.mapper.CeDeliveryTaskMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class DeliveryTaskService extends ServiceImpl<CeDeliveryTaskMapper, CeDeliveryTask>
        implements ICeDeliveryTaskService {

    @Autowired
    private RiderService riderService;

    public List<CeDeliveryTask> getPendingTasks() {
        return baseMapper.selectPendingTasks();
    }

    public void assignTask(Long taskId, Long riderId) {
        baseMapper.updateTaskAssignment(taskId, "ASSIGNED", riderId, LocalDateTime.now());
    }

    public CeDeliveryTask createPendingTask(Long orderId, Double pickupLat, Double pickupLng,
                                             Double deliveryLat, Double deliveryLng) {
        CeDeliveryTask task = new CeDeliveryTask();
        task.setOrderId(orderId);
        task.setStatus("PENDING");
        task.setPickupLat(pickupLat);
        task.setPickupLng(pickupLng);
        task.setDeliveryLat(deliveryLat);
        task.setDeliveryLng(deliveryLng);
        task.setCreateTime(LocalDateTime.now());
        save(task);
        return task;
    }

    @Override
    public CeDeliveryTask dispatch(Long orderId, Long operatorId) {
        return createPendingTask(orderId, 0.0, 0.0, 0.0, 0.0);
    }

    @Override
    public CeDeliveryTask pickup(Long taskId, Long operatorId) {
        CeDeliveryTask task = getById(taskId);
        if (task != null) {
            task.setStatus("PICKING");
            updateById(task);
        }
        return task;
    }

    @Override
    public CeDeliveryTask startDelivery(Long taskId, Long operatorId) {
        CeDeliveryTask task = getById(taskId);
        if (task != null) {
            task.setStatus("DELIVERING");
            updateById(task);
        }
        return task;
    }

    @Autowired
    private com.campuseats.business.common.statemachine.OrderStateMachine orderStateMachine;

    @Autowired
    private com.campuseats.business.order.service.CeOrderService ceOrderService;

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public CeDeliveryTask complete(Long taskId, Long operatorId) {
        CeDeliveryTask task = getById(taskId);
        if (task != null) {
            task.setStatus("COMPLETED");
            task.setCompletedTime(LocalDateTime.now());
            updateById(task);
            releaseRider(task.getRiderId());

            // 骑手送达同步完成订单
            try {
                com.campuseats.business.order.domain.CeOrder order = ceOrderService.getById(task.getOrderId());
                if (order != null && "3".equals(order.getStatus())) {
                    orderStateMachine.transition(order.getId(), order.getOrderNo(),
                            com.campuseats.business.common.enums.OrderStatusEnum.DELIVERING,
                            com.campuseats.business.common.enums.OrderStatusEnum.COMPLETED);
                }
            } catch (Exception e) {
                log.warn("骑手送达同步完成订单失败: taskId={}, orderId={}", taskId, task.getOrderId(), e);
            }
        }
        return task;
    }

    private void releaseRider(Long riderId) {
        if (riderId == null) return;
        CeDeliveryRider rider = riderService.getById(riderId);
        if (rider != null) {
            rider.setStatus("ONLINE");
            int currentLoad = rider.getCurrentLoad() != null ? rider.getCurrentLoad() : 0;
            rider.setCurrentLoad(Math.max(currentLoad - 1, 0));
            riderService.updateById(rider);
        }
    }

    @Override
    public CeDeliveryTask getByOrderId(Long orderId) {
        return getOne(new LambdaQueryWrapper<CeDeliveryTask>()
                .eq(CeDeliveryTask::getOrderId, orderId)
                .orderByDesc(CeDeliveryTask::getCreateTime)
                .last("LIMIT 1"));
    }

    @Override
    public Map<String, Object> buildTrackPayload(CeDeliveryTask task) {
        Map<String, Object> payload = new HashMap<>();
        if (task != null) {
            payload.put("taskId", task.getId());
            payload.put("orderId", task.getOrderId());
            payload.put("status", task.getStatus());
            payload.put("riderId", task.getRiderId());
            payload.put("pickupLat", task.getPickupLat());
            payload.put("pickupLng", task.getPickupLng());
            payload.put("deliveryLat", task.getDeliveryLat());
            payload.put("deliveryLng", task.getDeliveryLng());
            payload.put("distance", task.getDistance());

            if (task.getRiderId() != null) {
                CeDeliveryRider rider = riderService.getById(task.getRiderId());
                if (rider != null) {
                    payload.put("riderName", rider.getRiderName());
                    payload.put("riderPhone", rider.getPhone());
                }
            }
        }
        return payload;
    }

    @Override
    public void advanceActiveTasks() {
        List<CeDeliveryTask> activeTasks = list(
                new LambdaQueryWrapper<CeDeliveryTask>()
                        .in(CeDeliveryTask::getStatus, "ASSIGNED", "PICKING", "DELIVERING")
        );
        for (CeDeliveryTask task : activeTasks) {
            String status = task.getStatus();
            if ("ASSIGNED".equals(status)) {
                task.setStatus("PICKING");
                updateById(task);
            } else if ("PICKING".equals(status)) {
                task.setStatus("DELIVERING");
                updateById(task);
            } else if ("DELIVERING".equals(status)) {
                task.setStatus("COMPLETED");
                task.setCompletedTime(LocalDateTime.now());
                updateById(task);
                releaseRider(task.getRiderId());
            }
        }
    }
}
