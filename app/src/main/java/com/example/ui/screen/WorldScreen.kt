package com.example.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.example.viewmodel.WorldViewModel

data class SimLocation(val name: String, val lat: Double, val lon: Double)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorldScreen(
    viewModel: WorldViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    // Pre-defined clickable simulation regions in South Korea to test environmental change mechanism
    val simLocations = listOf(
        SimLocation("인천 (기본)", 37.4563, 126.7052),
        SimLocation("서울 (도심)", 37.5665, 126.9780),
        SimLocation("제주 (바람/하천)", 33.4996, 126.5312),
        SimLocation("부산 (기온/해변)", 35.1796, 129.0756),
        SimLocation("설악산 (강추위)", 38.1189, 128.4552)
    )

    var activeSimLocation by remember { mutableStateOf(simLocations[0]) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
    ) {
        // Top Header: World Identity & Specialist Tool Look
        val currentLocName = when (val state = uiState) {
            is WorldViewModel.WorldUiState.Success -> state.worldState.location
            else -> "인천, 대한민국"
        }
        val currentWorldName = when (val state = uiState) {
            is WorldViewModel.WorldUiState.Success -> state.worldState.worldName
            else -> "동기화 중..."
        }
        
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
                    text = "REAL MONSTER WEATHER RPG",
                    color = RetroGreen,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = currentWorldName,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.5).sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "LOCATION",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = currentLocName,
                    color = Color.White,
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
            when (val state = uiState) {
            is WorldViewModel.WorldUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = RetroGreen)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "실시간 날씨 위성을 탐색하며 월드를 생성하는 중...",
                        color = Color.LightGray,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            }
            is WorldViewModel.WorldUiState.Success -> {
                val world = state.worldState
                val rare = state.rareTypes

                // 1. POETIC LOG DESCRIPTION
                val ambientLogLine = when (world.weather) {
                    "맑음" -> "찬란한 태양광이 지면을 따스히 터치합니다. 풀숲에서 푸르른 풀 타입 포켓몬들이 낮잠을 즐깁니다."
                    "비" -> "하천 부근에 수분이 충만한 강풍과 짙은 수증기가 번져갑니다. 전류 기절치가 크게 출렁입니다."
                    "눈" -> "차가운 백색 결정들이 대기를 수놓습니다. 얼어붙은 골목 깊이 신비로운 요동이 일어납니다."
                    "흐림" -> "먹구름이 내려앉아 주위가 으스스해집니다. 어둑한 골목의 야생 음기가 점차 요동칩니다."
                    "안개" -> "뿌연 해무가 시야를 흐려놓습니다. 차원 근방의 초능력 에너지가 흐릿해지고 신비로워집니다."
                    else -> "일기가 변화무쌍하게 전환되어 가고 있으며, 수집가들의 발걸음이 빨라집니다."
                }

                LogBox(
                    logs = listOf(
                        "현재 시각을 반영하여 '${world.worldName}' 차원이 성공적으로 연결되었습니다.",
                        "환경 변조: 온/습도 정위 ${world.temperature}℃, 습도 ${world.humidity}%.",
                        ambientLogLine
                    ),
                    title = "ENVIRONMENT SYNCHRONIZATION LOG",
                    borderColor = RetroSkyBlue,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // 2. WORLD STATUS GRID
                StatusCard(
                    title = "오늘의 현실 월드 정보",
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            WorldMetaItem(Icons.Default.LocationOn, "탐색 지역", world.location)
                            WorldMetaItem(
                                icon = when (world.timeOfDay) {
                                    "낮" -> Icons.Default.WbSunny
                                    "저녁" -> Icons.Default.WbTwilight
                                    "새벽" -> Icons.Default.WbTwilight
                                    else -> Icons.Default.NightsStay
                                },
                                label = "차원 시간대",
                                value = world.timeOfDay
                            )
                            WorldMetaItem(Icons.Default.DeviceThermostat, "월드 기온", "${world.temperature} ℃")
                        }
                        Column {
                            WorldMetaItem(
                                icon = when (world.weather) {
                                    "맑음" -> Icons.Default.WbSunny
                                    "비" -> Icons.Default.WaterDrop
                                    "눈" -> Icons.Default.AcUnit
                                    "안개" -> Icons.Default.Cloud
                                    else -> Icons.Default.Cloud
                                },
                                label = "기상 상태",
                                value = world.weather
                            )
                            WorldMetaItem(Icons.Default.WaterDrop, "차원 습도", "${world.humidity} %")
                            WorldMetaItem(Icons.Default.Air, "월드 풍속", "${world.windSpeed} km/h")
                        }
                    }
                }

                // 3. SPAWN BOOST RATE CARD
                StatusCard(
                    title = "기후 조건에 따른 출현 보정치",
                    borderColor = RetroGreen,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Text(
                        text = "현재 수증기 및 고도 일지에 맞춰 특정 타입 포켓몬 서식 확률이 증가합니다:",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        world.bonusTypes.forEach { (type, bonus) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp))
                                    .border(1.dp, TerminalBorder, shape = RoundedCornerShape(12.dp))
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                TypeBadge(typeName = type)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (bonus > 0) "+$bonus%" else "$bonus%",
                                    color = if (bonus > 0) RetroGreen else Color.Red,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                        }
                        if (world.bonusTypes.isEmpty()) {
                            Text(
                                text = "활성화된 기상 보정이 없습니다. 기본 스폰율이 적용됩니다.",
                                color = Color.Gray,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                // 4. DAILY RARE SPAWNS
                StatusCard(
                    title = "오늘의 희귀 출현 상태",
                    borderColor = RetroYellow,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Column {
                        Text(
                            text = "차원의 왜곡에 의하여 오늘의 특수 활성 희귀 종류가 지정됩니다.",
                            color = Color.LightGray,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = "희귀 타입:  ",
                                color = RetroYellow,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            TypeBadge(typeName = rare.first)
                            Spacer(modifier = Modifier.width(6.dp))
                            TypeBadge(typeName = rare.second)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "💡 '비밀 둥지 탐색' 지역에서 위의 희귀 타입 포켓몬이 등장할 기절치가 무척 호조를 보입니다!",
                            color = RetroYellow.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 15.sp
                        )
                    }
                }

                // 5. REGION SIMULATION CONTROLLER (High fidelity test utility)
                StatusCard(
                    title = "지역 기후 시뮬레이터",
                    borderColor = TerminalBorder,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Column {
                        Text(
                            text = "다양한 위도/경도로 기상 상태를 시뮬레이션하여 생태 변화를 관측해보세요:",
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            simLocations.forEach { loc ->
                                val active = loc == activeSimLocation
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (active) RetroSkyBlue.copy(alpha = 0.15f) else Color.Transparent,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (active) RetroSkyBlue else TerminalBorder.copy(alpha = 0.3f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            activeSimLocation = loc
                                            viewModel.loadWorldState(loc.lat, loc.lon, forceRefresh = true)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = loc.name,
                                        color = if (active) RetroSkyBlue else Color.White.copy(alpha = 0.4f),
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                // Force refresh button
                RetroButton(
                    text = "차원 기후 강제 동기화",
                    icon = Icons.Default.Refresh,
                    onClick = {
                        viewModel.loadWorldState(activeSimLocation.lat, activeSimLocation.lon, forceRefresh = true)
                    },
                    color = RetroSkyBlue,
                    textColor = Color.Black,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )
            }
            is WorldViewModel.WorldUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .border(1.dp, Color.Red, RoundedCornerShape(4.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = state.message,
                        color = Color.Red,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    RetroButton(
                        text = "기본 설정(인천)으로 다시 시도",
                        icon = Icons.Default.Refresh,
                        onClick = { viewModel.loadWorldState(null, null, forceRefresh = true) },
                        color = RetroYellow
                    )
                }
            }
        }
    }
    }
}

@Composable
fun WorldMetaItem(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = RetroGreen,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$label: ",
            color = Color.LightGray,
            fontSize = 12.sp,
            fontFamily = FontFamily.SansSerif
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 13.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold
        )
    }
}
