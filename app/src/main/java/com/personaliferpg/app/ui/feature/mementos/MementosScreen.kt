package com.personaliferpg.app.ui.feature.mementos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personaliferpg.app.domain.engine.StarterActivityTemplate
import com.personaliferpg.app.domain.engine.StarterCatalog
import com.personaliferpg.app.domain.model.SocialStatType
import com.personaliferpg.app.ui.components.P5ActionPlate
import com.personaliferpg.app.ui.components.P5CutCornerShape
import com.personaliferpg.app.ui.theme.P5BodyFont
import com.personaliferpg.app.ui.theme.P5Colors
import com.personaliferpg.app.ui.theme.P5DisplayFont

@Composable
fun MementosScreen(onSchedule: (String) -> Unit, onBack: () -> Unit) {
    var selectedStat by remember { mutableStateOf<SocialStatType?>(null) }
    val activities = StarterCatalog.starterActivities.filter {
        selectedStat == null || it.primaryStat == selectedStat
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(P5Colors.Black)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp)
    ) {
        Text(
            text = "MEMENTOS",
            modifier = Modifier.padding(vertical = 14.dp),
            color = P5Colors.Yellow,
            fontFamily = P5DisplayFont,
            fontWeight = FontWeight.Black,
            fontSize = 21.sp
        )
        Text(
            text = "Chọn một hành động vừa sức, rồi đưa vào Time Slot. Thu nhỏ mục tiêu cũng là tiến bộ.",
            color = P5Colors.Muted,
            fontFamily = P5BodyFont,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MementoFilterChip(
                title = "TẤT CẢ",
                selected = selectedStat == null,
                onClick = { selectedStat = null }
            )
            SocialStatType.entries.forEach { stat ->
                MementoFilterChip(
                    title = stat.vietnameseName.uppercase(),
                    selected = selectedStat == stat,
                    onClick = { selectedStat = stat }
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f).padding(top = 10.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            activities.forEach { activity ->
                MementoCard(activity = activity, onSchedule = { onSchedule(activity.id) })
            }
        }

        P5ActionPlate(
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp)
        ) {
            Text("QUAY LẠI", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun MementoFilterChip(title: String, selected: Boolean, onClick: () -> Unit) {
    P5ActionPlate(
        onClick = onClick,
        backgroundColor = if (selected) P5Colors.Red else P5Colors.Surface,
        borderColor = if (selected) P5Colors.Yellow else P5Colors.Border
    ) {
        Text(title, color = P5Colors.White, fontFamily = P5DisplayFont, fontSize = 10.sp)
    }
}

@Composable
private fun MementoCard(activity: StarterActivityTemplate, onSchedule: () -> Unit) {
    val shape = P5CutCornerShape(topRightCut = 10.dp, bottomLeftCut = 10.dp)
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(P5Colors.Panel, shape)
            .border(1.dp, P5Colors.Border, shape)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = activity.title,
                color = P5Colors.White,
                fontFamily = P5DisplayFont,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
            )
            Text(
                text = activity.description,
                color = P5Colors.Muted,
                fontFamily = P5BodyFont,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${activity.primaryStat.vietnameseName}  ·  ${"♪".repeat(activity.intensityNotes.coerceIn(1, 3))}",
                color = P5Colors.Yellow,
                fontFamily = P5DisplayFont,
                fontSize = 10.sp
            )
        }
        P5ActionPlate(onClick = onSchedule, backgroundColor = P5Colors.Red) {
            Text("LÊN LỊCH", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black, fontSize = 10.sp)
        }
    }
}
