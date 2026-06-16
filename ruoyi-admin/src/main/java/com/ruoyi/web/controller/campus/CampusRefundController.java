package com.ruoyi.web.controller.campus;

import java.util.Map;

import com.campuseats.business.payment.domain.CeRefundRecord;
import com.campuseats.business.payment.service.IRefundService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/campus/refund")
public class CampusRefundController extends BaseController {

    private final IRefundService refundService;

    public CampusRefundController(IRefundService refundService) {
        this.refundService = refundService;
    }

    @PreAuthorize("@ss.hasPermi('campus:refund:edit')")
    @PostMapping("/{orderId}")
    public AjaxResult refund(@PathVariable Long orderId, @RequestBody(required = false) Map<String, String> params) {
        String reason = params == null ? null : params.get("reason");
        CeRefundRecord record = refundService.refundOrder(orderId, reason, getUsername());
        return AjaxResult.success(record);
    }
}
