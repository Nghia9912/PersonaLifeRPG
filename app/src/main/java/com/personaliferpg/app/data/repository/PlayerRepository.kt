package com.personaliferpg.app.data.repository

import androidx.room.withTransaction
import com.personaliferpg.app.core.database.PersonaDatabase
import com.personaliferpg.app.core.database.entity.ActivityArchetypeEntity
import com.personaliferpg.app.core.database.entity.LifeStatEntity
import com.personaliferpg.app.core.database.entity.PalaceEntity
import com.personaliferpg.app.core.database.entity.QuestReviewEntity
import com.personaliferpg.app.core.database.entity.QuestSlotEntity
import com.personaliferpg.app.core.database.entity.StatAuditLogEntity
import com.personaliferpg.app.core.database.entity.UserProfileEntity
import com.personaliferpg.app.domain.engine.StarterCatalog
import com.personaliferpg.app.domain.engine.StatFormula
import com.personaliferpg.app.domain.engine.TimeSlotValidator
import com.personaliferpg.app.domain.model.AuthMethod
import com.personaliferpg.app.domain.model.FreeTimeSlot
import com.personaliferpg.app.domain.model.SocialStatType
import com.personaliferpg.app.domain.model.TimeSlotStatus
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

class PlayerRepository(
    private val database: PersonaDatabase
) {
    private val userProfileDao = database.userProfileDao()
    private val lifeStatDao = database.lifeStatDao()
    private val palaceDao = database.palaceDao()
    private val activityDao = database.activityDao()
    private val questSlotDao = database.questSlotDao()
    private val questReviewDao = database.questReviewDao()
    private val statAuditLogDao = database.statAuditLogDao()

    fun observeProfile(): Flow<UserProfileEntity?> = userProfileDao.observeProfile()

    fun observeStats(): Flow<List<LifeStatEntity>> = lifeStatDao.observeAll()

    fun observeActivePalace(): Flow<PalaceEntity?> = palaceDao.observeActivePalace()

    fun observeSelectedStarters(): Flow<List<ActivityArchetypeEntity>> =
        activityDao.observeSelectedStarters()

    fun observeQuestSlots(): Flow<List<QuestSlotEntity>> = questSlotDao.observeAll()

    fun observeAuditLogs(): Flow<List<StatAuditLogEntity>> = statAuditLogDao.observeAll()

    suspend fun isOnboardingCompleted(): Boolean {
        return userProfileDao.getProfileOnce()?.onboardingCompleted == true
    }

    /**
     * Lưu trọn vẹn hồ sơ khởi tạo từ Stage 1 Onboarding vào Room DB trong một transaction:
     * - UserProfile (tên, authMethod, khung giờ rảnh)
     * - 5 LifeStatEntity (khởi đầu cân bằng ở Rank 1, cộng một chút nhịp khởi động cho 3 hoạt động đã chọn)
     * - Palace đầu tiên (deadline 30 ngày)
     * - Danh sách hoạt động Mementos nền + đánh dấu 3 starter habits đã chọn
     */
    suspend fun completeOnboarding(
        displayName: String,
        authMethod: AuthMethod,
        email: String?,
        freeSlot: FreeTimeSlot,
        firstPalaceTitle: String,
        firstPalaceStat: SocialStatType,
        selectedStarterIds: Set<String>
    ) {
        val now = System.currentTimeMillis()
        val cleanName = displayName.trim().ifBlank { "Joker" }
        val cleanPalace = firstPalaceTitle.trim().ifBlank { "Hoàn thiện mục tiêu đầu tiên" }

        database.withTransaction {
            userProfileDao.clear()
            lifeStatDao.clear()
            palaceDao.clear()
            activityDao.clear()

            userProfileDao.upsert(
                UserProfileEntity(
                    id = 1,
                    displayName = cleanName,
                    authMethod = authMethod.name,
                    email = email?.takeIf { it.isNotBlank() },
                    preferredFreeSlot = freeSlot.name,
                    onboardingCompleted = true,
                    createdAtEpochMs = now
                )
            )

            // Khởi tạo 5 stat: ưu ái nhẹ +18 XP cho các stat gắn với hoạt động & Palace đầu tiên
            val starterBonusByStat = mutableMapOf<SocialStatType, Double>()
            StarterCatalog.starterActivities
                .filter { it.id in selectedStarterIds }
                .forEach { starter ->
                    starterBonusByStat[starter.primaryStat] =
                        (starterBonusByStat[starter.primaryStat] ?: 0.0) + 18.0
                }
            starterBonusByStat[firstPalaceStat] =
                (starterBonusByStat[firstPalaceStat] ?: 0.0) + 12.0

            val initialStats = SocialStatType.entries.map { stat ->
                val initialXp = (starterBonusByStat[stat] ?: 8.0).coerceAtMost(65.0)
                LifeStatEntity(
                    statKey = stat.name,
                    lifetimeXp = initialXp,
                    activeXp = initialXp,
                    lastActivityAtEpochMs = now
                )
            }
            lifeStatDao.upsertAll(initialStats)

            palaceDao.insert(
                PalaceEntity(
                    title = cleanPalace,
                    targetStatKey = firstPalaceStat.name,
                    deadlineEpochMs = now + TimeUnit.DAYS.toMillis(30),
                    infiltrationProgress = 0.0f,
                    isActive = true,
                    createdAtEpochMs = now
                )
            )

            val starterEntities = StarterCatalog.starterActivities.map { template ->
                ActivityArchetypeEntity(
                    id = template.id,
                    title = template.title,
                    description = template.description,
                    primaryStatKey = template.primaryStat.name,
                    intensityNotes = template.intensityNotes,
                    isSelectedStarter = template.id in selectedStarterIds
                )
            }
            activityDao.upsertAll(starterEntities)
        }
    }

    /**
     * Dùng để kiểm tra tương tác tăng stat ở màn hình chính (tiền đề cho Stage 2 Quest loop).
     */
    suspend fun logStarterPractice(activity: ActivityArchetypeEntity) {
        val statKey = activity.primaryStatKey
        val existing = lifeStatDao.getByKey(statKey) ?: return
        val deltaXp = StatFormula.computeQuestDeltaXp(
            basePoints = activity.intensityNotes * 16.0,
            difficultyFactor = 1.0,
            qualityScore = 1.0
        )
        lifeStatDao.upsert(
            existing.copy(
                lifetimeXp = existing.lifetimeXp + deltaXp,
                activeXp = existing.activeXp + deltaXp,
                lastActivityAtEpochMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun boostAllStatsToMaxForPreview() {
        val now = System.currentTimeMillis()
        val maxStats = SocialStatType.entries.map { stat ->
            LifeStatEntity(
                statKey = stat.name,
                lifetimeXp = 420.0,
                activeXp = 420.0,
                lastActivityAtEpochMs = now
            )
        }
        lifeStatDao.upsertAll(maxStats)
    }

    suspend fun resetStatsToInitial() {
        val now = System.currentTimeMillis()
        val baseStats = SocialStatType.entries.map { stat ->
            LifeStatEntity(
                statKey = stat.name,
                lifetimeXp = 25.0,
                activeXp = 25.0,
                lastActivityAtEpochMs = now
            )
        }
        lifeStatDao.upsertAll(baseStats)
    }

    suspend fun createQuestSlot(
        startEpochMs: Long,
        endEpochMs: Long,
        objective: String,
        passCriteria: String,
        statKey: String,
        difficultyFactor: Double,
        dayMode: String
    ): Result<Long> {
        val overlapCount = questSlotDao.countOverlaps(startEpochMs, endEpochMs)
        val validationError = TimeSlotValidator.validate(
            startEpochMs = startEpochMs,
            endEpochMs = endEpochMs,
            objective = objective,
            passCriteria = passCriteria,
            existingOverlapCount = overlapCount
        )
        if (validationError != null) return Result.failure(IllegalArgumentException(validationError))

        val now = System.currentTimeMillis()
        val id = questSlotDao.insert(
            QuestSlotEntity(
                startEpochMs = startEpochMs,
                endEpochMs = endEpochMs,
                objective = objective.trim(),
                passCriteria = passCriteria.trim(),
                statKey = statKey,
                difficultyFactor = difficultyFactor,
                dayMode = dayMode,
                status = TimeSlotStatus.PLANNED.name,
                createdAtEpochMs = now,
                updatedAtEpochMs = now
            )
        )
        return Result.success(id)
    }

    suspend fun startQuestSlot(slotId: Long): Result<Unit> {
        val slot = questSlotDao.getById(slotId)
            ?: return Result.failure(IllegalArgumentException("Không tìm thấy Time Slot."))
        if (slot.status != TimeSlotStatus.PLANNED.name) {
            return Result.failure(IllegalArgumentException("Chỉ có thể bắt đầu Time Slot ở trạng thái PLANNED."))
        }
        val activeCount = questSlotDao.countOverlaps(slot.startEpochMs, slot.endEpochMs)
        if (activeCount > 1) {
            return Result.failure(IllegalArgumentException("Đã có Time Slot active trùng khung giờ."))
        }
        questSlotDao.upsert(
            slot.copy(
                status = TimeSlotStatus.ACTIVE.name,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun completeQuestSlot(
        slotId: Long,
        finalStatus: TimeSlotStatus,
        evidenceText: String,
        qualityScore: Double,
        feedback: String
    ): Result<Unit> {
        val slot = questSlotDao.getById(slotId)
            ?: return Result.failure(IllegalArgumentException("Không tìm thấy Time Slot."))
        if (finalStatus == TimeSlotStatus.PLANNED ||
            finalStatus == TimeSlotStatus.ACTIVE ||
            finalStatus == TimeSlotStatus.CANCELLED
        ) {
            return Result.failure(IllegalArgumentException("Trạng thái hoàn thành không hợp lệ."))
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            questSlotDao.upsert(
                slot.copy(
                    status = finalStatus.name,
                    evidenceText = evidenceText.trim(),
                    updatedAtEpochMs = now
                )
            )
            questReviewDao.insert(
                QuestReviewEntity(
                    questId = slot.id,
                    evidenceText = evidenceText.trim(),
                    aiProposalJson = null,
                    qualityScore = qualityScore.coerceIn(0.0, 1.5),
                    finalStatus = finalStatus.name,
                    feedback = feedback.trim(),
                    renegotiationHistory = "",
                    createdAtEpochMs = now
                )
            )

            if (finalStatus == TimeSlotStatus.PASS) {
                val existing = lifeStatDao.getByKey(slot.statKey)
                if (existing != null) {
                    val diminishingFactor = if (existing.lifetimeXp >= 200.0) 0.8 else 1.0
                    val deltaXp = StatFormula.computeQuestDeltaXp(
                        basePoints = 12.0,
                        difficultyFactor = slot.difficultyFactor,
                        qualityScore = qualityScore,
                        diminishingFactor = diminishingFactor
                    )
                    lifeStatDao.upsert(
                        existing.copy(
                            lifetimeXp = existing.lifetimeXp + deltaXp,
                            activeXp = existing.activeXp + deltaXp,
                            lastActivityAtEpochMs = now
                        )
                    )
                    statAuditLogDao.insert(
                        StatAuditLogEntity(
                            statKey = slot.statKey,
                            questId = slot.id,
                            eventType = "GAIN",
                            deltaXp = deltaXp,
                            formulaSnapshot = "B=12;D=${
                                slot.difficultyFactor
                            };Q=${qualityScore.coerceIn(0.0, 1.5)};DR=$diminishingFactor",
                            createdAtEpochMs = now
                        )
                    )
                }
            }
        }
        return Result.success(Unit)
    }

    suspend fun cancelQuestSlot(slotId: Long): Result<Unit> {
        val slot = questSlotDao.getById(slotId)
            ?: return Result.failure(IllegalArgumentException("Không tìm thấy Time Slot."))
        questSlotDao.upsert(
            slot.copy(
                status = TimeSlotStatus.CANCELLED.name,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    /**
     * Xóa hồ sơ để test lại luồng Onboarding từ đầu.
     */
    suspend fun resetAllProfile() {
        database.withTransaction {
            userProfileDao.clear()
            lifeStatDao.clear()
            palaceDao.clear()
            activityDao.clear()
            questSlotDao.clear()
            questReviewDao.clear()
            statAuditLogDao.clear()
        }
    }
}
