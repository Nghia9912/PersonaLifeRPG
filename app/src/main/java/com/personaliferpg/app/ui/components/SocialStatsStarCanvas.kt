package com.personaliferpg.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.personaliferpg.app.ui.theme.P5Colors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class SocialStatsVisualState(
    val knowledge: Float = 1.6f,   // Giá trị hiển thị từ 1.0f đến 5.0f
    val guts: Float = 1.4f,
    val proficiency: Float = 1.8f,
    val kindness: Float = 1.3f,
    val charm: Float = 1.5f
)

@Composable
fun SocialStatsStarCanvas(
    stats: SocialStatsVisualState,
    modifier: Modifier = Modifier
) {
    val springSpec = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    val animKnowledge by animateFloatAsState(stats.knowledge.coerceIn(1f, 5f), springSpec, label = "k")
    val animGuts by animateFloatAsState(stats.guts.coerceIn(1f, 5f), springSpec, label = "g")
    val animProf by animateFloatAsState(stats.proficiency.coerceIn(1f, 5f), springSpec, label = "p")
    val animKind by animateFloatAsState(stats.kindness.coerceIn(1f, 5f), springSpec, label = "kn")
    val animCharm by animateFloatAsState(stats.charm.coerceIn(1f, 5f), springSpec, label = "c")

    val values = listOf(animKnowledge, animGuts, animProf, animKind, animCharm)
    val facetColors = listOf(
        P5Colors.GoldDark to P5Colors.GoldBright,
        Color(0xFFECAB09) to Color(0xFFFAC412),
        Color(0xFFE8A408) to Color(0xFFF9C010),
        Color(0xFFE39C07) to Color(0xFFF7BC0E),
        Color(0xFFE5A008) to Color(0xFFF9C211)
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.08f)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val scale = min(size.width, size.height) / 680f
        val baseAngle = -87.0
        val valleyRatio = 0.39f
        val rankRadii = listOf(66f, 110f, 154f, 198f, 248f).map { it * scale }

        // 1. Nền đen + Ngôi sao xám khổng lồ nghiêng góc Persona 5
        drawRect(color = P5Colors.Black)
        drawPath(
            path = buildStarPath(cx, cy, 460f * scale, 205f * scale, baseAngle),
            color = P5Colors.GreyStar
        )

        // 2. 5 vòng ngôi sao đồng tâm nền đen/xám
        drawPath(
            path = buildStarPath(cx, cy, rankRadii[4] + 2f, (rankRadii[4] + 2f) * valleyRatio, baseAngle),
            color = Color(0xFF111111)
        )
        for (i in 4 downTo 0) {
            val r = rankRadii[i]
            val p = buildStarPath(cx, cy, r, r * valleyRatio, baseAngle)
            drawPath(path = p, color = if (i % 2 == 0) Color(0xFF121212) else Color(0xFF161616))
            drawPath(path = p, color = Color(0xFF4A4A4A), style = Stroke(width = 2f * scale))
        }

        // 3. Tính tọa độ 5 đỉnh & 5 hõm của ngôi sao vàng động
        val armRadii = values.map { valToRadius(it, rankRadii) }
        val peaks = List(5) { i -> polar(cx, cy, armRadii[i], baseAngle + i * 72.0) }
        val valleys = List(5) { i ->
            val avgR = (armRadii[i] + armRadii[(i + 1) % 5]) * 0.5f
            polar(cx, cy, avgR * valleyRatio, baseAngle + i * 72.0 + 36.0)
        }

        // 4. Vẽ 10 mặt tam giác 3D (2 mặt sáng/tối trên mỗi cánh sao)
        for (i in 0 until 5) {
            val prevValley = valleys[(i + 4) % 5]
            val peak = peaks[i]
            val nextValley = valleys[i]
            val (leftCol, rightCol) = facetColors[i]

            drawTriangle(Offset(cx, cy), prevValley, peak, leftCol)
            drawTriangle(Offset(cx, cy), peak, nextValley, rightCol)
        }

        // 5. Lõi ngôi sao sáng màu vàng chanh ở trung tâm
        val minR = armRadii.min()
        val avgAll = armRadii.average().toFloat()
        val coreScale = min(0.46f, max(0.28f, (minR / avgAll) * 0.44f))
        val corePeaks = List(5) { i ->
            polar(cx, cy, max(24f * scale, armRadii[i] * coreScale), baseAngle + i * 72.0)
        }
        val coreValleys = List(5) { i ->
            val r1 = max(24f * scale, armRadii[i] * coreScale)
            val r2 = max(24f * scale, armRadii[(i + 1) % 5] * coreScale)
            polar(cx, cy, ((r1 + r2) * 0.5f) * valleyRatio, baseAngle + i * 72.0 + 36.0)
        }
        for (i in 0 until 5) {
            drawTriangle(Offset(cx, cy), coreValleys[(i + 4) % 5], corePeaks[i], P5Colors.CoreMid.copy(alpha = 0.88f))
            drawTriangle(Offset(cx, cy), corePeaks[i], coreValleys[i], P5Colors.CoreBright.copy(alpha = 0.92f))
        }

        // 6. 5 chấm nhỏ dọc theo mỗi trục chỉ số
        for (i in 0 until 5) {
            val deg = baseAngle + i * 72.0
            for (rIdx in 0 until 5) {
                val dotR = rankRadii[rIdx]
                val pt = polar(cx, cy, dotR, deg)
                val insideGold = dotR <= armRadii[i] + 2f
                drawCircle(
                    color = if (insideGold) Color(0xFF735700) else Color(0xFF7C7C7C),
                    radius = (if (rIdx == 4) 2.6f else 2.2f) * scale,
                    center = pt
                )
            }
        }
    }
}

private fun polar(cx: Float, cy: Float, r: Float, deg: Double): Offset {
    val rad = deg * PI / 180.0
    return Offset(cx + (r * cos(rad)).toFloat(), cy + (r * sin(rad)).toFloat())
}

private fun buildStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float, startDeg: Double): Path {
    val path = Path()
    for (i in 0 until 5) {
        val pOut = polar(cx, cy, outerR, startDeg + i * 72.0)
        val pIn = polar(cx, cy, innerR, startDeg + i * 72.0 + 36.0)
        if (i == 0) path.moveTo(pOut.x, pOut.y) else path.lineTo(pOut.x, pOut.y)
        path.lineTo(pIn.x, pIn.y)
    }
    path.close()
    return path
}

private fun valToRadius(value: Float, rankRadii: List<Float>): Float {
    val clamped = value.coerceIn(1f, 5f) - 1f
    val low = floor(clamped).toInt().coerceIn(0, 4)
    val high = min(4, low + 1)
    val t = clamped - low
    return rankRadii[low] + (rankRadii[high] - rankRadii[low]) * t
}

private fun DrawScope.drawTriangle(a: Offset, b: Offset, c: Offset, color: Color) {
    val path = Path().apply {
        moveTo(a.x, a.y)
        lineTo(b.x, b.y)
        lineTo(c.x, c.y)
        close()
    }
    drawPath(path = path, color = color)
}
