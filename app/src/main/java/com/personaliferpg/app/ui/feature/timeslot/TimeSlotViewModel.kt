package com.personaliferpg.app.ui.feature.timeslot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.personaliferpg.app.core.audio.P5Sfx
import com.personaliferpg.app.core.audio.SoundManager
import com.personaliferpg.app.core.database.entity.QuestSlotEntity
import com.personaliferpg.app.core.database.entity.PalaceEntity
import com.personaliferpg.app.core.database.entity.PalaceMilestoneEntity
import com.personaliferpg.app.data.repository.PlayerRepository
import com.personaliferpg.app.domain.engine.StarterCatalog
import com.personaliferpg.app.domain.model.SocialStatType
import com.personaliferpg.app.domain.model.TimeSlotStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.ZonedDateTime

data class TimeSlotUiState(
    val slots: List<QuestSlotEntity> = emptyList(),
    val activePalace: PalaceEntity? = null,
    val milestones: List<PalaceMilestoneEntity> = emptyList(),
    val selectedMilestoneId: Long? = null,
    val isPalaceLinked: Boolean = true,
    val selectedStat: SocialStatType = SocialStatType.PROFICIENCY,
    val dailyMode: String = "NORMAL",
    val objective: String = "",
    val passCriteria: String = "",
    val startHour: Int = 9,
    val startMinute: Int = 0,
    val durationMinutes: Int = 60,
    val difficultyIndex: Int = 1,
    val evidenceText: String = "",
    val message: String? = null,
    val isError: Boolean = false
)

