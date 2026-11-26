package com.personaliferpg.app.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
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
 * + Micro comic bounce mỗi khi đổi biểu cảm.
 */
@Composable
fun MorganaPortraitView(
    mood: MorganaMood,
    isSpeaking: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp
) {
    val sprites = mood.sprites

    // Micro comic bounce khi đổi biểu cảm
    val bounceOffsetY = remember { Animatable(0f) }
    LaunchedEffect(mood) {
        bounceOffsetY.snapTo(-10f)
        bounceOffsetY.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    // Lip-sync: cycle m1 → m2 → m3 → m2 → m1 khi đang nói
    val mouthFrames = listOf(sprites.m1, sprites.m2, sprites.m3, sprites.m2, sprites.m1)
    var mouthIndex by remember { mutableIntStateOf(-1) }

    LaunchedEffect(isSpeaking, mood) {
        if (isSpeaking) {
            mouthIndex = 0
            while (true) {
                delay(85L)
                mouthIndex = (mouthIndex + 1) % mouthFrames.size
            }
        } else {
            mouthIndex = -1
        }
    }

    // Eye blink ngẫu nhiên mỗi 2.2–4.8 giây
    var showBlink by remember { mutableStateOf(false) }

    LaunchedEffect(mood) {
        showBlink = false
        if (sprites.e1 != null) {
            while (true) {
                delay(Random.nextLong(2200, 4800))
                showBlink = true
                delay(120L)
                showBlink = false
            }
        }
    }

    val mouthWidth = size * 0.5f
    val mouthHeight = size * 0.25f
    val eyeSize = size * 0.5f

    val mouthOffsetX = size * 0.25f
    val mouthOffsetY = size * 0.75f
    val eyeOffsetX = size * 0.25f
    val eyeOffsetY = 0.dp

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                translationY = bounceOffsetY.value
            },
        contentAlignment = Alignment.TopStart
    ) {
        Crossfade(
            targetState = sprites.base,
            animationSpec = tween(durationMillis = 180),
            label = "morgana_base"
        ) { baseRes ->
            Image(
                painter = painterResource(id = baseRes),
                contentDescription = "Morgana ${mood.label}",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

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
