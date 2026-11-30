package org.gitanimals.quiz.domain.context

import jakarta.persistence.LockModeType
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import java.time.LocalDate

interface QuizSolveContextRepository : JpaRepository<QuizSolveContext, Long> {

    fun findQuizSolveContextByUserIdAndSolvedAt(
        userId: Long,
        solvedAt: LocalDate,
    ): QuizSolveContext?

    @Query("select q from QuizSolveContext q join fetch q.quizSolveContextQuiz where q.id = :id and q.userId = :userId")
    fun findByIdAndUserId(
        id: Long,
        userId: Long,
    ): QuizSolveContext?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select q from QuizSolveContext q join fetch q.quizSolveContextQuiz where q.id = :id and q.userId = :userId")
    fun findByIdAndUserIdWithLock(
        id: Long,
        userId: Long,
    ): QuizSolveContext?

    @Query(
        """
        select q
        from QuizSolveContext q
        where q.userId = :userId
          and q.id < :lastId
        order by q.id desc
        """
    )
    fun findAllByUserIdAndCursor(
        userId: Long,
        lastId: Long,
        pageable: Pageable,
    ): List<QuizSolveContext>

    fun findAllByUserId(userId: Long): List<QuizSolveContext>
}
