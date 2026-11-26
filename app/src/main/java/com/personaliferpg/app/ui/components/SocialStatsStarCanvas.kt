package com.personaliferpg.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import com.personaliferpg.app.domain.model.SocialStatType
import com.personaliferpg.app.ui.theme.P5Colors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class SocialStatsVisualState(
    val knowledge: Float = 1.0f,   // Giá trị hiển thị từ 1.0f đến 5.0f
    val guts: Float = 1.0f,
    val proficiency: Float = 1.0f,
    val kindness: Float = 1.0f,
    val charm: Float = 1.0f
) {
    fun asList(): List<Float> = listOf(knowledge, guts, proficiency, kindness, charm)
}

private data class LetterCutout(
    val ch: String,
    val box: Boolean = false,
    val dy: Float,
    val rot: Float,
    val scale: Float
)

private data class PlateRect(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val rot: Float
)

private data class StatBadgeMeta(
    val statType: SocialStatType,
    val badgePos: Offset,
    val badgeTilt: Float,
    val letters: List<LetterCutout>,
    val plates: List<PlateRect>,
    val rankOffset: Offset,
    val leftFacetColor: Color,
    val rightFacetColor: Color
)

private const val VIRTUAL_W = 920f
private const val VIRTUAL_H = 820f
private const val STAR_CX = 460f
private const val STAR_CY = 420f
private const val BASE_ANGLE = -87.0
private const val VALLEY_RATIO = 0.39f
private val RANK_RADII = listOf(66f, 110f, 154f, 198f, 248f)
private const val MAX_GRID_RADIUS = 249f

private val BADGE_METAS = listOf(
    StatBadgeMeta(
        statType = SocialStatType.KNOWLEDGE,
        badgePos = Offset(468f, 120f),
        badgeTilt = -6f,
        letters = listOf(
            LetterCutout("K", box = true, dy = -2f, rot = -4f, scale = 1.15f),
            LetterCutout("n", dy = 1f, rot = 2f, scale = 0.96f),
            LetterCutout("o", dy = -1f, rot = -2f, scale = 0.96f),
            LetterCutout("w", dy = 1f, rot = 3f, scale = 1.0f),
            LetterCutout("l", dy = -2f, rot = -3f, scale = 1.04f),
            LetterCutout("e", dy = 1f, rot = 2f, scale = 0.96f),
            LetterCutout("d", dy = -1f, rot = -2f, scale = 1.0f),
            LetterCutout("g", dy = 2f, rot = 3f, scale = 0.96f),
            LetterCutout("e", dy = -1f, rot = -2f, scale = 0.98f)
        ),
        plates = listOf(
            PlateRect(-72f, -32f, 46f, 52f, -5f),
            PlateRect(-28f, -35f, 44f, 54f, 3f),
            PlateRect(14f, -31f, 46f, 51f, -2f)
        ),
        rankOffset = Offset(64f, 0f),
        leftFacetColor = Color(0xFFE59D06),
        rightFacetColor = Color(0xFFF8BE0F)
    ),
    StatBadgeMeta(
        statType = SocialStatType.GUTS,
        badgePos = Offset(792f, 356f),
        badgeTilt = -5f,
        letters = listOf(
            LetterCutout("G", box = true, dy = -2f, rot = -5f, scale = 1.16f),
            LetterCutout("u", dy = 2f, rot = 3f, scale = 0.98f),
            LetterCutout("t", dy = -1f, rot = -3f, scale = 1.02f),
            LetterCutout("s", dy = 1f, rot = 4f, scale = 1.0f)
        ),
        plates = listOf(
            PlateRect(-46f, -33f, 48f, 54f, -6f),
            PlateRect(-2f, -29f, 44f, 50f, 4f)
        ),
        rankOffset = Offset(46f, 4f),
        leftFacetColor = Color(0xFFECAB09),
        rightFacetColor = Color(0xFFFAC412)
    ),
    StatBadgeMeta(
        statType = SocialStatType.PROFICIENCY,
        badgePos = Offset(644f, 696f),
        badgeTilt = -5f,
        letters = listOf(
            LetterCutout("P", box = true, dy = -2f, rot = -4f, scale = 1.16f),
            LetterCutout("r", dy = 1f, rot = 2f, scale = 0.96f),
            LetterCutout("o", dy = -1f, rot = -2f, scale = 0.95f),
            LetterCutout("f", dy = 1f, rot = 3f, scale = 1.02f),
            LetterCutout("i", dy = -2f, rot = -3f, scale = 0.98f),
            LetterCutout("c", dy = 1f, rot = 2f, scale = 0.95f),
            LetterCutout("i", dy = -1f, rot = -2f, scale = 0.98f),
            LetterCutout("e", dy = 1f, rot = 3f, scale = 0.95f),
            LetterCutout("n", dy = -1f, rot = -2f, scale = 0.96f),
            LetterCutout("c", dy = 2f, rot = 2f, scale = 0.95f),
            LetterCutout("y", dy = 0f, rot = -3f, scale = 1.0f)
        ),
        plates = listOf(
            PlateRect(-78f, -33f, 50f, 53f, -4f),
            PlateRect(-30f, -30f, 46f, 51f, 3f),
            PlateRect(14f, -34f, 48f, 53f, -3f)
        ),
        rankOffset = Offset(66f, 2f),
        leftFacetColor = Color(0xFFE8A408),
        rightFacetColor = Color(0xFFF9C010)
    ),
    StatBadgeMeta(
        statType = SocialStatType.KINDNESS,
        badgePos = Offset(222f, 684f),
        badgeTilt = -7f,
        letters = listOf(
            LetterCutout("K", box = true, dy = -2f, rot = -5f, scale = 1.15f),
            LetterCutout("i", dy = 1f, rot = 2f, scale = 0.98f),
            LetterCutout("n", dy = -1f, rot = -2f, scale = 0.96f),
            LetterCutout("d", dy = 1f, rot = 3f, scale = 1.0f),
            LetterCutout("n", dy = -2f, rot = -2f, scale = 0.96f),
            LetterCutout("e", dy = 1f, rot = 3f, scale = 0.96f),
            LetterCutout("s", dy = -1f, rot = -3f, scale = 0.98f),
            LetterCutout("s", dy = 1f, rot = 2f, scale = 0.98f)
        ),
        plates = listOf(
            PlateRect(-66f, -34f, 48f, 54f, -5f),
            PlateRect(-20f, -30f, 44f, 50f, 3f),
            PlateRect(20f, -33f, 42f, 52f, -2f)
        ),
        rankOffset = Offset(66f, 0f),
        leftFacetColor = Color(0xFFE39C07),
        rightFacetColor = Color(0xFFF7BC0E)
    ),
    StatBadgeMeta(
        statType = SocialStatType.CHARM,
        badgePos = Offset(112f, 332f),
        badgeTilt = -6f,
        letters = listOf(
            LetterCutout("C", box = true, dy = -2f, rot = -5f, scale = 1.15f),
            LetterCutout("h", dy = 1f, rot = 3f, scale = 1.0f),
            LetterCutout("a", dy = -1f, rot = -3f, scale = 0.96f),
            LetterCutout("r", dy = 2f, rot = 3f, scale = 0.96f),
            LetterCutout("m", dy = -1f, rot = -2f, scale = 1.02f)
        ),
        plates = listOf(
            PlateRect(-56f, -32f, 50f, 54f, -5f),
            PlateRect(-8f, -30f, 54f, 51f, 3f)
        ),
        rankOffset = Offset(52f, -16f),
        leftFacetColor = Color(0xFFE5A008),
        rightFacetColor = Color(0xFFF9C211)
    )
)

