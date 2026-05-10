package com.topview.server;

import com.topview.entity.UserCoupon;
import com.topview.result.PageResult;
import com.topview.result.Result;

public interface CouponService {
    Result grabCoupon(Long couponId);

    Result<PageResult<UserCoupon>> listUserCoupons(int page, int size);
}
