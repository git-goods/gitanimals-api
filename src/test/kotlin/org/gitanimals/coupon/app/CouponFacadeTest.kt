package org.gitanimals.coupon.app

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import org.gitanimals.core.auth.InternalAuth
import org.gitanimals.coupon.app.event.CouponUsed
import org.gitanimals.coupon.app.response.UserResponse
import org.gitanimals.coupon.domain.CouponService
import org.junit.jupiter.api.DisplayName
import org.rooftop.netx.api.SagaManager

@DisplayName("CouponFacade 의")
internal class CouponFacadeTest : DescribeSpec({

    val couponService = mockk<CouponService>(relaxed = true)
    val sagaManager = mockk<SagaManager>(relaxed = true)
    val identityApi = mockk<IdentityApi>()
    val internalAuth = mockk<InternalAuth>()
    val facade = CouponFacade(couponService, sagaManager, identityApi, internalAuth)

    beforeEach {
        clearAllMocks()
        every { internalAuth.getUserId() } returns 1L
        every { couponService.isValidCoupon(1L, any()) } returns true
        every { identityApi.getUserByToken(any()) } returns UserResponse("1", "devxb", "100", "")
    }

    describe("useCoupon 은") {
        it("사가를 시작하기 전에 뽑은 펫으로 쿠폰을 저장한다") {
            val result = facade.useCoupon("token", "XMAS_2026", "")

            verifyOrder {
                couponService.useCoupon(1L, "XMAS_2026", result!!.result, "devxb")
                sagaManager.startSync(any<CouponUsed>())
            }
        }

        it("쿠폰 저장이 실패하면 사가를 시작하지 않는다") {
            every { couponService.useCoupon(any(), any(), any(), any()) } throws
                IllegalArgumentException("Duplicated coupon use request")

            shouldThrow<IllegalArgumentException> { facade.useCoupon("token", "XMAS_2026", "") }

            verify(exactly = 0) { sagaManager.startSync(any<CouponUsed>()) }
        }

        it("사가 시작이 실패하면 저장한 쿠폰을 지운다") {
            every { sagaManager.startSync(any<CouponUsed>()) } throws IllegalStateException("redis down")

            shouldThrow<IllegalStateException> { facade.useCoupon("token", "XMAS_2026", "") }

            verify { couponService.deleteCoupon(1L, "XMAS_2026") }
        }

        it("신규 유저 쿠폰은 고른 펫을 그대로 저장한다") {
            facade.useCoupon("token", "NEW_USER_BONUS_PET", "CAT") shouldBe null

            verify { couponService.useCoupon(1L, "NEW_USER_BONUS_PET", "CAT", "devxb") }
        }
    }

    describe("이벤트 조회는") {
        it("XMAS_2026 이벤트를 두 쿠폰 코드로 조회하고 limit 은 50 을 넘지 않는다") {
            facade.getRecentEventCoupons("XMAS_2026", 1000)

            verify { couponService.getRecentEventCoupons(listOf("XMAS_2026", "XMAS_2026_STAR_BONUS", "XMAS_2026_POINTS"), 50) }
        }

        it("모르는 이벤트 코드는 거절한다") {
            shouldThrow<IllegalArgumentException> { facade.countEventPets("NEW_USER_BONUS_PET") }
        }
    }
})
