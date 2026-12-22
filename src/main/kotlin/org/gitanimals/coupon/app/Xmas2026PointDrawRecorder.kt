package org.gitanimals.coupon.app

import org.gitanimals.coupon.domain.CouponService
import org.gitanimals.coupon.domain.Xmas2026Draw
import org.gitanimals.gotcha.app.event.GotchaDrawn
import org.slf4j.LoggerFactory
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

// XMAS_2026 포인트 뽑기도 이벤트 페이지의 최근 뽑기·통계에 나오도록 쿠폰 표에 남긴다.
// 펫과 포인트는 이미 처리됐으니 기록에 실패해도 뽑기는 실패시키지 않는다.
@Component
class Xmas2026PointDrawRecorder(
    private val couponService: CouponService,
) {

    private val logger = LoggerFactory.getLogger(this::class.simpleName)

    @EventListener
    fun on(event: GotchaDrawn) {
        if (event.type != Xmas2026Draw.EVENT_CODE) return
        event.pets.forEach { pet ->
            runCatching { couponService.recordEventDraw(event.userId, event.username, Xmas2026Draw.POINT_CODE, pet) }
                .onFailure { logger.warn("Fail to record XMAS_2026 point draw. userId: ${event.userId}, pet: $pet", it) }
        }
    }
}
