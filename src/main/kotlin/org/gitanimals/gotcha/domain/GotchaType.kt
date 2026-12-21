package org.gitanimals.gotcha.domain

import java.time.Instant
import kotlin.math.max
import kotlin.math.roundToInt

enum class GotchaType(
    val point: Long,
    val endAt: Instant? = null,
) {

    DEFAULT(1000L) {

        override fun createGotcha(): Gotcha = Gotcha(this, this.point, getCapsules())

        private fun getCapsules(): List<Capsule> {
            val capsules = mutableListOf<Capsule>()
            capsuleAndRatios.forEach { capsule ->
                val count = max(1, (capsule.ratio * 1000).toInt())
                repeat(count) { capsules.add(capsule) }
            }
            return capsules
        }
    },

    // 크리스마스 2026 이벤트 추가 뽑기. 무료 쿠폰(XMAS_2026)과 같은 펫·확률이고, 2026-12-31 23:59:59 KST 에 닫힌다.
    XMAS_2026(2000L, Instant.parse("2026-12-31T14:59:59Z")) {

        override fun createGotcha(): Gotcha = Gotcha(this, this.point, getCapsules())

        private fun getCapsules(): List<Capsule> = xmas2026CapsuleAndRatios.flatMap { capsule ->
            List((capsule.ratio * 1000).roundToInt()) { capsule }
        }
    },
    ;

    abstract fun createGotcha(): Gotcha

    fun isOpen(now: Instant): Boolean = endAt == null || !now.isAfter(endAt)

    private companion object {
        private val xmas2026CapsuleAndRatios = listOf(
            Capsule.of("GINGERBREAD", 0.5),
            Capsule.of("GINGERBREAD_SMILE", 0.3),
            Capsule.of("GINGERBREAD_DOT", 0.15),
            Capsule.of("GINGERBREAD_ICING", 0.04),
            Capsule.of("POLAR_BEAR", 0.01),
        )

        private val capsuleAndRatios = listOf(
            Capsule.of("GOOSE", 1.0),
            Capsule.of("GOOSE_SUNGLASSES", 0.05),
            Capsule.of("GOOSE_KOTLIN", 0.01),
            Capsule.of("GOOSE_JAVA", 0.01),
            Capsule.of("GOOSE_JS", 0.01),
            Capsule.of("GOOSE_NODE", 0.01),
            Capsule.of("GOOSE_SWIFT", 0.01),
            Capsule.of("GOOSE_LINUX", 0.01),
            Capsule.of("GOOSE_SPRING", 0.01),
            Capsule.of("LITTLE_CHICK", 0.9),
            Capsule.of("LITTLE_CHICK_SUNGLASSES", 0.04),
            Capsule.of("LITTLE_CHICK_KOTLIN", 0.01),
            Capsule.of("LITTLE_CHICK_JAVA", 0.01),
            Capsule.of("LITTLE_CHICK_JS", 0.01),
            Capsule.of("LITTLE_CHICK_NODE", 0.01),
            Capsule.of("LITTLE_CHICK_SWIFT", 0.01),
            Capsule.of("LITTLE_CHICK_LINUX", 0.01),
            Capsule.of("LITTLE_CHICK_SPRING", 0.01),
            Capsule.of("PENGUIN", 0.5),
            Capsule.of("PENGUIN_SUNGLASSES", 0.2),
            Capsule.of("PENGUIN_KOTLIN", 0.01),
            Capsule.of("PENGUIN_JAVA", 0.01),
            Capsule.of("PENGUIN_JS", 0.01),
            Capsule.of("PENGUIN_NODE", 0.01),
            Capsule.of("PENGUIN_SWIFT", 0.01),
            Capsule.of("PENGUIN_LINUX", 0.01),
            Capsule.of("PENGUIN_SPRING", 0.01),
            Capsule.of("PIG", 0.2),
            Capsule.of("PIG_SUNGLASSES", 0.08),
            Capsule.of("PIG_KOTLIN", 0.01),
            Capsule.of("PIG_JAVA", 0.01),
            Capsule.of("PIG_JS", 0.01),
            Capsule.of("PIG_NODE", 0.01),
            Capsule.of("PIG_SWIFT", 0.01),
            Capsule.of("PIG_LINUX", 0.01),
            Capsule.of("PIG_SPRING", 0.01),
            Capsule.of("SLIME_RED", 0.1),
            Capsule.of("SLIME_RED_KOTLIN", 0.001),
            Capsule.of("SLIME_RED_JAVA", 0.001),
            Capsule.of("SLIME_RED_JS", 0.001),
            Capsule.of("SLIME_RED_NODE", 0.001),
            Capsule.of("SLIME_RED_SWIFT", 0.001),
            Capsule.of("SLIME_RED_LINUX", 0.001),
            Capsule.of("SLIME_BLUE", 0.1),
            Capsule.of("SLIME_GREEN", 0.1),
            Capsule.of("FLAMINGO", 0.05),
            Capsule.of("GOBLIN", 0.06),
            Capsule.of("GOBLIN_BAG", 0.03),
            Capsule.of("CAT", 0.1),
            Capsule.of("CHEESE_CAT", 0.04),
            Capsule.of("GALCHI_CAT", 0.06),
            Capsule.of("WHITE_CAT", 0.06),
            Capsule.of("FISH_MAN", 0.001),
            Capsule.of("FISH_MAN_GLASSES", 0.001),
            Capsule.of("QUOKKA", 0.3),
            Capsule.of("QUOKKA_LEAF", 0.1),
            Capsule.of("QUOKKA_SUNGLASSES", 0.05),
            Capsule.of("MOLE", 0.3),
            Capsule.of("MOLE_GRASS", 0.1),
            Capsule.of("RABBIT", 0.9),
            Capsule.of("DESSERT_FOX", 0.05),
            Capsule.of("SLOTH", 0.7),
            Capsule.of("SLOTH_KING", 0.05),
            Capsule.of("SLOTH_SUNGLASSES", 0.06),
            Capsule.of("TURTLE", 0.03),
            Capsule.of("GHOST", 0.05),
            Capsule.of("GHOST_KING", 0.01),
            Capsule.of("SCREAM", 0.005),
            Capsule.of("SCREAM_GHOST", 0.001),
            Capsule.of("SLIME_PUMPKIN_1", 0.08),
            Capsule.of("SLIME_PUMPKIN_2", 0.08),
            Capsule.of("HAMSTER", 0.8),
            Capsule.of("HAMSTER_SPRING", 0.01),
            Capsule.of("HAMSTER_JAVA", 0.01),
            Capsule.of("HAMSTER_KOTLIN", 0.01),
            Capsule.of("HAMSTER_JS", 0.01),
            Capsule.of("SNOWMAN_MELT", 0.001),
            Capsule.of("SNOWMAN", 0.005),
            Capsule.of("DESSERT_FOX_RUDOLPH", 0.005),
            Capsule.of("RABBIT_BROWN_RUDOLPH", 0.007),
            Capsule.of("LITTLE_CHICK_SANTA", 0.01),
            Capsule.of("HAMSTER_SANTA", 0.01),
            Capsule.of("MALTESE", 0.02),
            Capsule.of("MALTESE_KING", 0.01),
            Capsule.of("UNICORN", 0.001),
            Capsule.of("SHIBA", 0.3),
            Capsule.of("SHIBA_KING", 0.01),
            Capsule.of("LITTLE_CHICK_TUBE", 0.01),
            Capsule.of("RABBIT_TUBE", 0.01),
            Capsule.of("HAMSTER_TUBE", 0.01),
            Capsule.of("CAPYBARA", 0.8),
            Capsule.of("CAPYBARA_CARROT", 0.6),
            Capsule.of("CAPYBARA_SWIM", 0.4),
            Capsule.of("HAMSTER_SNOW", 0.01),
            Capsule.of("HAMSTER_SNOW_SWEET_POTATO", 0.009),
            Capsule.of("RUDOLPH", 0.005),
        )
    }
}
