package com.topview.entity;

import com.topview.annotation.Column;
import com.topview.annotation.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity("coupon")
public class Coupon {
    private Long id;

    @Column("name")
    private String name;

    @Column("discount")
    private BigDecimal discount;

    @Column("discount_type")
    private String discountType;

    @Column("min_amount")
    private BigDecimal minAmount;

    @Column("total_stock")
    private Integer totalStock;

    @Column("remaining_stock")
    private Integer remainingStock;

    @Column("video_id")
    private Long videoId;

    @Column("expire_time")
    private LocalDateTime expireTime;

    @Column("create_time")
    private LocalDateTime createTime;

    public Coupon() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public Integer getTotalStock() {
        return totalStock;
    }

    public void setTotalStock(Integer totalStock) {
        this.totalStock = totalStock;
    }

    public Integer getRemainingStock() {
        return remainingStock;
    }

    public void setRemainingStock(Integer remainingStock) {
        this.remainingStock = remainingStock;
    }

    public Long getVideoId() {
        return videoId;
    }

    public void setVideoId(Long videoId) {
        this.videoId = videoId;
    }

    public LocalDateTime getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(LocalDateTime expireTime) {
        this.expireTime = expireTime;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Coupon{id = " + id + ", name = " + name + ", discount = " + discount + ", discountType = " + discountType + ", minAmount = " + minAmount + ", totalStock = " + totalStock + ", remainingStock = " + remainingStock + ", videoId = " + videoId + ", expireTime = " + expireTime + ", createTime = " + createTime + "}";
    }
}
