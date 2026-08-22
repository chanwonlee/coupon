package com.practice.coupon.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "issuance",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_issuance_user_coupon",
            columnNames = ["user_id", "coupon_id"]
        ),
    ],
    indexes = [
        Index(name = "idx_issuance_status", columnList = "status"),
        Index(name = "idx_issuance_coupon", columnList = "coupon_id"),
    ]
)
class Issuance(
    @Column(nullable = false)
    var userId: Long,

    @Column(nullable = false)
    var couponId: Long,

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    var status: IssuanceStatus = IssuanceStatus.ISSUED,

    @Column(nullable = false, updatable = false)
    var issuedAt: LocalDateTime,

    @Column(nullable = false)
    var expiresAt: LocalDateTime,

    var usedAt: LocalDateTime? = null,

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
) {

    fun isExpired(now: LocalDateTime): Boolean = !now.isBefore(expiresAt)

    fun markUsed(now: LocalDateTime) {
        usedAt = now;
        status = IssuanceStatus.USED
    }
}