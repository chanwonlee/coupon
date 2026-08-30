package com.practice.coupon.domain

import io.lettuce.core.dynamic.annotation.Param
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface IssuanceRepository : JpaRepository<Issuance, Long> {

    fun existsByUserIdAndCouponId(userId: Long, couponId: Long): Boolean

    fun findByUserIdOrderByIssuedAtDesc(userId: Long): List<Issuance>

    @Query("SELECT i.userId FROM Issuance i WHERE i.couponId = :couponId")
    fun findUserIdsByCouponId(@Param("couponId") couponId: Long): List<Long>

}