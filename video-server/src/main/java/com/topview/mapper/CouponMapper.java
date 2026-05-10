package com.topview.mapper;

import com.topview.annotation.Mapper;
import com.topview.annotation.SelectProvider;
import com.topview.annotation.UpdateProvider;
import com.topview.entity.Coupon;
import com.topview.provider.CouponProvider;

@Mapper
public interface CouponMapper {

    @SelectProvider(type = CouponProvider.class, method = "getById")
    Coupon getById(Long id);

    @UpdateProvider(type = CouponProvider.class, method = "decrementRemainingStock")
    int decrementRemainingStock(Long couponId);
}
