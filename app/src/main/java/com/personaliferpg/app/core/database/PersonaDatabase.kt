package com.personaliferpg.app.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.personaliferpg.app.core.database.dao.ActivityDao
import com.personaliferpg.app.core.database.dao.LifeStatDao
import com.personaliferpg.app.core.database.dao.PalaceDao
import com.personaliferpg.app.core.database.dao.UserProfileDao
import com.personaliferpg.app.core.database.entity.ActivityArchetypeEntity
import com.personaliferpg.app.core.database.entity.LifeStatEntity
import com.personaliferpg.app.core.database.entity.PalaceEntity
import com.personaliferpg.app.core.database.entity.UserProfileEntity

@Database(
    entities = [
        UserProfileEntity::class,
        LifeStatEntity::class,
        PalaceEntity::class,
        ActivityArchetypeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PersonaDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun lifeStatDao(): LifeStatDao
    abstract fun palaceDao(): PalaceDao
    abstract fun activityDao(): ActivityDao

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
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
