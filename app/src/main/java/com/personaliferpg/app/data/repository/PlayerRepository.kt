package com.personaliferpg.app.data.repository

import androidx.room.withTransaction
import com.personaliferpg.app.core.database.PersonaDatabase
import com.personaliferpg.app.core.database.entity.ActivityArchetypeEntity
import com.personaliferpg.app.core.database.entity.LifeStatEntity
import com.personaliferpg.app.core.database.entity.PalaceEntity
import com.personaliferpg.app.core.database.entity.UserProfileEntity
import com.personaliferpg.app.domain.engine.StarterCatalog
import com.personaliferpg.app.domain.engine.StatFormula
import com.personaliferpg.app.domain.model.AuthMethod
import com.personaliferpg.app.domain.model.FreeTimeSlot
import com.personaliferpg.app.domain.model.SocialStatType
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

class PlayerRepository(
    private val database: PersonaDatabase
) {
    private val userProfileDao = database.userProfileDao()
    private val lifeStatDao = database.lifeStatDao()
    private val palaceDao = database.palaceDao()
    private val activityDao = database.activityDao()

    fun observeProfile(): Flow<UserProfileEntity?> = userProfileDao.observeProfile()

    fun observeStats(): Flow<List<LifeStatEntity>> = lifeStatDao.observeAll()

    fun observeActivePalace(): Flow<PalaceEntity?> = palaceDao.observeActivePalace()

    fun observeSelectedStarters(): Flow<List<ActivityArchetypeEntity>> =
        activityDao.observeSelectedStarters()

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

    /**
     * Xóa hồ sơ để test lại luồng Onboarding từ đầu.
     */
    suspend fun resetAllProfile() {
        database.withTransaction {
            userProfileDao.clear()
            lifeStatDao.clear()
            palaceDao.clear()
            activityDao.clear()
        }
    }
}
