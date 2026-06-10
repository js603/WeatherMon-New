package com.example.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun TypeBadge(
    typeName: String,
    modifier: Modifier = Modifier
) {
    val cleanType = typeName.lowercase(Locale.getDefault()).trim()
    val (koreanName, color) = getTypeDetails(cleanType)

    Box(
        modifier = modifier
            .background(color.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp))
            .border(1.dp, color.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = koreanName,
            color = color,
            fontSize = 12.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold
        )
    }
}

fun getTypeDetails(type: String): Pair<String, Color> {
    return when (type) {
        "normal" -> Pair("노멀", Color(0xFFA8A77A))
        "fire" -> Pair("불꽃", Color(0xFFEF4444))
        "water" -> Pair("물", Color(0xFF3B82F6))
        "grass" -> Pair("풀", Color(0xFF10B981))
        "electric" -> Pair("전기", Color(0xFFFBBF24))
        "ice" -> Pair("얼음", Color(0xFF06B6D4))
        "fighting" -> Pair("격투", Color(0xFFDC2626))
        "poison" -> Pair("독", Color(0xFF8B5CF6))
        "ground" -> Pair("땅", Color(0xFFD97706))
        "flying" -> Pair("비행", Color(0xFF60A5FA))
        "psychic" -> Pair("에스퍼", Color(0xFFEC4899))
        "bug" -> Pair("벌레", Color(0xFF84CC16))
        "rock" -> Pair("바위", Color(0xFF78350F))
        "ghost" -> Pair("고스트", Color(0xFF6366F1))
        "dragon" -> Pair("드래곤", Color(0xFFA855F7))
        "dark" -> Pair("악", Color(0xFF374151))
        "steel" -> Pair("강철", Color(0xFF64748B))
        "fairy" -> Pair("페어리", Color(0xFFF472B6))
        else -> Pair(type.uppercase(Locale.getDefault()), Color(0xFF94A3B8))
    }
}
