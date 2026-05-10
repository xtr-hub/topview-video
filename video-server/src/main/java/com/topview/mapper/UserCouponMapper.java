package com.topview.mapper;

import com.topview.annotation.InsertProvider;
import com.topview.annotation.Mapper;
import com.topview.annotation.SelectProvider;
import com.topview.entity.UserCoupon;
import com.topview.provider.CouponProvider;

import java.util.List;

@Mapper
public interface UserCouponMapper {

    @SelectProvider(type = CouponProvider.class, method = "countUserCoupons")
    Long countUserCoupons(Long userId);

    @SelectProvider(type = CouponProvider.class, method = "listUserCoupons")
    List<UserCoupon> listUserCoupons(Long userId, Integer offset, Integer size);

    @InsertProvider(type = CouponProvider.class, method = "insertUserCoupon")
    int insertUserCoupon(UserCoupon userCoupon);

    @SelectProvider(type = CouponProvider.class, method = "existsByUserIdAndCouponId")
    Long existsByUserIdAndCouponId(Long userId, Long couponId);
}
