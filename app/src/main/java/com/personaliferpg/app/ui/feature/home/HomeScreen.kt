package com.personaliferpg.app.ui.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personaliferpg.app.core.audio.SoundManager
import com.personaliferpg.app.core.database.entity.ActivityArchetypeEntity
import com.personaliferpg.app.domain.engine.StatFormula
import com.personaliferpg.app.ui.components.MorganaDialogueBox
import com.personaliferpg.app.ui.components.P5ActionPlate
import com.personaliferpg.app.ui.components.P5CutCornerShape
import com.personaliferpg.app.ui.components.P5SkewedShape
import com.personaliferpg.app.ui.components.SocialStatsStarCanvas
import com.personaliferpg.app.ui.components.TopCalendarHeader
import com.personaliferpg.app.ui.theme.P5BodyFont
import com.personaliferpg.app.ui.theme.P5Colors
import com.personaliferpg.app.ui.theme.P5DisplayFont

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    soundManager: SoundManager,
    onOpenTimeSlots: () -> Unit,
    onRestartOnboarding: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showSettingsModal by remember { mutableStateOf(false) }

    if (showSettingsModal) {
        HomeOptionsDialog(
            state = state,
            onDismiss = { showSettingsModal = false },
            onToggleMultiplier = viewModel::toggleMultiplierMode,
            onToggleHeader = viewModel::toggleStatsHeader,
            onToggleIcons = viewModel::toggleThemeIcons,
            onPreviewMax = {
                viewModel.previewMaxStats()
                showSettingsModal = false
            },
            onResetStats = {
                viewModel.resetPreviewStats()
                showSettingsModal = false
            },
            onReplayOnboarding = {
                showSettingsModal = false
                viewModel.replayOnboarding(onRestartOnboarding)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(P5Colors.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // 1. Top Calendar Header (ngày / thứ / buổi + Palace deadline + nút Tùy chọn)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TopCalendarHeader(
                calendar = state.calendar,
                onPeriodClick = viewModel::cyclePreviewPeriod,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { showSettingsModal = true },
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Tùy chọn Stage 1",
                    tint = P5Colors.White
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 2. Ngôi sao Social Stats (chuyển thể 100% từ thiết kế HTML/SVG)
            SocialStatsStarCanvas(
                stats = state.starState,
                showStatsHeader = state.showStatsHeader,
                showThemeIcons = state.showThemeIcons,
                showMultiplierMode = state.showMultiplierMode,
                selectedStat = state.selectedStat,
                onStatSelected = viewModel::onStatTapped
            )

            // 3. Hộp thoại Morgana
            MorganaDialogueBox(
                mood = state.morganaMood,
                fullText = state.morganaLine,
                soundManager = soundManager,
                portraitSize = 78.dp
            )

            P5ActionPlate(
                onClick = onOpenTimeSlots,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = "TIME SLOT LOCK",
                    color = P5Colors.Yellow,
                    fontFamily = P5DisplayFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
            }

            // 4. 3 hoạt động khởi đầu đã chọn trong Onboarding (tap để thử tăng stat mượt)
            if (state.starterActivities.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HOẠT ĐỘNG KHỞI ĐẦU (CHẠM ĐỂ LUYỆN TẬP)",
                        color = P5Colors.Muted,
                        fontFamily = P5DisplayFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "STAGE 1 READY",
                        color = P5Colors.Yellow,
                        fontFamily = P5DisplayFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.starterActivities.forEach { activity ->
                        StarterQuickCard(
                            activity = activity,
                            onClick = { viewModel.practiceStarterActivity(activity) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun StarterQuickCard(
    activity: ActivityArchetypeEntity,
    onClick: () -> Unit
) {
    val shape = P5CutCornerShape(topRightCut = 10.dp, bottomLeftCut = 10.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(P5Colors.Panel, shape)
            .border(1.5.dp, P5Colors.Border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = activity.title,
                color = P5Colors.White,
                fontFamily = P5BodyFont,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = activity.primaryStatKey,
                color = P5Colors.Muted,
                fontFamily = P5DisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .background(P5Colors.Red, P5SkewedShape(8f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "+ ${StatFormula.intensityNotesLabel(activity.intensityNotes)}",
                color = P5Colors.Yellow,
                fontFamily = P5DisplayFont,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun HomeOptionsDialog(
    state: HomeUiState,
    onDismiss: () -> Unit,
    onToggleMultiplier: (Boolean) -> Unit,
    onToggleHeader: (Boolean) -> Unit,
    onToggleIcons: (Boolean) -> Unit,
    onPreviewMax: () -> Unit,
    onResetStats: () -> Unit,
    onReplayOnboarding: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = P5Colors.Panel,
        titleContentColor = P5Colors.Yellow,
        textContentColor = P5Colors.White,
        title = {
            Text(
                text = "TÙY CHỌN & TEST STAGE 1",
                fontFamily = P5DisplayFont,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Hồ sơ: ${state.displayName} (${state.authMethodLabel})\nSFX đã nạp: ${state.loadedSfxCount}/6 file trong res/raw/",
                    color = P5Colors.Muted,
                    fontFamily = P5BodyFont,
                    fontSize = 12.sp
                )

                OptionSwitchRow(
                    label = "Hiện hệ số Life RPG (1.00× – 5.00×)",
                    checked = state.showMultiplierMode,
                    onCheckedChange = onToggleMultiplier
                )
                OptionSwitchRow(
                    label = "Hiện bảng \"Stats\" góc trên phải",
                    checked = state.showStatsHeader,
                    onCheckedChange = onToggleHeader
                )
                OptionSwitchRow(
                    label = "Hiện icon chìm (Kính, Nắm đấm...)",
                    checked = state.showThemeIcons,
                    onCheckedChange = onToggleIcons
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    P5ActionPlate(
                        onClick = onPreviewMax,
                        backgroundColor = P5Colors.Yellow,
                        borderColor = P5Colors.Black,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Test MAX ★", color = P5Colors.Black, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                    P5ActionPlate(
                        onClick = onResetStats,
                        backgroundColor = P5Colors.Surface,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reset Stat ↺", color = P5Colors.White, fontFamily = P5DisplayFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                P5ActionPlate(
                    onClick = onReplayOnboarding,
                    backgroundColor = P5Colors.Red,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "CHẠY LẠI ONBOARDING TỪ ĐẦU",
                        color = P5Colors.White,
                        fontFamily = P5DisplayFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ĐÓNG", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black)
            }
        }
    )
}

@Composable
private fun OptionSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = P5Colors.White,
            fontFamily = P5BodyFont,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = P5Colors.White,
                checkedTrackColor = P5Colors.Red,
                uncheckedThumbColor = P5Colors.Muted,
                uncheckedTrackColor = P5Colors.Surface
            )
        )
    }
}
