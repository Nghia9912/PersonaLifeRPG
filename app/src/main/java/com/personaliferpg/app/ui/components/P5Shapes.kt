package com.personaliferpg.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.personaliferpg.app.ui.theme.P5Colors

/**
 * Hình bình hành nghiêng góc đặc trưng của Persona 5 (Skewed Shape).
 */
class P5SkewedShape(private val skewPx: Float = 18f) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val offset = skewPx.coerceAtMost(size.width * 0.35f)
        val path = Path().apply {
            moveTo(offset, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - offset, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Hình hộp cắt góc sắc cạnh phong cách JRPG Persona 5.
 */
class P5CutCornerShape(
    private val topLeftCut: Dp = 0.dp,
    private val topRightCut: Dp = 14.dp,
    private val bottomRightCut: Dp = 0.dp,
    private val bottomLeftCut: Dp = 14.dp
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val tl = with(density) { topLeftCut.toPx() }
        val tr = with(density) { topRightCut.toPx() }
        val br = with(density) { bottomRightCut.toPx() }
        val bl = with(density) { bottomLeftCut.toPx() }

        val path = Path().apply {
            moveTo(tl, 0f)
            lineTo(size.width - tr, 0f)
            lineTo(size.width, tr)
            lineTo(size.width, size.height - br)
            lineTo(size.width - br, size.height)
            lineTo(bl, size.height)
            lineTo(0f, size.height - bl)
            lineTo(0f, tl)
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Nền Persona 5 với mảng đỏ nghiêng góc + sọc chéo tối mạnh mẽ.
 */
@Composable
fun P5BackdropCanvas(
    accentColor: Color = P5Colors.Red,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = P5Colors.Black)

        // Mảng đỏ chéo góc trên-trái
        val topSlash = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width * 0.72f, 0f)
            lineTo(size.width * 0.24f, size.height * 0.32f)
            lineTo(0f, size.height * 0.26f)
            close()
        }
        drawPath(topSlash, color = accentColor.copy(alpha = 0.22f))

        // Mảng sọc chéo góc dưới-phải
        val bottomSlash = Path().apply {
            moveTo(size.width * 0.38f, size.height)
            lineTo(size.width, size.height * 0.72f)
            lineTo(size.width, size.height)
            close()
        }
        drawPath(bottomSlash, color = Color(0xFF1A1A1A))

        // Sọc chéo trang trí nhẹ toàn nền
        rotate(degrees = -26f, pivot = Offset(size.width / 2f, size.height / 2f)) {
            val step = 48f
            var x = -size.height
            while (x < size.width + size.height) {
                drawRect(
                    color = Color.White.copy(alpha = 0.025f),
                    topLeft = Offset(x, -size.height),
                    size = Size(14f, size.height * 3f)
                )
                x += step
            }
        }
    }
}

/**
 * Thẻ / Nút bấm cắt góc nghiêng P5 có viền tương phản.
 */
@Composable
fun P5ActionPlate(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = P5Colors.Red,
    borderColor: Color = P5Colors.White,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = P5SkewedShape(skewPx = 22f)
    Box(
        modifier = modifier
            .background(
                color = if (enabled) backgroundColor else P5Colors.Surface,
                shape = shape
            )
            .border(
                width = 2.dp,
                color = if (enabled) borderColor else P5Colors.Border,
                shape = shape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
        content = content
    )
}
