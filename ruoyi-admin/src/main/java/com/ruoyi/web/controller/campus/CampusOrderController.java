package com.ruoyi.web.controller.campus;

import com.campuseats.business.common.dto.OrderListResponse;
import com.campuseats.business.common.dto.OrderResponse;
import com.campuseats.business.order.service.CeOrderService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/campus/order")
public class CampusOrderController extends BaseController {

    @Autowired
    private CeOrderService orderService;

    @PreAuthorize("@ss.hasPermi('campus:order:list')")
    @GetMapping("/list")
    public TableDataInfo list(
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long shopId,
            @RequestParam(required = false) String beginTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        LocalDateTime start = null;
        LocalDateTime end = null;
        if (beginTime != null && !beginTime.isEmpty()) {
            start = LocalDate.parse(beginTime, DateTimeFormatter.ISO_LOCAL_DATE).atStartOfDay();
        }
        if (endTime != null && !endTime.isEmpty()) {
            end = LocalDate.parse(endTime, DateTimeFormatter.ISO_LOCAL_DATE).atTime(LocalTime.MAX);
        }

        OrderListResponse result = orderService.listAdminOrders(
                (status != null && !status.isEmpty()) ? status : null,
                shopId, orderNo, start, end, pageNum, pageSize);

        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(200);
        rspData.setMsg("查询成功");
        rspData.setRows(result.getRecords());
        rspData.setTotal(result.getTotal());
        return rspData;
    }

    @PreAuthorize("@ss.hasPermi('campus:order:query')")
    @GetMapping("/{orderId}")
    public AjaxResult getInfo(@PathVariable Long orderId) {
        OrderResponse order = orderService.getAdminOrderDetail(orderId);
        return AjaxResult.success(order);
    }

    @PreAuthorize("@ss.hasPermi('campus:order:remove')")
    @DeleteMapping("/{orderId}")
    public AjaxResult remove(@PathVariable Long orderId) {
        boolean removed = orderService.removeById(orderId);
        return removed ? AjaxResult.success() : AjaxResult.error("订单不存在");
    }
}
