package org.gitanimals.coupon.app

import io.kotest.core.spec.style.DescribeSpec
import io.mockk.clearMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.gitanimals.coupon.domain.CouponService
import org.gitanimals.coupon.domain.Xmas2026Draw
import org.gitanimals.gotcha.app.event.GotchaDrawn
import org.junit.jupiter.api.DisplayName

@DisplayName("Xmas2026PointDrawRecorder 의")
internal class Xmas2026PointDrawRecorderTest : DescribeSpec({

    val couponService = mockk<CouponService>(relaxed = true)
    val recorder = Xmas2026PointDrawRecorder(couponService)

    beforeEach { clearMocks(couponService) }

    describe("on 메소드는") {
        it("XMAS_2026 포인트 뽑기는 뽑은 펫마다 기록한다") {
            recorder.on(GotchaDrawn(1L, "devxb", "XMAS_2026", listOf("GINGERBREAD", "POLAR_BEAR")))

            verify(exactly = 1) { couponService.recordEventDraw(1L, "devxb", Xmas2026Draw.POINT_CODE, "GINGERBREAD") }
            verify(exactly = 1) { couponService.recordEventDraw(1L, "devxb", Xmas2026Draw.POINT_CODE, "POLAR_BEAR") }
        }

        it("다른 뽑기는 기록하지 않는다") {
            recorder.on(GotchaDrawn(1L, "devxb", "DEFAULT", listOf("GOOSE")))

            verify(exactly = 0) { couponService.recordEventDraw(any(), any(), any(), any()) }
        }

        it("기록에 실패해도 예외를 밖으로 던지지 않는다") {
            every { couponService.recordEventDraw(any(), any(), any(), any()) } throws IllegalStateException("for test")

            recorder.on(GotchaDrawn(1L, "devxb", "XMAS_2026", listOf("GINGERBREAD")))
        }
    }
})