class TimeSlotViewModel(
    private val repository: PlayerRepository,
    private val soundManager: SoundManager
) : ViewModel() {
    private val form = MutableStateFlow(TimeSlotUiState())

    val uiState: StateFlow<TimeSlotUiState> = combine(
        repository.observeQuestSlots(),
        repository.observeActivePalace(),
        repository.observeAllPalaceMilestones(),
        form
    ) { slots, palace, allMilestones, local ->
        val milestones = allMilestones.filter { it.palaceId == palace?.id && !it.isComplete }
        local.copy(
            slots = slots,
            activePalace = palace,
            milestones = milestones,
            selectedMilestoneId = if (!local.isPalaceLinked || palace == null) {
                null
            } else {
                local.selectedMilestoneId
                    ?.takeIf { id -> milestones.any { it.id == id } }
                    ?: milestones.firstOrNull()?.id
            }
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        TimeSlotUiState()
    )

    fun setObjective(value: String) = form.update { it.copy(objective = value, message = null) }
    fun setPassCriteria(value: String) = form.update { it.copy(passCriteria = value, message = null) }
    fun setStartHour(value: Int) = form.update { it.copy(startHour = value.coerceIn(0, 23), message = null) }
    fun setStartMinute(value: Int) = form.update { it.copy(startMinute = value.coerceIn(0, 59), message = null) }
    fun setDuration(value: Int) = form.update { it.copy(durationMinutes = value.coerceIn(15, 360), message = null) }
    fun setDifficulty(value: Int) = form.update { it.copy(difficultyIndex = value.coerceIn(0, 2), message = null) }
    fun setEvidence(value: String) = form.update { it.copy(evidenceText = value, message = null) }
    fun setDailyMode(value: String) = form.update {
        it.copy(dailyMode = value.takeIf { mode -> mode in setOf("NORMAL", "LOW_ENERGY", "CHALLENGE") } ?: "NORMAL")
    }

    fun selectStat(stat: SocialStatType) {
        soundManager.play(P5Sfx.CURSOR)
        form.update { it.copy(selectedStat = stat, message = null) }
    }

    fun selectMilestone(milestoneId: Long?) {
        soundManager.play(P5Sfx.CURSOR)
        form.update {
            it.copy(
                selectedMilestoneId = milestoneId,
                isPalaceLinked = milestoneId != null,
                message = null
            )
        }
    }

    fun prefillMemento(activityId: String) {
        val activity = StarterCatalog.starterActivities.firstOrNull { it.id == activityId } ?: return
        form.update {
            val lowEnergy = it.dailyMode == "LOW_ENERGY"
            it.copy(
                objective = if (lowEnergy) "Bản 5 phút: ${activity.title}" else activity.title,
                passCriteria = if (lowEnergy) {
                    "Dành 5 phút cho hoạt động này."
                } else {
                    "Hoàn thành: ${activity.description}"
                },
                selectedStat = activity.primaryStat,
                difficultyIndex = when {
                    lowEnergy -> 0
                    it.dailyMode == "CHALLENGE" -> 2
                    else -> activity.intensityNotes.coerceIn(1, 3) - 1
                },
                message = "Đã chuẩn bị mục tiêu từ Mementos. Cậu có thể điều chỉnh cho vừa sức.",
                isError = false
            )
        }
    }

    fun createSlot() {
        val state = uiState.value
        val start = ZonedDateTime.now(ZoneId.systemDefault())
            .withHour(state.startHour)
            .withMinute(state.startMinute)
            .withSecond(0)
            .withNano(0)
        val startMs = start.toInstant().toEpochMilli()
        val endMs = start.plusMinutes(state.durationMinutes.toLong()).toInstant().toEpochMilli()
        val difficulty = when (state.difficultyIndex) {
            0 -> 0.75
            2 -> 1.5
            else -> 1.0
        }
        viewModelScope.launch {
            val result = repository.createQuestSlot(
                startEpochMs = startMs,
                endEpochMs = endMs,
                objective = state.objective,
                passCriteria = state.passCriteria,
                statKey = state.selectedStat.name,
                difficultyFactor = difficulty,
                dayMode = state.dailyMode,
                palaceId = state.activePalace?.id.takeIf { state.selectedMilestoneId != null },
                milestoneId = state.selectedMilestoneId
            )
            result.fold(
                onSuccess = {
                    soundManager.play(P5Sfx.CONFIRM)
                    form.update {
                        it.copy(
                            objective = "",
                            passCriteria = "",
                            message = "Time Slot đã được khóa.",
                            isError = false
                        )
                    }
                },
                onFailure = { error ->
                    soundManager.play(P5Sfx.CANCEL)
                    form.update {
                        it.copy(message = error.message ?: "Không thể tạo Time Slot.", isError = true)
                    }
                }
            )
        }
    }

    fun startSlot(slotId: Long) {
        viewModelScope.launch {
            val result = repository.startQuestSlot(slotId)
            result.fold(
                onSuccess = { soundManager.play(P5Sfx.NOTE_UP) },
                onFailure = { form.update { state -> state.copy(message = it.message, isError = true) } }
            )
        }
    }

    fun completeSlot(slotId: Long, status: TimeSlotStatus) {
        val state = uiState.value
        viewModelScope.launch {
            val result = repository.completeQuestSlot(
                slotId = slotId,
                finalStatus = status,
                evidenceText = state.evidenceText,
                feedback = if (status == TimeSlotStatus.PASS) "Hoàn thành đúng Pass Criteria." else "Chưa đạt toàn bộ Pass Criteria."
            )
            result.fold(
                onSuccess = {
                    soundManager.play(if (status == TimeSlotStatus.PASS) P5Sfx.RANK_UP else P5Sfx.CANCEL)
                    form.update {
                        it.copy(
                            evidenceText = "",
                            message = if (status == TimeSlotStatus.PASS) "PASS - tiến bộ đã được ghi nhận." else "Kết quả đã được lưu.",
                            isError = false
                        )
                    }
                },
                onFailure = { error ->
                    form.update { it.copy(message = error.message, isError = true) }
                }
            )
        }
    }

    fun cancelSlot(slotId: Long) {
        viewModelScope.launch {
            val result = repository.cancelQuestSlot(slotId)
            result.fold(
                onSuccess = {
                    soundManager.play(P5Sfx.CANCEL)
                    form.update { it.copy(message = "Time Slot đã được hủy.", isError = false) }
                },
                onFailure = { error ->
                    form.update { it.copy(message = error.message, isError = true) }
                }
            )
        }
    }

    class Factory(
        private val repository: PlayerRepository,
        private val soundManager: SoundManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TimeSlotViewModel(repository, soundManager) as T
    }
}
