package com.ruoyi.web.controller.campus;

import com.campuseats.business.dashboard.service.DashboardService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/campus/dashboard")
public class AdminDashboardController extends BaseController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/stats")
    public AjaxResult getStats() {
        if (!SecurityUtils.isAdmin()) {
            return AjaxResult.error("无权限访问");
        }
        Map<String, Object> stats = dashboardService.getStats();
        return AjaxResult.success(stats);
    }

    @GetMapping("/orderTrend")
    public AjaxResult getOrderTrend(@RequestParam(defaultValue = "7") Integer days) {
        if (!SecurityUtils.isAdmin()) {
            return AjaxResult.error("无权限访问");
        }
        Map<String, Object> data = dashboardService.getOrderTrend(days);
        return AjaxResult.success(data);
    }

    @GetMapping("/categorySales")
    public AjaxResult getCategorySales(@RequestParam(defaultValue = "10") Integer limit) {
        if (!SecurityUtils.isAdmin()) {
            return AjaxResult.error("无权限访问");
        }
        Map<String, Object> data = dashboardService.getCategorySales(limit);
        return AjaxResult.success(data);
    }

    @GetMapping("/orderStatusDist")
    public AjaxResult getOrderStatusDist() {
        if (!SecurityUtils.isAdmin()) {
            return AjaxResult.error("无权限访问");
        }
        List<Map<String, String>> data = dashboardService.getOrderStatusDist();
        return AjaxResult.success(data);
    }

    @GetMapping("/topShops")
    public AjaxResult getTopShops(@RequestParam(defaultValue = "10") Integer limit) {
        if (!SecurityUtils.isAdmin()) {
            return AjaxResult.error("无权限访问");
        }
        Map<String, Object> data = dashboardService.getTopShops(limit);
        return AjaxResult.success(data);
    }
}
