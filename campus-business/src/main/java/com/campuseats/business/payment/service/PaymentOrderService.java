package com.campuseats.business.payment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.mapper.CeOrderMapper;
import com.campuseats.business.payment.domain.CePaymentOrder;
import com.campuseats.business.payment.domain.CePaymentOrderRel;
import com.campuseats.business.payment.mapper.CePaymentOrderMapper;
import com.campuseats.business.payment.mapper.CePaymentOrderRelMapper;
import com.ruoyi.common.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 支付单服务 — 多订单合并支付
 */
@Service
public class PaymentOrderService {

    private static final Logger log = LoggerFactory.getLogger(PaymentOrderService.class);

    private static final Integer STATUS_WAIT_PAY = 0;
    private static final Integer STATUS_PAID = 1;
    private static final Integer STATUS_CANCELLED = 2;

    private final CePaymentOrderMapper paymentOrderMapper;
    private final CePaymentOrderRelMapper paymentOrderRelMapper;
    private final CeOrderMapper orderMapper;

    public PaymentOrderService(CePaymentOrderMapper paymentOrderMapper,
                               CePaymentOrderRelMapper paymentOrderRelMapper,
                               CeOrderMapper orderMapper) {
        this.paymentOrderMapper = paymentOrderMapper;
        this.paymentOrderRelMapper = paymentOrderRelMapper;
        this.orderMapper = orderMapper;
    }

    /**
     * 根据订单ID列表创建合并支付单，合计金额，生成支付单号
     */
    @Transactional(rollbackFor = Exception.class)
    public CePaymentOrder createPaymentOrder(List<Long> orderIds) {
        if (CollectionUtils.isEmpty(orderIds)) {
            throw new ServiceException("订单ID列表不能为空");
        }

        List<CeOrder> orders = orderMapper.selectBatchIds(orderIds);
        if (CollectionUtils.isEmpty(orders) || orders.size() != orderIds.size()) {
            throw new ServiceException("部分订单不存在");
        }

        for (CeOrder order : orders) {
            if (!"0".equals(order.getStatus())) {
                throw new ServiceException("订单" + order.getOrderNo() + "状态不是待支付，无法合并");
            }
        }

        BigDecimal totalAmount = orders.stream()
                .map(CeOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String paymentNo = generatePaymentNo();
        LocalDateTime now = LocalDateTime.now();

        CePaymentOrder paymentOrder = new CePaymentOrder();
        paymentOrder.setPaymentNo(paymentNo);
        paymentOrder.setUserId(orders.get(0).getUserId());
        paymentOrder.setTotalAmount(totalAmount);
        paymentOrder.setStatus(STATUS_WAIT_PAY);
        paymentOrder.setExpireTime(now.plusMinutes(15));
        paymentOrder.setCreateTime(now);
        paymentOrderMapper.insert(paymentOrder);

        for (CeOrder order : orders) {
            CePaymentOrderRel rel = new CePaymentOrderRel();
            rel.setPaymentOrderId(paymentOrder.getId());
            rel.setOrderId(order.getId());
            paymentOrderRelMapper.insert(rel);
        }

        log.info("创建合并支付单成功, paymentNo={}, orderCount={}, totalAmount={}",
                paymentNo, orders.size(), totalAmount);
        return paymentOrder;
    }

    /**
     * 支付成功回调：更新支付单状态为已支付，批量更新关联订单为已支付
     */
    @Transactional(rollbackFor = Exception.class)
    public void paySuccess(String paymentNo) {
        CePaymentOrder paymentOrder = getByPaymentNo(paymentNo);
        if (paymentOrder == null) {
            throw new ServiceException("支付单不存在: " + paymentNo);
        }
        if (STATUS_PAID.equals(paymentOrder.getStatus())) {
            log.warn("支付单已支付，跳过重复回调: {}", paymentNo);
            return;
        }
        if (STATUS_CANCELLED.equals(paymentOrder.getStatus())) {
            throw new ServiceException("支付单已取消，无法支付: " + paymentNo);
        }

        LocalDateTime now = LocalDateTime.now();

        LambdaUpdateWrapper<CePaymentOrder> poWrapper = new LambdaUpdateWrapper<>();
        poWrapper.eq(CePaymentOrder::getPaymentNo, paymentNo)
                .set(CePaymentOrder::getStatus, STATUS_PAID)
                .set(CePaymentOrder::getPayTime, now);
        paymentOrderMapper.update(null, poWrapper);

        List<CePaymentOrderRel> rels = getRelsByPaymentOrderId(paymentOrder.getId());
        List<Long> orderIds = rels.stream().map(CePaymentOrderRel::getOrderId).collect(Collectors.toList());

        LambdaUpdateWrapper<CeOrder> orderWrapper = new LambdaUpdateWrapper<>();
        orderWrapper.in(CeOrder::getId, orderIds)
                .set(CeOrder::getStatus, "1")
                .set(CeOrder::getPayTime, now);
        orderMapper.update(null, orderWrapper);

        log.info("合并支付成功, paymentNo={}, affectedOrders={}", paymentNo, orderIds.size());
    }

    /**
     * 取消支付单：取消支付单 + 取消所有关联订单
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelPaymentOrder(String paymentNo) {
        CePaymentOrder paymentOrder = getByPaymentNo(paymentNo);
        if (paymentOrder == null) {
            throw new ServiceException("支付单不存在: " + paymentNo);
        }
        if (STATUS_CANCELLED.equals(paymentOrder.getStatus())) {
            log.warn("支付单已取消，跳过重复取消: {}", paymentNo);
            return;
        }
        if (STATUS_PAID.equals(paymentOrder.getStatus())) {
            throw new ServiceException("支付单已支付，无法取消: " + paymentNo);
        }

        LocalDateTime now = LocalDateTime.now();

        LambdaUpdateWrapper<CePaymentOrder> poWrapper = new LambdaUpdateWrapper<>();
        poWrapper.eq(CePaymentOrder::getPaymentNo, paymentNo)
                .set(CePaymentOrder::getStatus, STATUS_CANCELLED);
        paymentOrderMapper.update(null, poWrapper);

        List<CePaymentOrderRel> rels = getRelsByPaymentOrderId(paymentOrder.getId());
        List<Long> orderIds = rels.stream().map(CePaymentOrderRel::getOrderId).collect(Collectors.toList());

        LambdaUpdateWrapper<CeOrder> orderWrapper = new LambdaUpdateWrapper<>();
        orderWrapper.in(CeOrder::getId, orderIds)
                .set(CeOrder::getStatus, "5")
                .set(CeOrder::getCancelTime, now);
        orderMapper.update(null, orderWrapper);

        log.info("取消合并支付单成功, paymentNo={}, affectedOrders={}", paymentNo, orderIds.size());
    }

    private CePaymentOrder getByPaymentNo(String paymentNo) {
        LambdaQueryWrapper<CePaymentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CePaymentOrder::getPaymentNo, paymentNo);
        return paymentOrderMapper.selectOne(wrapper);
    }

    private List<CePaymentOrderRel> getRelsByPaymentOrderId(Long paymentOrderId) {
        LambdaQueryWrapper<CePaymentOrderRel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CePaymentOrderRel::getPaymentOrderId, paymentOrderId);
        return paymentOrderRelMapper.selectList(wrapper);
    }

    private String generatePaymentNo() {
        long timestamp = System.currentTimeMillis();
        int random = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "PAY" + timestamp + random;
    }
}
