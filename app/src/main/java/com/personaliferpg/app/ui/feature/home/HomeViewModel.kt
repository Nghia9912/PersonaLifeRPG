package com.personaliferpg.app.ui.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.personaliferpg.app.core.assets.MorganaMood
import com.personaliferpg.app.core.audio.P5Sfx
import com.personaliferpg.app.core.audio.SoundManager
import com.personaliferpg.app.core.database.entity.ActivityArchetypeEntity
import com.personaliferpg.app.core.database.entity.LifeStatEntity
import com.personaliferpg.app.core.database.entity.PalaceEntity
import com.personaliferpg.app.core.database.entity.QuestSlotEntity
import com.personaliferpg.app.core.database.entity.UserProfileEntity
import com.personaliferpg.app.data.repository.PlayerRepository
import com.personaliferpg.app.domain.engine.StatFormula
import com.personaliferpg.app.domain.model.CalendarDisplayState
import com.personaliferpg.app.domain.model.DayPeriod
import com.personaliferpg.app.domain.model.SocialStatType
import com.personaliferpg.app.ui.components.SocialStatsVisualState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import kotlin.math.max

enum class DailyMode(val label: String) {
    NORMAL("Vừa sức"),
    LOW_ENERGY("Ít năng lượng"),
    CHALLENGE("Thử thách")
}

data class HomeUiState(
    val displayName: String = "Joker",
    val authMethodLabel: String = "Local Offline",
    val calendar: CalendarDisplayState = CalendarDisplayState.fromDateTime(),
    val starState: SocialStatsVisualState = SocialStatsVisualState(),
    val starterActivities: List<ActivityArchetypeEntity> = emptyList(),
    val todaySlots: List<QuestSlotEntity> = emptyList(),
    val dailyMode: DailyMode = DailyMode.NORMAL,
    val activePalaceTitle: String? = null,
    val selectedStat: SocialStatType? = null,
    val morganaMood: MorganaMood = MorganaMood.SMILING,
    val morganaLine: String = "Chào mừng trở lại! Ngôi sao Social Stats của cậu đã sẵn sàng rồi đấy.",
    val showMultiplierMode: Boolean = false,
    val showStatsHeader: Boolean = true,
    val showThemeIcons: Boolean = true,
    val loadedSfxCount: Int = 0
)

private data class HomeInteractionState(
    val selectedStat: SocialStatType? = null,
    val customMood: MorganaMood? = null,
    val customLine: String? = null,
    val overridePeriod: DayPeriod? = null,
    val showMultiplierMode: Boolean = false,
    val showStatsHeader: Boolean = true,
    val showThemeIcons: Boolean = true,
    val dailyMode: DailyMode = DailyMode.NORMAL
)

private data class HomeObservedData(
    val profile: UserProfileEntity?,
    val stats: List<LifeStatEntity>,
    val activePalace: PalaceEntity?,
    val starters: List<ActivityArchetypeEntity>,
    val questSlots: List<QuestSlotEntity>
)

