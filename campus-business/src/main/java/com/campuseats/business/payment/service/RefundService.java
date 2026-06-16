package com.campuseats.business.payment.service;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.common.enums.OrderStatusEnum;
import com.campuseats.business.common.statemachine.OrderStateMachine;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.mapper.CeOrderMapper;
import com.campuseats.business.payment.domain.CeRefundRecord;
import com.campuseats.business.payment.mapper.CeRefundRecordMapper;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.uuid.IdUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 退款服务
 * refundOrder() - 学生/管理端主动退款
 * refundForMerchantReject() - 商家拒单触发退款
 */
@Service
@Slf4j
public class RefundService extends ServiceImpl<CeRefundRecordMapper, CeRefundRecord> implements IRefundService {

    private static final String REFUND_STATUS_PROCESSING = "PROCESSING";
    private static final String REFUND_STATUS_SUCCESS = "SUCCESS";

    private final CeOrderMapper orderMapper;
    private final OrderStateMachine orderStateMachine;
    private final boolean mockMode;

    public RefundService(CeOrderMapper orderMapper,
                         OrderStateMachine orderStateMachine,
                         @Value("${campus.payment.mock:true}") boolean mockMode) {
        this.orderMapper = orderMapper;
        this.orderStateMachine = orderStateMachine;
        this.mockMode = mockMode;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CeRefundRecord refundOrder(Long orderId, String reason, String operator) {
        CeOrder order = requireRefundableOrder(orderId);

        CeRefundRecord existing = findExistingRefund(orderId);
        if (existing != null) {
            return existing;
        }

        if (order.getPayAmount() == null || BigDecimal.ZERO.compareTo(order.getPayAmount()) >= 0) {
            throw new ServiceException("订单实付金额无效");
        }

        OrderStatusEnum currentStatus = OrderStatusEnum.fromCode(order.getStatus());
        orderStateMachine.transition(order.getId(), order.getOrderNo(), currentStatus, OrderStatusEnum.REFUNDED);

        Date now = new Date();
        CeRefundRecord record = buildRefundRecord(order, reason, operator, now);
        save(record);

        if (mockMode) {
            markRefundSuccess(record, operator, "MOCK-" + record.getRefundNo());
            return record;
        }

        markRefundSuccess(record, operator, "ALIPAY-" + record.getRefundNo());
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CeRefundRecord refundForMerchantReject(Long orderId, String reason, String operator) {
        CeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new ServiceException("订单不存在");
        }

        OrderStatusEnum currentStatus = OrderStatusEnum.fromCode(order.getStatus());
        if (currentStatus != OrderStatusEnum.PAID) {
            throw new ServiceException("仅已支付状态的订单可以拒单，当前状态: " + currentStatus.getDesc());
        }

        orderStateMachine.transition(order.getId(), order.getOrderNo(), currentStatus, OrderStatusEnum.REFUNDED);

        Date now = new Date();
        CeRefundRecord record = buildRefundRecord(order, reason != null ? reason : "商家拒单", operator, now);
        save(record);

        if (mockMode) {
            markRefundSuccess(record, operator, "MOCK-" + record.getRefundNo());
        } else {
            markRefundSuccess(record, operator, "ALIPAY-" + record.getRefundNo());
        }

        log.info("商家拒单退款完成: orderId={}, orderNo={}, refundNo={}",
                orderId, order.getOrderNo(), record.getRefundNo());

        return record;
    }

    private CeOrder requireRefundableOrder(Long orderId) {
        if (orderId == null) {
            throw new ServiceException("订单ID不能为空");
        }
        CeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new ServiceException("订单不存在");
        }

        OrderStatusEnum currentStatus = OrderStatusEnum.fromCode(order.getStatus());

        if (currentStatus == OrderStatusEnum.REFUNDED || currentStatus == OrderStatusEnum.CANCELLED) {
            throw new ServiceException("订单状态为[" + currentStatus.getDesc() + "]，不能退款");
        }

        if (currentStatus == OrderStatusEnum.PENDING_PAY) {
            throw new ServiceException("订单未支付，不能退款");
        }

        return order;
    }

    private CeRefundRecord findExistingRefund(Long orderId) {
        return getOne(new LambdaQueryWrapper<CeRefundRecord>()
                .eq(CeRefundRecord::getOrderId, orderId)
                .in(CeRefundRecord::getRefundStatus, REFUND_STATUS_PROCESSING, REFUND_STATUS_SUCCESS)
                .last("limit 1"), false);
    }

    private CeRefundRecord buildRefundRecord(CeOrder order, String reason, String operator, Date now) {
        return CeRefundRecord.builder()
                .orderId(order.getId())
                .orderNo(order.getOrderNo())
                .refundNo(IdUtils.fastSimpleUUID())
                .payMethod("ALIPAY")
                .refundAmount(order.getPayAmount())
                .reason(reason)
                .refundStatus(REFUND_STATUS_PROCESSING)
                .mockFlag(mockMode ? "1" : "0")
                .createBy(operator)
                .createTime(now)
                .updateBy(operator)
                .updateTime(now)
                .build();
    }

    private void markRefundSuccess(CeRefundRecord record, String operator, String outRefundNo) {
        Date now = new Date();
        record.setRefundStatus(REFUND_STATUS_SUCCESS);
        record.setOutRefundNo(outRefundNo);
        record.setUpdateBy(operator);
        record.setUpdateTime(now);
        updateById(record);
    }
}
