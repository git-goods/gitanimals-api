package org.gitanimals.identity.app

import org.gitanimals.identity.domain.EntryPoint
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.service.annotation.DeleteExchange

fun interface RenderApi {

    @DeleteExchange("/internals/users/{user-id}")
    fun deleteUser(
        @PathVariable("user-id") userId: Long,
        @RequestParam("username") username: String,
        @RequestParam("entry-point") entryPoint: EntryPoint,
        @RequestParam("authentication-id") authenticationId: String,
    )
}
