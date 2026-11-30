package org.gitanimals.quiz.domain.approved

import org.gitanimals.quiz.domain.core.Category
import org.gitanimals.quiz.domain.core.Language
import org.gitanimals.quiz.domain.core.Level
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface QuizRepository : JpaRepository<Quiz, Long> {

    @Query(
        """
        select q
        from Quiz q
        where q.id < :lastId
          and (:level is null or q.level = :level)
          and (:category is null or q.category = :category)
          and (:language is null or q.language = :language)
        order by q.id desc
        """
    )
    fun findAllByCursor(
        lastId: Long,
        level: Level?,
        category: Category?,
        language: Language?,
        pageable: Pageable,
    ): List<Quiz>

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Quiz as q set q.userId = 0 where q.userId = :userId")
    fun anonymizeAllByUserId(@Param("userId") userId: Long)
}
