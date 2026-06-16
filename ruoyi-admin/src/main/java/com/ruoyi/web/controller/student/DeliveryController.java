package com.ruoyi.web.controller.student;

import java.util.Map;

import com.campuseats.business.delivery.domain.CeDeliveryTask;
import com.campuseats.business.delivery.service.DeliveryTrackBroadcaster;
import com.campuseats.business.delivery.service.ICeDeliveryTaskService;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/delivery")
public class DeliveryController {

    @Autowired
    private ICeDeliveryTaskService deliveryTaskService;

    @Autowired(required = false)
    private DeliveryTrackBroadcaster deliveryTrackBroadcaster;

    @PostMapping("/dispatch")
    public AjaxResult dispatch(@RequestBody Map<String, Long> params) {
        CeDeliveryTask task = deliveryTaskService.dispatch(params.get("orderId"), SecurityUtils.getUserId());
        broadcastIfNeeded(task);
        return AjaxResult.success(task);
    }

    @GetMapping("/track/{orderId}")
    public AjaxResult track(@PathVariable Long orderId) {
        CeDeliveryTask task = deliveryTaskService.getByOrderId(orderId);
        if (task == null) {
            return AjaxResult.error("配送任务不存在");
        }
        return AjaxResult.success(deliveryTaskService.buildTrackPayload(task));
    }

    @PutMapping("/{taskId}/pickup")
    public AjaxResult pickup(@PathVariable Long taskId) {
        CeDeliveryTask task = deliveryTaskService.pickup(taskId, SecurityUtils.getUserId());
        broadcastIfNeeded(task);
        return AjaxResult.success(task);
    }

    @PutMapping("/{taskId}/start")
    public AjaxResult startDelivery(@PathVariable Long taskId) {
        CeDeliveryTask task = deliveryTaskService.startDelivery(taskId, SecurityUtils.getUserId());
        broadcastIfNeeded(task);
        return AjaxResult.success(task);
    }

    @PutMapping("/{taskId}/complete")
    public AjaxResult complete(@PathVariable Long taskId) {
        CeDeliveryTask task = deliveryTaskService.complete(taskId, SecurityUtils.getUserId());
        broadcastIfNeeded(task);
        return AjaxResult.success(task);
    }

    private void broadcastIfNeeded(CeDeliveryTask task) {
        if (deliveryTrackBroadcaster != null && task != null) {
            deliveryTrackBroadcaster.broadcast(task);
        }
    }
}
