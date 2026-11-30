package org.gitanimals.quiz.domain.context

import jakarta.persistence.LockModeType
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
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

    @Query("select q.id from QuizSolveContext as q where q.userId = :userId")
    fun findAllIdsByUserId(@Param("userId") userId: Long): List<Long>

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from QuizSolveContextQuiz as q where q.quizSolveContext.id in :ids")
    fun deleteAllQuizsByContextIds(@Param("ids") ids: List<Long>)

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from QuizSolveContext as q where q.id in :ids")
    fun deleteAllByContextIds(@Param("ids") ids: List<Long>)
}
