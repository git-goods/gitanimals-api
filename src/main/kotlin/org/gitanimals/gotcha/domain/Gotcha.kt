package org.gitanimals.gotcha.domain

import org.gitanimals.core.instant
import org.gitanimals.gotcha.core.AggregateRoot
import org.gitanimals.gotcha.domain.response.GotchaResponse
import java.time.Instant

@AggregateRoot
class Gotcha(
    val type: GotchaType,
    val point: Long,
    private val capsules: List<Capsule>,
) {

    internal fun countCapsulesByName(): Map<String, Int> = capsules.groupingBy { it.name }.eachCount()

    fun random(point: Long, now: Instant = instant()): GotchaResponse {
        require(type.endAt == null || !now.isAfter(type.endAt)) { "Gotcha ${type.name} has ended" }
        require(point >= this.point) {
            "Not enough point \"$point\" <= \"${this.point}\""
        }
        val gotchaResult = capsules.random()
        return GotchaResponse(
            name = gotchaResult.name,
            ratio = gotchaResult.ratio.toString(),
            point = type.point.toString(),
        )
    }
}
