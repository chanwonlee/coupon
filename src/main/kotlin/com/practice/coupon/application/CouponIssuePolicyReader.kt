package com.practice.coupon.application

import com.practice.coupon.domain.CouponRepository
import com.practice.coupon.infrastructure.cache.CacheProperties
import com.practice.coupon.infrastructure.cache.CouponCacheRepository
import com.practice.coupon.support.CouponNotFoundException
import org.springframework.stereotype.Service

@Service
class CouponIssuePolicyReader(
    private val couponRepository: CouponRepository,
    private val couponCacheRepository: CouponCacheRepository,
    private val cacheProperties: CacheProperties,
) {
    fun get(id: Long): CouponIssuePolicy = couponCacheRepository.getIssuePolicyOrLoad(id) {
        Thread.sleep(cacheProperties.simulatedLoadLatencyMs)
        couponRepository.findById(id)
            .orElseThrow { CouponNotFoundException() }
            .let(CouponIssuePolicy::from)
    }
}