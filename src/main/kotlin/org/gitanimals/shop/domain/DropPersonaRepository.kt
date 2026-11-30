package org.gitanimals.shop.domain

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface DropPersonaRepository : JpaRepository<DropPersona, Long> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from DropPersona as d where d.droppedUserId = :userId")
    fun deleteAllByDroppedUserId(@Param("userId") userId: Long)
}
