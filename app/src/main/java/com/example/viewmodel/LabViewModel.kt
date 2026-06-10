package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.repository.CollectionRepository
import com.example.data.repository.GameProgressRepository
import com.example.domain.model.Pokemon
import com.example.domain.model.SpawnArea
import com.example.domain.model.WorldState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

class LabViewModel(
    private val collectionRepository: CollectionRepository,
    private val gameProgressRepository: GameProgressRepository
) : ViewModel() {

    data class LabStats(
        val totalCaught: Int,
        val uniqueCount: Int,
        val collectionPercent: Float, // index out of 151
        val mostCaughtType: String?,
        val highestAttackPokemon: Pokemon?,
        val fastestPokemon: Pokemon?,
        val highestLevelPokemon: Pokemon?,
        val recommendedArea: SpawnArea,
        val recommendedReason: String
    )

    data class QuestItem(
        val id: String,
        val title: String,
        val description: String,
        val currentProgress: Int,
        val targetProgress: Int,
        val goldReward: Int,
        val itemReward: String?,
        val completed: Boolean,
        val claimed: Boolean
    )

    private val _worldState = MutableStateFlow<WorldState?>(null)

    // Exposed reactive wallet & inventory flows
    val gold: StateFlow<Int> = gameProgressRepository.gold
    val inventory: StateFlow<List<String>> = gameProgressRepository.inventory
    val activeTitle: StateFlow<String> = gameProgressRepository.activeTitle
    val unlockedTitles: StateFlow<List<String>> = gameProgressRepository.unlockedTitles

    // Reactive quest list
    val quests: StateFlow<List<QuestItem>> = combine(
        gameProgressRepository.questWaterCatchCount,
        gameProgressRepository.questExploreCount,
        gameProgressRepository.questBattleWinCount,
        gameProgressRepository.questGhostFound,
        gameProgressRepository.claimedQuests
    ) { water, explore, battle, ghost, claimed ->
        listOf(
            QuestItem(
                id = "quest_water",
                title = "💧 물가 조사하기",
                description = "물 타입 몬스터 3마리 포획하기",
                currentProgress = water,
                targetProgress = 3,
                goldReward = 200,
                itemReward = "생명의 수정",
                completed = water >= 3,
                claimed = claimed.contains("quest_water")
            ),
            QuestItem(
                id = "quest_explore",
                title = "🧭 대탐색의 날",
                description = "주변 구역 10회 탐색 완료하기",
                currentProgress = explore,
                targetProgress = 10,
                goldReward = 300,
                itemReward = "신속의 나침반",
                completed = explore >= 10,
                claimed = claimed.contains("quest_explore")
            ),
            QuestItem(
                id = "quest_battle",
                title = "⚔️ 백전백승 승부사",
                description = "야생 전투에서 5회 승리하기",
                currentProgress = battle,
                targetProgress = 5,
                goldReward = 200,
                itemReward = "태양의 목걸이",
                completed = battle >= 5,
                claimed = claimed.contains("quest_battle")
            ),
            QuestItem(
                id = "quest_ghost",
                title = "🔮 심령 현상 추적",
                description = "고스트, 악, 독 타입 중 1마리 이상 발견 또는 포획 시 완료",
                currentProgress = if (ghost) 1 else 0,
                targetProgress = 1,
                goldReward = 150,
                itemReward = "수호의 부적",
                completed = ghost,
                claimed = claimed.contains("quest_ghost")
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Exposed DB stats
    val stats: StateFlow<LabStats?> = combine(
        collectionRepository.allCapturedFlow,
        _worldState
    ) { capturedList, world ->
        if (capturedList.isEmpty()) {
            return@combine LabStats(
                totalCaught = 0,
                uniqueCount = 0,
                collectionPercent = 0f,
                mostCaughtType = "없음",
                highestAttackPokemon = null,
                fastestPokemon = null,
                highestLevelPokemon = null,
                recommendedArea = SpawnArea.PARK,
                recommendedReason = "웨더몬을 포획하면 박사님의 인공지능 기후 분석 장치로 정밀 검진을 시작할 수 있습니다. 지금 인근 공원에 출현 속도가 높으니 선두 탐색해 보세요!"
            )
        }

        val total = capturedList.size
        val uniqueList = capturedList.distinctBy { it.name.lowercase(Locale.getDefault()) }
        val unique = uniqueList.size
        val percent = (unique.toFloat() / 151f * 100f).coerceAtMost(100f)

        // Find most caught type
        val flatTypes = capturedList.flatMap { it.types }
        val mostCaughtType = flatTypes.groupBy { it }
            .maxByOrNull { it.value.size }?.key ?: "없음"

        // Active stat calculations (uses level-scaled values instead of base stats!)
        val highestAttack = capturedList.maxByOrNull { it.currentAttack }
        val fastest = capturedList.maxByOrNull { it.currentSpeed }
        val highestLvl = capturedList.maxByOrNull { it.level }

        // Recommend Area depending on current Weather State
        val weather = world?.weather ?: "흐림"
        val timeOfDay = world?.timeOfDay ?: "낮"

        val (recArea, recReason) = when {
            weather == "비" -> Pair(
                SpawnArea.RIVER,
                "현재 비가 내리는 기후 조건으로 하천 및 호수 부근의 습도가 치솟아 파도치는 물 타입 몬스터들이 대대적으로 서식 구도를 틀고 있습니다!"
            )
            weather == "눈" -> Pair(
                SpawnArea.SECRET_NEST,
                "함박눈과 찬 공기가 대기를 가득 메워 신비로운 비밀 둥지 차원문 내부 얼음 결정 몬스터들이 높은 전투력으로 모여들고 있습니다."
            )
            weather == "맑음" -> Pair(
                SpawnArea.PARK,
                "공원의 푸른 잔디와 따스한 햇빛 광합성이 시너지를 내 풀, 비행, 강인한 불꽃 기류 야생 몬스터들이 신나게 야외로 기포를 불고 있습니다."
            )
            timeOfDay == "밤" || weather == "흐림" || weather == "안개" -> Pair(
                SpawnArea.NIGHT_ALLEY,
                "대기가 흐릿하고 기압이 낮아 골못길 고스트와 악의 그림자 원소 기척이 농밀하게 흩어져 기습 출현 가능 포고가 짙습니다."
            )
            else -> Pair(
                SpawnArea.DOWNTOWN,
                "지자기 전류와 고밀도 전파가 흐르는 번잡한 도심 거리에서 전기와 영리의 강철 타입 몬스터들이 높은 감도로 충전 상태를 띠고 비치됩니다."
            )
        }

        LabStats(
            totalCaught = total,
            uniqueCount = unique,
            collectionPercent = percent,
            mostCaughtType = mostCaughtType,
            highestAttackPokemon = highestAttack,
            fastestPokemon = fastest,
            highestLevelPokemon = highestLvl,
            recommendedArea = recArea,
            recommendedReason = recReason
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // AI Lab Forecast States
    private val _aiForecast = MutableStateFlow<String>("연구소 인공지능 분석 가동 상태 대기 중...")
    val aiForecast: StateFlow<String> = _aiForecast

    fun updateWorldContext(worldState: WorldState) {
        _worldState.value = worldState
        generateAiForecast(worldState)
    }

    fun selectTitle(title: String) {
        gameProgressRepository.selectTitle(title)
    }

    fun claimQuest(quest: QuestItem) {
        if (quest.completed && !quest.claimed) {
            gameProgressRepository.claimQuest(quest.id, quest.goldReward, quest.itemReward)
        }
    }

    fun forceResetQuests() {
        gameProgressRepository.resetDaily()
    }

    // Gemini API Request Client
    private fun generateAiForecast(world: WorldState) {
        viewModelScope.launch {
            _aiForecast.value = "📜 인공지능 기후 위성 연결 중마치..."
            
            val prompt = """
                당신은 '웨더몬' 연구소의 천재 기후 인공지능 박사입니다.
                현재 기후 환경 정보를 바탕으로 한국어 기보 형식 연구소 브리핑 리포트를 작성하십시오.
                
                [현재 지리 정보]
                위치: ${world.location}
                지역 기후: ${world.weather} (온도: ${world.temperature}°C)
                시간대: ${world.timeOfDay}
                월드 명칭: ${world.worldName}
                
                [작성 규격]
                - 1인칭 과학자(~구먼, ~했네, ~일세 비격식적 혹은 정중한 지적 풍미 구사) 말투 사용
                - 기압 기온 날씨 기반 몬스터 출현 확률 변화를 미려하고 그럴싸한 설정 과학으로 융합
                - 추천 탐색 구역 1곳 제안
                - 3문장 분량의 개괄 보고서 작성
            """.trimIndent()

            val response = callGeminiApi(prompt)
            _aiForecast.value = response ?: getHeuristicFallback(world)
        }
    }

    private suspend fun callGeminiApi(prompt: String): String? = withContext(Dispatchers.IO) {
        val key = BuildConfig.GEMINI_API_KEY
        if (key.isEmpty() || key == "MY_GEMINI_API_KEY") {
            return@withContext null
        }

        try {
            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            val jsonRequest = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val requestBody = jsonRequest.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$key")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val bodyString = response.body?.string() ?: return@withContext null
                val jsonResponse = JSONObject(bodyString)
                val candidates = jsonResponse.getJSONArray("candidates")
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.getJSONObject("content")
                val parts = content.getJSONArray("parts")
                val firstPart = parts.getJSONObject(0)
                return@withContext firstPart.getString("text")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun getHeuristicFallback(world: WorldState): String {
        return when (world.weather) {
            "비" -> """
                허허, 날씨 센서를 보니 온통 수령이 가득하구먼! 대기 중 축적된 전하가 하천 기린 습지 부근의 몰아치는 푸른 물 전지 부근에 폭발적으로 집결하고 있네. 번개의 지자기 진동 역시 유달리 정밀하여 물 타입과 전기 타입의 파괴적인 습격 가능성이 75% 상승하였네! 자네가 하천(River) 구역을 면밀하게 순찰한다면 희귀 닻줄 몬스터를 조우할 가능성이 드높을 걸세!
            """.trimIndent()
            "눈" -> """
                이런이런, 차가운 빙극 한기가 전파 수신을 얼려버릴 지경이군! 혹한 기압 벨트가 비밀 둥지에 우연히 축적되며 영리의 공간 균열을 직경 2km 폭으로 뒤틀고 있네. 얼음 결정의 광채와 염동 에너가 공명하고 있으니 두터운 옷을 껴입어야 할 걸세. 비밀 둥지(Secret Nest) 차원문 뒤에 숨어 성에를 부는 얼음 에스퍼 몬스터를 수집해 봄이 지혜의 척도겠네!
            """.trimIndent()
            "맑음" -> """
                흐음, 광합성 양자에너지가 아주 비장하게 방출되고 있어 기분이 매우 쾌청하구먼! 자외선 입자가 평화 공원의 잔디 세포와 격렬히 반작용하며 온갖 비행과 격투 식물 타입들이 대규모의 원동력으로 군락을 구성했네. 풀벌레 역시 공원의 나무 둥지 밑에서 신비로운 부적 정기를 흡입 중이니 공원(Park) 탐사에 즉시 집중해 보게나!
            """.trimIndent()
            "흐림", "안개" -> """
                음, 어슬렁거리는 기류 밀도가 과중하여 야습의 심기가 아주 짙구먼. 대지 위 지중해성 저압부가 뒷골목과 도심 폐허 깊숙한 무덤 뒤를 메우며 고스트, 배신의 독기 타입 포켓 에너지들을 소폭 압정 배치해 나열하였네. 우산 없이도 숨이 깔리는 골목길(Night Alley) 구역의 음기가 극대화되어 전율의 몬스터 획득 기포가 높을 걸루 예상되네!
            """.trimIndent()
            else -> """
                연구팀 전대 무리 기상 스위치가 도심 고압 전류로 번쩍거리네! 전파와 지자 자철 강철 밀도가 자웅을 가리는 도심지(Downtown) 구역이 아주 안성맞춤의 자력선 배전반 노선을 이루었구먼. 영리하고 빠릿한 전기 강철 합금형 수집이 시급하니, 즉시 스마트 패드를 쥐고 도심 복판에서 영전기를 포식 시동해 보게나!
            """.trimIndent()
        }
    }

    companion object {
        fun provideFactory(
            repository: CollectionRepository,
            progressRepository: GameProgressRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LabViewModel(repository, progressRepository) as T
                }
            }
    }
}
