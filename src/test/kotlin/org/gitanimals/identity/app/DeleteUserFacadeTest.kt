package org.gitanimals.identity.app

import com.ninjasquad.springmockk.MockkBean
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.throwables.shouldThrowExactly
import io.kotest.core.annotation.DisplayName
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.verify
import org.gitanimals.auction.domain.Product
import org.gitanimals.auction.domain.ProductRepository
import org.gitanimals.auction.domain.ProductService
import org.gitanimals.auction.domain.ProductState
import org.gitanimals.auction.infra.AuctionUserDeletedEventListener
import org.gitanimals.core.AuthorizationException
import org.gitanimals.core.event.UserDeleted
import org.gitanimals.core.redis.RedisConfiguration
import org.gitanimals.coupon.domain.Coupon
import org.gitanimals.coupon.domain.CouponRepository
import org.gitanimals.coupon.domain.CouponService
import org.gitanimals.coupon.infra.CouponUserDeletedEventListener
import org.gitanimals.identity.domain.*
import org.gitanimals.identity.infra.JwtTokenManager
import org.gitanimals.inbox.domain.InboxRepository
import org.gitanimals.inbox.domain.InboxService
import org.gitanimals.inbox.domain.inbox
import org.gitanimals.inbox.infra.InboxUserDeletedEventListener
import org.gitanimals.quiz.domain.approved.QuizRepository
import org.gitanimals.quiz.domain.approved.QuizService
import org.gitanimals.quiz.domain.context.QuizSolveContextRepository
import org.gitanimals.quiz.domain.context.QuizSolveContextService
import org.gitanimals.quiz.domain.context.quizSolveContext
import org.gitanimals.quiz.domain.not_approved.NotApprovedQuizRepository
import org.gitanimals.quiz.domain.not_approved.NotApprovedQuizService
import org.gitanimals.quiz.domain.quiz.notApprovedQuiz
import org.gitanimals.quiz.domain.quiz.quiz
import org.gitanimals.quiz.infra.QuizUserDeletedEventListener
import org.gitanimals.shop.domain.DropPersona
import org.gitanimals.shop.domain.DropPersonaRepository
import org.gitanimals.shop.domain.DropPersonaService
import org.gitanimals.shop.infra.ShopUserDeletedEventListener
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestComponent
import org.springframework.context.event.EventListener
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.data.repository.findByIdOrNull
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.TestPropertySource

