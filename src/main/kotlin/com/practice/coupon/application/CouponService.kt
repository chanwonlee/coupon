package com.practice.coupon.application

import com.practice.coupon.api.dto.request.CreateCouponRequest
import com.practice.coupon.domain.Coupon
import com.practice.coupon.domain.CouponRepository
import com.practice.coupon.domain.Issuance
import com.practice.coupon.infrastructure.cache.CacheProperties
import com.practice.coupon.infrastructure.messaging.IssuanceRequestProducer
import com.practice.coupon.infrastructure.messaging.IssuanceRequested
import com.practice.coupon.support.CouponNotFoundException
import com.practice.coupon.support.NotStartedException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class CouponService(
    private val couponRepository: CouponRepository,
    private val couponIssuer: CouponIssuer,
    private val issuanceRequestProducer: IssuanceRequestProducer,
    private val cacheProperties: CacheProperties,
    private val cacheMetrics: CacheMetrics,
) {

    @Transactional
    fun createCoupon(request: CreateCouponRequest): Coupon {
        val coupon = couponRepository.save(
            Coupon(
                name = request.name,
                totalQuantity = request.totalQuantity,
                validityDays = request.validityDays,
                startsAt = request.startsAt
            )
        )
        couponIssuer.initStock(coupon.id!!, coupon.totalQuantity)
        return (coupon)
    }

    @Transactional
    fun issue(couponId: Long, userId: Long): Issuance {
        cacheMetrics.incrementCouponDbRead()
        Thread.sleep(cacheProperties.simulatedLoadLatencyMs)
        val coupon = couponRepository.findById(couponId)
            .orElseThrow { CouponNotFoundException() }

        val now = LocalDateTime.now()

        if (!coupon.isBookingOpen(now)) {
            throw NotStartedException()
        }

        val expiresAt = now.plusDays(coupon.validityDays.toLong())
        couponIssuer.tryIssue(couponId, userId)
        issuanceRequestProducer.publish(
            IssuanceRequested(
                couponId = couponId,
                userId = userId,
                issuedAt = now,
                expiresAt = expiresAt,
            )
        )

        return Issuance(
            userId = userId,
            couponId = couponId,
            issuedAt = now,
            expiresAt = expiresAt,
        )
    }
}