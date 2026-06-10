package com.example.ui.screen

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactPage
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Recommend
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.component.LogBox
import com.example.ui.component.RetroButton
import com.example.ui.component.StatusCard
import com.example.ui.component.TypeBadge
import com.example.ui.theme.RetroGreen
import com.example.ui.theme.RetroPink
import com.example.ui.theme.RetroSkyBlue
import com.example.ui.theme.RetroYellow
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalSurface
import com.example.viewmodel.CollectionViewModel
import com.example.viewmodel.LabViewModel
import java.text.DecimalFormat
import java.util.Locale

@Composable
fun LabScreen(
    viewModel: LabViewModel,
    collectionViewModel: CollectionViewModel,
    modifier: Modifier = Modifier
) {
    val statsState by viewModel.stats.collectAsStateWithLifecycle()
    val gold by viewModel.gold.collectAsStateWithLifecycle()
    val inventory by viewModel.inventory.collectAsStateWithLifecycle()
    val activeTitle by viewModel.activeTitle.collectAsStateWithLifecycle()
    val unlockedTitles by viewModel.unlockedTitles.collectAsStateWithLifecycle()
    val quests by viewModel.quests.collectAsStateWithLifecycle()
    val aiForecast by viewModel.aiForecast.collectAsStateWithLifecycle()

    val context = LocalContext.current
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
                    text = "WEATHER BIOMETRICS ADVANCED RESEARCH LAB",
                    color = RetroGreen,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "인공지능 연구소 & 길드 연단 콘솔",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.5).sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "LAB BALANCE",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${DecimalFormat("#,###").format(gold)} Gold",
                    color = RetroYellow,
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

            val stats = statsState
            if (stats == null) {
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
                        text = "연구소 메인프레임을 동조하는 중...",
                        color = Color.LightGray,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
                return
            }

            // Acknowledge current active title
            val formattedTitle = if (activeTitle.isNotEmpty()) "[$activeTitle]" else "[훈련생]"

            // 1. LAB MAIN LOGS CARD
            LogBox(
                logs = listOf(
                    "지구 위성 기상 슈퍼컴퓨터 온라인 연동.",
                    "활성 연구원 명칭: $formattedTitle, 보유 장비: 총 ${inventory.size}개.",
                    "활성 도감 수량: 총 ${stats.totalCaught}회 (고유 개체: ${stats.uniqueCount}개 / 종합 수치 완료)."
                ),
                title = "CENTRAL RESEARCH MAINFRAME",
                borderColor = RetroSkyBlue,
                modifier = Modifier.padding(bottom = 14.dp)
            )

            // 2. DAILY QUEST BOARD (CRITICAL PROGRESSION TOOL)
            StatusCard(
                title = "🧭 기후 요역 일일 퀘스트 (DAILY MISSION)",
                borderColor = RetroSkyBlue,
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "💡 퀘스트를 완료하면 스파르타 특훈 골드와 장비 장화 전리품을 수령할 수 있습니다.",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    quests.forEach { quest ->
                        val progressRatio = (quest.currentProgress.toFloat() / quest.targetProgress).coerceIn(0f, 1f)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.3f), shape = RoundedCornerShape(8.dp))
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        if (quest.completed) RetroGreen.copy(alpha = 0.5f) else TerminalBorder.copy(alpha = 0.2f)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = quest.title,
                                        color = if (quest.completed) RetroGreen else Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = quest.description,
                                        color = Color.LightGray,
                                        fontSize = 11.sp
                                    )
                                }

                                // Claim status action
                                when {
                                    quest.claimed -> {
                                        Text(text = "수령 완료", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    quest.completed -> {
                                        RetroButton(
                                            text = "보상 받기",
                                            onClick = {
                                                viewModel.claimQuest(quest)
                                                Toast.makeText(context, "${quest.goldReward} 골드 소득 획득 완료!", Toast.LENGTH_SHORT).show()
                                            },
                                            color = RetroGreen,
                                            textColor = Color.Black,
                                            modifier = Modifier.testTag("claim_${quest.id}")
                                        )
                                    }
                                    else -> {
                                        Text(
                                            text = "${quest.currentProgress}/${quest.targetProgress}",
                                            color = RetroYellow,
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            if (!quest.claimed) {
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = progressRatio,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = if (quest.completed) RetroGreen else RetroSkyBlue,
                                    trackColor = Color(0xFF1E293B)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "보상율: +${quest.goldReward} Gold / 📦 ${quest.itemReward}",
                                    color = Color.Gray,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }

                    // Developer debug/reset quests
                    RetroButton(
                        text = "🕒 퀘스트 강제 초기화 (개발 테스트 회수)",
                        onClick = {
                            viewModel.forceResetQuests()
                            Toast.makeText(context, "일일 퀘스트가 강제 갱신 리셋되었습니다.", Toast.LENGTH_SHORT).show()
                        },
                        color = Color(0xFF1E293B),
                        textColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        testTag = "reset_quests_btn"
                    )
                }
            }

            // 3. AI WEATHER ANALYST DESK (GEMINI INTEGRATED!)
            StatusCard(
                title = "🧠 AI 기후 위성 분석 보고서 (GEMINI LAB REPORT)",
                borderColor = RetroGreen,
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚡ Gemini 3.5 Flash 실시간 진단",
                            color = RetroGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.Science,
                            contentDescription = null,
                            tint = RetroGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.4f), shape = RoundedCornerShape(12.dp))
                            .border(1.dp, TerminalBorder.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = aiForecast,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.SansSerif,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // 4. UNLOCKED TITLE SELECTION PANEL
            StatusCard(
                title = "🎖️ 장치 계급 및 특별 명칭 (ACTIVE TITLE)",
                borderColor = RetroYellow,
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                Column {
                    Text(
                        text = "현재 착용 중인 타이틀: $formattedTitle",
                        color = RetroYellow,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = "보유 명함 창크 (터치하여 장비 즉시 변경):",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        unlockedTitles.forEach { title ->
                            val active = activeTitle == title
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (active) RetroYellow.copy(alpha = 0.15f) else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (active) RetroYellow else TerminalBorder.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        viewModel.selectTitle(title)
                                        Toast.makeText(context, "'$title' 명칭을 착용하였습니다.", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "🏅 $title",
                                    color = if (active) RetroYellow else Color.White.copy(alpha = 0.5f),
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // 5. COMPENDIUM SUITS (Gen 1 stats)
            StatusCard(
                title = "도감 수집 통화 비율 (Gen 1 COMPOSITE)",
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "연구 완료율: ${String.format(Locale.getDefault(), "%.1f", stats.collectionPercent)}%",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${stats.uniqueCount} / 151마리",
                            color = RetroSkyBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = stats.collectionPercent / 100f,
                        color = RetroSkyBlue,
                        trackColor = Color(0xFF0F172A),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }

            // 6. SCIENTIFIC ATTRIBUTE GRID
            StatusCard(
                title = "아군 단말 전지 정밀 분석표",
                borderColor = TerminalBorder,
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Most caught type
                    LabDetailItem(
                        icon = Icons.Default.Analytics,
                        label = "수집 편중 원소",
                        content = {
                            if (stats.mostCaughtType != null && stats.mostCaughtType != "없음") {
                                TypeBadge(typeName = stats.mostCaughtType)
                            } else {
                                Text("기장 기록부 부족", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    )

                    // Highest Attack pokemon
                    LabDetailItem(
                        icon = Icons.Default.AutoAwesome,
                        label = "아군 최강 무력 개체 (ATK)",
                        content = {
                            val mon = stats.highestAttackPokemon
                            if (mon != null) {
                                Text(
                                    text = "${mon.koreanName ?: mon.name} (Lv.${mon.level}, ATK: ${mon.currentAttack})",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text("기장 기록부 부족", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    )

                    // Highest level pokemon
                    LabDetailItem(
                        icon = Icons.Default.MilitaryTech,
                        label = "최고 연마 육성 개체 (LV)",
                        content = {
                            val mon = stats.highestLevelPokemon
                            if (mon != null) {
                                Text(
                                    text = "${mon.koreanName ?: mon.name} (최고 레벨: Lv.${mon.level})",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text("기장 기록부 부족", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    )
                }
            }

            // 7. LAB RECOMMEND CARD
            StatusCard(
                title = "특수 기학 서식지 추천 노선",
                borderColor = RetroYellow,
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Recommend,
                            contentDescription = null,
                            tint = RetroYellow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stats.recommendedArea.displayName,
                            color = RetroYellow,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = stats.recommendedReason,
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }

            // 8. EMERGENCY FORMAT RECEPTOR
            StatusCard(
                title = "메인프레임 통제 위험 구역",
                borderColor = RetroPink,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Column {
                    Text(
                        text = "경고: 위성 데이터를 포맷하고 귀하의 모든 몬스터, 골드, 퀘스트, 장비 보관함을 초기화 가동합니다.",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    RetroButton(
                        text = "도감 메인프레임 영구 포맷 초기화",
                        icon = Icons.Default.DeleteForever,
                        onClick = {
                            collectionViewModel.releaseAll()
                            viewModel.forceResetQuests()
                            Toast.makeText(context, "도감과 퀘스트가 영구 초기화되었습니다.", Toast.LENGTH_SHORT).show()
                        },
                        color = RetroPink,
                        textColor = Color.Black,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun LabDetailItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp))
            .border(1.dp, TerminalBorder.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = RetroGreen,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "$label:  ",
            color = Color.LightGray,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        content()
    }
}
