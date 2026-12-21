# Gotcha

pet을 뽑기 할 수 있습니다.

> [!IMPORTANT]   
> 기존 단일 뽑기 API는 RequestHeader에 아무값도 넣지 마세요.   
> count가 추가된 뽑기는 RequestHeader에 ApiVersion=2 를 입력해야합니다.

## Request

### HTTP METHOD : `POST`

### url : `https://api.gitanimals.org/gotchas?type={gotcha-type}?count={count}`

### RequestHeader

- Authorization: `{token}`
- ApiVersion: 3 // 아무값도 넣지 않을시 버전 1 api로 매핑됩니다.

### Request param

- gotcha-type: gotcha에 사용할 뽑기 기계의 type입니다. 입력 가능한 type은 아래와 같습니다.   
  입력 가능한 type : `DEFAULT`, `XMAS_2026`
  - `DEFAULT`: 1회 1000 포인트.
  - `XMAS_2026`: 크리스마스 2026 이벤트 추가 뽑기. 1회 2000 포인트, 횟수 제한 없음.
    2026-12-31 23:59:59 KST 가 지나면 400 을 반환합니다.
    확률은 `GINGERBREAD` 50%, `GINGERBREAD_SMILE` 30%, `GINGERBREAD_DOT` 15%, `GINGERBREAD_ICING` 4%, `POLAR_BEAR` 1% 입니다.
- count: 뽑을 횟수 입니다. 아무것도 입력하지 않을시, 1로 매핑됩니다.

# Response

성공시 이름, 뽑히는 확률을 반환합니다.

``` json
{
  "gotchaResults": [
    {
      "name" : "CAT",
      "dropRate" : "0.2"
    },
    {
      "name" : "LITTLE_CHICK",
      "dropRate" : "0.9"
    }
  ]
}
```

### 400 error
- 포인트가 부족할 경우 발생 가능
- 기간이 끝난 type 으로 요청할 경우 발생 가능
- 요청 이상

### 500 error 
- 서버 이슈
