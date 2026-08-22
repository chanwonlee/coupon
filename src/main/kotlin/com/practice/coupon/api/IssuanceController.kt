package com.practice.coupon.api

import com.practice.coupon.api.dto.response.IssuanceResponse
import com.practice.coupon.application.IssuanceService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/issuances")
class IssuanceController(
    private val issuanceService: IssuanceService
) {

    @PostMapping("/{issuanceId}/use")
    fun use(
        @PathVariable issuanceId: Long,
        @RequestHeader("X-User-id") userId: Long,
    ): IssuanceResponse {
        val issuance = issuanceService.use(issuanceId, userId)
        return IssuanceResponse.from(issuance)
    }
}