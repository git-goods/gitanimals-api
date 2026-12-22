package org.gitanimals.gotcha.app.event

// 포인트 뽑기가 끝나(포인트 차감·펫 지급까지) 성공한 뒤 발행한다. type 은 GotchaType 이름이다.
data class GotchaDrawn(
    val userId: Long,
    val username: String,
    val type: String,
    val pets: List<String>,
)