@DataJpaTest
@ContextConfiguration(
    classes = [
        RedisContainer::class,
        RedisConfiguration::class,
        JwtTokenManager::class,
        UserService::class,
        UserFacade::class,
        RefreshTokenFacade::class,
        DeleteUserFacade::class,
        ProductService::class,
        AuctionUserDeletedEventListener::class,
        CouponService::class,
        CouponUserDeletedEventListener::class,
        InboxService::class,
        InboxUserDeletedEventListener::class,
        QuizService::class,
        NotApprovedQuizService::class,
        QuizSolveContextService::class,
        QuizUserDeletedEventListener::class,
        DropPersonaService::class,
        ShopUserDeletedEventListener::class,
        FailableUserDeletedListener::class,
    ]
)
@EntityScan(basePackages = ["org.gitanimals"])
@EnableJpaRepositories(
    basePackages = [
        "org.gitanimals.identity.domain",
        "org.gitanimals.auction.domain",
        "org.gitanimals.coupon.domain",
        "org.gitanimals.inbox.domain",
        "org.gitanimals.quiz.domain",
        "org.gitanimals.shop.domain",
    ]
)
@TestPropertySource("classpath:test.properties")
@DisplayName("DeleteUserFacade 클래스의")
internal class DeleteUserFacadeTest(
    private val deleteUserFacade: DeleteUserFacade,
    private val userFacade: UserFacade,
    private val refreshTokenFacade: RefreshTokenFacade,
    private val tokenManager: TokenManager,
    private val failableUserDeletedListener: FailableUserDeletedListener,
    private val userRepository: UserRepository,
    private val productRepository: ProductRepository,
    private val couponRepository: CouponRepository,
    private val inboxRepository: InboxRepository,
    private val quizRepository: QuizRepository,
    private val notApprovedQuizRepository: NotApprovedQuizRepository,
    private val quizSolveContextRepository: QuizSolveContextRepository,
    private val dropPersonaRepository: DropPersonaRepository,
    @Value("\${login.secret}") private val loginSecret: String,
    @MockkBean(relaxed = true) private val renderApi: RenderApi,
) : DescribeSpec({

    beforeEach {
        failableUserDeletedListener.fail = false
        every { renderApi.deleteUser(any(), any(), any(), any()) } returns Unit
    }

    afterEach {
        listOf(
            userRepository, productRepository, couponRepository, inboxRepository, quizRepository,
            notApprovedQuizRepository, quizSolveContextRepository, dropPersonaRepository,
        ).forEach { it.deleteAll() }
    }

    fun saveProduct(sellerId: Long, personaId: Long, state: ProductState): Product {
        val product = Product.of(sellerId, personaId, "CAT", 1, 100L)
        when (state) {
            ProductState.ON_SALE -> {}
            ProductState.WAIT_DELETE -> product.waitDelete()
            ProductState.WAIT_SOLD_OUT -> product.waitBuy(OTHER_USER_ID)
            ProductState.SOLD_OUT -> {
                product.waitBuy(OTHER_USER_ID)
                product.buy()
            }
        }
        return productRepository.save(product)
    }

    describe("deleteUser 메소드는") {
        context("token에 해당하는 유저가 있으면,") {
            it("render 서버에 삭제를 요청하고 유저와 유저의 데이터만 삭제한다.") {
                val user = userRepository.save(user().apply { givePoint(100, "test") })
                val token = tokenManager.createToken(user)

                val userIds = listOf(user.id, OTHER_USER_ID)
                userIds.forEach { userId ->
                    couponRepository.save(Coupon.newCoupon(userId, "NEW_USER_BONUS_PET"))
                    inboxRepository.save(inbox(userId = userId))
                    notApprovedQuizRepository.save(notApprovedQuiz(userId = userId))
                    quizSolveContextRepository.save(quizSolveContext(userId = userId))
                    dropPersonaRepository.save(DropPersona.of(1L, userId))
                }
                val quiz = quizRepository.save(quiz(userId = user.id))
                val otherQuiz = quizRepository.save(quiz(userId = OTHER_USER_ID))
                saveProduct(user.id, 1L, ProductState.ON_SALE)
                saveProduct(user.id, 2L, ProductState.WAIT_DELETE)
                val waitSoldOut = saveProduct(user.id, 3L, ProductState.WAIT_SOLD_OUT)
                val soldOut = saveProduct(user.id, 4L, ProductState.SOLD_OUT)
                val otherProduct = saveProduct(OTHER_USER_ID, 5L, ProductState.ON_SALE)

                deleteUserFacade.deleteUser(token)

                verify(exactly = 1) {
                    renderApi.deleteUser(user.id, "devxb", EntryPoint.GITHUB, "devxb")
                }
                userRepository.findAll().shouldBeEmpty()
                couponRepository.findAll().map { it.userId } shouldBe listOf(OTHER_USER_ID)
                inboxRepository.findAll().map { it.userId } shouldBe listOf(OTHER_USER_ID)
                notApprovedQuizRepository.findAll().map { it.userId } shouldBe listOf(OTHER_USER_ID)
                quizSolveContextRepository.findAll().map { it.userId } shouldBe listOf(OTHER_USER_ID)
                dropPersonaRepository.findAll().map { it.droppedUserId } shouldBe listOf(OTHER_USER_ID)
                quizRepository.findByIdOrNull(quiz.id)!!.userId shouldBe 0L
                quizRepository.findByIdOrNull(otherQuiz.id)!!.userId shouldBe OTHER_USER_ID
                productRepository.findAll().map { it.id }.toSet() shouldBe
                        setOf(waitSoldOut.id, soldOut.id, otherProduct.id)
            }

            it("이후 같은 token과 refresh token을 사용할 수 없다.") {
                val user = userRepository.save(user())
                val token = tokenManager.createToken(user)
                val refreshToken = refreshTokenFacade.generateRefreshToken(loginSecret, token.withType())

                deleteUserFacade.deleteUser(token)

                shouldThrowExactly<AuthorizationException> { userFacade.getUserByToken(token) }
                shouldThrowExactly<AuthorizationException> { deleteUserFacade.deleteUser(token) }
                shouldThrowExactly<AuthorizationException> {
                    refreshTokenFacade.getTokenByRefreshToken(loginSecret, refreshToken)
                }
                shouldThrowExactly<AuthorizationException> {
                    refreshTokenFacade.generateRefreshToken(loginSecret, token.withType())
                }
            }
        }

        context("render 서버의 삭제가 실패하면,") {
            it("유저를 삭제하지 않는다.") {
                val user = userRepository.save(user())
                every {
                    renderApi.deleteUser(any(), any(), any(), any())
                } throws IllegalStateException("render fail")

                shouldThrow<IllegalStateException> {
                    deleteUserFacade.deleteUser(tokenManager.createToken(user))
                }

                userRepository.findByIdOrNull(user.id).shouldNotBeNull()
            }
        }

        context("다른 컨텍스트의 삭제가 실패하면,") {
            it("모두 롤백하고, 다시 요청할 수 있다.") {
                val user = userRepository.save(user())
                val token = tokenManager.createToken(user)
                inboxRepository.save(inbox(userId = user.id))
                failableUserDeletedListener.fail = true

                shouldThrow<IllegalStateException> { deleteUserFacade.deleteUser(token) }

                userRepository.findByIdOrNull(user.id).shouldNotBeNull()
                inboxRepository.findByUserId(user.id).size shouldBe 1

                failableUserDeletedListener.fail = false
                deleteUserFacade.deleteUser(token)

                userRepository.findAll().shouldBeEmpty()
                inboxRepository.findAll().shouldBeEmpty()
            }
        }
    }
}) {
    private companion object {
        private const val OTHER_USER_ID = 999L
    }
}

@TestComponent
internal class FailableUserDeletedListener {

    var fail = false

    @Order(Ordered.LOWEST_PRECEDENCE)
    @EventListener(UserDeleted::class)
    fun handleUserDeleted(userDeleted: UserDeleted) {
        check(fail.not()) { "Fail to handle user deleted" }
    }
}
