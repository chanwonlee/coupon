package com.practice.coupon.support

import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.net.URI

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(DomainException::class)
    fun handleDomain(
        ex: DomainException,
        request: HttpServletRequest,
    ): ResponseEntity<ProblemDetail> {
        val problemDetail = ProblemDetail.forStatusAndDetail(ex.httpStatus, ex.message ?: "")
        problemDetail.title = humanize(ex.code)
        problemDetail.instance = URI.create(request.requestURI)
        problemDetail.setProperty("code", ex.code)
        return ResponseEntity.status(ex.httpStatus).body(problemDetail)
    }

    private fun humanize(code: String): String =
        code.split('_').joinToString(" ") { it.lowercase().replaceFirstChar { c -> c.titlecase() } }
}
