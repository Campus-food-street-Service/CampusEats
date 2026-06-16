package com.campuseats.business.delivery.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.delivery.domain.CeDeliveryRider;
import com.campuseats.business.delivery.domain.CeDeliveryTask;
import com.campuseats.business.delivery.service.DeliveryTaskService;
import com.campuseats.business.delivery.service.RiderService;
import com.campuseats.business.delivery.ws.DeliveryWebSocketHandler;
import com.campuseats.business.delivery.util.HaversineUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 配送位置模拟器：定时推送骑手位置 (线性插值)
 *
 * 每10秒扫描所有DELIVERING状态的配送任务，计算骑手当前位置并推送给前端。
 * 使用线性插值模拟骑手从取货点向送货点移动。
 * 到达目的地后自动完成配送并释放骑手。
 */
@Component
public class DeliveryLocationSimulator {

    private static final Logger log = LoggerFactory.getLogger(DeliveryLocationSimulator.class);

    /** 模拟配送速度 (m/s)，约18km/h */
    private static final double SPEED_MPS = 5.0;

    /** taskId -> deliveryStartTimeMillis */
    private final ConcurrentHashMap<Long, Long> deliveryStartTimes = new ConcurrentHashMap<>();

    private final DeliveryTaskService deliveryTaskService;
    private final RiderService riderService;
    private final DeliveryWebSocketHandler webSocketHandler;

    public DeliveryLocationSimulator(DeliveryTaskService deliveryTaskService,
                                      RiderService riderService,
                                      DeliveryWebSocketHandler webSocketHandler) {
        this.deliveryTaskService = deliveryTaskService;
        this.riderService = riderService;
        this.webSocketHandler = webSocketHandler;
    }

    @Scheduled(fixedRate = 10000)
    public void simulatePositionUpdates() {
        List<CeDeliveryTask> deliveringTasks = deliveryTaskService.list(
                new LambdaQueryWrapper<CeDeliveryTask>().eq(CeDeliveryTask::getStatus, "DELIVERING"));

        log.debug("配送位置模拟: 发现{}个配送中任务", deliveringTasks.size());

        for (CeDeliveryTask task : deliveringTasks) {
            try {
                simulateTask(task);
            } catch (Exception e) {
                log.error("模拟配送位置异常: taskId={}, error={}", task.getId(), e.getMessage());
            }
        }
    }

    private void simulateTask(CeDeliveryTask task) {
        Long taskId = task.getId();
        long now = System.currentTimeMillis();

        Long startTime = deliveryStartTimes.computeIfAbsent(taskId, k -> now);

        double totalDistanceM = HaversineUtil.calculate(
                task.getPickupLat(), task.getPickupLng(),
                task.getDeliveryLat(), task.getDeliveryLng()) * 1000.0;

        double totalTimeSec = totalDistanceM / SPEED_MPS;
        if (totalTimeSec < 10) {
            totalTimeSec = 10;
        }

        double elapsedSec = (now - startTime) / 1000.0;
        double progress = elapsedSec / totalTimeSec;

        if (progress >= 1.0) {
            completeDelivery(task);
        } else {
            double lat = task.getPickupLat() + progress * (task.getDeliveryLat() - task.getPickupLat());
            double lng = task.getPickupLng() + progress * (task.getDeliveryLng() - task.getPickupLng());

            double remainingSec = totalTimeSec - elapsedSec;
            int remainingMinutes = (int) Math.ceil(remainingSec / 60.0);
            String estimatedArrival = LocalDateTime.now()
                    .plusMinutes(remainingMinutes)
                    .format(DateTimeFormatter.ofPattern("HH:mm"));

            String statusFrontend = mapStatus(task.getStatus());

            Map<String, Object> payload = new HashMap<>();
            payload.put("type", "position");
            payload.put("latitude", lat);
            payload.put("longitude", lng);
            payload.put("status", statusFrontend);
            payload.put("estimatedArrival", estimatedArrival);
            payload.put("distance", formatDistance(totalDistanceM * (1.0 - progress)));

            CeDeliveryRider rider = null;
            if (task.getRiderId() != null) {
                rider = riderService.getById(task.getRiderId());
            }
            if (rider != null) {
                Map<String, Object> riderInfo = new HashMap<>();
                riderInfo.put("name", rider.getRiderName());
                riderInfo.put("phone", rider.getPhone());
                payload.put("rider", riderInfo);
            }

            webSocketHandler.broadcast(task.getOrderId(), com.alibaba.fastjson2.JSON.toJSONString(payload));
        }
    }

    private void completeDelivery(CeDeliveryTask task) {
        log.info("配送完成: taskId={}, orderId={}", task.getId(), task.getOrderId());

        task.setStatus("COMPLETED");
        task.setCompletedTime(LocalDateTime.now());
        deliveryTaskService.updateById(task);

        if (task.getRiderId() != null) {
            riderService.decrementLoad(task.getRiderId());
        }

        deliveryStartTimes.remove(task.getId());

        String statusFrontend = mapStatus("COMPLETED");
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "position");
        payload.put("latitude", task.getDeliveryLat());
        payload.put("longitude", task.getDeliveryLng());
        payload.put("status", statusFrontend);
        payload.put("distance", "0m");

        CeDeliveryRider rider = null;
        if (task.getRiderId() != null) {
            rider = riderService.getById(task.getRiderId());
        }
        if (rider != null) {
            Map<String, Object> riderInfo = new HashMap<>();
            riderInfo.put("name", rider.getRiderName());
            riderInfo.put("phone", rider.getPhone());
            payload.put("rider", riderInfo);
        }

        webSocketHandler.broadcast(task.getOrderId(), com.alibaba.fastjson2.JSON.toJSONString(payload));
    }

    private String mapStatus(String dbStatus) {
        if (dbStatus == null) return "pending";
        switch (dbStatus) {
            case "PENDING": return "pending";
            case "ASSIGNED": return "accepted";
            case "PICKING": return "picked_up";
            case "DELIVERING": return "delivering";
            case "COMPLETED": return "completed";
            default: return "pending";
        }
    }

    private String formatDistance(double meters) {
        if (meters < 1000) {
            return (int) meters + "m";
        }
        return String.format("%.1fkm", meters / 1000.0);
    }
}
