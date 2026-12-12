package com.personaliferpg.app.ui.feature.palace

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personaliferpg.app.core.database.entity.PalaceEntity
import com.personaliferpg.app.core.database.entity.PalaceMilestoneEntity
import com.personaliferpg.app.domain.model.SocialStatType
import com.personaliferpg.app.ui.components.P5ActionPlate
import com.personaliferpg.app.ui.components.P5CutCornerShape
import com.personaliferpg.app.ui.theme.P5BodyFont
import com.personaliferpg.app.ui.theme.P5Colors
import com.personaliferpg.app.ui.theme.P5DisplayFont
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

@Composable
fun PalaceScreen(viewModel: PalaceViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val shape = P5CutCornerShape(topRightCut = 14.dp, bottomLeftCut = 14.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(P5Colors.Black)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp)
    ) {
        Text(
            text = "PALACE / CALLING CARD",
            modifier = Modifier.padding(vertical = 14.dp),
            color = P5Colors.Yellow,
            fontFamily = P5DisplayFont,
            fontWeight = FontWeight.Black,
            fontSize = 19.sp
        )

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .background(P5Colors.Panel, shape)
                    .border(1.5.dp, P5Colors.Border, shape)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("GỬI CALLING CARD", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black)
                PalaceField(state.title, viewModel::setTitle, "Tên Palace")
                PalaceField(state.firstMilestone, viewModel::setFirstMilestone, "Safe Room đầu tiên")
                PalaceField(state.treasure, viewModel::setTreasure, "Treasure / thành quả mong muốn")

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PalaceField(
                        value = state.deadlineDays,
                        onValueChange = viewModel::setDeadlineDays,
                        label = "Deadline (ngày)",
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "1–365 ngày",
                        modifier = Modifier.align(Alignment.CenterVertically),
                        color = P5Colors.Muted,
                        fontFamily = P5BodyFont,
                        fontSize = 11.sp
                    )
                }

                Text("Stat gắn với Palace", color = P5Colors.Muted, fontFamily = P5BodyFont, fontSize = 12.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SocialStatType.entries.forEach { stat ->
                        P5ActionPlate(
                            onClick = { viewModel.selectStat(stat) },
                            backgroundColor = if (state.selectedStat == stat) P5Colors.Red else P5Colors.Surface,
                            borderColor = if (state.selectedStat == stat) P5Colors.Yellow else P5Colors.Border
                        ) {
                            Text(stat.vietnameseName, color = P5Colors.White, fontFamily = P5DisplayFont, fontSize = 11.sp)
                        }
                    }
                }
                P5ActionPlate(onClick = viewModel::createPalace, modifier = Modifier.align(Alignment.End)) {
                    Text("GỬI CALLING CARD", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black)
                }
            }

            state.message?.let {
                Text(
                    text = it,
                    color = if (state.isError) P5Colors.RedBright else P5Colors.Green,
                    fontFamily = P5BodyFont,
                    fontWeight = FontWeight.Bold
                )
            }

            Text("PALACE CỦA BẠN", color = P5Colors.White, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black)
            if (state.palaces.isEmpty()) {
                Text("Chưa có Palace. Tạo Calling Card đầu tiên ở trên.", color = P5Colors.Muted, fontFamily = P5BodyFont)
            }
            state.palaces.forEach { palace ->
                PalaceCard(
                    palace = palace,
                    milestones = state.milestones.filter { it.palaceId == palace.id },
                    newMilestone = state.newMilestone,
                    onMilestoneChange = viewModel::setNewMilestone,
                    onAddMilestone = { viewModel.addSafeRoom(palace.id) }
                )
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
private fun PalaceCard(
    palace: PalaceEntity,
    milestones: List<PalaceMilestoneEntity>,
    newMilestone: String,
    onMilestoneChange: (String) -> Unit,
    onAddMilestone: () -> Unit
) {
    val shape = P5CutCornerShape(topRightCut = 12.dp, bottomLeftCut = 12.dp)
    val daysLeft = TimeUnit.MILLISECONDS.toDays(palace.deadlineEpochMs - System.currentTimeMillis()).toInt()
    val deadline = DateTimeFormatter.ofPattern("dd MMM yyyy")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(palace.deadlineEpochMs))
    val conquered = palace.infiltrationProgress >= 100f
    val nearComplete = palace.infiltrationProgress >= 80f && !conquered

    Column(
        modifier = Modifier.fillMaxWidth()
            .background(P5Colors.Panel, shape)
            .border(1.5.dp, if (palace.isActive) P5Colors.Red else P5Colors.Border, shape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            text = when {
                conquered -> "PALACE CONQUERED"
                palace.isActive && daysLeft < 0 -> "DEADLINE PASSED"
                palace.isActive && daysLeft <= 3 -> "CALLING CARD: $daysLeft DAYS LEFT"
                palace.isActive -> "PALACE ACTIVE"
                else -> "PALACE ARCHIVED"
            },
            color = when {
                conquered -> P5Colors.Yellow
                palace.isActive && daysLeft <= 3 -> P5Colors.RedBright
                else -> P5Colors.Muted
            },
            fontFamily = P5DisplayFont,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp
        )
        Text(palace.title, color = P5Colors.White, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black, fontSize = 18.sp)
        Text("Deadline: $deadline · ${palace.targetStatKey}", color = P5Colors.Muted, fontFamily = P5BodyFont, fontSize = 12.sp)

        Text(
            text = "INFILTRATION ROUTE  ${palace.infiltrationProgress.toInt()}%",
            color = if (nearComplete || conquered) P5Colors.Yellow else P5Colors.White,
            fontFamily = P5DisplayFont,
            fontWeight = FontWeight.Black
        )
        androidx.compose.material3.LinearProgressIndicator(
            progress = { (palace.infiltrationProgress / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
            color = P5Colors.Red,
            trackColor = P5Colors.Surface
        )

        if (nearComplete) {
            Text("Gần đến Treasure — hoàn thành Safe Room cuối cùng!", color = P5Colors.Yellow, fontFamily = P5BodyFont, fontWeight = FontWeight.Bold)
        }
        if (conquered) {
            Text("TREASURE: ${palace.treasure.ifBlank { "Mục tiêu đã hoàn thành" }}", color = P5Colors.Yellow, fontFamily = P5BodyFont, fontWeight = FontWeight.Bold)
        } else if (palace.treasure.isNotBlank()) {
            Text("TREASURE: ${palace.treasure}", color = P5Colors.Muted, fontFamily = P5BodyFont, fontSize = 12.sp)
        }

        Text("SAFE ROOMS", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black, fontSize = 12.sp)
        milestones.forEachIndexed { index, milestone ->
            Text(
                text = "${if (milestone.isComplete) "✓" else "◇"}  ${index + 1}. ${milestone.title}",
                color = if (milestone.isComplete) P5Colors.Green else P5Colors.White,
                fontFamily = P5BodyFont,
                fontSize = 13.sp
            )
        }

        if (palace.isActive) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PalaceField(
                    value = newMilestone,
                    onValueChange = onMilestoneChange,
                    label = "Tên Safe Room tiếp theo",
                    modifier = Modifier.weight(1f)
                )
                P5ActionPlate(onClick = onAddMilestone, backgroundColor = P5Colors.Surface) {
                    Text("THÊM", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun PalaceField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontFamily = P5BodyFont) },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = P5Colors.White,
            unfocusedTextColor = P5Colors.White,
            focusedLabelColor = P5Colors.Yellow,
            unfocusedLabelColor = P5Colors.Muted,
            focusedBorderColor = P5Colors.Yellow,
            unfocusedBorderColor = P5Colors.Border,
            cursorColor = P5Colors.Yellow
        )
    )
}
