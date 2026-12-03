package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerEntity::class,
        MissionProgressEntity::class,
        EvidenceEntity::class,
        InventoryItemEntity::class,
        SkillEntity::class,
        AchievementEntity::class,
        DailyChallengeEntity::class,
        SettingsEntity::class,
        PlayerStatisticsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NyxastrixDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun missionDao(): MissionDao
    abstract fun evidenceDao(): EvidenceDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun skillDao(): SkillDao
    abstract fun achievementDao(): AchievementDao
    abstract fun dailyChallengeDao(): DailyChallengeDao
    abstract fun settingsDao(): SettingsDao
    abstract fun statisticsDao(): StatisticsDao

    companion object {
        @Volatile
        private var INSTANCE: NyxastrixDatabase? = null

        fun getInstance(context: Context): NyxastrixDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NyxastrixDatabase::class.java,
                    "nyxastrix_game_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
