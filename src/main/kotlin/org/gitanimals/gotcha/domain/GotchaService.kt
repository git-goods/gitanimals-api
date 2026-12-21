package org.gitanimals.gotcha.domain

import org.gitanimals.gotcha.domain.response.GotchaResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
@Transactional(readOnly = true)
class GotchaService {

    fun gotcha(point: Long, type: GotchaType, now: Instant = Instant.now()): GotchaResponse {
        require(type.isOpen(now)) { "Gotcha ${type.name} has ended" }

        return gotchas.getValue(type).random(point)
    }

    private companion object {
        val gotchas = GotchaType.entries.associateWith { it.createGotcha() }
    }
}
