package com.campuseats.business.order.scheduler;

import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.service.CeOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderAutoCancelScheduler {

    private final CeOrderService orderService;

    @Scheduled(fixedRate = 60000)
    public void cancelExpiredOrders() {
        List<CeOrder> expiredOrders = orderService.findExpiredPendingOrders();
        if (expiredOrders.isEmpty()) {
            return;
        }

        log.info("发现{}个超时未支付订单，开始自动取消", expiredOrders.size());
        int cancelled = 0;
        for (CeOrder order : expiredOrders) {
            try {
                if (orderService.cancelExpiredOrder(order.getId())) {
                    cancelled++;
                }
            } catch (Exception e) {
                log.error("自动取消订单[{}]失败", order.getOrderNo(), e);
            }
        }
        log.info("自动取消完成，成功{}个，跳过{}个", cancelled, expiredOrders.size() - cancelled);
    }
}
