package org.gitanimals.quiz.infra

import org.gitanimals.core.event.UserDeleted
import org.gitanimals.quiz.domain.approved.QuizService
import org.gitanimals.quiz.domain.context.QuizSolveContextService
import org.gitanimals.quiz.domain.not_approved.NotApprovedQuizService
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class QuizUserDeletedEventListener(
    private val quizService: QuizService,
    private val notApprovedQuizService: NotApprovedQuizService,
    private val quizSolveContextService: QuizSolveContextService,
) {

    @EventListener(UserDeleted::class)
    fun handleUserDeleted(userDeleted: UserDeleted) {
        quizService.anonymizeAllByUserId(userDeleted.userId)
        notApprovedQuizService.deleteAllByUserId(userDeleted.userId)
        quizSolveContextService.deleteAllByUserId(userDeleted.userId)
    }
}