/**
 * Ngôi sao Social Stats Persona 5 chuyển thể trung thực 100% từ thiết kế Vector HTML/SVG:
 * - Nền đen + sọc chéo góc kiểu P5
 * - Ngôi sao xám khổng lồ nghiêng góc + 5 icon biểu tượng chìm (gồm đảo âm bản bàn tay Guts)
 * - 5 vòng đồng tâm nền tối + ngôi sao vàng 10 mặt 3D + lõi vàng chanh phát sáng
 * - 5 badge cắt dán kiểu Ransom-Note + khung chữ cái đầu + Rank / MAX stamp + Danh hiệu
 * - Bong bóng thoại "Stats" kèm mini D-pad ở góc trên phải
 * - Hiệu ứng Spring 60fps + hỗ trợ chạm vào từng stat để xem phản hồi của Morgana
 */
@Composable
fun SocialStatsStarCanvas(
    stats: SocialStatsVisualState,
    modifier: Modifier = Modifier,
    showStatsHeader: Boolean = true,
    showThemeIcons: Boolean = true,
    showMultiplierMode: Boolean = false,
    selectedStat: SocialStatType? = null,
    onStatSelected: ((SocialStatType) -> Unit)? = null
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

    val animValues = listOf(animKnowledge, animGuts, animProf, animKind, animCharm)
    val targetValues = stats.asList()

    val textMeasurer = rememberTextMeasurer()

    // Cache các path tĩnh trong hệ tọa độ 920×820
    val staticPaths = remember { StaticStarPaths() }

    val tapModifier = if (onStatSelected != null) {
        Modifier.pointerInput(onStatSelected) {
            detectTapGestures { tapOffset ->
                val scale = min(size.width / VIRTUAL_W, size.height / VIRTUAL_H)
                val offsetX = (size.width - VIRTUAL_W * scale) / 2f
                val offsetY = (size.height - VIRTUAL_H * scale) / 2f
                val vx = (tapOffset.x - offsetX) / scale
                val vy = (tapOffset.y - offsetY) / scale

                val closest = BADGE_METAS.minByOrNull { meta ->
                    hypot(vx - meta.badgePos.x, vy - meta.badgePos.y)
                }
                if (closest != null && hypot(vx - closest.badgePos.x, vy - closest.badgePos.y) <= 135f) {
                    onStatSelected(closest.statType)
                } else {
                    // Fallback: kiểm tra hướng cánh sao nếu người dùng chạm gần đỉnh sao
                    val dx = vx - STAR_CX
                    val dy = vy - STAR_CY
                    val dist = hypot(dx, dy)
                    if (dist in 40f..265f) {
                        val hit = BADGE_METAS.indices.minByOrNull { i ->
                            val peak = polar(STAR_CX, STAR_CY, 180f, BASE_ANGLE + i * 72.0)
                            hypot(vx - peak.x, vy - peak.y)
                        }
                        if (hit != null) {
                            onStatSelected(BADGE_METAS[hit].statType)
                        }
                    }
                }
            }
        }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(VIRTUAL_W / VIRTUAL_H)
            .then(tapModifier)
    ) {
        // 1. Nền đen toàn canvas
        drawRect(color = P5Colors.Black)

        val scale = min(size.width / VIRTUAL_W, size.height / VIRTUAL_H)
        val offsetX = (size.width - VIRTUAL_W * scale) / 2f
        val offsetY = (size.height - VIRTUAL_H * scale) / 2f

        withTransform({
            translate(offsetX, offsetY)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            // 1b. Sọc chéo góc kiểu Persona 5
            drawCornerStripes(staticPaths)

            // 2. Ngôi sao xám khổng lồ nghiêng góc
            drawPath(path = staticPaths.giantGreyStar, color = P5Colors.GreyStar)

            // 3. 5 biểu tượng chìm đặc trưng của từng chỉ số
            if (showThemeIcons) {
                drawThematicIcons(staticPaths)
            }

            // 4. 5 vòng ngôi sao đồng tâm nền đen/xám
            drawConcentricStarGrid(staticPaths)

            // 5. Ngôi sao vàng 10 mặt 3D + bóng đổ + viền + lõi sáng + 5 chấm trục
            drawGoldenStatStar(animValues)

            // 6. 5 badge cắt dán Ransom-Note + Rank / MAX + Titles
            drawStatBadges(
                values = targetValues,
                textMeasurer = textMeasurer,
                showMultiplierMode = showMultiplierMode,
                selectedStat = selectedStat
            )

            // 7. Bảng "Stats" góc trên phải kèm mini D-pad
            if (showStatsHeader) {
                drawStatsSpeechBubbleHeader(textMeasurer = textMeasurer)
            }
        }
    }
}

private class StaticStarPaths {
    val topLeftCorner: Path = Path().apply {
        moveTo(0f, 0f); lineTo(240f, 0f); lineTo(135f, 180f); lineTo(0f, 180f); close()
    }
    val bottomRightCorner1: Path = Path().apply {
        moveTo(690f, 820f); lineTo(920f, 660f); lineTo(920f, 820f); close()
    }
    val bottomRightCorner2: Path = Path().apply {
        moveTo(845f, 420f); lineTo(920f, 385f); lineTo(920f, 645f); lineTo(810f, 695f); close()
    }

    val giantGreyStar: Path = buildStarPath(STAR_CX, STAR_CY, 520f, 232f, BASE_ANGLE)
    val maxGridCutout: Path = buildStarPath(
        STAR_CX, STAR_CY, MAX_GRID_RADIUS, MAX_GRID_RADIUS * VALLEY_RATIO, BASE_ANGLE
    )
    val gridRingPaths: List<Path> = RANK_RADII.map { r ->
        buildStarPath(STAR_CX, STAR_CY, r, r * VALLEY_RATIO, BASE_ANGLE)
    }

    // Knowledge: Eyeglasses
    val glassesLeftLens: Path = Path().apply {
        fillType = PathFillType.EvenOdd
        moveTo(-76f, -14f)
        cubicTo(-72f, -32f, -44f, -36f, -18f, -26f)
        cubicTo(-10f, -22f, -8f, -6f, -14f, 10f)
        cubicTo(-22f, 26f, -48f, 28f, -68f, 16f)
        cubicTo(-78f, 8f, -80f, -4f, -76f, -14f)
        close()
        moveTo(-64f, -8f)
        cubicTo(-66f, 2f, -58f, 12f, -44f, 14f)
        cubicTo(-30f, 16f, -22f, 6f, -22f, -4f)
        cubicTo(-22f, -14f, -34f, -20f, -48f, -18f)
        cubicTo(-58f, -17f, -63f, -13f, -64f, -8f)
        close()
    }
    val glassesRightLens: Path = Path().apply {
        fillType = PathFillType.EvenOdd
        moveTo(12f, -14f)
        cubicTo(16f, -28f, 42f, -32f, 68f, -22f)
        cubicTo(78f, -18f, 82f, -4f, 76f, 12f)
        cubicTo(68f, 26f, 42f, 30f, 22f, 18f)
        cubicTo(10f, 10f, 8f, -2f, 12f, -14f)
        close()
        moveTo(24f, -8f)
        cubicTo(22f, 2f, 30f, 12f, 44f, 14f)
        cubicTo(58f, 16f, 66f, 6f, 66f, -4f)
        cubicTo(66f, -14f, 54f, -20f, 40f, -18f)
        cubicTo(30f, -17f, 25f, -13f, 24f, -8f)
        close()
    }
    val glassesBridgeAndTemples: Path = Path().apply {
        moveTo(-14f, -14f)
        quadraticTo(0f, -26f, 14f, -14f)
        lineTo(12f, -5f)
        quadraticTo(0f, -15f, -12f, -5f)
        close()
        // Left temple
        moveTo(-74f, -16f); lineTo(-106f, -46f); lineTo(-98f, -54f); lineTo(-66f, -22f); close()
        // Right temple
        moveTo(74f, -14f); lineTo(110f, -38f); lineTo(116f, -28f); lineTo(80f, -4f); close()
    }

    // Guts: Clenched fist (EvenOdd)
    val gutsFist: Path = Path().apply {
        fillType = PathFillType.EvenOdd
        moveTo(-44f, 104f)
        lineTo(-54f, 60f); lineTo(-72f, 30f); lineTo(-78f, -4f)
        lineTo(-56f, -34f); lineTo(-36f, -62f); lineTo(-16f, -74f)
        lineTo(24f, -90f); lineTo(46f, -46f); lineTo(50f, -6f)
        lineTo(76f, 6f); lineTo(70f, 38f); lineTo(48f, 74f)
        lineTo(34f, 94f); lineTo(-24f, 116f); close()
        // Finger cutouts
        moveTo(0f, -60f); lineTo(20f, -67f); lineTo(30f, -20f); lineTo(10f, -15f); close()
        moveTo(-30f, -48f); lineTo(-12f, -54f); lineTo(-3f, -10f); lineTo(-21f, -4f); close()
        moveTo(-56f, -22f); lineTo(-41f, -29f); lineTo(-30f, 4f); lineTo(-45f, 10f); close()
        moveTo(-67f, 6f); lineTo(-54f, 1f); lineTo(-48f, 22f); lineTo(-60f, 26f); close()
        moveTo(-22f, 22f); lineTo(24f, 4f); lineTo(58f, 12f); lineTo(49f, 34f); lineTo(22f, 27f); lineTo(-16f, 40f); close()
        moveTo(34f, 42f); lineTo(54f, 36f); lineTo(46f, 58f); lineTo(28f, 60f); close()
    }

    // Proficiency: Compass spikes & facets
    val compassSpikes: Path = Path().apply {
        // 4 major spikes
        moveTo(0f, -96f); lineTo(14f, -14f); lineTo(0f, 0f); lineTo(-14f, -14f); close()
        moveTo(96f, 0f); lineTo(14f, 14f); lineTo(0f, 0f); lineTo(14f, -14f); close()
        moveTo(0f, 96f); lineTo(-14f, 14f); lineTo(0f, 0f); lineTo(14f, 14f); close()
        moveTo(-96f, 0f); lineTo(-14f, -14f); lineTo(0f, 0f); lineTo(-14f, 14f); close()
        // 4 minor diagonal spikes
        moveTo(62f, -62f); lineTo(16f, -4f); lineTo(0f, 0f); lineTo(4f, -16f); close()
        moveTo(62f, 62f); lineTo(4f, 16f); lineTo(0f, 0f); lineTo(16f, 4f); close()
        moveTo(-62f, 62f); lineTo(-16f, 4f); lineTo(0f, 0f); lineTo(-4f, 16f); close()
        moveTo(-62f, -62f); lineTo(-4f, -16f); lineTo(0f, 0f); lineTo(-16f, -4f); close()
    }
    val compassFacets: Path = Path().apply {
        moveTo(0f, -78f); lineTo(7f, -12f); lineTo(0f, 0f); close()
        moveTo(78f, 0f); lineTo(12f, 7f); lineTo(0f, 0f); close()
        moveTo(0f, 78f); lineTo(-7f, 12f); lineTo(0f, 0f); close()
        moveTo(-78f, 0f); lineTo(-12f, -7f); lineTo(0f, 0f); close()
    }

    // Kindness: Heart + sweeping wave
    val kindnessHeart: Path = Path().apply {
        moveTo(0f, 78f)
        cubicTo(-56f, 36f, -86f, -6f, -76f, -42f)
        cubicTo(-68f, -72f, -32f, -80f, -8f, -54f)
        lineTo(0f, -44f)
        lineTo(8f, -54f)
        cubicTo(32f, -80f, 68f, -72f, 76f, -42f)
        cubicTo(86f, -6f, 56f, 36f, 0f, 78f)
        close()
    }
    val kindnessWave: Path = Path().apply {
        moveTo(-74f, -18f)
        cubicTo(-42f, -36f, -10f, -6f, 18f, 4f)
        cubicTo(42f, 12f, 64f, 2f, 76f, -12f)
        lineTo(68f, 8f)
        cubicTo(48f, 24f, 22f, 26f, -4f, 12f)
        cubicTo(-30f, -2f, -54f, -12f, -72f, 4f)
        close()
    }

    // Charm: Glossy lips
    val charmLipsBase: Path = Path().apply {
        // Upper lip
        moveTo(-86f, 4f)
        cubicTo(-60f, -28f, -26f, -42f, -4f, -22f)
        cubicTo(4f, -16f, 10f, -16f, 18f, -22f)
        cubicTo(40f, -42f, 68f, -26f, 88f, 4f)
        cubicTo(56f, 14f, 24f, 8f, 0f, 4f)
        cubicTo(-24f, 8f, -56f, 14f, -86f, 4f)
        close()
        // Lower lip
        moveTo(-80f, 12f)
        cubicTo(-48f, 22f, -18f, 16f, 0f, 14f)
        cubicTo(18f, 16f, 48f, 22f, 80f, 12f)
        cubicTo(62f, 48f, 26f, 60f, 0f, 60f)
        cubicTo(-26f, 60f, -62f, 48f, -80f, 12f)
        close()
    }
    val charmLipsHighlights: Path = Path().apply {
        moveTo(-46f, -14f)
        cubicTo(-34f, -24f, -18f, -24f, -12f, -14f)
        cubicTo(-22f, -16f, -36f, -14f, -46f, -14f)
        close()
        moveTo(-38f, 28f)
        cubicTo(-16f, 42f, 18f, 42f, 42f, 26f)
        cubicTo(24f, 48f, -14f, 50f, -38f, 28f)
        close()
    }

    // Speech bubble polygons ("Stats")
    val statsOuterBubble: Path = Path().apply {
        moveTo(0f, 16f); lineTo(248f, 0f); lineTo(242f, 36f); lineTo(254f, 38f)
        lineTo(242f, 84f); lineTo(224f, 84f); lineTo(218f, 104f); lineTo(102f, 102f)
        lineTo(22f, 148f); lineTo(56f, 102f); lineTo(18f, 100f); close()
    }
    val statsInnerBubble: Path = Path().apply {
        moveTo(10f, 23f); lineTo(238f, 9f); lineTo(232f, 42f); lineTo(243f, 44f)
        lineTo(233f, 76f); lineTo(216f, 76f); lineTo(211f, 95f); lineTo(96f, 93f)
        lineTo(42f, 126f); lineTo(68f, 93f); lineTo(26f, 91f); close()
    }
    val dpadPath: Path = Path().apply {
        // Up
        moveTo(-7f, -22f); lineTo(7f, -22f); lineTo(7f, -9f); lineTo(0f, -3f); lineTo(-7f, -9f); close()
        // Down
        moveTo(-7f, 22f); lineTo(7f, 22f); lineTo(7f, 9f); lineTo(0f, 3f); lineTo(-7f, 9f); close()
        // Left
        moveTo(-22f, -7f); lineTo(-22f, 7f); lineTo(-9f, 7f); lineTo(-3f, 0f); lineTo(-9f, -7f); close()
        // Right
        moveTo(22f, -7f); lineTo(22f, 7f); lineTo(9f, 7f); lineTo(3f, 0f); lineTo(9f, -7f); close()
    }
}

private fun DrawScope.drawCornerStripes(paths: StaticStarPaths) {
    // Top-left stripe accent
    clipPath(paths.topLeftCorner) {
        drawRect(color = Color(0xFF101010).copy(alpha = 0.22f), size = Size(260f, 200f))
        withTransform({
            rotate(-28f, pivot = Offset(120f, 90f))
        }) {
            var x = -120f
            while (x < 360f) {
                drawRect(
                    color = Color(0xFF1C1C1C).copy(alpha = 0.22f),
                    topLeft = Offset(x, -140f),
                    size = Size(11f, 420f)
                )
                x += 28f
            }
        }
    }

    // Bottom-right corner stripes
    clipPath(paths.bottomRightCorner1) {
        drawRect(
            color = Color(0xFF111111).copy(alpha = 0.22f),
            topLeft = Offset(680f, 650f),
            size = Size(250f, 180f)
        )
        withTransform({
            rotate(-22f, pivot = Offset(820f, 740f))
        }) {
            var x = 620f
            while (x < 1020f) {
                drawRect(
                    color = Color(0xFF3A3A3A).copy(alpha = 0.22f),
                    topLeft = Offset(x, 560f),
                    size = Size(10f, 320f)
                )
                x += 24f
            }
        }
    }

    clipPath(paths.bottomRightCorner2) {
        drawRect(
            color = Color(0xFF111111).copy(alpha = 0.15f),
            topLeft = Offset(800f, 380f),
            size = Size(130f, 320f)
        )
        withTransform({
            rotate(-22f, pivot = Offset(865f, 540f))
        }) {
            var x = 720f
            while (x < 1000f) {
                drawRect(
                    color = Color(0xFF3A3A3A).copy(alpha = 0.15f),
                    topLeft = Offset(x, 340f),
                    size = Size(10f, 420f)
                )
                x += 24f
            }
        }
    }
}

private fun DrawScope.drawThematicIcons(paths: StaticStarPaths) {
    val darkInk = Color(0xFF151515)

    // 1. Knowledge Eyeglasses
    withTransform({
        translate(502f, 86f)
        rotate(22f, pivot = Offset.Zero)
        scale(0.95f, 0.95f, pivot = Offset.Zero)
    }) {
        drawPath(paths.glassesLeftLens, color = darkInk.copy(alpha = 0.78f))
        drawPath(paths.glassesRightLens, color = darkInk.copy(alpha = 0.78f))
        drawPath(paths.glassesBridgeAndTemples, color = darkInk.copy(alpha = 0.78f))
    }

    // 2. Guts Fist — Negative-space inversion across giant grey star boundary!
    clipPath(paths.giantGreyStar, clipOp = ClipOp.Difference) {
        withTransform({
            translate(804f, 326f)
            rotate(4f, pivot = Offset.Zero)
            scale(1.04f, 1.04f, pivot = Offset.Zero)
        }) {
            drawPath(paths.gutsFist, color = P5Colors.GreyStar)
        }
    }
    clipPath(paths.giantGreyStar, clipOp = ClipOp.Intersect) {
        withTransform({
            translate(804f, 326f)
            rotate(4f, pivot = Offset.Zero)
            scale(1.04f, 1.04f, pivot = Offset.Zero)
        }) {
            drawPath(paths.gutsFist, color = Color(0xFF111111))
        }
    }

    // 3. Proficiency Compass Rose
    withTransform({
        translate(534f, 728f)
        rotate(-8f, pivot = Offset.Zero)
        scale(0.92f, 0.92f, pivot = Offset.Zero)
    }) {
        val ink = darkInk.copy(alpha = 0.82f)
        drawCircle(color = ink, radius = 82f, center = Offset.Zero, style = Stroke(width = 15f))
        drawCircle(color = ink, radius = 54f, center = Offset.Zero, style = Stroke(width = 6f))
        drawPath(paths.compassSpikes, color = ink)
        drawPath(paths.compassFacets, color = P5Colors.GreyStar.copy(alpha = 0.82f))
    }

    // 4. Kindness Heart with sweeping wave
    withTransform({
        translate(122f, 650f)
        rotate(-14f, pivot = Offset.Zero)
        scale(0.96f, 0.96f, pivot = Offset.Zero)
    }) {
        drawPath(paths.kindnessHeart, color = darkInk.copy(alpha = 0.82f))
        drawPath(paths.kindnessWave, color = P5Colors.GreyStar.copy(alpha = 0.82f))
    }

    // 5. Charm Glossy Lips
    withTransform({
        translate(115f, 294f)
        rotate(-8f, pivot = Offset.Zero)
        scale(0.98f, 0.98f, pivot = Offset.Zero)
    }) {
        drawPath(paths.charmLipsBase, color = darkInk.copy(alpha = 0.82f))
        drawPath(paths.charmLipsHighlights, color = P5Colors.GreyStar.copy(alpha = 0.82f))
    }
}

private fun DrawScope.drawConcentricStarGrid(paths: StaticStarPaths) {
    drawPath(path = paths.maxGridCutout, color = Color(0xFF111111))

    val ringColors = listOf(
        Color(0xFF121212) to (Color(0xFF3E3E3E) to 1.5f),
        Color(0xFF161616) to (Color(0xFF444444) to 1.8f),
        Color(0xFF121212) to (Color(0xFF484848) to 2.0f),
        Color(0xFF151515) to (Color(0xFF4C4C4C) to 2.0f),
        Color(0xFF121212) to (Color(0xFF555555) to 2.2f)
    )

    for (i in 4 downTo 0) {
        val p = paths.gridRingPaths[i]
        val (fillCol, strokeSpec) = ringColors[i]
        drawPath(path = p, color = fillCol)
        drawPath(
            path = p,
            color = strokeSpec.first,
            style = Stroke(width = strokeSpec.second, join = StrokeJoin.Miter)
        )
    }
}

private fun DrawScope.drawGoldenStatStar(values: List<Float>) {
    val armRadii = values.map { valToRadius(it) }
    val peaks = List(5) { i -> polar(STAR_CX, STAR_CY, armRadii[i], BASE_ANGLE + i * 72.0) }
    val valleys = List(5) { i ->
        val avgR = (armRadii[i] + armRadii[(i + 1) % 5]) * 0.5f
        polar(STAR_CX, STAR_CY, avgR * VALLEY_RATIO, BASE_ANGLE + i * 72.0 + 36.0)
    }

    val perimeterPath = Path().apply {
        for (i in 0 until 5) {
            if (i == 0) moveTo(peaks[i].x, peaks[i].y) else lineTo(peaks[i].x, peaks[i].y)
            lineTo(valleys[i].x, valleys[i].y)
        }
        close()
    }

    // Subtle drop shadow behind golden star
    withTransform({ translate(0f, 4f) }) {
        drawPath(path = perimeterPath, color = Color.Black.copy(alpha = 0.45f))
    }

    // 10 3D-shaded triangular facets (2 per arm)
    for (i in 0 until 5) {
        val prevValley = valleys[(i + 4) % 5]
        val peak = peaks[i]
        val nextValley = valleys[i]
        val meta = BADGE_METAS[i]

        drawTriangle(Offset(STAR_CX, STAR_CY), prevValley, peak, meta.leftFacetColor)
        drawTriangle(Offset(STAR_CX, STAR_CY), peak, nextValley, meta.rightFacetColor)
    }

    // Crisp subtle dark-gold outline around golden star
    drawPath(
        path = perimeterPath,
        color = P5Colors.GoldOutline,
        style = Stroke(width = 1.4f, join = StrokeJoin.Miter)
    )

    // Inner brighter lemon-yellow core star
    val minR = armRadii.min()
    val avgAll = armRadii.average().toFloat()
    val coreScale = min(0.46f, max(0.28f, (minR / avgAll) * 0.44f))
    val corePeaks = List(5) { i ->
        polar(STAR_CX, STAR_CY, max(26f, armRadii[i] * coreScale), BASE_ANGLE + i * 72.0)
    }
    val coreValleys = List(5) { i ->
        val r1 = max(26f, armRadii[i] * coreScale)
        val r2 = max(26f, armRadii[(i + 1) % 5] * coreScale)
        polar(STAR_CX, STAR_CY, ((r1 + r2) * 0.5f) * VALLEY_RATIO, BASE_ANGLE + i * 72.0 + 36.0)
    }
    for (i in 0 until 5) {
        drawTriangle(
            Offset(STAR_CX, STAR_CY),
            coreValleys[(i + 4) % 5],
            corePeaks[i],
            P5Colors.CoreMid.copy(alpha = 0.88f)
        )
        drawTriangle(
            Offset(STAR_CX, STAR_CY),
            corePeaks[i],
            coreValleys[i],
            P5Colors.CoreBright.copy(alpha = 0.92f)
        )
    }

    // Subtle radial glow at center
    val glowRadius = max(36f, avgAll * 0.35f)
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFFFFF46B).copy(alpha = 0.45f),
                0.65f to Color(0xFFFFD519).copy(alpha = 0.12f),
                1.0f to Color(0xFFF2A900).copy(alpha = 0f)
            ),
            center = Offset(STAR_CX, STAR_CY),
            radius = glowRadius
        ),
        radius = glowRadius,
        center = Offset(STAR_CX, STAR_CY)
    )

    // 5 tiny dots along each spoke
    for (i in 0 until 5) {
        val deg = BASE_ANGLE + i * 72.0
        val armR = armRadii[i]
        for (rIdx in 0 until 5) {
            val dotR = RANK_RADII[rIdx]
            val pt = polar(STAR_CX, STAR_CY, dotR, deg)
            val isInsideGold = dotR <= armR + 1.5f
            drawCircle(
                color = if (isInsideGold) Color(0xFF735700).copy(alpha = 0.85f)
                else Color(0xFF7C7C7C).copy(alpha = 0.9f),
                radius = if (rIdx == 4) 2.5f else 2.2f,
                center = pt
            )
        }
    }
}

