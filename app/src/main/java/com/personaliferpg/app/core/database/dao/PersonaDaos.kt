package com.personaliferpg.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.personaliferpg.app.core.database.entity.ActivityArchetypeEntity
import com.personaliferpg.app.core.database.entity.LifeStatEntity
import com.personaliferpg.app.core.database.entity.PalaceEntity
import com.personaliferpg.app.core.database.entity.QuestReviewEntity
import com.personaliferpg.app.core.database.entity.QuestSlotEntity
import com.personaliferpg.app.core.database.entity.StatAuditLogEntity
import com.personaliferpg.app.core.database.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun clear()
}

@Dao
interface LifeStatDao {
    @Query("SELECT * FROM life_stats")
    fun observeAll(): Flow<List<LifeStatEntity>>

    @Query("SELECT * FROM life_stats WHERE statKey = :statKey")
    suspend fun getByKey(statKey: String): LifeStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(stats: List<LifeStatEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(stat: LifeStatEntity)

    @Query("DELETE FROM life_stats")
    suspend fun clear()
}

@Dao
interface PalaceDao {
    @Query("SELECT * FROM palaces WHERE isActive = 1 ORDER BY createdAtEpochMs DESC LIMIT 1")
    fun observeActivePalace(): Flow<PalaceEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(palace: PalaceEntity): Long

    @Query("DELETE FROM palaces")
    suspend fun clear()
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activity_archetypes WHERE isSelectedStarter = 1")
    fun observeSelectedStarters(): Flow<List<ActivityArchetypeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(activities: List<ActivityArchetypeEntity>)

    @Query("DELETE FROM activity_archetypes")
    suspend fun clear()
}

@Dao
interface QuestSlotDao {
    @Query("SELECT * FROM quest_slots ORDER BY startEpochMs DESC")
    fun observeAll(): Flow<List<QuestSlotEntity>>

    @Query("SELECT * FROM quest_slots WHERE status IN ('PLANNED','ACTIVE','NEEDS_REVIEW') ORDER BY startEpochMs DESC")
    fun observeOpenSlots(): Flow<List<QuestSlotEntity>>

    @Query("SELECT * FROM quest_slots WHERE id = :id")
    suspend fun getById(id: Long): QuestSlotEntity?

    @Query("SELECT COUNT(*) FROM quest_slots WHERE status IN ('PLANNED','ACTIVE','NEEDS_REVIEW') AND startEpochMs < :endEpochMs AND endEpochMs > :startEpochMs")
    suspend fun countOverlaps(startEpochMs: Long, endEpochMs: Long): Int

    @Insert
    suspend fun insert(slot: QuestSlotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(slot: QuestSlotEntity)

    @Query("DELETE FROM quest_slots")
    suspend fun clear()
}

@Dao
interface QuestReviewDao {
    @Insert
    suspend fun insert(review: QuestReviewEntity): Long

    @Query("DELETE FROM quest_reviews")
    suspend fun clear()
}

@Dao
interface StatAuditLogDao {
    @Query("SELECT * FROM stat_audit_logs ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<StatAuditLogEntity>>

    @Insert
    suspend fun insert(log: StatAuditLogEntity): Long

    @Query("DELETE FROM stat_audit_logs")
    suspend fun clear()
}
