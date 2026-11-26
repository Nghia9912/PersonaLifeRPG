package com.personaliferpg.app.ui.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personaliferpg.app.core.audio.SoundManager
import com.personaliferpg.app.domain.engine.StarterCatalog
import com.personaliferpg.app.domain.engine.StatFormula
import com.personaliferpg.app.domain.model.AuthMethod
import com.personaliferpg.app.domain.model.FreeTimeSlot
import com.personaliferpg.app.domain.model.SocialStatType
import com.personaliferpg.app.ui.components.MorganaDialogueBox
import com.personaliferpg.app.ui.components.MorganaPortraitView
import com.personaliferpg.app.ui.components.P5ActionPlate
import com.personaliferpg.app.ui.components.P5BackdropCanvas
import com.personaliferpg.app.ui.components.P5CutCornerShape
import com.personaliferpg.app.ui.components.P5SkewedShape
import com.personaliferpg.app.ui.theme.P5BodyFont
import com.personaliferpg.app.ui.theme.P5Colors
import com.personaliferpg.app.ui.theme.P5DisplayFont

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    soundManager: SoundManager,
    onCompleted: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    if (state.showGoogleSandboxDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissGoogleSandboxDialog,
            containerColor = P5Colors.Panel,
            titleContentColor = P5Colors.Yellow,
            textContentColor = P5Colors.White,
            title = {
                Text(
                    text = "GOOGLE SIGN-IN (SANDBOX)",
                    fontFamily = P5DisplayFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "App đã tích hợp sẵn Credential Manager API, nhưng chưa gắn OAuth Web Client ID trong strings.xml.\n\nBạn có muốn dùng tài khoản Google mẫu để test tiếp luồng Stage 1 ngay không?",
                    fontFamily = P5BodyFont,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::useSampleGoogleAccount) {
                    Text("DÙNG TÀI KHOẢN MẪU", color = P5Colors.Yellow, fontFamily = P5DisplayFont, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissGoogleSandboxDialog) {
                    Text("CHỌN CÁCH KHÁC", color = P5Colors.Muted, fontFamily = P5DisplayFont)
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        P5BackdropCanvas(
            accentColor = when (state.phase) {
                OnboardingPhase.CELEBRATION -> P5Colors.Yellow
                else -> P5Colors.Red
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            // Top bar: Badge + Step Indicator / Skip
            OnboardingHeaderBar(
                phase = state.phase,
                onSkipIntro = viewModel::skipIntroToAuth,
                onBackStep = viewModel::goBackStep
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Nội dung chính của từng phase
            AnimatedContent(
                targetState = state.phase,
                modifier = Modifier.weight(1f),
                label = "onboarding_phase"
            ) { phase ->
                when (phase) {
                    OnboardingPhase.INTRO_CUTSCENE -> {
                        IntroCutsceneContent(
                            viewModel = viewModel,
                            state = state,
                            soundManager = soundManager
                        )
                    }

                    OnboardingPhase.AUTH_SELECTION -> {
                        AuthSelectionContent(
                            state = state,
                            soundManager = soundManager,
                            onSelectMethod = viewModel::selectAuthMode,
                            onGoogleSignIn = { viewModel.startGoogleSignIn(context) },
                            onUpdateName = viewModel::updateDisplayName,
                            onUpdateEmail = viewModel::updateEmail,
                            onUpdatePassword = viewModel::updatePassword,
                            onSubmitAuth = viewModel::submitEmailOrLocalAuth
                        )
                    }

                    OnboardingPhase.STEP_FREE_SLOT -> {
                        Step1FreeSlotContent(
                            state = state,
                            soundManager = soundManager,
                            onSelectSlot = viewModel::selectFreeSlot,
                            onNext = viewModel::goToStep2Palace
                        )
                    }

                    OnboardingPhase.STEP_FIRST_PALACE -> {
                        Step2FirstPalaceContent(
                            state = state,
                            soundManager = soundManager,
                            onTitleChange = viewModel::updateFirstPalaceTitle,
                            onSelectStat = viewModel::selectFirstPalaceStat,
                            onApplyInspiration = viewModel::applyPalaceInspiration,
                            onNext = viewModel::goToStep3Starters
                        )
                    }

                    OnboardingPhase.STEP_STARTER_HABITS -> {
                        Step3StarterHabitsContent(
                            state = state,
                            soundManager = soundManager,
                            onToggleStarter = viewModel::toggleStarterActivity,
                            onFinish = { viewModel.finishSetupAndSave(onCompleted) }
                        )
                    }

                    OnboardingPhase.CELEBRATION -> {
                        CelebrationContent(
                            state = state,
                            soundManager = soundManager,
                            onEnterHome = { viewModel.enterHomeFromCelebration(onCompleted) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingHeaderBar(
    phase: OnboardingPhase,
    onSkipIntro: () -> Unit,
    onBackStep: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (phase in listOf(
                    OnboardingPhase.STEP_FREE_SLOT,
                    OnboardingPhase.STEP_FIRST_PALACE,
                    OnboardingPhase.STEP_STARTER_HABITS
                )
            ) {
                IconButton(onClick = onBackStep, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = P5Colors.White
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }

            Box(
                modifier = Modifier
                    .graphicsLayer { rotationZ = -3f }
                    .background(P5Colors.Red, P5SkewedShape(12f))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "PERSONA LIFE RPG",
                    color = P5Colors.White,
                    fontFamily = P5DisplayFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    letterSpacing = 0.8.sp
                )
            }
        }

        when (phase) {
            OnboardingPhase.INTRO_CUTSCENE -> {
                TextButton(onClick = onSkipIntro) {
                    Text(
                        text = "BỎ QUA ⏭",
                        color = P5Colors.Yellow,
                        fontFamily = P5DisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            OnboardingPhase.STEP_FREE_SLOT,
            OnboardingPhase.STEP_FIRST_PALACE,
            OnboardingPhase.STEP_STARTER_HABITS -> {
                val stepNum = when (phase) {
                    OnboardingPhase.STEP_FREE_SLOT -> 1
                    OnboardingPhase.STEP_FIRST_PALACE -> 2
                    else -> 3
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 1..3) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (i <= stepNum) P5Colors.Yellow else P5Colors.Surface,
                                    shape = P5SkewedShape(8f)
                                )
                                .border(1.dp, P5Colors.Black, P5SkewedShape(8f))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "0$i",
                                color = if (i <= stepNum) P5Colors.Black else P5Colors.Muted,
                                fontFamily = P5DisplayFont,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            else -> Unit
        }
    }
}

@Composable
private fun IntroCutsceneContent(
    viewModel: OnboardingViewModel,
    state: OnboardingUiState,
    soundManager: SoundManager
) {
    val line = viewModel.currentIntroLine()
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Chân dung Morgana cỡ lớn giữa sân khấu cutscene
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer { rotationZ = -2f }
                    .background(P5Colors.Panel, P5CutCornerShape(topRightCut = 24.dp, bottomLeftCut = 24.dp))
                    .border(3.dp, P5Colors.White, P5CutCornerShape(topRightCut = 24.dp, bottomLeftCut = 24.dp))
                    .padding(16.dp)
            ) {
                MorganaPortraitView(
                    mood = state.morganaMood,
                    isSpeaking = true,
                    size = 210.dp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "SCENE ${state.cutsceneIndex + 1} / ${viewModel.introScript.size}",
                color = P5Colors.Muted,
                fontFamily = P5DisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp
            )
        }

        // Hộp thoại Cutscene chạm để tua nhanh / sang câu tiếp
        MorganaDialogueBox(
            mood = line.mood,
            fullText = line.text,
            speaker = line.speaker,
            portraitSize = 72.dp,
            soundManager = soundManager,
            sfxOnStart = line.sfxOnStart,
            showAdvanceArrow = true,
            onAdvance = viewModel::advanceIntroCutscene
        )
    }
}

@Composable
private fun AuthSelectionContent(
    state: OnboardingUiState,
    soundManager: SoundManager,
    onSelectMethod: (AuthMethod) -> Unit,
    onGoogleSignIn: () -> Unit,
    onUpdateName: (String) -> Unit,
    onUpdateEmail: (String) -> Unit,
    onUpdatePassword: (String) -> Unit,
    onSubmitAuth: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MorganaDialogueBox(
            mood = state.morganaMood,
            fullText = state.morganaText,
            soundManager = soundManager
        )

        Text(
            text = "CHỌN PHƯƠNG THỨC ĐĂNG NHẬP",
            color = P5Colors.Yellow,
            fontFamily = P5DisplayFont,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            letterSpacing = 1.sp
        )

        // 1. Google Sign-In
        AuthMethodCard(
            title = "Đăng nhập bằng Google",
            subtitle = "Đồng bộ & sao lưu hồ sơ với Credential Manager",
            icon = Icons.Default.AccountCircle,
            selected = state.selectedAuthMethod == AuthMethod.GOOGLE,
            accentColor = P5Colors.White,
            onClick = {
                onSelectMethod(AuthMethod.GOOGLE)
                onGoogleSignIn()
            }
        )

        // 2. Email
        AuthMethodCard(
            title = "Tài khoản Email",
            subtitle = "Tạo hồ sơ bằng Email & Mật khẩu cá nhân",
            icon = Icons.Default.Email,
            selected = state.selectedAuthMethod == AuthMethod.EMAIL,
            accentColor = P5Colors.GoldBright,
            onClick = { onSelectMethod(AuthMethod.EMAIL) }
        )

        // 3. Local Offline
        AuthMethodCard(
            title = "Chế độ Local Offline",
            subtitle = "Dùng ngay 100% trên máy, không cần mạng hay tài khoản",
            icon = Icons.Default.PhoneAndroid,
            selected = state.selectedAuthMethod == AuthMethod.LOCAL_OFFLINE,
            accentColor = P5Colors.Red,
            onClick = { onSelectMethod(AuthMethod.LOCAL_OFFLINE) }
        )

        if (state.isAuthLoading) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = P5Colors.Yellow, modifier = Modifier.size(28.dp))
            }
        }

        // Form chi tiết khi chọn EMAIL hoặc LOCAL_OFFLINE
        if (state.selectedAuthMethod == AuthMethod.EMAIL ||
            state.selectedAuthMethod == AuthMethod.LOCAL_OFFLINE
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(P5Colors.Panel, P5CutCornerShape(topRightCut = 14.dp, bottomLeftCut = 14.dp))
                    .border(2.dp, P5Colors.Border, P5CutCornerShape(topRightCut = 14.dp, bottomLeftCut = 14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = state.displayName,
                    onValueChange = onUpdateName,
                    label = { Text("Mật danh (Codename)", fontFamily = P5BodyFont) },
                    placeholder = { Text("Ví dụ: Joker", fontFamily = P5BodyFont) },
                    singleLine = true,
                    colors = p5TextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.selectedAuthMethod == AuthMethod.EMAIL) {
                    OutlinedTextField(
                        value = state.emailInput,
                        onValueChange = onUpdateEmail,
                        label = { Text("Địa chỉ Email", fontFamily = P5BodyFont) },
                        placeholder = { Text("name@example.com", fontFamily = P5BodyFont) },
                        singleLine = true,
                        colors = p5TextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = state.passwordInput,
                        onValueChange = onUpdatePassword,
                        label = { Text("Mật khẩu (tối thiểu 6 ký tự)", fontFamily = P5BodyFont) },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Hiện/ẩn mật khẩu",
                                    tint = P5Colors.Muted
                                )
                            }
                        },
                        colors = p5TextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (state.authError != null) {
                    Text(
                        text = state.authError,
                        color = P5Colors.RedBright,
                        fontFamily = P5BodyFont,
                        fontSize = 12.sp
                    )
                }

                P5ActionPlate(
                    onClick = onSubmitAuth,
                    backgroundColor = P5Colors.Red,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (state.selectedAuthMethod == AuthMethod.LOCAL_OFFLINE)
                            "VÀO CHẾ ĐỘ LOCAL OFFLINE ▶"
                        else
                            "XÁC NHẬN HỒ SƠ EMAIL ▶",
                        color = P5Colors.White,
                        fontFamily = P5DisplayFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthMethodCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    val shape = P5CutCornerShape(topRightCut = 14.dp, bottomLeftCut = 10.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) Color(0xFF231819) else P5Colors.Panel, shape)
            .border(
                width = if (selected) 2.5.dp else 1.5.dp,
                color = if (selected) P5Colors.Yellow else P5Colors.Border,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accentColor,
            modifier = Modifier.size(30.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = P5Colors.White,
                fontFamily = P5BodyFont,
                fontSize = 15.sp
            )
            Text(
                text = subtitle,
                color = P5Colors.Muted,
                fontFamily = P5BodyFont,
                fontSize = 12.sp
            )
        }
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Đã chọn",
                tint = P5Colors.Yellow
            )
        }
    }
}

@Composable
private fun Step1FreeSlotContent(
    state: OnboardingUiState,
    soundManager: SoundManager,
    onSelectSlot: (FreeTimeSlot) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MorganaDialogueBox(
            mood = state.morganaMood,
            fullText = state.morganaText,
            soundManager = soundManager
        )

        Text(
            text = "BƯỚC 1/3 · KHUNG GIỜ RẢNH CHÍNH",
            color = P5Colors.Yellow,
            fontFamily = P5DisplayFont,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp
        )

        FreeTimeSlot.entries.forEach { slot ->
            val isSelected = slot == state.selectedFreeSlot
            val shape = P5CutCornerShape(topRightCut = 12.dp, bottomLeftCut = 12.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isSelected) Color(0xFF281316) else P5Colors.Panel, shape)
                    .border(
                        width = if (isSelected) 2.5.dp else 1.5.dp,
                        color = if (isSelected) P5Colors.Yellow else P5Colors.Border,
                        shape = shape
                    )
                    .clickable { onSelectSlot(slot) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = slot.title,
                            color = P5Colors.White,
                            fontFamily = P5BodyFont,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isSelected) P5Colors.Yellow else P5Colors.Surface,
                                    shape = P5SkewedShape(8f)
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = slot.timeRange,
                                color = if (isSelected) P5Colors.Black else P5Colors.Gold,
                                fontFamily = P5DisplayFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = slot.subtitle,
                        color = P5Colors.Muted,
                        fontFamily = P5BodyFont,
                        fontSize = 12.sp
                    )
                }

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Đã chọn",
                        tint = P5Colors.Yellow
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        P5ActionPlate(
            onClick = onNext,
            backgroundColor = P5Colors.Red,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "TIẾP TỤC · TẠO PALACE ĐẦU TIÊN ▶",
                color = P5Colors.White,
                fontFamily = P5DisplayFont,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step2FirstPalaceContent(
    state: OnboardingUiState,
    soundManager: SoundManager,
    onTitleChange: (String) -> Unit,
    onSelectStat: (SocialStatType) -> Unit,
    onApplyInspiration: (String, SocialStatType) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MorganaDialogueBox(
            mood = state.morganaMood,
            fullText = state.morganaText,
            soundManager = soundManager
        )

        Text(
            text = "BƯỚC 2/3 · MỤC TIÊU LỚN (PALACE ĐẦU TIÊN)",
            color = P5Colors.Yellow,
            fontFamily = P5DisplayFont,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp
        )

        OutlinedTextField(
            value = state.firstPalaceTitle,
            onValueChange = onTitleChange,
            label = { Text("Tên Palace / Mục tiêu 30 ngày tới", fontFamily = P5BodyFont) },
            placeholder = { Text("Ví dụ: Hoàn thành App Portfolio", fontFamily = P5BodyFont) },
            singleLine = true,
            colors = p5TextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "GỢI Ý NHANH (BẤM ĐỂ CHỌN):",
            color = P5Colors.Muted,
            fontFamily = P5DisplayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StarterCatalog.palaceInspirations.forEach { preset ->
                val selected = state.firstPalaceTitle == preset.title
                Box(
                    modifier = Modifier
                        .background(
                            color = if (selected) P5Colors.Yellow else P5Colors.Panel,
                            shape = P5SkewedShape(10f)
                        )
                        .border(
                            width = 1.5.dp,
                            color = if (selected) P5Colors.Yellow else P5Colors.Border,
                            shape = P5SkewedShape(10f)
                        )
                        .clickable { onApplyInspiration(preset.title, preset.stat) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = preset.title,
                        color = if (selected) P5Colors.Black else P5Colors.White,
                        fontFamily = P5BodyFont,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Text(
            text = "CHỈ SỐ TRỌNG TÂM CỦA PALACE NÀY:",
            color = P5Colors.Muted,
            fontFamily = P5DisplayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SocialStatType.entries.forEach { stat ->
                val isSelected = stat == state.firstPalaceStat
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isSelected) P5Colors.Red else P5Colors.Surface,
                            shape = P5SkewedShape(10f)
                        )
                        .border(
                            width = 1.5.dp,
                            color = if (isSelected) P5Colors.White else P5Colors.Border,
                            shape = P5SkewedShape(10f)
                        )
                        .clickable { onSelectStat(stat) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${stat.displayName} (${stat.vietnameseName})",
                        color = P5Colors.White,
                        fontFamily = P5DisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        P5ActionPlate(
            onClick = onNext,
            backgroundColor = P5Colors.Red,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "TIẾP TỤC · CHỌN 3 HOẠT ĐỘNG ▶",
                color = P5Colors.White,
                fontFamily = P5DisplayFont,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun Step3StarterHabitsContent(
    state: OnboardingUiState,
    soundManager: SoundManager,
    onToggleStarter: (String) -> Unit,
    onFinish: () -> Unit
) {
    val selectedCount = state.selectedStarterIds.size
    val canComplete = selectedCount == 3 && !state.isSaving

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MorganaDialogueBox(
            mood = state.morganaMood,
            fullText = state.morganaText,
            soundManager = soundManager
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "BƯỚC 3/3 · CHỌN 3 HOẠT ĐỘNG",
                color = P5Colors.Yellow,
                fontFamily = P5DisplayFont,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
            )
            Box(
                modifier = Modifier
                    .background(
                        color = if (canComplete) P5Colors.Yellow else P5Colors.Surface,
                        shape = P5SkewedShape(8f)
                    )
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "ĐÃ CHỌN $selectedCount / 3",
                    color = if (canComplete) P5Colors.Black else P5Colors.White,
                    fontFamily = P5DisplayFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StarterCatalog.starterActivities.forEach { activity ->
                val isSelected = activity.id in state.selectedStarterIds
                val shape = P5CutCornerShape(topRightCut = 10.dp, bottomLeftCut = 10.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isSelected) Color(0xFF281316) else P5Colors.Panel, shape)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) P5Colors.Yellow else P5Colors.Border,
                            shape = shape
                        )
                        .clickable { onToggleStarter(activity.id) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = activity.title,
                                color = P5Colors.White,
                                fontFamily = P5BodyFont,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = StatFormula.intensityNotesLabel(activity.intensityNotes),
                                color = P5Colors.Yellow,
                                fontFamily = P5DisplayFont,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${activity.primaryStat.displayName} · ${activity.description}",
                            color = P5Colors.Muted,
                            fontFamily = P5BodyFont,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }

                    if (isSelected) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Đã chọn",
                            tint = P5Colors.Yellow
                        )
                    }
                }
            }
        }

        P5ActionPlate(
            onClick = onFinish,
            enabled = canComplete,
            backgroundColor = P5Colors.Yellow,
            borderColor = P5Colors.Black,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(color = P5Colors.Black, modifier = Modifier.size(20.dp))
            } else {
                Text(
                    text = if (canComplete) "MỞ KHÓA SOCIAL STATS ★" else "CHỌN ĐỦ 3 HOẠT ĐỘNG ĐỂ TIẾP TỤC",
                    color = if (canComplete) P5Colors.Black else P5Colors.Muted,
                    fontFamily = P5DisplayFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun CelebrationContent(
    state: OnboardingUiState,
    soundManager: SoundManager,
    onEnterHome: () -> Unit
) {
    val starters = StarterCatalog.starterActivities.filter { it.id in state.selectedStarterIds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .graphicsLayer { rotationZ = -2f }
                    .background(P5Colors.Yellow, P5SkewedShape(18f))
                    .border(2.5.dp, P5Colors.Black, P5SkewedShape(18f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "PHANTOM PROFILE ACTIVATED ★",
                    color = P5Colors.Black,
                    fontFamily = P5DisplayFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(P5Colors.Panel, P5CutCornerShape(topRightCut = 18.dp, bottomLeftCut = 18.dp))
                    .border(2.dp, P5Colors.White, P5CutCornerShape(topRightCut = 18.dp, bottomLeftCut = 18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileSummaryRow("Mật danh", state.displayName)
                ProfileSummaryRow("Lưu trữ", state.selectedAuthMethod?.label ?: "Local Offline")
                ProfileSummaryRow("Giờ rảnh chính", "${state.selectedFreeSlot.title} (${state.selectedFreeSlot.timeRange})")
                ProfileSummaryRow("Palace đầu tiên", "${state.firstPalaceTitle} · 30 DAYS LEFT")

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "3 HOẠT ĐỘNG KHỞI ĐẦU:",
                    color = P5Colors.Yellow,
                    fontFamily = P5DisplayFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                )
                starters.forEach { act ->
                    Text(
                        text = "• ${act.title} ${StatFormula.intensityNotesLabel(act.intensityNotes)} (${act.primaryStat.displayName})",
                        color = P5Colors.White,
                        fontFamily = P5BodyFont,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MorganaDialogueBox(
                mood = state.morganaMood,
                fullText = state.morganaText,
                soundManager = soundManager
            )

            P5ActionPlate(
                onClick = onEnterHome,
                backgroundColor = P5Colors.Red,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "BƯỚC VÀO MÀN HÌNH CHÍNH ▶",
                    color = P5Colors.White,
                    fontFamily = P5DisplayFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun ProfileSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = P5Colors.Muted,
            fontFamily = P5BodyFont,
            fontSize = 12.sp
        )
        Text(
            text = value,
            color = P5Colors.White,
            fontFamily = P5BodyFont,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun p5TextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = P5Colors.Yellow,
    unfocusedBorderColor = P5Colors.Border,
    focusedLabelColor = P5Colors.Yellow,
    unfocusedLabelColor = P5Colors.Muted,
    focusedTextColor = P5Colors.White,
    unfocusedTextColor = P5Colors.White,
    cursorColor = P5Colors.Yellow
)
