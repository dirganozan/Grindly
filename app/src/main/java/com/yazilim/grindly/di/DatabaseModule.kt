package com.yazilim.grindly.di

import android.content.Context
import androidx.room.Room
import com.yazilim.grindly.data.local.GrindlyDatabase
import com.yazilim.grindly.data.local.dao.DailyActivityDao
import com.yazilim.grindly.data.local.dao.FocusSessionDao
import com.yazilim.grindly.data.local.dao.QuestDao
import com.yazilim.grindly.data.local.dao.ShopItemDao
import com.yazilim.grindly.data.local.dao.UserProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideGrindlyDatabase(
        @ApplicationContext context: Context
    ): GrindlyDatabase = Room.databaseBuilder(
        context,
        GrindlyDatabase::class.java,
        GrindlyDatabase.DATABASE_NAME
    ).addMigrations(GrindlyDatabase.MIGRATION_1_2).build()

    @Provides
    fun provideUserProfileDao(db: GrindlyDatabase): UserProfileDao = db.userProfileDao()

    @Provides
    fun provideQuestDao(db: GrindlyDatabase): QuestDao = db.questDao()

    @Provides
    fun provideFocusSessionDao(db: GrindlyDatabase): FocusSessionDao = db.focusSessionDao()

    @Provides
    fun provideShopItemDao(db: GrindlyDatabase): ShopItemDao = db.shopItemDao()

    @Provides
    fun provideDailyActivityDao(db: GrindlyDatabase): DailyActivityDao = db.dailyActivityDao()

    @Provides
    @Singleton
    fun provideClock(): Clock = Clock.systemDefaultZone()
}
