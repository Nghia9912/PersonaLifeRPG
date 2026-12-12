package com.personaliferpg.app.ui.feature.palace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.personaliferpg.app.core.audio.P5Sfx
import com.personaliferpg.app.core.audio.SoundManager
import com.personaliferpg.app.core.database.entity.PalaceEntity
import com.personaliferpg.app.core.database.entity.PalaceMilestoneEntity
import com.personaliferpg.app.data.repository.PlayerRepository
import com.personaliferpg.app.domain.model.SocialStatType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

data class PalaceUiState(
    val palaces: List<PalaceEntity> = emptyList(),
    val milestones: List<PalaceMilestoneEntity> = emptyList(),
    val title: String = "",
    val firstMilestone: String = "",
    val treasure: String = "",
    val deadlineDays: String = "30",
    val selectedStat: SocialStatType = SocialStatType.PROFICIENCY,
    val newMilestone: String = "",
    val message: String? = null,
    val isError: Boolean = false
)

class PalaceViewModel(
    private val repository: PlayerRepository,
    private val soundManager: SoundManager
) : ViewModel() {
    private val form = MutableStateFlow(PalaceUiState())

    val uiState: StateFlow<PalaceUiState> = combine(
        repository.observePalaces(),
        repository.observeAllPalaceMilestones(),
        form
    ) { palaces, milestones, local ->
        local.copy(palaces = palaces, milestones = milestones)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PalaceUiState())

    fun setTitle(value: String) = form.update { it.copy(title = value, message = null) }
    fun setFirstMilestone(value: String) = form.update { it.copy(firstMilestone = value, message = null) }
    fun setTreasure(value: String) = form.update { it.copy(treasure = value, message = null) }
    fun setDeadlineDays(value: String) = form.update { it.copy(deadlineDays = value.filter(Char::isDigit).take(3), message = null) }
    fun setNewMilestone(value: String) = form.update { it.copy(newMilestone = value, message = null) }

    fun selectStat(stat: SocialStatType) {
        soundManager.play(P5Sfx.CURSOR)
        form.update { it.copy(selectedStat = stat) }
    }

    fun createPalace() {
        val state = uiState.value
        val days = state.deadlineDays.toIntOrNull()
        if (days == null || days !in 1..365) {
            form.update { it.copy(message = "Deadline phải từ 1 đến 365 ngày.", isError = true) }
            return
        }
        viewModelScope.launch {
            val result = repository.createPalace(
                title = state.title,
                deadlineEpochMs = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(days.toLong()),
                targetStatKey = state.selectedStat.name,
                treasure = state.treasure,
                firstMilestoneTitle = state.firstMilestone
            )
            result.fold(
                onSuccess = {
                    soundManager.play(P5Sfx.CALLING_CARD)
                    form.update {
                        it.copy(
                            title = "",
                            firstMilestone = "",
                            treasure = "",
                            message = "Calling Card đã gửi. Palace mới đang hoạt động.",
                            isError = false
                        )
                    }
                },
                onFailure = { error ->
                    soundManager.play(P5Sfx.CANCEL)
                    form.update { it.copy(message = error.message ?: "Không tạo được Palace.", isError = true) }
                }
            )
        }
    }

    fun addSafeRoom(palaceId: Long) {
        val title = uiState.value.newMilestone
        viewModelScope.launch {
            val result = repository.addPalaceMilestone(palaceId, title)
            result.fold(
                onSuccess = {
                    soundManager.play(P5Sfx.CONFIRM)
                    form.update { it.copy(newMilestone = "", message = "Safe Room đã được thêm.", isError = false) }
                },
                onFailure = { error ->
                    soundManager.play(P5Sfx.CANCEL)
                    form.update { it.copy(message = error.message ?: "Không thêm được Safe Room.", isError = true) }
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
            PalaceViewModel(repository, soundManager) as T
    }
}
