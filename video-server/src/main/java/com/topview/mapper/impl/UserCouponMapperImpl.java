package com.topview.mapper.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Component;
import com.topview.core.DatabaseManager;
import com.topview.entity.UserCoupon;
import com.topview.mapper.UserCouponMapper;
import com.topview.session.SqlSessionFactory;

import java.util.List;

@Component
public class UserCouponMapperImpl implements UserCouponMapper {
    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    @Override
    public Long countUserCoupons(Long userId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            UserCouponMapper mapper = sqlSession.getMapper(UserCouponMapper.class);
            return mapper.countUserCoupons(userId);
        });
    }

    @Override
    public List<UserCoupon> listUserCoupons(Long userId, Integer offset, Integer size) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            UserCouponMapper mapper = sqlSession.getMapper(UserCouponMapper.class);
            return mapper.listUserCoupons(userId, offset, size);
        });
    }

    @Override
    public int insertUserCoupon(UserCoupon userCoupon) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            UserCouponMapper mapper = sqlSession.getMapper(UserCouponMapper.class);
            return mapper.insertUserCoupon(userCoupon);
        });
    }

    @Override
    public Long existsByUserIdAndCouponId(Long userId, Long couponId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            UserCouponMapper mapper = sqlSession.getMapper(UserCouponMapper.class);
            return mapper.existsByUserIdAndCouponId(userId, couponId);
        });
    }
}
