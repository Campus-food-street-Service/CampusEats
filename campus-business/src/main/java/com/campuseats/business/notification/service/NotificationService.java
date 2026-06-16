package com.campuseats.business.notification.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.notification.domain.CeNotification;
import com.campuseats.business.notification.mapper.CeNotificationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class NotificationService extends ServiceImpl<CeNotificationMapper, CeNotification> {

    public CeNotification createNotification(Long userId, Long orderId, String title, String content, String type) {
        CeNotification notification = new CeNotification();
        notification.setUserId(userId);
        notification.setOrderId(orderId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());
        notification.setUpdateTime(LocalDateTime.now());
        save(notification);
        log.info("通知创建成功: userId={}, orderId={}, title={}", userId, orderId, title);
        return notification;
    }

    public Page<CeNotification> getNotifications(Long userId, int pageNum, int pageSize) {
        Page<CeNotification> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CeNotification> wrapper = new LambdaQueryWrapper<CeNotification>()
                .eq(CeNotification::getUserId, userId)
                .orderByDesc(CeNotification::getCreateTime);
        return page(page, wrapper);
    }

    public long getUnreadCount(Long userId) {
        LambdaQueryWrapper<CeNotification> wrapper = new LambdaQueryWrapper<CeNotification>()
                .eq(CeNotification::getUserId, userId)
                .eq(CeNotification::getIsRead, 0);
        return count(wrapper);
    }

    public void markAsRead(Long id) {
        CeNotification notification = new CeNotification();
        notification.setId(id);
        notification.setIsRead(1);
        notification.setUpdateTime(LocalDateTime.now());
        updateById(notification);
    }

    public void markAllAsRead(Long userId) {
        LambdaQueryWrapper<CeNotification> wrapper = new LambdaQueryWrapper<CeNotification>()
                .eq(CeNotification::getUserId, userId)
                .eq(CeNotification::getIsRead, 0);
        CeNotification update = new CeNotification();
        update.setIsRead(1);
        update.setUpdateTime(LocalDateTime.now());
        update(update, wrapper);
    }
}
