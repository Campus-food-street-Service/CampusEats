package com.ruoyi.web.controller.student;

import com.campuseats.business.common.enums.OrderStatusEnum;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.mapper.CeOrderMapper;
import com.campuseats.business.payment.domain.CeRefundRecord;
import com.campuseats.business.payment.domain.RefundRequest;
import com.campuseats.business.payment.service.IRefundService;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/refund")
public class StudentRefundController {

    @Autowired
    private IRefundService refundService;

    @Autowired
    private CeOrderMapper orderMapper;

    @PostMapping("/{orderId}")
    public AjaxResult refund(@PathVariable Long orderId, @RequestBody(required = false) RefundRequest request) {
        Long currentUserId = SecurityUtils.getUserId();

        CeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new ServiceException("订单不存在");
        }

        if (!order.getUserId().equals(currentUserId)) {
            throw new ServiceException("无权操作此订单");
        }

        OrderStatusEnum currentStatus = OrderStatusEnum.fromCode(order.getStatus());
        if (currentStatus == OrderStatusEnum.DELIVERING) {
            throw new ServiceException("订单配送中，无法退款");
        }

        String reason = request == null ? null : request.getReason();
        CeRefundRecord record = refundService.refundOrder(orderId, reason, "student");
        return AjaxResult.success(record);
    }
}
