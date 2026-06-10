package com.example.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.model.SpawnArea
import com.example.domain.model.WorldState
import com.example.ui.component.LogBox
import com.example.ui.component.RetroButton
import com.example.ui.component.StatusCard
import com.example.ui.component.TypeBadge
import com.example.ui.theme.RetroGreen
import com.example.ui.theme.RetroSkyBlue
import com.example.ui.theme.RetroYellow
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalSurface
import com.example.viewmodel.ExploreViewModel
import java.util.Locale

@Composable
fun ExploreScreen(
    viewModel: ExploreViewModel,
    worldState: WorldState?,
    rareTypes: Pair<String, String>?,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
    ) {
        // Full Edge-to-Edge Retro Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF121214))
                .border(BorderStroke(1.dp, Color(0x1AFFFFFF)))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = "MONSTER DISCOVERY RPG CHANNEL",
                    color = RetroGreen,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "실시간 구역 탐색 & 배틀 레이더",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.5).sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "SYSTEM",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "ONLINE (v2.0)",
                    color = RetroGreen,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            if (worldState == null || rareTypes == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "⚠️ 전조 단계를 보정 중입니다...",
                        color = RetroYellow,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "먼저 '오늘의 월드' 탭에서 실시간 동기화를 완료하십시오.",
                        color = Color.LightGray,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
                return
            }

            when (val state = uiState) {
                is ExploreViewModel.ExploreUiState.Idle -> {
                    // Show Environmental status summary
                    LogBox(
                        logs = listOf(
                            "소속 위치 감지: ${worldState.location} (날씨: ${worldState.weather}, 시각: ${worldState.timeOfDay})",
                            "지역 레벨 변동계수 활성화 완료 (일반: Lv.1~5, 비밀둥지: Lv.5~10, 기상이변: Lv.10~20)",
                            "오늘의 주파수 증폭 원소: [${rareTypes.first.uppercase(Locale.getDefault())} / ${rareTypes.second.uppercase(Locale.getDefault())}]"
                        ),
                        title = "LOCAL BIOME INDEX CONTEXT",
                        borderColor = TerminalBorder,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Text(
                        text = "탐색할 구역을 선택하십시오:",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Render list of Areas
                    SpawnArea.values().forEach { area ->
                        AreaSelectionRow(
                            area = area,
                            onClick = { viewModel.selectAreaAndSearch(area, worldState, rareTypes) }
                        )
                    }
                }

                is ExploreViewModel.ExploreUiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(350.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = RetroGreen, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "📡 주파수 탐지 및 몬스터 추적 중...",
                            color = RetroGreen,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "대기 입자와 지자 전파 진폭을 계산하여 몬스터 둥지를 분석하는 중...",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                is ExploreViewModel.ExploreUiState.Encounter -> {
                    val pokemon = state.pokemon
                    val chance = state.catchChance
                    val area = state.area

                    LogBox(
                        logs = listOf(
                            "[${area.displayName}] 기압 요동 범위 진입 완료!",
                            "야생의 '${pokemon.koreanName ?: pokemon.name}' (Lv.${state.wildLevel})이(가) 뛰쳐나왔습니다!"
                        ),
                        title = "ENCOUNTER SENSORS ALERT",
                        titleColor = Color.Red,
                        borderColor = Color.Red,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Card showing stats
                    StatusCard(
                        title = "야생의 웨더몬 세부 상태",
                        borderColor = Color.Red,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Image / Emoji
                            Box(
                                modifier = Modifier
                                    .size(130.dp)
                                    .background(Color(0xFF030712), shape = RoundedCornerShape(4.dp))
                                    .border(1.dp, TerminalBorder, shape = RoundedCornerShape(4.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                var isError by remember { mutableStateOf(false) }
                                if (isError) {
                                    Text(
                                        text = "👾",
                                        fontSize = 48.sp,
                                        modifier = Modifier.testTag("fallback_monster_icon")
                                    )
                                } else {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(pokemon.imageUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = pokemon.name,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(110.dp),
                                        onError = { isError = true }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "${pokemon.koreanName ?: pokemon.name} (Lv.${state.wildLevel})",
                                color = Color.White,
                                fontSize = 21.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                modifier = Modifier.padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pokemon.types.forEach { type ->
                                    TypeBadge(typeName = type)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Stats bar representations (Using dynamically auto-calculated properties according to Lv)
                            StatItemBar(label = "최대 HP ", value = pokemon.maxHp, maxValue = 200)
                            StatItemBar(label = "공격력 ", value = pokemon.currentAttack, maxValue = 180)
                            StatItemBar(label = "방어력 ", value = pokemon.currentDefense, maxValue = 180)
                            StatItemBar(label = "민첩성 ", value = pokemon.currentSpeed, maxValue = 180)

                            Spacer(modifier = Modifier.height(12.dp))

                            // Factors
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF030712))
                                    .border(1.dp, TerminalBorder)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "[출현 연산 구성요소]",
                                    color = RetroYellow,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                state.triggers.forEach { trig ->
                                    Text(
                                        text = "· $trig",
                                        color = Color.LightGray,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Catch Chance
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "종합 포획 확률 (직사): $chance%",
                                    color = RetroYellow,
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = chance / 100f,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = if (chance >= 50) RetroGreen else RetroYellow,
                                    trackColor = Color(0xFF1E293B)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "💡 아군 파티 1선 몬스터와 전투를 벌여 지치게 하면 포획 확률이 +30% 보정됩니다!",
                                    color = Color.Gray,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    // Options
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RetroButton(
                                text = "⚔️ 대전 개시하기",
                                icon = Icons.Default.SportsKabaddi,
                                onClick = { viewModel.startBattle() },
                                color = RetroYellow,
                                textColor = Color.Black,
                                modifier = Modifier.weight(1f),
                                testTag = "battle_f_button"
                            )

                            RetroButton(
                                text = "☄️ 즉시 포획",
                                icon = Icons.Default.CrisisAlert,
                                onClick = { viewModel.runCapture() },
                                color = RetroGreen,
                                textColor = Color.Black,
                                modifier = Modifier.weight(1f),
                                testTag = "capture_button"
                            )
                        }

                        RetroButton(
                            text = "↩️ 안전 후퇴 (Flee)",
                            icon = Icons.Default.DirectionsRun,
                            onClick = { viewModel.flee() },
                            color = Color(0xFF334155),
                            textColor = Color.White,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                is ExploreViewModel.ExploreUiState.Battle -> {
                    val wild = state.wildPokemon
                    val playerLead = state.partyPokemon
                    val lazyListState = rememberLazyListState()

                    // Auto scroll battle logs as they expand
                    LaunchedEffect(state.logs.size) {
                        if (state.logs.isNotEmpty()) {
                            lazyListState.animateScrollToItem(state.logs.size - 1)
                        }
                    }

                    LogBox(
                        logs = listOf(
                            "전투 시뮬레이터 실시간 작동 중...",
                            "속도가 더 높은 몬스터가 원거리 선제공격을 강타합니다."
                        ),
                        title = "BATTLE ARENA TERMINAL",
                        titleColor = RetroYellow,
                        borderColor = RetroYellow,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Clash Card Row (VS Display)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Player Leader Box
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFF0F172A), shape = RoundedCornerShape(8.dp))
                                .border(1.dp, RetroSkyBlue, shape = RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "아군 선두", color = RetroSkyBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            AsyncImage(
                                model = playerLead.imageUrl,
                                contentDescription = playerLead.name,
                                modifier = Modifier.size(54.dp)
                            )
                            Text(text = playerLead.koreanName ?: playerLead.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Text(text = "Lv.${playerLead.level} [${playerLead.nature}]", color = Color.LightGray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "HP: ${state.partyCurrentHp}/${state.partyMaxHp}", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            LinearProgressIndicator(
                                progress = (state.partyCurrentHp.toFloat() / state.partyMaxHp).coerceIn(0f, 1f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = RetroGreen,
                                trackColor = Color(0xFF1E293B)
                            )
                        }

                        // VS Indicator
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .size(28.dp)
                                .background(Color.Red, shape = RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "VS", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // Wild Monster Box
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFF030712), shape = RoundedCornerShape(8.dp))
                                .border(1.dp, Color.Red, shape = RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "야생 적군", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            AsyncImage(
                                model = wild.imageUrl,
                                contentDescription = wild.name,
                                modifier = Modifier.size(54.dp)
                            )
                            Text(text = wild.koreanName ?: wild.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Text(text = "Lv.${wild.level}", color = Color.LightGray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "HP: ${state.wildCurrentHp}/${state.wildMaxHp}", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            LinearProgressIndicator(
                                progress = (state.wildCurrentHp.toFloat() / state.wildMaxHp).coerceIn(0f, 1f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = Color.Red,
                                trackColor = Color(0xFF1E293B)
                            )
                        }
                    }

                    // Scrolling Text terminal console
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(Color.Black, shape = RoundedCornerShape(4.dp))
                            .border(1.dp, TerminalBorder, shape = RoundedCornerShape(4.dp))
                            .padding(8.dp)
                    ) {
                        LazyColumn(
                            state = lazyListState,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.logs) { log ->
                                Text(
                                    text = log,
                                    color = if (log.contains("💥") || log.contains("🏆") || log.contains("🎉")) RetroGreen else if (log.contains("🥊") || log.contains("💀")) RetroYellow else Color.White,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Buttons
                    if (!state.isFinished) {
                        RetroButton(
                            text = "⚔️ 전투 턴 개시하기 (Attack)",
                            icon = Icons.Default.ElectricBolt,
                            onClick = { viewModel.runBattleTurnByTurn() },
                            color = RetroYellow,
                            textColor = Color.Black,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (state.win) {
                                // Claim reward & try catching!
                                RetroButton(
                                    text = "🎁 전리품 획득 및 빈사 포획시도 (확률 +30%)",
                                    icon = Icons.Default.CrisisAlert,
                                    onClick = { viewModel.runCapture() },
                                    color = RetroGreen,
                                    textColor = Color.Black,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "weak_catch_btn"
                                )
                            } else {
                                RetroButton(
                                    text = "↩️ 메인 구역으로 도가 퇴귀",
                                    icon = Icons.Default.DirectionsRun,
                                    onClick = { viewModel.flee() },
                                    color = Color(0xFF334155),
                                    textColor = Color.White,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                is ExploreViewModel.ExploreUiState.CaptureSuccess -> {
                    val pokemon = state.pokemon

                    LogBox(
                        logs = listOf(
                            "도감 저장 장비 영구 수록 완료!!",
                            "몬스터 '${pokemon.koreanName ?: pokemon.name}' 회복 탱크 전송 완수."
                        ),
                        title = "SAVED SUCCESSFULLY",
                        titleColor = RetroGreen,
                        borderColor = RetroGreen,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    StatusCard(
                        title = "신규 영입 몬스터 카드",
                        borderColor = RetroGreen,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(130.dp)
                                    .background(Color(0xFF030712), shape = RoundedCornerShape(4.dp))
                                    .border(2.dp, RetroGreen, shape = RoundedCornerShape(4.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = pokemon.imageUrl,
                                    contentDescription = pokemon.name,
                                    modifier = Modifier.size(110.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "${pokemon.koreanName ?: pokemon.name} (Lv.${pokemon.level})",
                                color = RetroGreen,
                                fontSize = 20.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pokemon.types.forEach { type ->
                                    TypeBadge(typeName = type)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "종합 전투력(CP): ${pokemon.maxHp + pokemon.currentAttack + pokemon.currentDefense + pokemon.currentSpeed}",
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    RetroButton(
                        text = "계속해서 탐색하기",
                        onClick = { viewModel.flee() },
                        color = RetroSkyBlue,
                        textColor = Color.Black,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is ExploreViewModel.ExploreUiState.CaptureFailure -> {
                    val pokemon = state.pokemon

                    LogBox(
                        logs = listOf(
                            "포클의 충격 진폭 저항으로 포획에 최종 실패하였습니다.",
                            "야생의 '${pokemon.koreanName ?: pokemon.name}'은(는) 기운을 잃지 않고 달아났습니다."
                        ),
                        title = "ESCAPE DETECTED",
                        titleColor = RetroYellow,
                        borderColor = RetroYellow,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    StatusCard(
                        title = "탈출 연산 완료",
                        borderColor = RetroYellow,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "👾 기운 흩어짐",
                                fontSize = 32.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "주변 구역의 수분을 가르며 달리기 도망침이 완료되었습니다.",
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    RetroButton(
                        text = "구역 재조사 진출",
                        onClick = { viewModel.flee() },
                        color = RetroYellow,
                        textColor = Color.Black,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is ExploreViewModel.ExploreUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.Red, RoundedCornerShape(4.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color.Red,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.message,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        RetroButton(
                            text = "메인 탐색 구역으로 복환",
                            onClick = { viewModel.flee() },
                            color = RetroYellow,
                            textColor = Color.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AreaSelectionRow(
    area: SpawnArea,
    onClick: () -> Unit
) {
    val icon = when (area) {
        SpawnArea.DOWNTOWN -> Icons.Default.LocationCity
        SpawnArea.PARK -> Icons.Default.Forest
        SpawnArea.RIVER -> Icons.Default.Water
        SpawnArea.NIGHT_ALLEY -> Icons.Default.Nightlight
        SpawnArea.SECRET_NEST -> Icons.Default.Landscape
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .background(TerminalSurface, shape = RoundedCornerShape(16.dp))
            .border(1.dp, TerminalBorder.copy(alpha = 0.3f), shape = RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(Color.Black.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp))
                .border(1.dp, TerminalBorder.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RetroSkyBlue,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = area.displayName,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = area.description,
                color = Color.LightGray.copy(alpha = 0.8f),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = RetroGreen,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun StatItemBar(
    label: String,
    value: Int,
    maxValue: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.LightGray,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(74.dp)
        )
        Text(
            text = value.toString().padEnd(4),
            color = Color.White,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(44.dp)
        )
        LinearProgressIndicator(
            progress = (value.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f),
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = RetroSkyBlue,
            trackColor = Color(0xFF0F172A)
        )
    }
}
