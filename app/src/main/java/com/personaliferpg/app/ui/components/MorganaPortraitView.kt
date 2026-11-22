package com.personaliferpg.app.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.personaliferpg.app.core.assets.MorganaMood
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Composable vẽ chân dung Morgana theo kiểu sprite layering chuẩn Persona 5:
 *
 * Layer 1 (base): Ảnh 512×512 — toàn thân, biểu cảm mặc định
 * Layer 2 (mắt): Ảnh 256×256 overlay top-center — blink ngẫu nhiên
 * Layer 3 (miệng): Ảnh 256×128 overlay bottom-center — lip-sync khi đang nói
 *
 * @param mood Biểu cảm hiện tại (NEUTRAL, SURPRISED, GRINNING, v.v.)
 * @param isSpeaking true khi hộp thoại đang chạy typewriter → kích hoạt lip-sync
 * @param size Kích thước hiển thị portrait (mặc định 96dp cho dialogue box)
 */
@Composable
fun MorganaPortraitView(
    mood: MorganaMood,
    isSpeaking: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp
) {
    val sprites = mood.sprites

    // --- Lip-sync: cycle m1 → m2 → m3 → m2 → m1 → base khi đang nói ---
    val mouthFrames = listOf(sprites.m1, sprites.m2, sprites.m3, sprites.m2, sprites.m1)
    var mouthIndex by remember { mutableIntStateOf(-1) } // -1 = miệng đóng (dùng base)

    LaunchedEffect(isSpeaking, mood) {
        if (isSpeaking) {
            mouthIndex = 0
            while (true) {
                delay(90L) // ~11 fps lip-sync, tự nhiên hơn so với quá nhanh
                mouthIndex = (mouthIndex + 1) % mouthFrames.size
            }
        } else {
            mouthIndex = -1 // Miệng đóng khi ngưng nói
        }
    }

    // --- Eye blink: ngẫu nhiên nháy mắt mỗi 2–5 giây ---
    var showBlink by remember { mutableStateOf(false) }

    LaunchedEffect(mood) {
        if (sprites.e1 != null) {
            while (true) {
                delay(Random.nextLong(2000, 5000)) // Chờ 2–5s
                showBlink = true
                delay(120) // Mắt nhắm 120ms
                showBlink = false
            }
        }
    }

    // --- Scale factor: overlay kích thước tương đối so với base 512px ---
    // Miệng: 256×128 trên base 512×512 → 50% width, 25% height, vị trí bottom-center
    // Mắt:   256×256 trên base 512×512 → 50% width, 50% height, vị trí top-center

    val mouthWidth = size * 0.5f
    val mouthHeight = size * 0.25f
    val eyeSize = size * 0.5f

    // Offset cho miệng: đặt ở nửa dưới, giữa
    // Trong ảnh 512px: miệng (256×128) nằm ở x=128, y=384 (bottom quarter)
    val mouthOffsetX = size * 0.25f  // (512-256)/2 / 512 = 0.25
    val mouthOffsetY = size * 0.75f  // 384/512 = 0.75

    // Offset cho mắt: đặt ở nửa trên, giữa
    // Trong ảnh 512px: mắt (256×256) nằm ở x=128, y=0 (top half)
    val eyeOffsetX = size * 0.25f    // (512-256)/2 / 512 = 0.25
    val eyeOffsetY = 0.dp

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.TopStart
    ) {
        // Layer 1: Base — Crossfade khi đổi mood
        Crossfade(
            targetState = sprites.base,
            animationSpec = tween(durationMillis = 200),
            label = "morgana_base"
        ) { baseRes ->
            Image(
                painter = painterResource(id = baseRes),
                contentDescription = "Morgana ${mood.label}",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Layer 2: Mắt overlay (blink)
        if (showBlink && sprites.e1 != null) {
            Image(
                painter = painterResource(id = sprites.e1),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(eyeSize)
                    .offset(x = eyeOffsetX, y = eyeOffsetY)
            )
        }

        // Layer 3: Miệng overlay (lip-sync)
        if (mouthIndex >= 0) {
            val mouthRes = mouthFrames[mouthIndex]
            Image(
                painter = painterResource(id = mouthRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(width = mouthWidth, height = mouthHeight)
                    .offset(x = mouthOffsetX, y = mouthOffsetY)
            )
        }
    }
}
