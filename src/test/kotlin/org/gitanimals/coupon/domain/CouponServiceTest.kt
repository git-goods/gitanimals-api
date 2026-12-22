package org.gitanimals.coupon.domain

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrowWithMessage
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.equals.shouldBeEqual
import io.kotest.matchers.should
import io.kotest.matchers.shouldBe
import org.gitanimals.coupon.core.IdGenerator
import org.junit.jupiter.api.DisplayName
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.TestPropertySource
import java.time.Instant


@DataJpaTest
@ContextConfiguration(
    classes = [CouponService::class]
)
@TestPropertySource("classpath:test.properties")
@EntityScan(basePackages = ["org.gitanimals.coupon.domain"])
@EnableJpaRepositories(basePackages = ["org.gitanimals.coupon.domain"])
@DisplayName("CouponService 클래스의")
internal class CouponServiceTest(
    private val couponService: CouponService,
    private val couponRepository: CouponRepository,
    private val idempotencyRepository: IdempotencyRepository,
) : DescribeSpec({

    afterEach {
        couponRepository.deleteAll()
        idempotencyRepository.deleteAll()
    }

    describe("isValidCoupon 메소드는") {
        context("사용하지 않았으면서, 사용가능한 코드의 쿠폰이라면,") {
            val userId = 1L

            it("true를 반환한다.") {
                couponService.isValidCoupon(userId, VALID_COUPON_CODE) shouldBeEqual true
            }
        }

        context("사용할 수 없는 code의 쿠폰이라면,") {
            val userId = 1L
            val invalidCoupon = "IN_VALID_COUPON"

            it("false를 반환한다.") {
                couponService.isValidCoupon(userId, invalidCoupon) shouldBeEqual false
            }
        }

        context("이미 유저가 쿠폰을 사용했다면,") {
            val userId = 1L
            couponService.useCoupon(userId, VALID_COUPON_CODE)

            it("false를 반환한다.") {
                couponService.isValidCoupon(userId, VALID_COUPON_CODE) shouldBeEqual false
            }
        }
    }

    describe("useCoupon 메소드는") {
        context("사용하지 않은 쿠폰 코드가 들어오면,") {
            val userId = 1L

            it("쿠폰을 사용한다.") {
                shouldNotThrowAny { couponService.useCoupon(userId, VALID_COUPON_CODE) }
            }
        }

        context("이미 사용한 쿠폰 코드가 들어오면,") {
            val userId = 1L

            it("쿠폰을 사용하지 않고, 예외를 던진다.") {
                couponService.useCoupon(userId, VALID_COUPON_CODE)

                shouldThrowWithMessage<IllegalArgumentException>("Duplicated coupon use request") {
                    couponService.useCoupon(userId, VALID_COUPON_CODE)
                }
            }
        }

        context("뽑은 펫과 유저 이름을 함께 받으면,") {
            val userId = 1L

            it("쿠폰에 함께 저장한다.") {
                couponService.useCoupon(userId, "XMAS_2026", "POLAR_BEAR", "devxb")

                couponRepository.findAllByUserId(userId).single().should {
                    it.pet shouldBe "POLAR_BEAR"
                    it.username shouldBe "devxb"
                }
            }
        }
    }

    describe("deleteCoupon 메소드는") {
        context("유저의 아이디와 쿠폰코드를 받으면,") {
            val userId = 1L

            couponService.useCoupon(userId, VALID_COUPON_CODE)
            it("해당하는 쿠폰을 삭제한다.") {
                couponService.deleteCoupon(userId, VALID_COUPON_CODE)

                val coupons = couponRepository.findAll()
                coupons.isEmpty() shouldBeEqual true
            }
        }
    }

    describe("getCouponsByUserId 메소드는") {
        context("userId 를 입력받으면,") {
            val userId = 1L
            couponService.useCoupon(userId, VALID_COUPON_CODE)

            it("userId에 해당하는 유저가 사용한 Coupon 을 반환한다.") {
                val coupons = couponService.getCouponsByUserId(userId)

                coupons.shouldHaveSize(1)
                    .should {
                        it.first().userId shouldBeEqual userId
                    }
            }
        }
    }

    describe("recordEventDraw 메소드는") {
        it("같은 유저가 여러 번 뽑아도 모두 남기고 중복 사용 기록은 만들지 않는다") {
            couponService.recordEventDraw(1L, "devxb", "XMAS_2026_POINTS", "GINGERBREAD")
            couponService.recordEventDraw(1L, "devxb", "XMAS_2026_POINTS", "POLAR_BEAR")

            couponRepository.findAllByUserId(1L).map { it.pet } shouldBe listOf("GINGERBREAD", "POLAR_BEAR")
            idempotencyRepository.findAll() shouldHaveSize 0
        }
    }

    describe("이벤트 조회 메소드는") {
        fun saveDraw(userId: Long, username: String, code: String, pet: String, usedAt: String) =
            couponRepository.save(
                Coupon(IdGenerator.generate(), userId, code, Instant.parse(usedAt), pet, username)
            )

        beforeEach {
            saveDraw(1L, "devxb", "XMAS_2026", "POLAR_BEAR", "2026-12-24T00:00:00Z")
            saveDraw(1L, "devxb", "XMAS_2026_STAR_BONUS", "GINGERBREAD", "2026-12-24T00:01:00Z")
            saveDraw(2L, "sumi", "XMAS_2026", "GINGERBREAD", "2026-12-24T00:02:00Z")
            couponRepository.save(Coupon(IdGenerator.generate(), 3L, VALID_COUPON_CODE, Instant.parse("2026-12-24T00:03:00Z")))
        }

        it("getRecentEventCoupons 는 두 코드를 합쳐 최신순으로 limit 개를 반환한다") {
            couponService.getRecentEventCoupons(XMAS_CODES, 2).map { it.username to it.pet } shouldBe listOf(
                "sumi" to "GINGERBREAD",
                "devxb" to "GINGERBREAD",
            )
        }

        it("countEventPets 는 두 코드를 합쳐 펫별 수를 반환한다") {
            couponService.countEventPets(XMAS_CODES) shouldBe mapOf("POLAR_BEAR" to 1L, "GINGERBREAD" to 2L)
        }

        it("getEventCouponsByUsername 은 그 유저의 두 코드 결과를 반환한다") {
            couponService.getEventCouponsByUsername(XMAS_CODES, "devxb").map { it.pet }.toSet() shouldBe
                setOf("POLAR_BEAR", "GINGERBREAD")
        }
    }
}) {

    companion object {
        private val XMAS_CODES = listOf("XMAS_2026", "XMAS_2026_STAR_BONUS")
        private const val VALID_COUPON_CODE = "NEW_USER_BONUS_PET"
    }
}
