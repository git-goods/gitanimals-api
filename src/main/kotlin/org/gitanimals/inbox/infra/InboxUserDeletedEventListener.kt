package org.gitanimals.inbox.infra

import org.gitanimals.core.event.UserDeleted
import org.gitanimals.inbox.domain.InboxService
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class InboxUserDeletedEventListener(
    private val inboxService: InboxService,
) {

    @EventListener(UserDeleted::class)
    fun handleUserDeleted(userDeleted: UserDeleted) {
        inboxService.deleteAllByUserId(userDeleted.userId)
    }
}
