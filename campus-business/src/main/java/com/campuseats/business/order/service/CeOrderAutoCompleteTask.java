package com.campuseats.business.order.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CeOrderAutoCompleteTask {

    private static final Logger log = LoggerFactory.getLogger(CeOrderAutoCompleteTask.class);

    private final ICeOrderService orderService;

    public CeOrderAutoCompleteTask(ICeOrderService orderService) {
        this.orderService = orderService;
    }

    @Scheduled(cron = "0 */10 * * * ?")
    public void autoCompleteDeliveredOrders() {
        int completed = orderService.autoCompleteDeliveredOrders();
        if (completed > 0) {
            log.info("Auto completed {} delivered CampusEats orders", completed);
        }
    }
}
