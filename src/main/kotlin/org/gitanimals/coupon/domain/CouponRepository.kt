package org.gitanimals.coupon.domain

import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface CouponRepository : JpaRepository<Coupon, Long> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from coupon as c where code = :code and c.userId = :userId")
    fun deleteByUserIdAndCode(@Param("userId") userId: Long, @Param("code") code: String)

    fun existsByUserIdAndCode(userId: Long, code: String): Boolean

    fun findAllByUserId(userId: Long): List<Coupon>

    fun findAllByCodeIn(codes: List<String>, pageable: Pageable): List<Coupon>

    fun findAllByCodeInAndUsername(codes: List<String>, username: String): List<Coupon>

    @Query("select c.pet as pet, count(c) as count from coupon c where c.code in :codes group by c.pet")
    fun countByPet(@Param("codes") codes: List<String>): List<PetCount>

    interface PetCount {
        val pet: String?
        val count: Long
    }
}
