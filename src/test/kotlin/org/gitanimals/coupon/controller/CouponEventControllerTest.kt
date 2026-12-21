package org.gitanimals.coupon.controller

import io.kotest.core.spec.style.DescribeSpec
import io.mockk.every
import io.mockk.mockk
import org.gitanimals.core.IdGenerator
import org.gitanimals.coupon.app.CouponFacade
import org.gitanimals.coupon.domain.Coupon
import org.junit.jupiter.api.DisplayName
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import java.time.Instant

@DisplayName("CouponController 이벤트 조회 API 의")
internal class CouponEventControllerTest : DescribeSpec({

    val facade = mockk<CouponFacade>()
    val mockMvc = MockMvcBuilders.standaloneSetup(CouponController(facade)).build()
    val draw = Coupon(IdGenerator.generate(), 1L, "XMAS_2026", Instant.parse("2026-12-24T00:00:00Z"), "POLAR_BEAR", "devxb")

    describe("GET /coupons/events/{code}/recent 는") {
        it("최근 뽑기를 username, pet, usedAt 으로 반환한다") {
            every { facade.getRecentEventCoupons("XMAS_2026", 20) } returns listOf(draw)

            mockMvc.get("/coupons/events/XMAS_2026/recent").andExpect {
                status { isOk() }
                jsonPath("$.draws[0].username") { value("devxb") }
                jsonPath("$.draws[0].pet") { value("POLAR_BEAR") }
                jsonPath("$.draws[0].usedAt") { exists() }
            }
        }
    }

    describe("GET /coupons/events/{code}/stats 는") {
        it("총 뽑기 수와 펫별 수를 반환한다") {
            every { facade.countEventPets("XMAS_2026") } returns mapOf("POLAR_BEAR" to 1L, "GINGERBREAD" to 2L)

            mockMvc.get("/coupons/events/XMAS_2026/stats").andExpect {
                status { isOk() }
                jsonPath("$.total") { value(3) }
                jsonPath("$.pets.GINGERBREAD") { value(2) }
            }
        }
    }

    describe("GET /coupons/events/{code}/users/{username} 는") {
        it("그 유저의 결과를 반환한다") {
            every { facade.getEventCouponsByUsername("XMAS_2026", "devxb") } returns listOf(draw)

            mockMvc.get("/coupons/events/XMAS_2026/users/devxb").andExpect {
                status { isOk() }
                jsonPath("$.draws[0].pet") { value("POLAR_BEAR") }
            }
        }

        it("결과가 없으면 404 를 반환한다") {
            every { facade.getEventCouponsByUsername("XMAS_2026", "nobody") } returns emptyList()

            mockMvc.get("/coupons/events/XMAS_2026/users/nobody").andExpect {
                status { isNotFound() }
            }
        }
    }
})
