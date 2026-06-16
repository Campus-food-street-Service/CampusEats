package com.campuseats.business.delivery.service;

import com.campuseats.business.delivery.domain.CeDeliveryRider;
import com.campuseats.business.delivery.domain.CeDeliveryTask;
import com.campuseats.business.delivery.util.HaversineUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/**
 * 智能派单服务
 *
 * 基于骑手距离(Haversine公式)和当前负载进行最优骑手分配。
 * 评分公式: score = DISTANCE_WEIGHT * 归一化距离 + LOAD_WEIGHT * 归一化负载
 * 距离权重更高(0.6)，优先选择最近骑手; 负载权重(0.4)保证骑手间公平分配。
 */
@Service
public class DispatchService {

    private static final Logger log = LoggerFactory.getLogger(DispatchService.class);

    /** 距离权重: 距离在派单评分中的占比 */
    private static final double DISTANCE_WEIGHT = 0.6;

    /** 负载权重: 骑手负载在派单评分中的占比 */
    private static final double LOAD_WEIGHT = 0.4;

    /** 校区内最大合理配送距离(km)，用于归一化距离评分 */
    private static final double MAX_REASONABLE_DISTANCE_KM = 5.0;

    private final RiderService riderService;
    private final DeliveryTaskService deliveryTaskService;

    public DispatchService(RiderService riderService,
                           DeliveryTaskService deliveryTaskService) {
        this.riderService = riderService;
        this.deliveryTaskService = deliveryTaskService;
    }

    /**
     * 为指定任务执行派单
     *
     * @param taskId 待分配的配送任务ID
     * @return true-分配成功, false-暂无可用骑手(任务保持PENDING)
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean dispatch(Long taskId) {
        CeDeliveryTask task = deliveryTaskService.getById(taskId);
        if (task == null) {
            log.warn("派单失败: 任务不存在, taskId={}", taskId);
            return false;
        }

        if (!"PENDING".equals(task.getStatus())) {
            log.info("任务非待分配状态, 跳过派单: taskId={}, status={}", taskId, task.getStatus());
            return false;
        }

        List<CeDeliveryRider> availableRiders = riderService.getAvailableRiders();
        if (availableRiders.isEmpty()) {
            log.info("无可用骑手, 任务保持待分配: taskId={} (不阻塞订单流程)", taskId);
            return false;
        }

        CeDeliveryRider bestRider = selectBestRider(task, availableRiders);
        if (bestRider == null) {
            log.warn("未找到合适的骑手, 任务保持待分配: taskId={}", taskId);
            return false;
        }

        assignRider(taskId, bestRider);
        log.info("派单成功: taskId={}, riderId={}, rider={}, distance={:.2f}km, load={}/{}",
                taskId, bestRider.getId(), bestRider.getRiderName(),
                calculateRiderDistance(task, bestRider),
                bestRider.getCurrentLoad() + 1, bestRider.getMaxLoad());

        return true;
    }

    /**
     * 批量重试所有待分配任务 (由定时任务调用)
     *
     * @return 成功分配的订单数
     */
    @Transactional(rollbackFor = Exception.class)
    public int retryPendingTasks() {
        List<CeDeliveryTask> pendingTasks = deliveryTaskService.getPendingTasks();
        if (pendingTasks.isEmpty()) {
            return 0;
        }

        log.info("定时重试派单: 发现{}个待分配任务", pendingTasks.size());

        int successCount = 0;
        for (CeDeliveryTask task : pendingTasks) {
            if (dispatch(task.getId())) {
                successCount++;
            }
        }

        log.info("定时重试派单完成: 成功{}个, 剩余{}个待分配",
                successCount, pendingTasks.size() - successCount);

        return successCount;
    }

    /**
     * 选择最优骑手
     *
     * 综合考虑:
     * 1. 骑手到取货点的距离 (Haversine公式)
     * 2. 骑手当前负载 (已接单数/最大接单数)
     *
     * @param task   待分配任务
     * @param riders 可用骑手列表
     * @return 最优骑手 (最近且最闲)
     */
    private CeDeliveryRider selectBestRider(CeDeliveryTask task, List<CeDeliveryRider> riders) {
        return riders.stream()
                .min(Comparator.comparingDouble(rider -> calculateScore(task, rider)))
                .orElse(null);
    }

    /**
     * 计算骑手的综合评分 (分数越低越优)
     *
     * 评分 = DISTANCE_WEIGHT * 归一化距离 + LOAD_WEIGHT * 归一化负载
     */
    private double calculateScore(CeDeliveryTask task, CeDeliveryRider rider) {
        double distance = calculateRiderDistance(task, rider);

        double normalizedDistance = Math.min(distance / MAX_REASONABLE_DISTANCE_KM, 1.0);

        int maxLoad = rider.getMaxLoad() != null && rider.getMaxLoad() > 0
                ? rider.getMaxLoad() : 5;
        int currentLoad = rider.getCurrentLoad() != null ? rider.getCurrentLoad() : 0;
        double normalizedLoad = (double) currentLoad / maxLoad;

        return DISTANCE_WEIGHT * normalizedDistance + LOAD_WEIGHT * normalizedLoad;
    }

    /**
     * 计算骑手到任务取货点的直线距离 (Haversine公式)
     */
    private double calculateRiderDistance(CeDeliveryTask task, CeDeliveryRider rider) {
        Double riderLat = rider.getLatitude() != null ? rider.getLatitude() : 0.0;
        Double riderLng = rider.getLongitude() != null ? rider.getLongitude() : 0.0;
        Double pickupLat = task.getPickupLat() != null ? task.getPickupLat() : 0.0;
        Double pickupLng = task.getPickupLng() != null ? task.getPickupLng() : 0.0;
        return HaversineUtil.calculate(riderLat, riderLng, pickupLat, pickupLng);
    }

    /**
     * 执行骑手分配: 更新任务状态 + 增加骑手负载
     */
    private void assignRider(Long taskId, CeDeliveryRider rider) {
        deliveryTaskService.assignTask(taskId, rider.getId());
        riderService.incrementLoad(rider.getId());
    }

    /**
     * 出餐后自动触发派单
     *
     * @param orderId    订单ID
     * @param pickupLat  取货点纬度(店铺位置)
     * @param pickupLng  取货点经度(店铺位置)
     * @param deliveryLat 送货点纬度(用户地址)
     * @param deliveryLng 送货点经度(用户地址)
     * @return 创建的配送任务
     */
    @Transactional(rollbackFor = Exception.class)
    public CeDeliveryTask onOrderReady(Long orderId, Double pickupLat, Double pickupLng,
                                        Double deliveryLat, Double deliveryLng) {
        CeDeliveryTask task = deliveryTaskService.createPendingTask(
                orderId, pickupLat, pickupLng, deliveryLat, deliveryLng);

        dispatch(task.getId());

        return task;
    }
}
