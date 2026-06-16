package com.ruoyi.web.controller.student;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campuseats.business.notification.domain.CeNotification;
import com.campuseats.business.notification.service.NotificationService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notification")
public class NotificationController extends BaseController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(defaultValue = "1") int pageNum,
                              @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = SecurityUtils.getUserId();
        Page<CeNotification> page = notificationService.getNotifications(userId, pageNum, pageSize);
        TableDataInfo dataTable = new TableDataInfo();
        dataTable.setRows(page.getRecords());
        dataTable.setTotal(page.getTotal());
        dataTable.setCode(200);
        dataTable.setMsg("查询成功");
        return dataTable;
    }

    @GetMapping("/unread-count")
    public AjaxResult unreadCount() {
        Long userId = SecurityUtils.getUserId();
        long count = notificationService.getUnreadCount(userId);
        return success().put("count", count);
    }

    @PutMapping("/{id}/read")
    public AjaxResult markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return success();
    }

    @PutMapping("/read-all")
    public AjaxResult markAllAsRead() {
        Long userId = SecurityUtils.getUserId();
        notificationService.markAllAsRead(userId);
        return success();
    }
}
