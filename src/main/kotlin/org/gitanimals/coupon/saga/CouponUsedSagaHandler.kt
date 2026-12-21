package org.gitanimals.coupon.saga

import org.gitanimals.coupon.app.event.CouponUsed
import org.gitanimals.coupon.domain.CouponService
import org.rooftop.netx.api.*
import org.rooftop.netx.meta.SagaHandler

@SagaHandler
class CouponUsedSagaHandler(
    private val couponService: CouponService,
) {

    @SagaStartListener(event = CouponUsed::class, successWith = SuccessWith.PUBLISH_COMMIT)
    fun handleCouponUsedStartSaga(sagaStartEvent: SagaStartEvent) {
        // 쿠폰은 CouponFacade 가 사가 시작 전에 저장한다.
        sagaStartEvent.setNextEvent(sagaStartEvent.decodeEvent(CouponUsed::class))
    }

    @SagaRollbackListener(event = CouponUsed::class)
    fun handleCouponUsedRollbackSaga(sagaRollbackEvent: SagaRollbackEvent) {
        val couponUsed = sagaRollbackEvent.decodeEvent(CouponUsed::class)

        couponService.deleteCoupon(couponUsed.userId, couponUsed.code)
    }
}
