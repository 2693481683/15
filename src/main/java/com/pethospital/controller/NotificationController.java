package com.pethospital.controller;

import com.pethospital.common.Result;
import com.pethospital.entity.Notification;
import com.pethospital.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/user/{userId}")
    public Result<List<Notification>> getByUserId(@PathVariable Long userId) {
        return Result.success(notificationService.findByUserId(userId));
    }

    @GetMapping("/user/{userId}/unread")
    public Result<List<Notification>> getUnreadByUserId(@PathVariable Long userId) {
        return Result.success(notificationService.findUnreadByUserId(userId));
    }

    @GetMapping("/user/{userId}/count")
    public Result<Map<String, Object>> countUnread(@PathVariable Long userId) {
        long count = notificationService.countUnreadByUserId(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }

    @PutMapping("/{id}/read")
    public Result<Notification> markAsRead(@PathVariable Long id) {
        try {
            Notification notification = notificationService.markAsRead(id);
            return Result.success(notification);
        } catch (Exception e) {
            return Result.error("标记已读失败：" + e.getMessage());
        }
    }

    @PutMapping("/user/{userId}/read-all")
    public Result<Void> markAllAsRead(@PathVariable Long userId) {
        try {
            notificationService.markAllAsRead(userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("标记全部已读失败：" + e.getMessage());
        }
    }
}
