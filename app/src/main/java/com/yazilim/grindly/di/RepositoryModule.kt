package com.yazilim.grindly.di

import com.yazilim.grindly.data.billing.FakeBillingRepository
import com.yazilim.grindly.data.remote.CloudSyncService
import com.yazilim.grindly.data.remote.FirestoreSyncService
import com.yazilim.grindly.data.repository.AuthRepositoryImpl
import com.yazilim.grindly.data.repository.FocusRepositoryImpl
import com.yazilim.grindly.data.repository.QuestRepositoryImpl
import com.yazilim.grindly.data.repository.ShopRepositoryImpl
import com.yazilim.grindly.data.repository.UserRepositoryImpl
import com.yazilim.grindly.domain.billing.BillingRepository
import com.yazilim.grindly.domain.repository.AuthRepository
import com.yazilim.grindly.domain.repository.FocusRepository
import com.yazilim.grindly.domain.repository.QuestRepository
import com.yazilim.grindly.domain.repository.ShopRepository
import com.yazilim.grindly.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCloudSyncService(impl: FirestoreSyncService): CloudSyncService

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindQuestRepository(impl: QuestRepositoryImpl): QuestRepository

    @Binds
    @Singleton
    abstract fun bindFocusRepository(impl: FocusRepositoryImpl): FocusRepository

    @Binds
    @Singleton
    abstract fun bindShopRepository(impl: ShopRepositoryImpl): ShopRepository

    /**
     * Swap [FakeBillingRepository] with Google Play Billing / RevenueCat implementation
     * when publishing to Google Play Console.
     */
    @Binds
    @Singleton
    abstract fun bindBillingRepository(impl: FakeBillingRepository): BillingRepository
}
