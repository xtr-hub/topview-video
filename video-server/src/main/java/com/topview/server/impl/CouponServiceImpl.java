package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.context.BaseContext;
import com.topview.entity.Coupon;
import com.topview.entity.UserCoupon;
import com.topview.mapper.CouponMapper;
import com.topview.mapper.UserCouponMapper;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.CouponService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CouponServiceImpl implements CouponService {

    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private UserCouponMapper userCouponMapper;

    @Override
    public Result grabCoupon(Long couponId) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Coupon coupon = couponMapper.getById(couponId);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }

        if (coupon.getExpireTime() != null && coupon.getExpireTime().isBefore(LocalDateTime.now())) {
            return Result.error("优惠券已过期");
        }

        if (coupon.getRemainingStock() == null || coupon.getRemainingStock() <= 0) {
            return Result.error("优惠券已抢光");
        }

        Long exists = userCouponMapper.existsByUserIdAndCouponId(userId, couponId);
        if (exists != null && exists > 0) {
            return Result.error("您已领取该优惠券");
        }

        int affected = couponMapper.decrementRemainingStock(couponId);
        if (affected == 0) {
            return Result.error("优惠券已抢光");
        }

        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus((byte) 0);
        userCouponMapper.insertUserCoupon(userCoupon);

        return Result.success();
    }

    @Override
    public Result<PageResult<UserCoupon>> listUserCoupons(int page, int size) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Long total = userCouponMapper.countUserCoupons(userId);
        if (total == null) total = 0L;

        int fromIndex = (page - 1) * size;
        if (fromIndex >= total) {
            return Result.success(new PageResult<>(0, new ArrayList<>()));
        }

        List<UserCoupon> coupons = userCouponMapper.listUserCoupons(userId, fromIndex, size);
        if (coupons == null) coupons = new ArrayList<>();

        return Result.success(new PageResult<>(total, coupons));
    }
}
