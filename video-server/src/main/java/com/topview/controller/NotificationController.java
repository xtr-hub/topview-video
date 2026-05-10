package com.topview.controller;

import com.topview.annotation.*;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.NotificationService;
import com.topview.vo.NotificationVO;

@RequestController("/api/notifications")
public class    NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("")
    public Result<PageResult<NotificationVO>> listNotifications(@RequestParam("page") int page,
                                                                 @RequestParam("size") int size,
                                                                 @RequestParam("type") String type) {
        return notificationService.listNotifications(page, size, type);
    }

    @PostMapping("")
    public Result markAllRead() {
        return notificationService.markAllRead();
    }

    @PostMapping("/{notification_id}/read")
    public Result markRead(@PathVariable("notification_id") Long notificationId) {
        return notificationService.markRead(notificationId);
    }

    @PostMapping("/read-all")
    public Result markAllReadAlt() {
        return notificationService.markAllRead();
    }

    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount() {
        return notificationService.getUnreadCount();
    }
}
