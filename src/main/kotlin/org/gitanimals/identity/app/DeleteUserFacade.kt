package org.gitanimals.identity.app

import org.gitanimals.identity.domain.UserService
import org.springframework.stereotype.Component

@Component
class DeleteUserFacade(
    private val userFacade: UserFacade,
    private val userService: UserService,
    private val refreshTokenFacade: RefreshTokenFacade,
    private val renderApi: RenderApi,
) {

    // user를 마지막에 삭제해야, 중간에 실패해도 같은 토큰으로 다시 요청할 수 있다.
    fun deleteUser(token: Token) {
        val user = userFacade.getUserByToken(token)
        val authenticationId = user.findAuthenticationId()
            ?: throw IllegalArgumentException("Cannot delete user cause authenticationId is not set. Login again. userId: \"${user.id}\"")

        renderApi.deleteUser(
            userId = user.id,
            username = user.getName(),
            entryPoint = user.getEntryPoint(),
            authenticationId = authenticationId,
        )
        refreshTokenFacade.deleteRefreshToken(user.id)
        userService.deleteUser(user.id)
    }
}
