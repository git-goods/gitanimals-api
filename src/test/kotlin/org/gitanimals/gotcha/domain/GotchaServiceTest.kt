package org.gitanimals.gotcha.domain

import io.kotest.assertions.throwables.shouldThrowWithMessage
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.springframework.test.context.ContextConfiguration
import java.time.Instant

@ContextConfiguration(
    classes = [
        GotchaService::class,
    ]
)
@DisplayName("GotchaService 클래스의")
internal class GotchaServiceTest(
    private val gotchaService: GotchaService,
) : DescribeSpec({

    describe("gotcha 메소드는") {
        context("GotchaType으로 default를 입력받으면,") {
            it("random한 GotchaResponse를 응답한다.") {
                val result = gotchaService.gotcha(1000L, GotchaType.DEFAULT)
                result.shouldNotBeNull()
            }
        }

        context("GotchaType으로 XMAS_2026을 입력받으면,") {
            it("2000 포인트로 크리스마스 펫 중 하나를 응답한다.") {
                repeat(200) {
                    val result = gotchaService.gotcha(2000L, GotchaType.XMAS_2026, beforeEnd)

                    result.name shouldBeIn xmasPets
                    result.point shouldBe 2000L
                }
            }

            it("포인트가 2000 보다 적으면 IllegalArgumentException을 던진다.") {
                shouldThrowWithMessage<IllegalArgumentException>("Not enough point \"1999\" <= \"2000\"") {
                    gotchaService.gotcha(1999L, GotchaType.XMAS_2026, beforeEnd)
                }
            }

            it("마감 시각까지는 뽑을 수 있고, 지나면 IllegalArgumentException을 던진다.") {
                gotchaService.gotcha(2000L, GotchaType.XMAS_2026, GotchaType.XMAS_2026.endAt!!).shouldNotBeNull()

                shouldThrowWithMessage<IllegalArgumentException>("Gotcha XMAS_2026 has ended") {
                    gotchaService.gotcha(2000L, GotchaType.XMAS_2026, GotchaType.XMAS_2026.endAt!!.plusSeconds(1))
                }
            }
        }
    }

    describe("GotchaType.XMAS_2026 은") {
        it("진저브레드 50%, 스마일 30%, 점눈 15%, 아이싱 4%, 북극곰 1% 로 캡슐을 채운다.") {
            GotchaType.XMAS_2026.createGotcha().countCapsulesByName() shouldBe mapOf(
                "GINGERBREAD" to 500,
                "GINGERBREAD_SMILE" to 300,
                "GINGERBREAD_DOT" to 150,
                "GINGERBREAD_ICING" to 40,
                "POLAR_BEAR" to 10,
            )
        }

        it("2026-12-31 23:59:59 KST 에 닫힌다.") {
            GotchaType.XMAS_2026.endAt shouldBe Instant.parse("2026-12-31T14:59:59Z")
        }
    }
}) {

    private companion object {
        val beforeEnd: Instant = Instant.parse("2026-12-25T00:00:00Z")
        val xmasPets = listOf(
            "GINGERBREAD", "GINGERBREAD_SMILE", "GINGERBREAD_DOT", "GINGERBREAD_ICING", "POLAR_BEAR",
        )
    }
}
