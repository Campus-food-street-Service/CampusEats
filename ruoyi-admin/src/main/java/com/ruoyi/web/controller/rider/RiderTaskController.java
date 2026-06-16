package com.ruoyi.web.controller.rider;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.delivery.domain.CeDeliveryRider;
import com.campuseats.business.delivery.domain.CeDeliveryTask;
import com.campuseats.business.delivery.service.DeliveryTaskService;
import com.campuseats.business.delivery.service.RiderService;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.service.CeOrderService;
import com.campuseats.business.rider.domain.CeRider;
import com.campuseats.business.rider.service.CeRiderService;
import com.campuseats.business.shop.domain.CeShop;
import com.campuseats.business.shop.service.CeShopService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rider")
public class RiderTaskController extends BaseController {

    @Autowired
    private DeliveryTaskService deliveryTaskService;

    @Autowired
    private CeRiderService ceRiderService;

    @Autowired
    private RiderService riderService;

    @Autowired
    private CeOrderService orderService;

    @Autowired
    private CeShopService shopService;

    /**
     * 获取当前骑手的 delivery_rider_id
     */
    private Long getDeliveryRiderId() {
        Long userId = SecurityUtils.getUserId();
        CeRider rider = ceRiderService.getOne(
                new LambdaQueryWrapper<CeRider>().eq(CeRider::getUserId, userId).last("LIMIT 1"));
        if (rider == null) {
            throw new RuntimeException("骑手信息不存在");
        }
        CeDeliveryRider deliveryRider = riderService.getOne(
                new LambdaQueryWrapper<CeDeliveryRider>().eq(CeDeliveryRider::getPhone, rider.getPhone()).last("LIMIT 1"));
        if (deliveryRider == null) {
            throw new RuntimeException("骑手未激活配送服务");
        }
        return deliveryRider.getId();
    }

    @GetMapping("/tasks")
    public AjaxResult myTasks(@RequestParam(required = false) String status) {
        Long deliveryRiderId = getDeliveryRiderId();
        LambdaQueryWrapper<CeDeliveryTask> qw = new LambdaQueryWrapper<CeDeliveryTask>()
                .eq(CeDeliveryTask::getRiderId, deliveryRiderId)
                .orderByDesc(CeDeliveryTask::getCreateTime);
        if (status != null && !status.isEmpty()) {
            qw.eq(CeDeliveryTask::getStatus, status);
        }
        List<CeDeliveryTask> tasks = deliveryTaskService.list(qw);

        // 补充订单和店铺信息
        Set<Long> orderIds = tasks.stream().map(CeDeliveryTask::getOrderId).collect(Collectors.toSet());
        Map<Long, CeOrder> orderMap = orderIds.isEmpty() ? Map.of() :
                orderService.listByIds(orderIds).stream().collect(Collectors.toMap(CeOrder::getId, o -> o));

        Set<Long> shopIds = orderMap.values().stream().map(CeOrder::getShopId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, CeShop> shopMap = shopIds.isEmpty() ? Map.of() :
                shopService.listByIds(shopIds).stream().collect(Collectors.toMap(CeShop::getId, s -> s));

        List<Map<String, Object>> result = new ArrayList<>();
        for (CeDeliveryTask task : tasks) {
            Map<String, Object> item = new HashMap<>();
            item.put("taskId", task.getId());
            item.put("orderId", task.getOrderId());
            item.put("status", task.getStatus());
            item.put("assignedTime", task.getAssignedTime());
            item.put("completedTime", task.getCompletedTime());

            CeOrder order = orderMap.get(task.getOrderId());
            if (order != null) {
                item.put("orderNo", order.getOrderNo());
                item.put("contactName", order.getContactName());
                item.put("contactPhone", order.getContactPhone());
                item.put("deliveryAddress", order.getDeliveryAddress());
                item.put("payAmount", order.getPayAmount());
                CeShop shop = shopMap.get(order.getShopId());
                item.put("shopName", shop != null ? shop.getName() : "未知店铺");
                item.put("shopAddress", shop != null ? shop.getAddress() : "");
            }
            result.add(item);
        }
        return success(result);
    }

    @PutMapping("/task/{taskId}/pickup")
    public AjaxResult pickup(@PathVariable Long taskId) {
        validateTaskOwnership(taskId);
        deliveryTaskService.pickup(taskId, SecurityUtils.getUserId());
        return success("已取餐");
    }

    @PutMapping("/task/{taskId}/start")
    public AjaxResult startDelivery(@PathVariable Long taskId) {
        validateTaskOwnership(taskId);
        deliveryTaskService.startDelivery(taskId, SecurityUtils.getUserId());
        return success("开始配送");
    }

    @PutMapping("/task/{taskId}/complete")
    public AjaxResult complete(@PathVariable Long taskId) {
        validateTaskOwnership(taskId);
        deliveryTaskService.complete(taskId, SecurityUtils.getUserId());
        return success("已送达");
    }

    private void validateTaskOwnership(Long taskId) {
        Long deliveryRiderId = getDeliveryRiderId();
        CeDeliveryTask task = deliveryTaskService.getById(taskId);
        if (task == null || !deliveryRiderId.equals(task.getRiderId())) {
            throw new RuntimeException("任务不存在或不属于您");
        }
    }
}
