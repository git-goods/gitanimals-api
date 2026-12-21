package org.gitanimals.coupon.controller.response

data class EventStatsResponse(
    val total: Long,
    val pets: Map<String, Long>,
) {

    companion object {
        fun from(pets: Map<String, Long>): EventStatsResponse = EventStatsResponse(pets.values.sum(), pets)
    }
}
