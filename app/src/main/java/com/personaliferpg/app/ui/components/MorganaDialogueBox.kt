package com.personaliferpg.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personaliferpg.app.core.assets.MorganaMood
import com.personaliferpg.app.core.audio.P5Sfx
import com.personaliferpg.app.core.audio.SoundManager
import com.personaliferpg.app.ui.theme.P5BodyFont
import com.personaliferpg.app.ui.theme.P5Colors
import com.personaliferpg.app.ui.theme.P5DisplayFont
import kotlinx.coroutines.delay

/**
 * Dữ liệu 1 câu thoại trong Dialogue Cutscene Engine.
 */
data class DialogueLine(
    val id: String,
    val mood: MorganaMood,
    val text: String,
    val speaker: String = "MORGANA",
    val sfxOnStart: P5Sfx? = null
)

/**
 * Dialogue Cutscene Engine + Hộp thoại Persona 5:
 * - Typewriter gõ từng ký tự kèm SFX TEXT_BLIP (nếu có trong res/raw/)
 * - Chạm khi đang gõ: tua nhanh hiện toàn bộ câu ngay lập tức
 * - Chạm khi đã gõ xong: gọi onAdvance() sang câu tiếp theo (nếu có)
 * - Mũi tên nhấp nháy ▼ màu vàng ở góc dưới phải khi sẵn sàng qua câu mới
 */
@Composable
fun MorganaDialogueBox(
    mood: MorganaMood,
    fullText: String,
    modifier: Modifier = Modifier,
    speaker: String = "MORGANA",
    portraitSize: Dp = 84.dp,
    soundManager: SoundManager? = null,
    sfxOnStart: P5Sfx? = null,
    showAdvanceArrow: Boolean = false,
    onTypingComplete: (() -> Unit)? = null,
    onAdvance: (() -> Unit)? = null
) {
    var visibleChars by remember(fullText) { mutableIntStateOf(0) }
    val isTyping = visibleChars < fullText.length

    LaunchedEffect(fullText) {
        visibleChars = 0
        if (sfxOnStart != null) {
            soundManager?.play(sfxOnStart)
        }
        var lastBlipMs = 0L
        for (i in 1..fullText.length) {
            if (visibleChars >= fullText.length) break
            visibleChars = i
            val ch = fullText[i - 1]
            val now = System.currentTimeMillis()
            if (!ch.isWhitespace() && now - lastBlipMs >= 58L) {
                soundManager?.play(P5Sfx.TEXT_BLIP, volume = 0.45f)
                lastBlipMs = now
            }
            delay(18L)
        }
        if (visibleChars >= fullText.length) {
            onTypingComplete?.invoke()
        }
    }

    val boxShape = P5CutCornerShape(topRightCut = 18.dp, bottomLeftCut = 14.dp)

    val pulseTransition = rememberInfiniteTransition(label = "advance_arrow")
    val arrowBounce by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrow_y"
    )

    val clickModifier = if (onAdvance != null || isTyping) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ) {
            if (isTyping) {
                // Chạm để tua nhanh câu hiện tại
                soundManager?.play(P5Sfx.CURSOR)
                visibleChars = fullText.length
                onTypingComplete?.invoke()
            } else {
                soundManager?.play(P5Sfx.CONFIRM)
                onAdvance?.invoke()
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(clickModifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(boxShape)
                .background(Color(0xFF121212))
                .border(2.5.dp, P5Colors.White, boxShape)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Khung chân dung Morgana với lip-sync + blink + bounce
            Box(
                modifier = Modifier
                    .border(2.dp, P5Colors.White)
                    .background(Color(0xFF1D1D1D))
            ) {
                MorganaPortraitView(
                    mood = mood,
                    isSpeaking = isTyping,
                    size = portraitSize
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(P5Colors.Yellow, P5SkewedShape(10f))
                            .padding(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = speaker,
                            color = P5Colors.Black,
                            fontFamily = P5DisplayFont,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            letterSpacing = 0.8.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = mood.label.uppercase(),
                        color = P5Colors.Muted,
                        fontFamily = P5DisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = fullText.take(visibleChars),
                    color = P5Colors.White,
                    fontFamily = P5BodyFont,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                if (showAdvanceArrow) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = if (isTyping) "CHẠM TUA NHANH ▶" else "TIẾP TỤC ▼",
                            color = if (isTyping) P5Colors.Muted else P5Colors.Yellow,
                            fontFamily = P5DisplayFont,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            modifier = Modifier.offset(y = if (isTyping) 0.dp else arrowBounce.dp)
                        )
                    }
                }
            }
        }
    }
}
