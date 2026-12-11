package com.personaliferpg.app.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.personaliferpg.app.core.database.dao.ActivityDao
import com.personaliferpg.app.core.database.dao.LifeStatDao
import com.personaliferpg.app.core.database.dao.PalaceDao
import com.personaliferpg.app.core.database.dao.QuestReviewDao
import com.personaliferpg.app.core.database.dao.QuestSlotDao
import com.personaliferpg.app.core.database.dao.StatAuditLogDao
import com.personaliferpg.app.core.database.dao.UserProfileDao
import com.personaliferpg.app.core.database.entity.ActivityArchetypeEntity
import com.personaliferpg.app.core.database.entity.LifeStatEntity
import com.personaliferpg.app.core.database.entity.PalaceEntity
import com.personaliferpg.app.core.database.entity.QuestReviewEntity
import com.personaliferpg.app.core.database.entity.QuestSlotEntity
import com.personaliferpg.app.core.database.entity.StatAuditLogEntity
import com.personaliferpg.app.core.database.entity.UserProfileEntity

@Database(
    entities = [
        UserProfileEntity::class,
        LifeStatEntity::class,
        PalaceEntity::class,
        ActivityArchetypeEntity::class,
        QuestSlotEntity::class,
        QuestReviewEntity::class,
        StatAuditLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PersonaDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun lifeStatDao(): LifeStatDao
    abstract fun palaceDao(): PalaceDao
    abstract fun activityDao(): ActivityDao
    abstract fun questSlotDao(): QuestSlotDao
    abstract fun questReviewDao(): QuestReviewDao
    abstract fun statAuditLogDao(): StatAuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: PersonaDatabase? = null

        fun getInstance(context: Context): PersonaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PersonaDatabase::class.java,
                    "persona_life_rpg.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS quest_slots (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        startEpochMs INTEGER NOT NULL,
                        endEpochMs INTEGER NOT NULL,
                        objective TEXT NOT NULL,
                        passCriteria TEXT NOT NULL,
                        statKey TEXT NOT NULL,
                        difficultyFactor REAL NOT NULL,
                        dayMode TEXT NOT NULL,
                        status TEXT NOT NULL,
                        evidenceText TEXT NOT NULL,
                        milestoneId INTEGER,
                        createdAtEpochMs INTEGER NOT NULL,
                        updatedAtEpochMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS quest_reviews (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        questId INTEGER NOT NULL,
                        evidenceText TEXT NOT NULL,
                        aiProposalJson TEXT,
                        qualityScore REAL NOT NULL,
                        finalStatus TEXT NOT NULL,
                        feedback TEXT NOT NULL,
                        renegotiationHistory TEXT NOT NULL,
                        createdAtEpochMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS stat_audit_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        statKey TEXT NOT NULL,
                        questId INTEGER,
                        eventType TEXT NOT NULL,
                        deltaXp REAL NOT NULL,
                        formulaSnapshot TEXT NOT NULL,
                        createdAtEpochMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
