package com.personaliferpg.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.personaliferpg.app.R

/**
 * Display font — placeholder cho tiêu đề / nhãn / nút bấm.
 * Sau này sẽ thay bằng ảnh asset riêng cho từng nút.
 */
val P5DisplayFont: FontFamily = FontFamily.SansSerif

/**
 * Optima Nova LT Black — font chính cho lời thoại Morgana
 * và mọi text in-game (dialogue, mô tả, nội dung đọc).
 */
val P5BodyFont = FontFamily(
    Font(R.font.optima_nova_black, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.optima_nova_black_italic, FontWeight.Normal, FontStyle.Italic)
)

val P5Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = P5DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp
    ),
    titleLarge = TextStyle(
        fontFamily = P5DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = P5DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = P5BodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.3.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = P5BodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = P5DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = P5DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)
