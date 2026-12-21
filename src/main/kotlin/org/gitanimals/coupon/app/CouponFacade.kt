package org.gitanimals.coupon.app

import org.gitanimals.core.auth.InternalAuth
import org.gitanimals.coupon.app.event.CouponUsed
import org.gitanimals.coupon.app.response.CouponUsedResponse
import org.gitanimals.coupon.domain.Coupon
import org.gitanimals.coupon.domain.CouponCodes
import org.gitanimals.coupon.domain.CouponService
import org.gitanimals.coupon.domain.Xmas2026Draw
import org.rooftop.netx.api.SagaManager
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class CouponFacade(
    private val couponService: CouponService,
    private val sagaManager: SagaManager,
    private val identityApi: IdentityApi,
    private val internalAuth: InternalAuth,
) {

    fun useCoupon(token: String, code: String, dynamic: String): CouponUsedResponse? {
        val userId = internalAuth.getUserId()

        require(couponService.isValidCoupon(userId, code)) {
            "Cannot use coupon code $code"
        }

        return when (CouponCodes.getByCode(code)) {
            CouponCodes.NEW_USER_BONUS_PET -> useBonusCoupon(token, code, dynamic)
            CouponCodes.XMAS_2026,
            CouponCodes.XMAS_2026_STAR_BONUS -> {
                require(Xmas2026Draw.isOpen(Instant.now())) { "Event XMAS_2026 has ended" }
                val picked = Xmas2026Draw.pick()
                useBonusCoupon(token, code, picked)
                CouponUsedResponse(picked)
            }
        }
    }

    private fun useBonusCoupon(token: String, code: String, dynamic: String): CouponUsedResponse? {
        val user = identityApi.getUserByToken(token)

        sagaManager.startSync(CouponUsed(user.id.toLong(), user.username, code, dynamic))
        return null
    }

    fun getUsedCoupons(): List<Coupon> {
        val userId = internalAuth.getUserId()

        return couponService.getCouponsByUserId(userId)
    }
}
