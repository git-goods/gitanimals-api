package org.gitanimals.auction.infra

import org.gitanimals.auction.domain.ProductService
import org.gitanimals.core.event.UserDeleted
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class AuctionUserDeletedEventListener(
    private val productService: ProductService,
) {

    @EventListener(UserDeleted::class)
    fun handleUserDeleted(userDeleted: UserDeleted) {
        productService.deleteAllUnsoldBySellerId(userDeleted.userId)
    }
}
