package com.personaliferpg.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personaliferpg.app.core.assets.MorganaMood
import com.personaliferpg.app.ui.theme.P5BodyFont
import com.personaliferpg.app.ui.theme.P5Colors
import com.personaliferpg.app.ui.theme.P5DisplayFont
import kotlinx.coroutines.delay

/**
 * Hộp thoại Morgana phong cách Persona 5:
 * - Chân dung Morgana bên trái với lip-sync animation khi đang gõ chữ
 * - Nhãn "MORGANA" nền vàng
 * - Hiệu ứng typewriter gõ từng ký tự (18ms/char)
 * - Blink mắt ngẫu nhiên
 */
@Composable
fun MorganaDialogueBox(
    mood: MorganaMood,
    fullText: String,
    modifier: Modifier = Modifier
) {
    var visibleChars by remember(fullText) { mutableIntStateOf(0) }
    val isSpeaking = visibleChars < fullText.length

    LaunchedEffect(fullText) {
        visibleChars = 0
        for (i in 1..fullText.length) {
            visibleChars = i
            delay(18L) // Hiệu ứng gõ chữ mượt kiểu JRPG
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF141414))
            .border(2.dp, P5Colors.White)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Chân dung Morgana với lip-sync + blink
        Box(
            modifier = Modifier
                .border(2.dp, P5Colors.White)
                .background(Color(0xFF1A1A1A))
        ) {
            MorganaPortraitView(
                mood = mood,
                isSpeaking = isSpeaking,
                size = 80.dp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            // Nhãn tên "MORGANA" nền vàng đặc trưng
            Box(
                modifier = Modifier
                    .background(P5Colors.Yellow)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "MORGANA",
                    color = P5Colors.Black,
                    fontFamily = P5DisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            // Nội dung thoại với typewriter effect
            Text(
                text = fullText.take(visibleChars),
                color = P5Colors.White,
                fontFamily = P5BodyFont,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}
