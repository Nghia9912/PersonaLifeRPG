package com.personaliferpg.app.ui.feature.onboarding

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.personaliferpg.app.R
import com.personaliferpg.app.core.assets.MorganaMood
import com.personaliferpg.app.core.audio.P5Sfx
import com.personaliferpg.app.core.audio.SoundManager
import com.personaliferpg.app.core.auth.GoogleAuthHelper
import com.personaliferpg.app.core.auth.GoogleSignInResult
import com.personaliferpg.app.data.repository.PlayerRepository
import com.personaliferpg.app.domain.engine.StarterCatalog
import com.personaliferpg.app.domain.model.AuthMethod
import com.personaliferpg.app.domain.model.FreeTimeSlot
import com.personaliferpg.app.domain.model.SocialStatType
import com.personaliferpg.app.ui.components.DialogueLine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class OnboardingPhase {
    INTRO_CUTSCENE,
    AUTH_SELECTION,
    STEP_FREE_SLOT,
    STEP_FIRST_PALACE,
    STEP_STARTER_HABITS,
    CELEBRATION
}

data class OnboardingUiState(
    val phase: OnboardingPhase = OnboardingPhase.INTRO_CUTSCENE,
    val cutsceneIndex: Int = 0,
    val morganaMood: MorganaMood = MorganaMood.SURPRISED,
    val morganaText: String = "",
    val selectedAuthMethod: AuthMethod? = null,
    val displayName: String = "Joker",
    val emailInput: String = "",
    val passwordInput: String = "",
    val authError: String? = null,
    val showGoogleSandboxDialog: Boolean = false,
    val isAuthLoading: Boolean = false,
    val selectedFreeSlot: FreeTimeSlot = FreeTimeSlot.EVENING,
    val firstPalaceTitle: String = "",
    val firstPalaceStat: SocialStatType = SocialStatType.PROFICIENCY,
    val selectedStarterIds: Set<String> = emptySet(),
    val isSaving: Boolean = false
)

