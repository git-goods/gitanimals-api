package org.gitanimals.coupon.domain

import java.time.Instant
import kotlin.random.Random

object Xmas2026Draw {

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
