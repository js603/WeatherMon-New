package com.example.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.RetroGreen
import com.example.ui.theme.RetroYellow

@Composable
fun LogBox(
    logs: List<String>,
    modifier: Modifier = Modifier,
    title: String = "SYSTEM MESSAGE LOG",
    titleColor: Color = RetroGreen,
    borderColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.4f), shape = RoundedCornerShape(16.dp))
            .border(1.dp, borderColor.copy(alpha = 0.4f), shape = RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // Log Box Header
        Text(
            text = "[$title]",
            color = titleColor,
            fontSize = 11.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        // Log Lines
        Column {
            logs.forEach { log ->
                Row(modifier = Modifier.padding(vertical = 3.dp)) {
                    Text(
                        text = "› ",
                        color = titleColor,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = log,
                        color = Color(0xFFE0E0E0),
                        fontSize = 13.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}
