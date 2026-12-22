package org.gitanimals.coupon.domain

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import java.time.Instant
import kotlin.random.Random

@DisplayName("Xmas2026Draw 의")
internal class Xmas2026DrawTest : DescribeSpec({

    describe("CANDIDATES 는") {
        it("확률대로 1000개다") {
            Xmas2026Draw.CANDIDATES.groupingBy { it }.eachCount() shouldBe mapOf(
                "GINGERBREAD" to 500,
                "GINGERBREAD_SMILE" to 300,
                "GINGERBREAD_DOT" to 150,
                "GINGERBREAD_ICING" to 40,
                "POLAR_BEAR" to 10,
            )
        }
    }

    describe("POINT_CODE 는") {
        it("이벤트 조회 코드에 들어 있다") {
            (Xmas2026Draw.POINT_CODE in Xmas2026Draw.CODES) shouldBe true
        }

        it("쿠폰으로 쓸 수 없다") {
            CouponCodes.entries.none { it.name == Xmas2026Draw.POINT_CODE } shouldBe true
        }
    }

    describe("isOpen 은") {
        it("KST 12/31 23:59:59 까지 true") {
            Xmas2026Draw.isOpen(Instant.parse("2026-12-31T14:59:59Z")) shouldBe true
        }

        it("KST 1/1 00:00:00 부터 false") {
            Xmas2026Draw.isOpen(Instant.parse("2026-12-31T15:00:00Z")) shouldBe false
        }
    }

    describe("pick 은") {
        it("후보 중 하나를 반환한다") {
            Xmas2026Draw.pick(Random(42)) shouldBeIn Xmas2026Draw.CANDIDATES.toSet()
        }
    }
})
