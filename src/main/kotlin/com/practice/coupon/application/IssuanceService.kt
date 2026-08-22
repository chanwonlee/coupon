package com.practice.coupon.application

import com.practice.coupon.domain.Issuance
import com.practice.coupon.domain.IssuanceRepository
import com.practice.coupon.domain.IssuanceStatus
import com.practice.coupon.support.AlreadyIssuedException
import com.practice.coupon.support.ExpiredException
import com.practice.coupon.support.IssuanceNotFoundException
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class IssuanceService(
    private val issuanceRepository: IssuanceRepository
) {

    @Transactional
    fun use(issuanceId: Long, userId: Long): Issuance {
        val issuance = issuanceRepository.findById(issuanceId)
            .orElseThrow { IssuanceNotFoundException() }

        when (issuance.status) {
            IssuanceStatus.USED -> throw AlreadyIssuedException()
            IssuanceStatus.EXPIRED -> throw ExpiredException()
            IssuanceStatus.ISSUED -> Unit
        }

        val now = LocalDateTime.now();
        if (issuance.isExpired(now)) {
            throw ExpiredException()
        }

        issuance.markUsed(now)
        return issuance
    }

    fun findByUser(userId: Long): List<Issuance> {
        return issuanceRepository.findByUserIdOrderByIssuedAtDesc(userId)
    }
}