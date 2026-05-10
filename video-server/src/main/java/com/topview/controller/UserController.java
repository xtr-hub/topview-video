package com.topview.controller;

import com.topview.annotation.*;
import com.topview.dto.UserDTO;
import com.topview.entity.UserCoupon;
import com.topview.entity.Video;
import com.topview.model.ParseResult;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.CouponService;
import com.topview.server.FollowService;
import com.topview.server.UserServer;
import com.topview.server.VideoCollectionService;
import com.topview.server.VideoServer;
import com.topview.server.WatchHistoryService;
import com.topview.vo.UserVO;

@RequestController("/api/user")
public class UserController {

    @Autowired
    private UserServer userServer;

    @Autowired
    private VideoCollectionService videoCollectionService;

    @Autowired
    private VideoServer videoServer;

    @Autowired
    private FollowService followService;

    @Autowired
    private WatchHistoryService watchHistoryService;

    @Autowired
    private CouponService couponService;

    @GetMapping("/info")
    public Result<UserVO> getUserInfo(){
        return userServer.getUserInfo();
    }

    @PutMapping("/info")
    public Result updateUserInfo(@RequestBody("userDTO") UserDTO userDTO){
        return userServer.updateUserInfo(userDTO);
    }

    @GetMapping("/favorites")
    public Result<PageResult> listFavorites(@RequestParam("page") int page,
                                             @RequestParam("size") int size) {
        return videoCollectionService.listFavorites(page, size);
    }

    @PostMapping("/avatar")
    public Result<String> uploadAvatar(ParseResult parse){
        return userServer.uploadAvatar(parse);
    }

    @GetMapping("/videos")
    public Result<PageResult<Video>> listMyVideos(@RequestParam("page") int page,
                                                   @RequestParam("size") int size) {
        return videoServer.listMyVideos(page, size);
    }

    @PostMapping("/{user_id}/follow")
    public Result follow(@PathVariable("user_id") Long targetUserId) {
        return followService.follow(targetUserId);
    }

    @DeleteMapping("/{user_id}/follow")
    public Result unfollow(@PathVariable("user_id") Long targetUserId) {
        return followService.unfollow(targetUserId);
    }

    @GetMapping("/following")
    public Result<PageResult<UserVO>> listFollowing(@RequestParam("page") int page,
                                                     @RequestParam("size") int size) {
        return followService.listFollowing(page, size);
    }

    @GetMapping("/followers")
    public Result<PageResult<UserVO>> listFollowers(@RequestParam("page") int page,
                                                     @RequestParam("size") int size) {
        return followService.listFollowers(page, size);
    }

    @GetMapping("/{user_id}/follow/status")
    public Result<Boolean> getFollowStatus(@PathVariable("user_id") Long targetUserId) {
        return followService.getFollowStatus(targetUserId);
    }

    @GetMapping("/history")
    public Result<PageResult<Video>> listHistory(@RequestParam("page") int page,
                                                  @RequestParam("size") int size) {
        return watchHistoryService.listHistory(page, size);
    }

    @PostMapping("/history")
    public Result addToHistory(@RequestBody("video_id") Long videoId) {
        return watchHistoryService.addToHistory(videoId);
    }

    @GetMapping("/coupons")
    public Result<PageResult<UserCoupon>> listCoupons(@RequestParam("page") int page,
                                                       @RequestParam("size") int size) {
        return couponService.listUserCoupons(page, size);
    }
}
