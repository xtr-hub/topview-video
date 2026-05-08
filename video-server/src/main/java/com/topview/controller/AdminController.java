package com.topview.controller;

import com.topview.annotation.*;
import com.topview.entity.Video;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.AdminService;
import com.topview.vo.AdminCommentVO;
import com.topview.vo.AdminStatsVO;
import com.topview.vo.UserVO;

@RequestController("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/stats")
    public Result<AdminStatsVO> getStats() {
        return adminService.getStats();
    }

    @GetMapping("/videos")
    public Result<PageResult<Video>> listVideos(@RequestParam("page") Integer page,
                                                 @RequestParam("size") Integer size,
                                                 @RequestParam("status") Byte status,
                                                 @RequestParam("keyword") String keyword) {
        return adminService.listVideos(page, size, status, keyword);
    }

    @PutMapping("/videos/{video_id}/status")
    public Result<Void> updateVideoStatus(@PathVariable("video_id") Long videoId,
                                           @RequestBody("status") Byte status) {
        return adminService.updateVideoStatus(videoId, status);
    }

    @GetMapping("/users")
    public Result<PageResult<UserVO>> listUsers(@RequestParam("page") Integer page,
                                                 @RequestParam("size") Integer size,
                                                 @RequestParam("keyword") String keyword) {
        return adminService.listUsers(page, size, keyword);
    }

    @PutMapping("/users/{user_id}/role")
    public Result<Void> updateUserRole(@PathVariable("user_id") Long userId,
                                        @RequestBody("role") Byte role) {
        return adminService.updateUserRole(userId, role);
    }

    @GetMapping("/comments")
    public Result<PageResult<AdminCommentVO>> listComments(@RequestParam("page") Integer page,
                                                            @RequestParam("size") Integer size,
                                                            @RequestParam("keyword") String keyword) {
        return adminService.listComments(page, size, keyword);
    }
}
