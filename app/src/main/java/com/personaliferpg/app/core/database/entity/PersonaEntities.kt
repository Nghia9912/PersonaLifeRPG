package com.personaliferpg.app.core.database.entity

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val authMethod: String,
    val email: String?,
    val preferredFreeSlot: String,
    val onboardingCompleted: Boolean,
    val createdAtEpochMs: Long
)

@Entity(tableName = "life_stats")
data class LifeStatEntity(
    @PrimaryKey val statKey: String,
    val lifetimeXp: Double,
    val activeXp: Double,
    val lastActivityAtEpochMs: Long
)

@Entity(tableName = "palaces")
data class PalaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetStatKey: String,
    val deadlineEpochMs: Long,
    val infiltrationProgress: Float,
    val isActive: Boolean,
    val createdAtEpochMs: Long,
    @ColumnInfo(defaultValue = "''") val treasure: String = ""
)

@Entity(tableName = "palace_milestones")
data class PalaceMilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val palaceId: Long,
    val title: String,
    val orderIndex: Int,
    val isComplete: Boolean = false,
    val completedAtEpochMs: Long? = null,
    val createdAtEpochMs: Long
)

@Entity(tableName = "activity_archetypes")
data class ActivityArchetypeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val primaryStatKey: String,
    val intensityNotes: Int,
    val isSelectedStarter: Boolean
)

@Entity(tableName = "quest_slots")
data class QuestSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startEpochMs: Long,
    val endEpochMs: Long,
    val objective: String,
    val passCriteria: String,
    val statKey: String,
    val difficultyFactor: Double,
    val dayMode: String,
    val status: String,
    val evidenceText: String = "",
    val milestoneId: Long? = null,
    val palaceId: Long? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

@Entity(tableName = "quest_reviews")
data class QuestReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questId: Long,
    val evidenceText: String,
    val aiProposalJson: String?,
    val qualityScore: Double,
    val finalStatus: String,
    val feedback: String,
    val renegotiationHistory: String,
    val createdAtEpochMs: Long
)

@Entity(tableName = "stat_audit_logs")
data class StatAuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val statKey: String,
    val questId: Long?,
    val eventType: String,
    val deltaXp: Double,
    val formulaSnapshot: String,
    val createdAtEpochMs: Long
)
