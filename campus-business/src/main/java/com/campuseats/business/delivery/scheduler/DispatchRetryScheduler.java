package com.campuseats.business.delivery.scheduler;

import com.campuseats.business.delivery.service.DispatchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 派单重试定时任务
 *
 * 每30秒扫描一次所有PENDING状态的配送任务，尝试重新分配骑手。
 * 当有骑手上线或完成配送释放负载后，待分配订单可被此任务拾取并成功分配。
 */
@Component
public class DispatchRetryScheduler {

    private static final Logger log = LoggerFactory.getLogger(DispatchRetryScheduler.class);

    private final DispatchService dispatchService;

    public DispatchRetryScheduler(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    /**
     * 每30秒重试一次待分配任务
     */
    @Scheduled(fixedDelay = 30000)
    public void retryDispatch() {
        log.debug("定时派单重试开始...");
        int assigned = dispatchService.retryPendingTasks();
        if (assigned > 0) {
            log.info("定时派单重试: 本次成功分配{}单", assigned);
        }
    }
}
