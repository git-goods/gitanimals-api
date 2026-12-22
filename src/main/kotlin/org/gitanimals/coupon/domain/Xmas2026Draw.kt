package org.gitanimals.coupon.domain

import java.time.Instant
import kotlin.random.Random

object Xmas2026Draw {

    const val EVENT_CODE = "XMAS_2026"

    // 2,000 포인트 뽑기 기록. CouponCodes 에 넣지 않아 쿠폰으로는 쓸 수 없다.
    const val POINT_CODE = "XMAS_2026_POINTS"

    // 본 뽑기·스타 보너스·포인트 뽑기를 한 이벤트로 센다.
    val CODES: List<String> =
        listOf(CouponCodes.XMAS_2026.name, CouponCodes.XMAS_2026_STAR_BONUS.name, POINT_CODE)

    // 2026-12-31 23:59:59 KST
    val END_AT: Instant = Instant.parse("2026-12-31T14:59:59Z")

    val CANDIDATES: List<String> = buildList {
        repeat(500) { add("GINGERBREAD") }
        repeat(300) { add("GINGERBREAD_SMILE") }
        repeat(150) { add("GINGERBREAD_DOT") }
        repeat(40) { add("GINGERBREAD_ICING") }
        repeat(10) { add("POLAR_BEAR") }
    }

    fun isOpen(now: Instant): Boolean = !now.isAfter(END_AT)

    fun pick(random: Random = Random.Default): String = CANDIDATES.random(random)
}
