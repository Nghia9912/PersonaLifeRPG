package com.personaliferpg.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personaliferpg.app.domain.model.CalendarDisplayState
import com.personaliferpg.app.domain.model.DayPeriod
import com.personaliferpg.app.ui.theme.P5BodyFont
import com.personaliferpg.app.ui.theme.P5Colors
import com.personaliferpg.app.ui.theme.P5DisplayFont
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Top Calendar Header phong cách Persona 5:
 * - Ngày/Tháng lớn nghiêng góc kiểu P5 HUD (11 / 26)
 * - Thứ trong tuần (đỏ nếu cuối tuần, trắng/đen nếu ngày thường)
 * - Buổi trong ngày (MORNING / AFTERNOON / EVENING / LATE NIGHT) kèm biểu tượng thời gian
 * - Đếm ngược ngày Calling Card / Deadline của Palace đang hoạt động
 */
@Composable
fun TopCalendarHeader(
    calendar: CalendarDisplayState,
    onPeriodClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Cụm ngày + thứ + buổi bên trái
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .then(
                    if (onPeriodClick != null) Modifier.clickable(onClick = onPeriodClick)
                    else Modifier
                )
        ) {
            // Khối Ngày / Tháng nghiêng mạnh
            Box(
                modifier = Modifier
                    .graphicsLayer { rotationZ = -6f }
                    .background(P5Colors.White, P5SkewedShape(14f))
                    .border(2.5.dp, P5Colors.Black, P5SkewedShape(14f))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${calendar.monthNumber}",
                        color = P5Colors.Black,
                        fontFamily = P5DisplayFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        lineHeight = 22.sp
                    )
                    Text(
                        text = "/",
                        color = P5Colors.Red,
                        fontFamily = P5DisplayFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                    Text(
                        text = "${calendar.dayOfMonth}",
                        color = P5Colors.Black,
                        fontFamily = P5DisplayFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 26.sp,
                        lineHeight = 26.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Nhãn thứ trong tuần
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (calendar.isWeekend) P5Colors.Red else P5Colors.Black,
                                shape = P5SkewedShape(10f)
                            )
                            .border(
                                width = 1.5.dp,
                                color = P5Colors.White,
                                shape = P5SkewedShape(10f)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = calendar.weekdayShort,
                            color = P5Colors.White,
                            fontFamily = P5DisplayFont,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Icon thời gian + nhãn buổi
                    DayPeriodBadge(period = calendar.period)
                }

                Text(
                    text = "${calendar.weekdayVi} · ${calendar.period.viLabel}",
                    color = P5Colors.Muted,
                    fontFamily = P5BodyFont,
                    fontSize = 11.sp
                )
            }
        }

        // Cụm Calling Card Countdown bên phải (nếu đang có Palace active)
        if (calendar.daysUntilDeadline != null) {
            val isUrgent = calendar.daysUntilDeadline <= 3
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Box(
                    modifier = Modifier
                        .graphicsLayer { rotationZ = -3f }
                        .background(
                            color = if (isUrgent) P5Colors.Red else P5Colors.Yellow,
                            shape = P5SkewedShape(12f)
                        )
                        .border(2.dp, P5Colors.Black, P5SkewedShape(12f))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${calendar.daysUntilDeadline} DAYS LEFT",
                        color = if (isUrgent) P5Colors.White else P5Colors.Black,
                        fontFamily = P5DisplayFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
                if (!calendar.activePalaceName.isNullOrBlank()) {
                    Text(
                        text = calendar.activePalaceName,
                        color = P5Colors.White,
                        fontFamily = P5BodyFont,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DayPeriodBadge(period: DayPeriod) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(P5Colors.Surface, P5SkewedShape(8f))
            .border(1.dp, P5Colors.Border, P5SkewedShape(8f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        DayPeriodIcon(period = period, modifier = Modifier.size(13.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = period.p5Label,
            color = P5Colors.Yellow,
            fontFamily = P5DisplayFont,
            fontWeight = FontWeight.Black,
            fontSize = 10.sp,
            letterSpacing = 0.4.sp
        )
    }
}

@Composable
private fun DayPeriodIcon(period: DayPeriod, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.34f
        when (period) {
            DayPeriod.MORNING -> {
                // Mặt trời sáng với các tia nhỏ
                drawCircle(color = P5Colors.Yellow, radius = r, center = Offset(cx, cy))
                for (i in 0 until 8) {
                    val rad = i * 45.0 * PI / 180.0
                    drawLine(
                        color = P5Colors.Yellow,
                        start = Offset(cx + (r * 1.35f * cos(rad)).toFloat(), cy + (r * 1.35f * sin(rad)).toFloat()),
                        end = Offset(cx + (r * 1.75f * cos(rad)).toFloat(), cy + (r * 1.75f * sin(rad)).toFloat()),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round
                    )
                }
            }
            DayPeriod.AFTERNOON -> {
                // Mặt trời vàng cam rực rỡ
                drawCircle(color = P5Colors.GoldBright, radius = r * 1.15f, center = Offset(cx, cy))
            }
            DayPeriod.EVENING -> {
                // Hoàng hôn nửa vầng mặt trời trên đường chân trời
                drawArc(
                    color = P5Colors.RedBright,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - r * 1.2f, cy - r * 0.7f),
                    size = androidx.compose.ui.geometry.Size(r * 2.4f, r * 2.4f)
                )
                drawLine(
                    color = P5Colors.White,
                    start = Offset(cx - r * 1.5f, cy + r * 0.5f),
                    end = Offset(cx + r * 1.5f, cy + r * 0.5f),
                    strokeWidth = 2f
                )
            }
            DayPeriod.LATE_NIGHT -> {
                // Trăng khuyết
                val moonPath = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
                }
                drawPath(moonPath, color = P5Colors.Yellow, style = Stroke(width = 2.5f))
                drawCircle(
                    color = P5Colors.Surface,
                    radius = r * 0.85f,
                    center = Offset(cx + r * 0.45f, cy - r * 0.25f)
                )
            }
        }
    }
}
