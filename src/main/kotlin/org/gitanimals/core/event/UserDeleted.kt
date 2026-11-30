package org.gitanimals.core.event

/**
 * 유저를 삭제하는 트랜잭션 안에서 동기로 발행된다. 리스너가 실패하면 유저 삭제도 롤백된다.
 */
data class UserDeleted(
    val userId: Long,
)
