package org.gitanimals.coupon.controller.response

import org.gitanimals.coupon.domain.Coupon
import java.time.Instant

data class EventDrawsResponse(
    val draws: List<Draw>,
) {

    data class Draw(
        val username: String?,
        val pet: String?,
        val usedAt: Instant,
    )

    companion object {
        fun from(coupons: List<Coupon>): EventDrawsResponse =
            EventDrawsResponse(coupons.map { Draw(it.username, it.pet, it.usedAt) })
    }
}