class OnboardingViewModel(
    private val playerRepository: PlayerRepository,
    private val soundManager: SoundManager,
    private val googleAuthHelper: GoogleAuthHelper
) : ViewModel() {

    val introScript: List<DialogueLine> = listOf(
        DialogueLine(
            id = "intro_1",
            mood = MorganaMood.SURPRISED,
            text = "Này! Cuối cùng cậu cũng tỉnh rồi à? Tôi đã đợi cậu ở đây lâu lắm đấy!",
            sfxOnStart = P5Sfx.CONFIRM
        ),
        DialogueLine(
            id = "intro_2",
            mood = MorganaMood.SMILING,
            text = "Chào mừng tới Persona Life RPG! Tôi là Morgana — người dẫn đường giúp cậu biến mỗi ngày bình thường thành những phi vụ thay đổi bản thân thực thụ."
        ),
        DialogueLine(
            id = "intro_3",
            mood = MorganaMood.SQUINTING,
            text = "Thế giới này không chấm bằng những dòng to-do khô khan... Mọi nỗ lực của cậu sẽ nuôi lớn 5 chỉ số: Tri thức, Bản lĩnh, Kỹ năng, Thấu cảm và Sức hút!"
        ),
        DialogueLine(
            id = "intro_4",
            mood = MorganaMood.NEUTRAL,
            text = "Trước khi mở khóa ngôi sao Social Stats, hãy chọn cách cậu muốn lưu giữ hồ sơ Phantom Thief của mình nhé."
        )
    )

    private val _uiState = MutableStateFlow(
        OnboardingUiState(
            morganaMood = introScript.first().mood,
            morganaText = introScript.first().text
        )
    )
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun currentIntroLine(): DialogueLine = introScript[_uiState.value.cutsceneIndex]

    fun advanceIntroCutscene() {
        val currentIdx = _uiState.value.cutsceneIndex
        if (currentIdx < introScript.lastIndex) {
            val nextIdx = currentIdx + 1
            val nextLine = introScript[nextIdx]
            _uiState.update {
                it.copy(
                    cutsceneIndex = nextIdx,
                    morganaMood = nextLine.mood,
                    morganaText = nextLine.text
                )
            }
        } else {
            goToAuthSelection()
        }
    }

    fun skipIntroToAuth() {
        soundManager.play(P5Sfx.CURSOR)
        goToAuthSelection()
    }

    private fun goToAuthSelection() {
        _uiState.update {
            it.copy(
                phase = OnboardingPhase.AUTH_SELECTION,
                morganaMood = MorganaMood.NEUTRAL,
                morganaText = "Cậu muốn đồng bộ bằng tài khoản Google, dùng Email, hay lưu cục bộ ngay trên máy?"
            )
        }
    }

    fun selectAuthMode(method: AuthMethod) {
        soundManager.play(P5Sfx.CURSOR)
        val reaction = when (method) {
            AuthMethod.GOOGLE -> MorganaMood.SMILING to "Đăng nhập Google sẽ tiện sao lưu dữ liệu đám mây về sau đấy!"
            AuthMethod.EMAIL -> MorganaMood.NEUTRAL to "Nhập mật danh và Email của cậu để tôi ghi vào hồ sơ nhé."
            AuthMethod.LOCAL_OFFLINE -> MorganaMood.GRINNING to "Chế độ Phantom Local! Không cần mạng, toàn bộ dữ liệu nằm gọn trên máy cậu!"
        }
        _uiState.update {
            it.copy(
                selectedAuthMethod = method,
                authError = null,
                morganaMood = reaction.first,
                morganaText = reaction.second
            )
        }
    }

    fun startGoogleSignIn(context: Context) {
        soundManager.play(P5Sfx.CONFIRM)
        val webClientId = context.getString(R.string.google_web_client_id)
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authError = null) }
            when (val result = googleAuthHelper.signIn(context, webClientId)) {
                is GoogleSignInResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            selectedAuthMethod = AuthMethod.GOOGLE,
                            displayName = result.displayName,
                            emailInput = result.email
                        )
                    }
                    proceedToStep1FreeSlot()
                }
                GoogleSignInResult.NeedsWebClientId -> {
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            showGoogleSandboxDialog = true,
                            morganaMood = MorganaMood.SQUINTING,
                            morganaText = "App chưa gắn Google Cloud Web Client ID. Cậu có thể dùng thử tài khoản Google mẫu hoặc chọn Local Offline!"
                        )
                    }
                }
                GoogleSignInResult.Cancelled -> {
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            morganaMood = MorganaMood.NEUTRAL,
                            morganaText = "Cậu vừa hủy cửa sổ Google. Thử lại hoặc chọn cách khác nhé."
                        )
                    }
                }
                is GoogleSignInResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            authError = result.message,
                            morganaMood = MorganaMood.FROWNING,
                            morganaText = result.message
                        )
                    }
                }
            }
        }
    }

    fun dismissGoogleSandboxDialog() {
        soundManager.play(P5Sfx.CANCEL)
        _uiState.update { it.copy(showGoogleSandboxDialog = false) }
    }

    fun useSampleGoogleAccount() {
        soundManager.play(P5Sfx.CONFIRM)
        _uiState.update {
            it.copy(
                showGoogleSandboxDialog = false,
                selectedAuthMethod = AuthMethod.GOOGLE,
                displayName = it.displayName.ifBlank { "Joker" },
                emailInput = "phantom.leader@gmail.com"
            )
        }
        proceedToStep1FreeSlot()
    }

    fun updateDisplayName(name: String) {
        _uiState.update { it.copy(displayName = name, authError = null) }
    }

    fun updateEmail(email: String) {
        _uiState.update { it.copy(emailInput = email, authError = null) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(passwordInput = password, authError = null) }
    }

    fun submitEmailOrLocalAuth() {
        val state = _uiState.value
        val method = state.selectedAuthMethod ?: AuthMethod.LOCAL_OFFLINE
        val trimmedName = state.displayName.trim()

        if (trimmedName.isEmpty()) {
            soundManager.play(P5Sfx.CANCEL)
            _uiState.update {
                it.copy(
                    authError = "Hãy nhập mật danh (Codename) cho nhân vật của cậu.",
                    morganaMood = MorganaMood.FROWNING,
                    morganaText = "Đừng để trống mật danh chứ! Ít nhất cũng gọi cậu là Joker hoặc tên cậu muốn!"
                )
            }
            return
        }

        if (method == AuthMethod.EMAIL) {
            val email = state.emailInput.trim()
            if (!email.contains("@") || !email.contains(".")) {
                soundManager.play(P5Sfx.CANCEL)
                _uiState.update {
                    it.copy(
                        authError = "Email chưa đúng định dạng.",
                        morganaMood = MorganaMood.FROWNING,
                        morganaText = "Kiểm tra lại địa chỉ Email xem, hình như thiếu ký tự rồi!"
                    )
                }
                return
            }
            if (state.passwordInput.length < 6) {
                soundManager.play(P5Sfx.CANCEL)
                _uiState.update {
                    it.copy(
                        authError = "Mật khẩu cần tối thiểu 6 ký tự.",
                        morganaMood = MorganaMood.FROWNING,
                        morganaText = "Mật khẩu ngắn quá không an toàn đâu, ít nhất 6 ký tự nhé!"
                    )
                }
                return
            }
        }

        soundManager.play(P5Sfx.CONFIRM)
        proceedToStep1FreeSlot()
    }

    private fun proceedToStep1FreeSlot() {
        val name = _uiState.value.displayName.trim().ifBlank { "Joker" }
        _uiState.update {
            it.copy(
                phase = OnboardingPhase.STEP_FREE_SLOT,
                displayName = name,
                morganaMood = it.selectedFreeSlot.morganaMood,
                morganaText = "Tuyệt lắm $name! Bước 1/3: Mỗi ngày cậu thường có nhiều thời gian rảnh nhất vào buổi nào?"
            )
        }
    }

    fun selectFreeSlot(slot: FreeTimeSlot) {
        soundManager.play(P5Sfx.CURSOR)
        _uiState.update {
            it.copy(
                selectedFreeSlot = slot,
                morganaMood = slot.morganaMood,
                morganaText = slot.morganaReaction
            )
        }
    }

    fun goToStep2Palace() {
        soundManager.play(P5Sfx.CONFIRM)
        _uiState.update {
            it.copy(
                phase = OnboardingPhase.STEP_FIRST_PALACE,
                morganaMood = MorganaMood.GREEDY,
                morganaText = "Bước 2/3: Mục tiêu lớn (Palace) nào cậu muốn chinh phục trong 30 ngày tới? Chọn hoặc tự đặt tên nhé!"
            )
        }
    }

    fun updateFirstPalaceTitle(title: String) {
        _uiState.update { it.copy(firstPalaceTitle = title) }
    }

    fun selectFirstPalaceStat(stat: SocialStatType) {
        soundManager.play(P5Sfx.CURSOR)
        _uiState.update {
            it.copy(
                firstPalaceStat = stat,
                morganaMood = MorganaMood.SMILING,
                morganaText = "Mục tiêu gắn với ${stat.displayName} (${stat.vietnameseName}) à? Hợp lý đấy!"
            )
        }
    }

    fun applyPalaceInspiration(title: String, stat: SocialStatType) {
        soundManager.play(P5Sfx.CURSOR)
        _uiState.update {
            it.copy(
                firstPalaceTitle = title,
                firstPalaceStat = stat,
                morganaMood = MorganaMood.GRINNING,
                morganaText = "\"$title\" — nghe như một Palace đáng gờm thật sự! Tiến hành thôi!"
            )
        }
    }

    fun goToStep3Starters() {
        if (_uiState.value.firstPalaceTitle.trim().isEmpty()) {
            soundManager.play(P5Sfx.CANCEL)
            _uiState.update {
                it.copy(
                    morganaMood = MorganaMood.FROWNING,
                    morganaText = "Hãy đặt tên cho Palace đầu tiên hoặc bấm chọn 1 gợi ý bên dưới trước nhé!"
                )
            }
            return
        }
        soundManager.play(P5Sfx.CONFIRM)
        _uiState.update {
            it.copy(
                phase = OnboardingPhase.STEP_STARTER_HABITS,
                morganaMood = MorganaMood.NEUTRAL,
                morganaText = "Bước 3/3: Chọn 3 hoạt động quen thuộc cậu muốn duy trì hằng ngày. Ký hiệu ♪ càng nhiều thì càng đòi hỏi tập trung sâu!"
            )
        }
    }

    fun toggleStarterActivity(activityId: String) {
        val current = _uiState.value.selectedStarterIds
        val updated = if (activityId in current) {
            soundManager.play(P5Sfx.CANCEL)
            current - activityId
        } else if (current.size < 3) {
            soundManager.play(P5Sfx.NOTE_UP)
            current + activityId
        } else {
            soundManager.play(P5Sfx.CANCEL)
            _uiState.update {
                it.copy(
                    morganaMood = MorganaMood.SQUINTING,
                    morganaText = "Cậu đã chọn đủ 3 hoạt động rồi! Bỏ chọn bớt 1 cái nếu muốn đổi sang hoạt động khác."
                )
            }
            return
        }

        val (mood, line) = when (updated.size) {
            0 -> MorganaMood.NEUTRAL to "Chọn 3 hoạt động quen thuộc để tôi đưa vào lịch gợi ý hằng ngày của cậu."
            1 -> MorganaMood.SMILING to "Đã chọn 1/3! Chọn thêm 2 hoạt động nữa để cân bằng các chỉ số nhé."
            2 -> MorganaMood.SMILING to "Còn 1 hoạt động nữa thôi! Hãy chọn điều giúp cậu tiến gần tới Palace nhất."
            else -> MorganaMood.GRINNING to "Đủ bộ 3 hoạt động khởi đầu rồi! Sẵn sàng đánh thức Social Stats chưa?"
        }

        _uiState.update {
            it.copy(
                selectedStarterIds = updated,
                morganaMood = mood,
                morganaText = line
            )
        }
    }

    fun goBackStep() {
        soundManager.play(P5Sfx.CANCEL)
        when (_uiState.value.phase) {
            OnboardingPhase.STEP_FREE_SLOT -> goToAuthSelection()
            OnboardingPhase.STEP_FIRST_PALACE -> _uiState.update {
                it.copy(
                    phase = OnboardingPhase.STEP_FREE_SLOT,
                    morganaMood = it.selectedFreeSlot.morganaMood,
                    morganaText = "Muốn đổi lại khung giờ rảnh à? Cứ chọn thoải mái!"
                )
            }
            OnboardingPhase.STEP_STARTER_HABITS -> _uiState.update {
                it.copy(
                    phase = OnboardingPhase.STEP_FIRST_PALACE,
                    morganaMood = MorganaMood.NEUTRAL,
                    morganaText = "Chỉnh sửa lại tên Palace đầu tiên nếu cậu muốn nhé."
                )
            }
            else -> Unit
        }
    }

    fun finishSetupAndSave(onSavedAndEnterHome: () -> Unit) {
        val state = _uiState.value
        if (state.selectedStarterIds.size != 3 || state.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            playerRepository.completeOnboarding(
                displayName = state.displayName,
                authMethod = state.selectedAuthMethod ?: AuthMethod.LOCAL_OFFLINE,
                email = state.emailInput,
                freeSlot = state.selectedFreeSlot,
                firstPalaceTitle = state.firstPalaceTitle,
                firstPalaceStat = state.firstPalaceStat,
                selectedStarterIds = state.selectedStarterIds
            )
            soundManager.play(P5Sfx.RANK_UP)
            _uiState.update {
                it.copy(
                    isSaving = false,
                    phase = OnboardingPhase.CELEBRATION,
                    morganaMood = MorganaMood.SURPRISED,
                    morganaText = "Tuyệt vời! Hồ sơ của ${state.displayName} đã được lưu. Chào mừng đến với ngày đầu tiên của cuộc đột nhập!"
                )
            }
            // Giữ lại màn Celebration để người dùng bấm "Bước vào Thế Giới Thực" hoặc gọi callback khi user bấm
        }
    }

    fun enterHomeFromCelebration(onEnterHome: () -> Unit) {
        soundManager.play(P5Sfx.CONFIRM)
        onEnterHome()
    }

    class Factory(
        private val playerRepository: PlayerRepository,
        private val soundManager: SoundManager,
        private val googleAuthHelper: GoogleAuthHelper
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OnboardingViewModel(playerRepository, soundManager, googleAuthHelper) as T
        }
    }
}
