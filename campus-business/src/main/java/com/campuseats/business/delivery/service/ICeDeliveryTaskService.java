package com.campuseats.business.delivery.service;

import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campuseats.business.delivery.domain.CeDeliveryTask;

public interface ICeDeliveryTaskService extends IService<CeDeliveryTask> {

    CeDeliveryTask dispatch(Long orderId, Long operatorId);

    CeDeliveryTask pickup(Long taskId, Long operatorId);

    CeDeliveryTask startDelivery(Long taskId, Long operatorId);

    CeDeliveryTask complete(Long taskId, Long operatorId);

    CeDeliveryTask getByOrderId(Long orderId);

    Map<String, Object> buildTrackPayload(CeDeliveryTask task);

    void advanceActiveTasks();
}
