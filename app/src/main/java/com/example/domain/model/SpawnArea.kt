package com.example.domain.model

enum class SpawnArea(val id: String, val displayName: String, val description: String) {
    DOWNTOWN("downtown", "도심 탐색", "전류가 흔들리는 번화한 도심가. 전기, 강철, 노멀, 독 타입 기운이 강합니다."),
    PARK("park", "공원 탐색", "풀과 나무가 울창한 평화로운 공원. 풀, 벌레, 비행 타입이 주로 서식합니다."),
    RIVER("river", "하천 탐색", "강바람이 차가운 한강 강변. 물, 벌레, 전기 타입 기척이 느껴집니다."),
    NIGHT_ALLEY("night_alley", "야간 골목 탐색", "그림자가 짙게 깔린 조용한 뒷골목. 고스트, 악, 독 타입이 출현합니다."),
    SECRET_NEST("secret_nest", "비밀 둥지 탐색", "차원이 왜곡된 숨겨진 공간. 드래곤, 에스퍼 타입 및 오늘의 희귀 출현 확률이 증가합니다.")
}
