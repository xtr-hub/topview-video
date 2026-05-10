package com.topview.controller;

import com.topview.annotation.*;
import com.topview.entity.UserCoupon;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.CouponService;

@RequestController("/api/coupon")
public class CouponController {

    @Autowired
    private CouponService couponService;

    @PostMapping("/{coupon_id}/grab")
    public Result grabCoupon(@PathVariable("coupon_id") Long couponId) {
        return couponService.grabCoupon(couponId);
    }

    @GetMapping("/list")
    public Result<PageResult<UserCoupon>> listCoupons(@RequestParam("page") int page,
                                                       @RequestParam("size") int size) {
        return couponService.listUserCoupons(page, size);
    }
}
