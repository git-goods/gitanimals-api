package org.gitanimals.coupon.controller

import org.gitanimals.core.auth.RequiredUserEntryPoints
import org.gitanimals.core.auth.UserEntryPoint
import org.gitanimals.coupon.app.CouponFacade
import org.gitanimals.coupon.controller.request.CouponRequest
import org.gitanimals.coupon.controller.response.CouponResponses
import org.gitanimals.coupon.controller.response.EventDrawsResponse
import org.gitanimals.coupon.controller.response.EventStatsResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

@RestController
class CouponController(
    private val couponFacade: CouponFacade
) {

    @PostMapping("/coupons")
    @ResponseStatus(HttpStatus.OK)
    @RequiredUserEntryPoints([UserEntryPoint.GITHUB])
    fun useCoupon(
        @RequestHeader(HttpHeaders.AUTHORIZATION) token: String,
        @RequestBody couponRequest: CouponRequest,
    ) = couponFacade.useCoupon(token, couponRequest.code, couponRequest.dynamic)?.toResponse()

    @GetMapping("/coupons/users")
    @ResponseStatus(HttpStatus.OK)
    @RequiredUserEntryPoints([UserEntryPoint.GITHUB])
    fun getUsedCoupons(
        @RequestHeader(HttpHeaders.AUTHORIZATION) token: String,
    ): CouponResponses = CouponResponses.from(couponFacade.getUsedCoupons())

    // 아래 이벤트 조회 3개는 이벤트 페이지·공유 페이지용 공개 API 다(인증 없음).
    @GetMapping("/coupons/events/{code}/recent")
    fun getRecentEventDraws(
        @PathVariable code: String,
        @RequestParam(defaultValue = "20") limit: Int,
    ): EventDrawsResponse = EventDrawsResponse.from(couponFacade.getRecentEventCoupons(code, limit))

    @GetMapping("/coupons/events/{code}/stats")
    fun getEventStats(@PathVariable code: String): EventStatsResponse =
        EventStatsResponse.from(couponFacade.countEventPets(code))

    @GetMapping("/coupons/events/{code}/users/{username}")
    fun getEventDrawsByUsername(
        @PathVariable code: String,
        @PathVariable username: String,
    ): EventDrawsResponse {
        val coupons = couponFacade.getEventCouponsByUsername(code, username)
        if (coupons.isEmpty()) throw ResponseStatusException(HttpStatus.NOT_FOUND)
        return EventDrawsResponse.from(coupons)
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(illegalArgumentException: IllegalArgumentException): ErrorResponse {
        return ErrorResponse.from(illegalArgumentException)
    }

}
