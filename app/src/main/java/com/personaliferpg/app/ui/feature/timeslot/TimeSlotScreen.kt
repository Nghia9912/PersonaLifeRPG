package com.personaliferpg.app.ui.feature.timeslot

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personaliferpg.app.core.database.entity.QuestSlotEntity
import com.personaliferpg.app.core.audio.SoundManager
import com.personaliferpg.app.domain.model.SocialStatType
import com.personaliferpg.app.domain.model.TimeSlotStatus
import com.personaliferpg.app.ui.components.P5ActionPlate
import com.personaliferpg.app.ui.components.P5CutCornerShape
import com.personaliferpg.app.ui.theme.P5BodyFont
import com.personaliferpg.app.ui.theme.P5Colors
import com.personaliferpg.app.ui.theme.P5DisplayFont
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun TimeSlotScreen(
    viewModel: TimeSlotViewModel,
    soundManager: SoundManager,
    onBack: () -> Unit,
    mementoId: String? = null,
    dailyMode: String? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val shape = P5CutCornerShape(topRightCut = 12.dp, bottomLeftCut = 12.dp)

    LaunchedEffect(mementoId, dailyMode) {
        dailyMode?.let(viewModel::setDailyMode)
        mementoId?.let(viewModel::prefillMemento)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(P5Colors.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp)
    ) {
        Text(
            text = "TIME SLOT LOCK",
            modifier = Modifier.padding(vertical = 12.dp),
            color = P5Colors.Yellow,
            fontFamily = P5DisplayFont,
            fontWeight = FontWeight.Black,
            fontSize = 20.sp
        )
        Text(
            text = when (state.dailyMode) {
                "LOW_ENERGY" -> "CHẾ ĐỘ ÍT NĂNG LƯỢNG · Mục tiêu nhỏ vẫn được tính."
                "CHALLENGE" -> "CHẾ ĐỘ THỬ THÁCH · Giữ tiêu chí PASS rõ ràng."
                else -> "CHẾ ĐỘ VỪA SỨC · Một mục tiêu trong một khung giờ."
            },
            color = P5Colors.Muted,
            fontFamily = P5BodyFont,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(P5Colors.Panel, shape)
                    .border(1.5.dp, P5Colors.Border, shape)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("1 OBJECTIVE - 1 KHUÔN GIỜ", color = P5Colors.White, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black)
                OutlinedTextField(
                    value = state.objective,
                    onValueChange = viewModel::setObjective,
                    label = { Text("Objective") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors()
                )
                OutlinedTextField(
                    value = state.passCriteria,
                    onValueChange = viewModel::setPassCriteria,
                    label = { Text("Pass Criteria công bố trước") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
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

                Text("MỨC ĐỘ NỖ LỰC HÔM NAY", color = P5Colors.Muted, fontFamily = P5BodyFont, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("NHẸ ♪", "VỪA ♪♪", "SÂU ♪♪♪").forEachIndexed { index, label ->
                        P5ActionPlate(
                            onClick = { viewModel.setDifficulty(index) },
                            backgroundColor = if (state.difficultyIndex == index) P5Colors.Red else P5Colors.Surface,
                            borderColor = if (state.difficultyIndex == index) P5Colors.Yellow else P5Colors.Border
                        ) {
                            Text(label, color = P5Colors.White, fontFamily = P5DisplayFont, fontSize = 10.sp)
                        }
                    }
                }

                state.activePalace?.let { activePalace ->
                    Text(
                        text = "GẮN VỚI PALACE: ${activePalace.title}",
                        color = P5Colors.Yellow,
                        fontFamily = P5DisplayFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        state.milestones.forEach { milestone ->
                            P5ActionPlate(
                                onClick = { viewModel.selectMilestone(milestone.id) },
                                backgroundColor = if (state.selectedMilestoneId == milestone.id) P5Colors.Red else P5Colors.Surface,
                                borderColor = if (state.selectedMilestoneId == milestone.id) P5Colors.Yellow else P5Colors.Border
                            ) {
                                Text(milestone.title, color = P5Colors.White, fontFamily = P5DisplayFont, fontSize = 10.sp)
                            }
                        }
                    }
                    P5ActionPlate(
                        onClick = { viewModel.selectMilestone(null) },
                        backgroundColor = if (state.selectedMilestoneId == null) P5Colors.Red else P5Colors.Surface,
                        borderColor = if (state.selectedMilestoneId == null) P5Colors.Yellow else P5Colors.Border
                    ) {
                        Text("KHÔNG GẮN PALACE", color = P5Colors.White, fontFamily = P5DisplayFont, fontSize = 10.sp)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = state.startHour.toString(),
                        onValueChange = { it.toIntOrNull()?.let(viewModel::setStartHour) },
                        label = { Text("Giờ") },
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors()
                    )
                    OutlinedTextField(
                        value = state.startMinute.toString(),
                        onValueChange = { it.toIntOrNull()?.let(viewModel::setStartMinute) },
                        label = { Text("Phút") },
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors()
                    )
                    OutlinedTextField(
                        value = state.durationMinutes.toString(),
                        onValueChange = { it.toIntOrNull()?.let(viewModel::setDuration) },
                        label = { Text("Số phút") },
                        modifier = Modifier.weight(1f),
                        colors = textFieldColors()
                    )
                }

                P5ActionPlate(onClick = viewModel::createSlot, modifier = Modifier.align(Alignment.End)) {
                    Text("KHÓA SLOT", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black)
                }
            }

            OutlinedTextField(
                value = state.evidenceText,
                onValueChange = viewModel::setEvidence,
                label = { Text("Ghi chú sau phiên (tùy chọn)") },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors()
            )

            state.message?.let {
                Text(
                    text = it,
                    color = if (state.isError) P5Colors.Yellow else P5Colors.Green,
                    fontFamily = P5BodyFont,
                    fontWeight = FontWeight.Bold
                )
            }

            state.slots.forEach { slot ->
                QuestSlotCard(slot = slot, viewModel = viewModel)
            }
        }

        P5ActionPlate(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp)) {
            Text("QUAY LẠI", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun QuestSlotCard(slot: QuestSlotEntity, viewModel: TimeSlotViewModel) {
    val shape = P5CutCornerShape(topRightCut = 10.dp, bottomLeftCut = 10.dp)
    val time = DateTimeFormatter.ofPattern("HH:mm").format(
        Instant.ofEpochMilli(slot.startEpochMs).atZone(ZoneId.systemDefault())
    )
    val status = TimeSlotStatus.valueOf(slot.status)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(P5Colors.Panel, shape)
            .border(1.5.dp, P5Colors.Border, shape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("$time - $status", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black)
        Text(slot.objective, color = P5Colors.White, fontFamily = P5BodyFont, fontWeight = FontWeight.Bold)
        Text("PASS: ${slot.passCriteria}", color = P5Colors.Muted, fontFamily = P5BodyFont, fontSize = 12.sp)

        if (status == TimeSlotStatus.PLANNED || status == TimeSlotStatus.ACTIVE) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (status == TimeSlotStatus.PLANNED) {
                    P5ActionPlate(onClick = { viewModel.startSlot(slot.id) }) {
                        Text("BẮT ĐẦU", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontSize = 11.sp)
                    }
                } else {
                    P5ActionPlate(onClick = { viewModel.completeSlot(slot.id, TimeSlotStatus.PASS) }) {
                        Text("PASS", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontSize = 11.sp)
                    }
                    P5ActionPlate(onClick = { viewModel.completeSlot(slot.id, TimeSlotStatus.FAIL) }) {
                        Text("FAIL", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontSize = 11.sp)
                    }
                }
                P5ActionPlate(onClick = { viewModel.cancelSlot(slot.id) }, backgroundColor = P5Colors.Surface) {
                    Text("HỦY", color = P5Colors.White, fontFamily = P5DisplayFont, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = P5Colors.White,
    unfocusedTextColor = P5Colors.White,
    focusedLabelColor = P5Colors.Yellow,
    unfocusedLabelColor = P5Colors.Muted,
    focusedBorderColor = P5Colors.Yellow,
    unfocusedBorderColor = P5Colors.Border,
    cursorColor = P5Colors.Yellow
)
