package com.topview.provider;

import com.topview.annotation.ProviderSQL;
import com.topview.entity.Coupon;
import com.topview.entity.UserCoupon;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CouponProvider {

    public ProviderSQL getById(Long id) {
        String sql = "select id, name, discount, discount_type, min_amount, total_stock, remaining_stock, video_id, expire_time, create_time from coupon where id = ?";
        return new ProviderSQL(sql, new Object[]{id});
    }

    public ProviderSQL decrementRemainingStock(Long couponId) {
        String sql = "update coupon set remaining_stock = remaining_stock - 1 where id = ? and remaining_stock > 0";
        return new ProviderSQL(sql, new Object[]{couponId});
    }

    public ProviderSQL countUserCoupons(Long userId) {
        String sql = "select count(*) from user_coupon where user_id = ?";
        return new ProviderSQL(sql, new Object[]{userId});
    }

    public ProviderSQL listUserCoupons(Long userId, Integer offset, Integer size) {
        String sql = "select uc.id, uc.user_id, uc.coupon_id, uc.status, uc.grab_time, uc.use_time, "
                + "c.name, c.discount, c.discount_type, c.min_amount, c.expire_time "
                + "from user_coupon uc left join coupon c on uc.coupon_id = c.id "
                + "where uc.user_id = ? order by uc.grab_time desc limit ? offset ?";
        return new ProviderSQL(sql, new Object[]{userId, size, offset});
    }

    public ProviderSQL insertUserCoupon(UserCoupon userCoupon) {
        String sql = "insert into user_coupon (user_id, coupon_id, status, grab_time) values (?, ?, ?, ?)";
        return new ProviderSQL(sql, new Object[]{
            userCoupon.getUserId(), userCoupon.getCouponId(), userCoupon.getStatus(), LocalDateTime.now()
        });
    }

    public ProviderSQL existsByUserIdAndCouponId(Long userId, Long couponId) {
        String sql = "select count(*) from user_coupon where user_id = ? and coupon_id = ? and status = 0";
        return new ProviderSQL(sql, new Object[]{userId, couponId});
    }
}
