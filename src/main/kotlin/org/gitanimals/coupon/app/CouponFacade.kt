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
            CouponCodes.NEW_USER_BONUS_PET -> {
                useBonusCoupon(token, code, dynamic)
                null
            }
            CouponCodes.XMAS_2026,
            CouponCodes.XMAS_2026_STAR_BONUS -> {
                require(Xmas2026Draw.isOpen(Instant.now())) { "Event XMAS_2026 has ended" }
                val picked = Xmas2026Draw.pick()
                useBonusCoupon(token, code, picked)
                CouponUsedResponse(picked)
            }
        }
    }

    private fun useBonusCoupon(token: String, code: String, dynamic: String) {
        val user = identityApi.getUserByToken(token)
        val userId = user.id.toLong()

        // 사가 안에서 저장하면 늦게 온 중복 요청의 롤백이 먼저 저장된 쿠폰을 지운다.
        couponService.useCoupon(userId, code, dynamic, user.username)
        runCatching { sagaManager.startSync(CouponUsed(userId, user.username, code, dynamic)) }
            .onFailure {
                couponService.deleteCoupon(userId, code)
                throw it
            }
    }

    fun getRecentEventCoupons(eventCode: String, limit: Int): List<Coupon> =
        couponService.getRecentEventCoupons(eventCodes(eventCode), limit.coerceIn(1, MAX_RECENT))

    fun countEventPets(eventCode: String): Map<String, Long> =
        couponService.countEventPets(eventCodes(eventCode))

    fun getEventCouponsByUsername(eventCode: String, username: String): List<Coupon> =
        couponService.getEventCouponsByUsername(eventCodes(eventCode), username)

    private fun eventCodes(eventCode: String): List<String> {
        require(eventCode == Xmas2026Draw.EVENT_CODE) { "Unknown event $eventCode" }
        return Xmas2026Draw.CODES
    }

    fun getUsedCoupons(): List<Coupon> {
        val userId = internalAuth.getUserId()

        return couponService.getCouponsByUserId(userId)
    }

    private companion object {
        const val MAX_RECENT = 50
    }
}
