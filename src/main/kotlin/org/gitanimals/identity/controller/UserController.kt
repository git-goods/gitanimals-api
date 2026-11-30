package org.gitanimals.identity.controller

import org.gitanimals.identity.app.DeleteUserFacade
import org.gitanimals.identity.app.Token
import org.gitanimals.identity.app.UserFacade
import org.gitanimals.identity.controller.request.UsernameUpdateRequest
import org.gitanimals.identity.controller.response.UserResponse
import org.gitanimals.identity.domain.EntryPoint
import org.gitanimals.identity.domain.UserService
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
class UserController(
    private val userFacade: UserFacade,
    private val userService: UserService,
    private val deleteUserFacade: DeleteUserFacade,
) {

    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/users")
    fun getUserByToken(
        @RequestHeader(HttpHeaders.AUTHORIZATION) token: String,
    ): UserResponse {
        val user = userFacade.getUserByToken(Token.from(token))
        return UserResponse.from(user)
    }

    @ResponseStatus(HttpStatus.OK)
    @DeleteMapping("/users")
    fun deleteUserByToken(
        @RequestHeader(HttpHeaders.AUTHORIZATION) token: String,
    ) {
        deleteUserFacade.deleteUser(Token.from(token))
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/internals/users/{user-id}")
    fun getUserById(
        @PathVariable("user-id") userId: Long,
    ): UserResponse {
        val user = userService.getUserById(userId)
        return UserResponse.from(user)
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/internals/users/by-name/{name}")
    fun getUserByName(
        @PathVariable("name") username: String,
        @RequestParam(
            name = "entryPoint",
            defaultValue = "GITHUB",
        )
        entryPoint: EntryPoint = EntryPoint.GITHUB,
    ): UserResponse {
        val user = userService.getUserByNameAndEntryPoint(username, entryPoint)
        return UserResponse.from(user)
    }

    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/internals/users/points/decreases")
    fun decreaseUserPoints(
        @RequestHeader(HttpHeaders.AUTHORIZATION) token: String,
        @RequestParam("point") point: Long,
        @RequestParam("idempotency-key") idempotencyKey: String,
    ) {
        userFacade.decreasePoint(Token.from(token), idempotencyKey, point)
    }

    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/internals/users/points/increases")
    fun increaseUserPoints(
        @RequestHeader(HttpHeaders.AUTHORIZATION) token: String,
        @RequestParam("point") point: Long,
        @RequestParam("idempotency-key") idempotencyKey: String,
    ) {
        userFacade.increasePoint(Token.from(token), idempotencyKey, point)
    }

    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/internals/users/points/decreases/{user-id}")
    fun decreaseUserPointsById(
        @PathVariable("user-id") userId: Long,
        @RequestParam("point") point: Long,
        @RequestParam("idempotency-key") idempotencyKey: String,
    ) {
        userService.decreasePoint(userId, idempotencyKey, point)
    }

    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/internals/users/points/increases/{user-id}")
    fun increaseUserPointsById(
        @PathVariable("user-id") userId: Long,
        @RequestParam("point") point: Long,
        @RequestParam("idempotency-key") idempotencyKey: String,
    ) {
        userService.increasePoint(userId, idempotencyKey, point)
    }

    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/internals/users/points/increases/by-username/{username}")
    fun increaseUserPointsByUsername(
        @PathVariable("username") username: String,
        @RequestParam("point") point: Long,
        @RequestParam("idempotency-key") idempotencyKey: String,
        @RequestParam(
            name = "entryPoint",
            defaultValue = "GITHUB",
        )
        entryPoint: EntryPoint = EntryPoint.GITHUB,
    ) {
        userService.increasePointByUsername(username, entryPoint, idempotencyKey, point)
    }

    @ResponseStatus(HttpStatus.OK)
    @PatchMapping("/internals/users")
    fun updateUserByAuthInfo(
        @RequestParam("entry-point") entryPoint: EntryPoint,
        @RequestParam("authentication-id") authenticationId: String,
        @RequestBody request: UsernameUpdateRequest,
    ) {
        userService.updateUsernameByEntryPointAndAuthenticationId(
            username = request.changedName,
            entryPoint = entryPoint,
            authenticationId = authenticationId,
        )
    }
}
