package com.topview.mapper.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Component;
import com.topview.core.DatabaseManager;
import com.topview.entity.Coupon;
import com.topview.mapper.CouponMapper;
import com.topview.session.SqlSessionFactory;

@Component
public class CouponMapperImpl implements CouponMapper {
    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    @Override
    public Coupon getById(Long id) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            CouponMapper mapper = sqlSession.getMapper(CouponMapper.class);
            return mapper.getById(id);
        });
    }

    @Override
    public int decrementRemainingStock(Long couponId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            CouponMapper mapper = sqlSession.getMapper(CouponMapper.class);
            return mapper.decrementRemainingStock(couponId);
        });
    }
}
