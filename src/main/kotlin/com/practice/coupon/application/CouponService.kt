package com.practice.coupon.application

import com.practice.coupon.api.dto.request.CreateCouponRequest
import com.practice.coupon.domain.Coupon
import com.practice.coupon.domain.CouponRepository
import com.practice.coupon.domain.Issuance
import com.practice.coupon.infrastructure.messaging.IssuanceRequestProducer
import com.practice.coupon.infrastructure.messaging.IssuanceRequested
import com.practice.coupon.support.NotStartedException
import com.practice.coupon.support.SoldOutException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class CouponService(
    private val couponRepository: CouponRepository,
    private val couponIssuer: CouponIssuer,
    private val issuanceRequestProducer: IssuanceRequestProducer,
    private val couponIssuePolicyReader: CouponIssuePolicyReader,
    private val soldOutState: SoldOutState,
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
        if (soldOutState.isSoldOut(couponId)){
            throw SoldOutException()
        }

        val policy = couponIssuePolicyReader.get(couponId)

        val now = LocalDateTime.now()
        if (!policy.isBookingOpen(now)) {
            throw NotStartedException()
        }

        val expiresAt = now.plusDays(policy.validityDays.toLong())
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