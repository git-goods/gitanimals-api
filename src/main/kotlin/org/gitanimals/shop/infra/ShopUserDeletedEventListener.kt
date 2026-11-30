package org.gitanimals.shop.infra

import org.gitanimals.core.event.UserDeleted
import org.gitanimals.shop.domain.DropPersonaService
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class ShopUserDeletedEventListener(
    private val dropPersonaService: DropPersonaService,
) {

    @EventListener(UserDeleted::class)
    fun handleUserDeleted(userDeleted: UserDeleted) {
        dropPersonaService.deleteAllByUserId(userDeleted.userId)
    }
}
