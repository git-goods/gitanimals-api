package org.gitanimals.gotcha.domain

import io.kotest.assertions.throwables.shouldThrowWithMessage
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.springframework.test.context.ContextConfiguration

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
            it("2000 포인트짜리 XMAS_2026 Gotcha로 뽑는다.") {
                gotchaService.gotcha(2000L, GotchaType.XMAS_2026).point shouldBe 2000L
            }

            it("포인트가 2000 보다 적으면 IllegalArgumentException을 던진다.") {
                shouldThrowWithMessage<IllegalArgumentException>("Not enough point \"1999\" <= \"2000\"") {
                    gotchaService.gotcha(1999L, GotchaType.XMAS_2026)
                }
            }
        }
    }

    describe("Gotcha.random 은") {
        val xmasGotcha = GotchaType.XMAS_2026.createGotcha()
        val endAt = GotchaType.XMAS_2026.endAt!!

        it("마감 시각까지는 뽑을 수 있다.") {
            xmasGotcha.random(2000L, endAt).shouldNotBeNull()
        }

        it("마감 시각이 지나면 IllegalArgumentException을 던진다.") {
            shouldThrowWithMessage<IllegalArgumentException>("Gotcha XMAS_2026 has ended") {
                xmasGotcha.random(2000L, endAt.plusSeconds(1))
            }
        }
    }

    describe("GotchaType.DEFAULT 는") {
        it("확률 1.0 을 캡슐 1000개로 펼치고, 확률이 낮아도 1개는 넣는다.") {
            val counts = GotchaType.DEFAULT.createGotcha().countCapsulesByName()

            counts["GOOSE"] shouldBe 1000
            counts["RABBIT_BROWN_RUDOLPH"] shouldBe 7
            counts["HAMSTER_SNOW_SWEET_POTATO"] shouldBe 9
            counts["UNICORN"] shouldBe 1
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
    }
})
