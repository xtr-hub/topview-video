package com.topview.controller;

import com.topview.annotation.*;
import com.topview.entity.Video;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.AdminService;
import com.topview.vo.AdminCommentVO;
import com.topview.vo.AdminStatsVO;
import com.topview.vo.UserVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequestController("/api/admin")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private AdminService adminService;

    @GetMapping("/stats")
    public Result<AdminStatsVO> getStats() {
        logger.info("收到管理后台统计请求");
        return adminService.getStats();
    }

    @GetMapping("/videos")
    public Result<PageResult<Video>> listVideos(@RequestParam("page") Integer page,
                                                 @RequestParam("size") Integer size,
                                                 @RequestParam("status") Byte status,
                                                 @RequestParam("keyword") String keyword) {
        logger.info("收到管理后台视频列表请求，page={}, size={}, status={}, keyword={}", page, size, status, keyword);
        return adminService.listVideos(page, size, status, keyword);
    }

    @PutMapping("/videos/{video_id}/status")
    public Result<Void> updateVideoStatus(@PathVariable("video_id") Long videoId,
                                           @RequestBody("status") Byte status) {
        logger.info("收到管理后台审核视频请求，视频ID: {}, 状态: {}", videoId, status);
        return adminService.updateVideoStatus(videoId, status);
    }

    @GetMapping("/users")
    public Result<PageResult<UserVO>> listUsers(@RequestParam("page") Integer page,
                                                 @RequestParam("size") Integer size,
                                                 @RequestParam("keyword") String keyword) {
        logger.info("收到管理后台用户列表请求，page={}, size={}, keyword={}", page, size, keyword);
        return adminService.listUsers(page, size, keyword);
    }

    @PutMapping("/users/{user_id}/role")
    public Result<Void> updateUserRole(@PathVariable("user_id") Long userId,
                                        @RequestBody("role") Byte role) {
        logger.info("收到管理后台修改用户角色请求，用户ID: {}, 角色: {}", userId, role);
        return adminService.updateUserRole(userId, role);
    }

    @GetMapping("/comments")
    public Result<PageResult<AdminCommentVO>> listComments(@RequestParam("page") Integer page,
                                                            @RequestParam("size") Integer size,
                                                            @RequestParam("keyword") String keyword) {
        logger.info("收到管理后台评论列表请求，page={}, size={}, keyword={}", page, size, keyword);
        return adminService.listComments(page, size, keyword);
    }
}
