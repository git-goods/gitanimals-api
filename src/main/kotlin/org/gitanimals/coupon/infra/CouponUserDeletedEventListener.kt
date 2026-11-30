package org.gitanimals.coupon.infra

import org.gitanimals.core.event.UserDeleted
import org.gitanimals.coupon.domain.CouponService
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class CouponUserDeletedEventListener(
    private val couponService: CouponService,
) {

    @EventListener(UserDeleted::class)
    fun handleUserDeleted(userDeleted: UserDeleted) {
        couponService.deleteAllByUserId(userDeleted.userId)
    }
}