private fun DrawScope.drawStatBadges(
    values: List<Float>,
    textMeasurer: TextMeasurer,
    showMultiplierMode: Boolean,
    selectedStat: SocialStatType?
) {
    BADGE_METAS.forEachIndexed { idx, meta ->
        val valFloat = values[idx].coerceIn(1f, 5f)
        val rankInt = floor(valFloat + 0.0001f).toInt().coerceIn(1, 5)
        val isMax = valFloat >= 4.99f
        val isSelected = selectedStat == meta.statType
        val plateFill = if (isMax) P5Colors.YellowMax else P5Colors.GoldBadge

        withTransform({
            translate(meta.badgePos.x, meta.badgePos.y)
            rotate(meta.badgeTilt, pivot = Offset.Zero)
        }) {
            // 0. Subtle red selection highlight behind badge if tapped
            if (isSelected) {
                meta.plates.forEach { p ->
                    withTransform({
                        rotate(p.rot, pivot = Offset(p.x + p.w / 2f, p.y + p.h / 2f))
                    }) {
                        drawRect(
                            color = P5Colors.Red,
                            topLeft = Offset(p.x - 4f, p.y - 4f),
                            size = Size(p.w + 8f, p.h + 8f)
                        )
                    }
                }
            }

            // 1. Jagged ransom-note background plates
            meta.plates.forEach { p ->
                withTransform({
                    rotate(p.rot, pivot = Offset(p.x + p.w / 2f, p.y + p.h / 2f))
                }) {
                    drawRect(
                        color = plateFill,
                        topLeft = Offset(p.x, p.y),
                        size = Size(p.w, p.h)
                    )
                }
            }

            // 2. Condensed per-letter cutout typography
            val totalChars = meta.letters.size
            val charStep = when {
                totalChars > 8 -> 12.2f
                totalChars > 5 -> 14.8f
                else -> 19.0f
            }
            val boxExtraGap = 6.5f
            val totalWidth = (totalChars - 1) * charStep + boxExtraGap
            val startX = -totalWidth / 2f - 3f

            meta.letters.forEachIndexed { cIdx, lt ->
                val lx = startX + cIdx * charStep + (if (cIdx > 0) boxExtraGap else 0f)
                val ly = 6f + lt.dy

                if (lt.box) {
                    withTransform({
                        rotate(lt.rot, pivot = Offset(lx, ly - 10f))
                    }) {
                        drawRect(
                            color = Color(0xFF101010),
                            topLeft = Offset(lx - 11.5f, ly - 31f),
                            size = Size(23f, 40f),
                            style = Stroke(width = 3.2f)
                        )
                    }
                }

                val letterStyle = TextStyle(
                    color = Color(0xFF0E0E0E),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = (31f * lt.scale).toSp()
                )
                val layout = textMeasurer.measure(lt.ch, style = letterStyle)
                withTransform({
                    rotate(lt.rot, pivot = Offset(lx, ly - 10f))
                    translate(lx, ly)
                    scale(0.72f, 1.15f, pivot = Offset.Zero)
                }) {
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(-layout.size.width / 2f, -layout.firstBaseline)
                    )
                }
            }

            // 3. Rank badge (Number 1-4, Multiplier, or jagged MAX stamp)
            withTransform({
                translate(meta.rankOffset.x, meta.rankOffset.y)
            }) {
                if (showMultiplierMode) {
                    val multPoly = Path().apply {
                        moveTo(-2f, -18f); lineTo(74f, -24f); lineTo(68f, 12f); lineTo(-6f, 16f); close()
                    }
                    drawPath(multPoly, color = plateFill)
                    drawPath(multPoly, color = Color(0xFF0E0E0E), style = Stroke(width = 2.5f))

                    val multLayout = textMeasurer.measure(
                        text = String.format(java.util.Locale.US, "%.2f×", valFloat),
                        style = TextStyle(
                            color = Color(0xFF0E0E0E),
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Black,
                            fontSize = 18f.toSp()
                        )
                    )
                    drawText(
                        textLayoutResult = multLayout,
                        topLeft = Offset(33f - multLayout.size.width / 2f, 5f - multLayout.firstBaseline)
                    )
                } else if (isMax) {
                    val maxPoly = Path().apply {
                        moveTo(-4f, -12f); lineTo(64f, -24f); lineTo(58f, -8f)
                        lineTo(72f, 8f); lineTo(-2f, 20f); lineTo(4f, 3f); close()
                    }
                    drawPath(maxPoly, color = P5Colors.YellowMax)
                    drawPath(maxPoly, color = Color(0xFF0E0E0E), style = Stroke(width = 2f))

                    val maxLayout = textMeasurer.measure(
                        text = "MAX",
                        style = TextStyle(
                            color = Color(0xFF0E0E0E),
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Black,
                            fontSize = 20f.toSp()
                        )
                    )
                    withTransform({
                        rotate(-8f, pivot = Offset(31f, 4f))
                    }) {
                        drawText(
                            textLayoutResult = maxLayout,
                            topLeft = Offset(31f - maxLayout.size.width / 2f, 8f - maxLayout.firstBaseline)
                        )
                    }
                } else {
                    val rankPoly = Path().apply {
                        moveTo(-4f, -12f); lineTo(24f, -15f); lineTo(20f, 16f); lineTo(-8f, 18f); close()
                    }
                    drawPath(rankPoly, color = P5Colors.GoldBadge)
                    drawPath(rankPoly, color = Color(0xFF0E0E0E), style = Stroke(width = 2f))

                    val rankLayout = textMeasurer.measure(
                        text = rankInt.toString(),
                        style = TextStyle(
                            color = Color(0xFF0E0E0E),
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Black,
                            fontSize = 22f.toSp()
                        )
                    )
                    withTransform({
                        rotate(-4f, pivot = Offset(8f, 5f))
                    }) {
                        drawText(
                            textLayoutResult = rankLayout,
                            topLeft = Offset(8f - rankLayout.size.width / 2f, 11f - rankLayout.firstBaseline)
                        )
                    }
                }
            }

            // 4. White Rank Title below the stat plate
            val titleLayout = textMeasurer.measure(
                text = meta.statType.titleForRank(rankInt),
                style = TextStyle(
                    color = Color.White,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19f.toSp()
                )
            )
            drawText(
                textLayoutResult = titleLayout,
                topLeft = Offset(-titleLayout.size.width / 2f, 40f - titleLayout.firstBaseline)
            )
        }
    }
}

