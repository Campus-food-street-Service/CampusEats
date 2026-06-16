package com.campuseats.business.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campuseats.business.order.domain.CeOrder;

public interface ICeOrderService extends IService<CeOrder> {

    boolean confirmReceipt(Long orderId, Long userId);

    int autoCompleteDeliveredOrders();
}
