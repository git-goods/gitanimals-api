# Delete user by token

토큰에 해당하는 유저를 탈퇴시킵니다. 되돌릴 수 없습니다.

- 삭제: 유저, 포인트, refresh token, 펫, 배경, 판매중인 경매 상품, 우편함, 쿠폰, 승인되지 않은 퀴즈, 퀴즈 풀이 기록, 판매한 펫 기록, 랭킹
- 유지: 판매 완료된 경매 기록
- 익명화: 승인된 퀴즈의 작성자, 유저 랭킹 수상 기록
- 길드: 길드장이라면 기여도가 가장 높은 멤버에게 길드장을 넘기고, 멤버가 없으면 길드를 해산합니다.

요청이 실패하면 같은 토큰으로 다시 요청할 수 있습니다.

## Request
### HTTP METHOD : `DELETE`
### url : `https://api.gitanimals.org/users`
### RequestHeader
- Authorization: `{token}`

## Response
200 OK

탈퇴한 유저의 토큰으로 요청하면 401을 응답합니다.