private fun DrawScope.drawStatsSpeechBubbleHeader(textMeasurer: TextMeasurer) {
    withTransform({
        translate(658f, 38f)
    }) {
        drawPath(path = BADGE_STATS_OUTER, color = Color.White)
        drawPath(path = BADGE_STATS_INNER, color = Color(0xFF101010))

        val statsLayout = textMeasurer.measure(
            text = "Stats",
            style = TextStyle(
                color = Color.White,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Black,
                fontSize = 46f.toSp()
            )
        )
        withTransform({
            translate(60f, 75f)
            scale(0.84f, 1.04f, pivot = Offset.Zero)
        }) {
            drawText(
                textLayoutResult = statsLayout,
                topLeft = Offset(0f, -statsLayout.firstBaseline)
            )
        }

        // Mini stylized D-pad icon
        withTransform({
            translate(202f, 54f)
            scale(0.95f, 0.95f, pivot = Offset.Zero)
        }) {
            drawPath(path = BADGE_DPAD, color = Color(0xFF181818))
            drawPath(
                path = BADGE_DPAD,
                color = Color.White,
                style = Stroke(width = 2.6f, join = StrokeJoin.Miter)
            )
        }
    }
}

private val BADGE_STATS_OUTER = Path().apply {
    moveTo(0f, 16f); lineTo(248f, 0f); lineTo(242f, 36f); lineTo(254f, 38f)
    lineTo(242f, 84f); lineTo(224f, 84f); lineTo(218f, 104f); lineTo(102f, 102f)
    lineTo(22f, 148f); lineTo(56f, 102f); lineTo(18f, 100f); close()
}

