package com.personaliferpg.app.core.database.entity

import androidx.room.Entity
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
