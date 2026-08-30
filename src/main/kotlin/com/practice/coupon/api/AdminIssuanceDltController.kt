package com.practice.coupon.api

import com.practice.coupon.api.dto.request.ReplayIssuanceDltRequest
import com.practice.coupon.api.dto.response.IssuanceDltReplayResponse
import com.practice.coupon.api.dto.response.IssuanceDltResponse
import com.practice.coupon.application.IssuanceDltReplayService
import com.practice.coupon.application.IssuanceDltService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/admin/issuance/dlt")
class AdminIssuanceDltController(
    private val issuanceDltService: IssuanceDltService,
    private val issuanceDltReplayService: IssuanceDltReplayService,
) {

    @GetMapping
    fun findRecent(): List<IssuanceDltResponse> =
        issuanceDltService.findRecent().map(IssuanceDltResponse::from)

    @PostMapping("/replay")
    fun reply(@RequestBody request: ReplayIssuanceDltRequest): IssuanceDltReplayResponse =
        IssuanceDltReplayResponse(issuanceDltReplayService.replay(request.ids))
}