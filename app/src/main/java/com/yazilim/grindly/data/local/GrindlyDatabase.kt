package com.yazilim.grindly.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.yazilim.grindly.data.local.dao.DailyActivityDao
import com.yazilim.grindly.data.local.dao.FocusSessionDao
import com.yazilim.grindly.data.local.dao.QuestDao
import com.yazilim.grindly.data.local.dao.ShopItemDao
import com.yazilim.grindly.data.local.dao.UserProfileDao
import com.yazilim.grindly.data.local.entity.DailyActivityEntity
import com.yazilim.grindly.data.local.entity.FocusSessionEntity
import com.yazilim.grindly.data.local.entity.QuestEntity
import com.yazilim.grindly.data.local.entity.ShopItemEntity
import com.yazilim.grindly.data.local.entity.UserProfileEntity

@Database(
    entities = [
        UserProfileEntity::class,
        QuestEntity::class,
        FocusSessionEntity::class,
        ShopItemEntity::class,
        DailyActivityEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(GrindlyConverters::class)
abstract class GrindlyDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun questDao(): QuestDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun shopItemDao(): ShopItemDao
    abstract fun dailyActivityDao(): DailyActivityDao

    companion object {
        const val DATABASE_NAME = "grindly_rpg.db"

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE user_profiles ADD COLUMN unlockedItemIds TEXT NOT NULL DEFAULT ''"
                )
            }
        }
    }
}
