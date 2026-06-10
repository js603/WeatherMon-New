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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.engine.EvolutionEngine
import com.example.domain.engine.SpawnRateEngine
import com.example.domain.model.Pokemon
import com.example.domain.model.WorldState
import com.example.ui.component.RetroButton
import com.example.ui.component.StatusCard
import com.example.ui.component.TypeBadge
import com.example.ui.theme.RetroGreen
import com.example.ui.theme.RetroSkyBlue
import com.example.ui.theme.RetroYellow
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalSurface
import com.example.viewmodel.CollectionViewModel
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CollectionScreen(
    viewModel: CollectionViewModel,
    worldState: WorldState?,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()
    val selectedSort by viewModel.selectedSort.collectAsStateWithLifecycle()
    val capturedList by viewModel.capturedList.collectAsStateWithLifecycle()
    val partyList by viewModel.partyList.collectAsStateWithLifecycle()
    val gold by viewModel.gold.collectAsStateWithLifecycle()
    val inventory by viewModel.inventory.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var activeDetailPokemon by remember { mutableStateOf<Pokemon?>(null) }
    val typeScrollState = rememberScrollState()

    // Listen to party assignment errors
    LaunchedEffect(key1 = true) {
        viewModel.partyError.collect { errorMsg ->
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    // Update active detailed dialog view if stats shift (e.g. after training or evolution)
    val latestDetails = capturedList.find { it.dbId == activeDetailPokemon?.dbId }
    if (latestDetails != null && activeDetailPokemon != latestDetails) {
        activeDetailPokemon = latestDetails
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                    text = "MONSTER RPG ARCHIVE PROTOCOL",
                    color = RetroGreen,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "파티 및 캐릭터 도감 정밀 진단 DB",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.5).sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "RECORDS & BALANCES",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${capturedList.size}마리 / ${DecimalFormat("#,###").format(gold)} Gold",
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
                .weight(1f)
                .padding(14.dp)
        ) {
            // 1. ACTIVE PARTY OVERVIEW (MAX 6 SLOTS)
            StatusCard(
                title = "🛡️ 실시간 전투 행정 파티 (PARTY CONFIG) [${partyList.size}/6]",
                borderColor = RetroSkyBlue,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Party horizontal rack scroll
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (i in 1..6) {
                            val mon = partyList.find { it.partyPosition == i }
                            if (mon != null) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 82.dp, height = 110.dp)
                                        .background(Color(0xFF0F172A), shape = RoundedCornerShape(8.dp))
                                        .border(2.dp, RetroSkyBlue, shape = RoundedCornerShape(8.dp))
                                        .clickable { activeDetailPokemon = mon }
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        AsyncImage(
                                            model = mon.imageUrl,
                                            contentDescription = mon.name,
                                            modifier = Modifier.size(44.dp)
                                        )
                                        Text(
                                            text = mon.koreanName ?: mon.name,
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "Lv.${mon.level}",
                                            color = RetroYellow,
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        LinearProgressIndicator(
                                            progress = 1.0f,
                                            color = RetroGreen,
                                            trackColor = Color(0xFF1E293B),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                        )
                                    }
                                }
                            } else {
                                // Empty Slot
                                Box(
                                    modifier = Modifier
                                        .size(width = 82.dp, height = 110.dp)
                                        .background(Color.Black.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
                                        .border(
                                            BorderStroke(1.dp, TerminalBorder.copy(alpha = 0.4f)),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "[빈 슬롯]",
                                            color = Color.DarkGray,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.Group,
                                            contentDescription = null,
                                            tint = Color.DarkGray,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quick buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RetroButton(
                            text = "🦾 아군 추천 자동 편성",
                            icon = Icons.Default.Groups,
                            onClick = { viewModel.autoConfigureParty() },
                            color = RetroSkyBlue,
                            textColor = Color.Black,
                            modifier = Modifier.weight(1.5f),
                            testTag = "auto_party_btn"
                        )
                        RetroButton(
                            text = "🧹 전체 해제",
                            onClick = {
                                capturedList.forEach { mon ->
                                    if (mon.partyPosition > 0) {
                                        viewModel.toggleParty(mon)
                                    }
                                }
                            },
                            color = Color(0xFF334155),
                            textColor = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2. SEARCH & CONTEXT FILTERS
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                label = {
                    Text(
                        "이름 또는 도감 검색",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = RetroGreen
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .testTag("collection_search_bar"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RetroGreen,
                    unfocusedBorderColor = TerminalBorder.copy(alpha = 0.3f),
                    focusedLabelColor = RetroGreen,
                    cursorColor = RetroGreen,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.LightGray
                )
            )

            // Horizontal filters selection for type
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(typeScrollState)
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            if (selectedType == null) RetroGreen.copy(alpha = 0.15f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(
                            1.dp,
                            if (selectedType == null) RetroGreen else TerminalBorder.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.selectTypeFilter(null) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "전체",
                        color = if (selectedType == null) RetroGreen else Color.LightGray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                SpawnRateEngine.ALL_TYPES.forEach { type ->
                    val active = selectedType == type
                    Box(
                        modifier = Modifier
                            .background(
                                if (active) RetroGreen.copy(alpha = 0.15f) else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                1.dp,
                                if (active) RetroGreen else TerminalBorder.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.selectTypeFilter(type) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = type.uppercase(Locale.getDefault()),
                            color = if (active) RetroGreen else Color.White.copy(alpha = 0.4f),
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // Sorters Line selection
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Sort,
                        contentDescription = null,
                        tint = RetroSkyBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "정렬 기준: ",
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CollectionViewModel.SortOrder.values().forEach { sort ->
                        val active = selectedSort == sort
                        val label = when (sort) {
                            CollectionViewModel.SortOrder.RECENTS -> "최근순"
                            CollectionViewModel.SortOrder.NAME -> "이름순"
                            CollectionViewModel.SortOrder.HP -> "최대HP"
                            CollectionViewModel.SortOrder.ATTACK -> "공격"
                            CollectionViewModel.SortOrder.DEFENSE -> "방어"
                            CollectionViewModel.SortOrder.SPEED -> "민첩"
                            CollectionViewModel.SortOrder.LEVEL -> "레벨"
                        }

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
                                .clickable { viewModel.updateSortOrder(sort) }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (active) RetroSkyBlue else Color.White.copy(alpha = 0.4f),
                                fontSize = 10.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // 3. RECESS STORAGE GRID
            if (capturedList.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FactCheck,
                        contentDescription = null,
                        tint = TerminalBorder,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "출현하거나 포획한 보관물이 없습니다.",
                        color = Color.Gray,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("captured_pokemon_list"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(capturedList) { pokemon ->
                        CapturedPokemonItemRow(
                            pokemon = pokemon,
                            onClick = { activeDetailPokemon = pokemon }
                        )
                    }
                }
            }
        }
    }

    // Modal popup showing extensive parameters (Training, Equipping, Evolution and Party Slottings!)
    activeDetailPokemon?.let { pokemon ->
        PokemonDetailDialog(
            pokemon = pokemon,
            gold = gold,
            inventory = inventory,
            worldState = worldState,
            viewModel = viewModel,
            onDismiss = { activeDetailPokemon = null }
        )
    }
}

@Composable
fun CapturedPokemonItemRow(
    pokemon: Pokemon,
    onClick: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()) }
    val dateText = pokemon.capturedAt?.let { formatter.format(Date(it)) } ?: "00-00 00:00"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(TerminalSurface, shape = RoundedCornerShape(16.dp))
            .border(
                BorderStroke(
                    1.dp,
                    if (pokemon.partyPosition > 0) RetroSkyBlue else TerminalBorder.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Thumbnail showing levels
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(Color.Black.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp))
                .border(1.dp, TerminalBorder.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(pokemon.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = pokemon.name,
                modifier = Modifier.size(48.dp)
            )
            // Small badge level
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(RetroYellow, shape = RoundedCornerShape(4.dp))
                    .padding(horizontal = 3.dp, vertical = 1.dp)
            ) {
                Text(text = "Lv.${pokemon.level}", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (pokemon.partyPosition > 0) {
                    Box(
                        modifier = Modifier
                            .background(RetroSkyBlue, shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(text = "파티 ${pokemon.partyPosition}", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                }

                Text(
                    text = pokemon.koreanName ?: pokemon.name,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                pokemon.types.forEach { type ->
                    TypeBadge(typeName = type)
                }

                if (pokemon.equipment.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF3B82F6), shape = RoundedCornerShape(12.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(text = "📦 ${pokemon.equipment}", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = dateText,
                color = Color.LightGray.copy(alpha = 0.6f),
                fontSize = 11.sp
            )
            Text(
                text = "${pokemon.capturedLocation}",
                color = RetroGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun PokemonDetailDialog(
    pokemon: Pokemon,
    gold: Int,
    inventory: List<String>,
    worldState: WorldState?,
    viewModel: CollectionViewModel,
    onDismiss: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }
    val capturedDate = pokemon.capturedAt?.let { formatter.format(Date(it)) } ?: "알 수 없음"

    val nextLevelExp = pokemon.level * 50
    val activeWeather = worldState?.weather ?: "맑음"

    // Nature mapping details
    val natureDesc = when (pokemon.nature) {
        "대담함" -> "공격 -10%, 방어 +10%"
        "신중함" -> "공격 -10%, 민첩 +10%"
        "고집함" -> "공격 +10%, 방어 -10%"
        "명랑함" -> "민첩 +10%, 방어 -10%"
        "성급함" -> "민첩 +10%, 최대HP -10%"
        else -> "중립 (균형 성격)"
    }

    // Check Evolution spec
    val canEvolve = EvolutionEngine.checkEvolution(pokemon, activeWeather)
    val evoReqText = EvolutionEngine.getRequirementsText(pokemon)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
                .testTag("pokemon_detail_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = TerminalSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, RetroGreen.copy(alpha = 0.4f))
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header console bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "POKEMON ANATOMY RPG CLINIC",
                            color = RetroGreen,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "닫기",
                                tint = Color.LightGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Core Sprite and general metadata
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .background(Color.Black.copy(alpha = 0.3f), shape = RoundedCornerShape(16.dp))
                                .border(1.dp, TerminalBorder.copy(alpha = 0.3f), shape = RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = pokemon.imageUrl,
                                contentDescription = pokemon.name,
                                modifier = Modifier.size(90.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "${pokemon.koreanName ?: pokemon.name} (Lv.${pokemon.level})",
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black
                        )

                        Text(
                            text = "성격: ${pokemon.nature} ($natureDesc)",
                            color = RetroYellow,
                            fontSize = 11.sp,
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

                        // Experience indicator bar
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "EXP: ${pokemon.experience} / $nextLevelExp",
                                color = Color.LightGray,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            LinearProgressIndicator(
                                progress = (pokemon.experience.toFloat() / nextLevelExp).coerceIn(0f,1f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = RetroYellow,
                                trackColor = Color(0xFF1E293B)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                // RPG Level-scaled Stats Values! (dynamic attributes instead of plain base stats)
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        StatItemBar(label = "실질체력 HP ", value = pokemon.maxHp, maxValue = 200)
                        StatItemBar(label = "실질공격 ATK", value = pokemon.currentAttack, maxValue = 180)
                        StatItemBar(label = "실질방어 DEF", value = pokemon.currentDefense, maxValue = 180)
                        StatItemBar(label = "실질신속 SPD", value = pokemon.currentSpeed, maxValue = 180)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // EVOLUTION REACTOR BANNER
                item {
                    if (canEvolve != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0F172A), shape = RoundedCornerShape(12.dp))
                                .border(2.dp, RetroGreen, shape = RoundedCornerShape(12.dp))
                                .clickable { viewModel.evolvePokemon(pokemon, activeWeather) }
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "🧬 기압 요행 공명 완료!",
                                    color = RetroGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "클릭하여 '${canEvolve.targetKoreanName}'(으)로 즉시 진화!",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    } else if (evoReqText != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
                                .border(1.dp, TerminalBorder.copy(alpha = 0.3f), shape = RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🧬 진화 조건: $evoReqText",
                                color = Color.Gray,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // ACTIVE ACTIONS: 1) Party Slotting Toggle, 2) Training session (Gold sink)
                item {
                    val inParty = pokemon.partyPosition > 0
                    val trainCost = pokemon.level * 40

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Party Toggle
                        RetroButton(
                            text = if (inParty) "❌ [파티 슬롯 ${pokemon.partyPosition}] 배속 제외" else "🛡️ [전투 파티] 선두원으로 배치하기",
                            icon = Icons.Default.Security,
                            onClick = { viewModel.toggleParty(pokemon) },
                            color = if (inParty) Color(0xFF991B1B) else RetroSkyBlue,
                            textColor = Color.White,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "party_toggle_btn"
                        )

                        // Sparta Training (Gold sink level-up tool)
                        RetroButton(
                            text = "🏋️ 스파르타 특훈 수행 (-${trainCost} Gold)",
                            onClick = { viewModel.trainPokemon(pokemon) },
                            color = RetroYellow,
                            textColor = Color.Black,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "training_btn"
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // EQUIPMENT LOCKER (Attach / Detach Items)
                item {
                    StatusCard(
                        title = "📦 착용 중 장비 슬롯",
                        borderColor = Color(0xFF3B82F6),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (pokemon.equipment.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "⚡ 활성화: [${pokemon.equipment}] 장착 상태",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "해제하기 [-]",
                                        color = Color.Red,
                                        fontSize = 11.sp,
                                        modifier = Modifier
                                            .clickable { viewModel.unequipItem(pokemon) }
                                            .padding(4.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = "현재 착용 중인 장비가 없습니다. (민숭 상태)",
                                    color = Color.Gray,
                                    fontSize = 11.sp
                                )
                            }

                            // Shows unlocked equipment from inventory to apply
                            if (inventory.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "배낭 보유 인벤토리 (터치하여 즉시 장착):",
                                    color = Color.LightGray,
                                    fontSize = 10.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    inventory.distinct().forEach { gear ->
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF1E3A8A), shape = RoundedCornerShape(12.dp))
                                                .border(1.dp, Color(0xFF3B82F6), shape = RoundedCornerShape(12.dp))
                                                .clickable { viewModel.equipItem(pokemon, gear) }
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = "+ $gear",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Historic details
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.3f), shape = RoundedCornerShape(16.dp))
                            .border(1.dp, TerminalBorder.copy(alpha = 0.3f), shape = RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "[ARCHIVED CLINICAL RECORDS]",
                            color = RetroYellow,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        MetaReportRow("수 정 시 각", capturedDate)
                        MetaReportRow("포 획 날 씨", pokemon.capturedWeather)
                        MetaReportRow("시 간 대", pokemon.capturedTimeOfDay)
                        MetaReportRow("영 입 지 역", pokemon.capturedLocation)
                        MetaReportRow("수 집 차 원", pokemon.capturedWorldName)

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "[영입 기상 요독 특질]",
                            color = RetroSkyBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                        Text(
                            text = pokemon.spawnReason ?: "자연 유출 원소",
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    RetroButton(
                        text = "도감 분석 콘솔 닫기",
                        onClick = onDismiss,
                        color = RetroSkyBlue,
                        textColor = Color.Black,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun MetaReportRow(label: String, value: String?) {
    Row(
        modifier = Modifier.padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "· $label :",
            color = Color.Gray,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(85.dp)
        )
        Text(
            text = value ?: "미정",
            color = Color.LightGray,
            fontSize = 11.sp
        )
    }
}
