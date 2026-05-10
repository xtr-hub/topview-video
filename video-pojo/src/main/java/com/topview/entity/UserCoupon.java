package com.topview.entity;

import com.topview.annotation.Column;
import com.topview.annotation.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity("user_coupon")
public class UserCoupon {
    private Long id;

    @Column("user_id")
    private Long userId;

    @Column("coupon_id")
    private Long couponId;

    @Column("status")
    private Byte status;

    @Column("grab_time")
    private LocalDateTime grabTime;

    @Column("use_time")
    private LocalDateTime useTime;

    // 以下为非@Column字段，用于JOIN查询时映射coupon表数据
    private String couponName;
    private BigDecimal discount;
    private String discountType;
    private BigDecimal minAmount;
    private LocalDateTime expireTime;

    public UserCoupon() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getCouponId() {
        return couponId;
    }

    public void setCouponId(Long couponId) {
        this.couponId = couponId;
    }

    public Byte getStatus() {
        return status;
    }

    public void setStatus(Byte status) {
        this.status = status;
    }

    public LocalDateTime getGrabTime() {
        return grabTime;
    }

    public void setGrabTime(LocalDateTime grabTime) {
        this.grabTime = grabTime;
    }

    public LocalDateTime getUseTime() {
        return useTime;
    }

    public void setUseTime(LocalDateTime useTime) {
        this.useTime = useTime;
    }

    public String getCouponName() {
        return couponName;
    }

    public void setCouponName(String couponName) {
        this.couponName = couponName;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public BigDecimal getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(BigDecimal minAmount) {
        this.minAmount = minAmount;
    }

    public LocalDateTime getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(LocalDateTime expireTime) {
        this.expireTime = expireTime;
    }

    @Override
    public String toString() {
        return "UserCoupon{id = " + id + ", userId = " + userId + ", couponId = " + couponId + ", status = " + status + ", grabTime = " + grabTime + ", useTime = " + useTime + "}";
    }
}