class HomeViewModel(
    private val playerRepository: PlayerRepository,
    private val soundManager: SoundManager
) : ViewModel() {

    private val interaction = MutableStateFlow(HomeInteractionState())

    private val observedData = combine(
        playerRepository.observeProfile(),
        playerRepository.observeStats(),
        playerRepository.observeActivePalace(),
        playerRepository.observeSelectedStarters(),
        playerRepository.observeQuestSlots()
    ) { profile, stats, activePalace, starters, questSlots ->
        HomeObservedData(profile, stats, activePalace, starters, questSlots)
    }

    val uiState: StateFlow<HomeUiState> = combine(observedData, interaction) { data, localUi ->
        val profile = data.profile
        val stats = data.stats
        val activePalace = data.activePalace
        val starters = data.starters
        val questSlots = data.questSlots
        val xpByStat = stats.associate { it.statKey to it.activeXp }
        val visualState = SocialStatsVisualState(
            knowledge = StatFormula.xpToVisualRank(xpByStat[SocialStatType.KNOWLEDGE.name] ?: 0.0),
            guts = StatFormula.xpToVisualRank(xpByStat[SocialStatType.GUTS.name] ?: 0.0),
            proficiency = StatFormula.xpToVisualRank(xpByStat[SocialStatType.PROFICIENCY.name] ?: 0.0),
            kindness = StatFormula.xpToVisualRank(xpByStat[SocialStatType.KINDNESS.name] ?: 0.0),
            charm = StatFormula.xpToVisualRank(xpByStat[SocialStatType.CHARM.name] ?: 0.0)
        )

        val daysLeft = activePalace?.let {
            val diffMs = it.deadlineEpochMs - System.currentTimeMillis()
            max(0, TimeUnit.MILLISECONDS.toDays(diffMs).toInt())
        }

        val baseCal = CalendarDisplayState.fromDateTime(
            now = LocalDateTime.now(),
            daysUntilDeadline = daysLeft,
            activePalaceName = activePalace?.title
        )
        val calendar = if (localUi.overridePeriod != null) {
            baseCal.copy(period = localUi.overridePeriod)
        } else {
            baseCal
        }
        val today = LocalDate.now()
        val todayStart = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val tomorrowStart = today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val todaySlots = questSlots
            .filter { it.startEpochMs >= todayStart && it.startEpochMs < tomorrowStart }
            .sortedBy { it.startEpochMs }

        val codename = profile?.displayName ?: "Joker"
        val latestOutcome = todaySlots.lastOrNull {
            it.status == "PASS" || it.status == "FAIL"
        }
        val defaultLine = when {
            localUi.dailyMode == DailyMode.LOW_ENERGY ->
                "Chào $codename. Hôm nay mình chọn một bước nhỏ và vừa sức thôi nhé. Nghỉ ngơi không làm mất đi tiến bộ của cậu."
            latestOutcome?.status == "FAIL" ->
                "Slot vừa rồi chưa đạt mục tiêu, nhưng đó là thông tin để điều chỉnh chứ không phải thất bại của cậu. Chọn bước tiếp theo nhỏ hơn nhé."
            latestOutcome?.status == "PASS" ->
                "Làm tốt lắm! Cậu vừa hoàn thành “${latestOutcome.objective}”. Nghỉ một chút rồi chọn bước tiếp theo nếu còn năng lượng."
            activePalace != null && calendar.daysUntilDeadline != null && calendar.daysUntilDeadline <= 3 ->
                "Calling Card của “${activePalace.title}” sắp đến hạn. Chọn Safe Room quan trọng nhất hôm nay; đừng cố nhồi quá nhiều việc."
            activePalace != null ->
                "Hôm nay là ${calendar.weekdayVi}. Palace “${activePalace.title}” đang chờ một bước tiến cụ thể. Chọn một Memento rồi khóa thời gian nhé."
            localUi.dailyMode == DailyMode.CHALLENGE ->
                "Sẵn sàng thử thách bản thân? Chọn một mục tiêu khó nhưng có thể hoàn thành và viết rõ tiêu chí PASS trước khi bắt đầu."
            todaySlots.isEmpty() ->
                "Chưa có kế hoạch hôm nay. Chọn một Memento nhỏ, đặt tiêu chí rõ ràng rồi bắt đầu khi cậu sẵn sàng."
            else ->
                "Kế hoạch hôm nay đã có. Làm từng việc một; không cần hoàn hảo mới được tính là tiến bộ."
        }

        HomeUiState(
            displayName = codename,
            authMethodLabel = profile?.authMethod ?: "LOCAL_OFFLINE",
            calendar = calendar,
            starState = visualState,
            starterActivities = starters,
            todaySlots = todaySlots,
            dailyMode = localUi.dailyMode,
            activePalaceTitle = activePalace?.title,
            selectedStat = localUi.selectedStat,
            morganaMood = localUi.customMood ?: MorganaMood.SMILING,
            morganaLine = localUi.customLine ?: defaultLine,
            showMultiplierMode = localUi.showMultiplierMode,
            showStatsHeader = localUi.showStatsHeader,
            showThemeIcons = localUi.showThemeIcons,
            loadedSfxCount = soundManager.loadedCount()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = HomeUiState(loadedSfxCount = soundManager.loadedCount())
    )

    fun onStatTapped(stat: SocialStatType) {
        soundManager.play(P5Sfx.CURSOR)
        val currentVisual = when (stat) {
            SocialStatType.KNOWLEDGE -> uiState.value.starState.knowledge
            SocialStatType.GUTS -> uiState.value.starState.guts
            SocialStatType.PROFICIENCY -> uiState.value.starState.proficiency
            SocialStatType.KINDNESS -> uiState.value.starState.kindness
            SocialStatType.CHARM -> uiState.value.starState.charm
        }
        val rank = StatFormula.visualToRankInt(currentVisual)
        val title = stat.titleForRank(rank)
        val mood = if (rank >= 5) MorganaMood.SURPRISED else MorganaMood.SQUINTING
        val line = if (rank >= 5) {
            "${stat.displayName} đã đạt MAX ($title)! Cậu đúng là bậc thầy trong lĩnh vực này rồi!"
        } else {
            "${stat.displayName} (${stat.vietnameseName}) đang ở Rank $rank — \"$title\". ${stat.description}"
        }

        interaction.update {
            it.copy(
                selectedStat = stat,
                customMood = mood,
                customLine = line
            )
        }
    }

    fun cyclePreviewPeriod() {
        soundManager.play(P5Sfx.CURSOR)
        val periods = DayPeriod.entries
        val current = uiState.value.calendar.period
        val next = periods[(periods.indexOf(current) + 1) % periods.size]
        val (mood, line) = when (next) {
            DayPeriod.MORNING -> MorganaMood.SMILING to "Buổi sáng tỉnh táo rồi! Sẵn sàng cho nhiệm vụ đầu tiên chưa?"
            DayPeriod.AFTERNOON -> MorganaMood.NEUTRAL to "Buổi chiều rất hợp để dồn lực vào công việc trọng tâm đấy."
            DayPeriod.EVENING -> MorganaMood.GRINNING to "Tối ở Leblanc rồi! Cùng tổng kết hoặc luyện thêm một kỹ năng nào."
            DayPeriod.LATE_NIGHT -> MorganaMood.FROWNING to "Đêm khuya rồi đấy... Làm nốt việc ngắn rồi nghỉ ngơi cho mai còn chiến đấu nhé!"
        }
        interaction.update {
            it.copy(
                overridePeriod = next,
                customMood = mood,
                customLine = line
            )
        }
    }

    fun setDailyMode(mode: DailyMode) {
        soundManager.play(P5Sfx.CURSOR)
        interaction.update { it.copy(dailyMode = mode, customMood = null, customLine = null) }
    }

    fun previewMaxStats() {
        soundManager.play(P5Sfx.RANK_UP)
        viewModelScope.launch {
            playerRepository.boostAllStatsToMaxForPreview()
            interaction.update {
                it.copy(
                    customMood = MorganaMood.SURPRISED,
                    customLine = "WHOA!! Không thể tin nổi — toàn bộ 5 chỉ số đã chạm đỉnh MAX ★"
                )
            }
        }
    }

    fun resetPreviewStats() {
        soundManager.play(P5Sfx.CANCEL)
        viewModelScope.launch {
            playerRepository.resetStatsToInitial()
            interaction.update {
                it.copy(
                    selectedStat = null,
                    customMood = MorganaMood.NEUTRAL,
                    customLine = "Đã đưa các chỉ số về mốc khởi đầu để cậu tiếp tục thử nghiệm."
                )
            }
        }
    }

    fun toggleMultiplierMode(enabled: Boolean) {
        soundManager.play(P5Sfx.CURSOR)
        interaction.update { it.copy(showMultiplierMode = enabled) }
    }

    fun toggleStatsHeader(enabled: Boolean) {
        soundManager.play(P5Sfx.CURSOR)
        interaction.update { it.copy(showStatsHeader = enabled) }
    }

    fun toggleThemeIcons(enabled: Boolean) {
        soundManager.play(P5Sfx.CURSOR)
        interaction.update { it.copy(showThemeIcons = enabled) }
    }

    fun replayOnboarding(onRestartOnboarding: () -> Unit) {
        soundManager.play(P5Sfx.CANCEL)
        viewModelScope.launch {
            playerRepository.resetAllProfile()
            onRestartOnboarding()
        }
    }

    class Factory(
        private val playerRepository: PlayerRepository,
        private val soundManager: SoundManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(playerRepository, soundManager) as T
        }
    }
}