private val BADGE_STATS_INNER = Path().apply {
    moveTo(10f, 23f); lineTo(238f, 9f); lineTo(232f, 42f); lineTo(243f, 44f)
    lineTo(233f, 76f); lineTo(216f, 76f); lineTo(211f, 95f); lineTo(96f, 93f)
    lineTo(42f, 126f); lineTo(68f, 93f); lineTo(26f, 91f); close()
}

private val BADGE_DPAD = Path().apply {
    moveTo(-7f, -22f); lineTo(7f, -22f); lineTo(7f, -9f); lineTo(0f, -3f); lineTo(-7f, -9f); close()
    moveTo(-7f, 22f); lineTo(7f, 22f); lineTo(7f, 9f); lineTo(0f, 3f); lineTo(-7f, 9f); close()
    moveTo(-22f, -7f); lineTo(-22f, 7f); lineTo(-9f, 7f); lineTo(-3f, 0f); lineTo(-9f, -7f); close()
    moveTo(22f, -7f); lineTo(22f, 7f); lineTo(9f, 7f); lineTo(3f, 0f); lineTo(9f, -7f); close()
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

private fun valToRadius(value: Float): Float {
    val clamped = value.coerceIn(1f, 5f) - 1f
    val low = floor(clamped).toInt().coerceIn(0, 4)
    val high = min(4, low + 1)
    val t = clamped - low
    return RANK_RADII[low] + (RANK_RADII[high] - RANK_RADII[low]) * t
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
