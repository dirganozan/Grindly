package com.yazilim.grindly.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.grindlyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "grindly_session_prefs"
)

@Singleton
class ActiveSessionStore @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private object Keys {
        val ACTIVE_UID = stringPreferencesKey("active_uid")
        val IS_GUEST_MODE = booleanPreferencesKey("is_guest_mode")
        val HAS_SIGNED_IN_OR_SKIPPED = booleanPreferencesKey("has_signed_in_or_skipped")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
        val TEST_PRO_ENTITLED = booleanPreferencesKey("test_pro_entitled")
        val TEST_PRO_PRODUCT_ID = stringPreferencesKey("test_pro_product_id")
    }

    val activeUid: Flow<String> = context.grindlyDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_UID] ?: UserProfileEntity.LOCAL_GUEST_UID
    }

    val isGuestMode: Flow<Boolean> = context.grindlyDataStore.data.map { prefs ->
        prefs[Keys.IS_GUEST_MODE] ?: true
    }

    val hasEnteredSession: Flow<Boolean> = context.grindlyDataStore.data.map { prefs ->
        prefs[Keys.HAS_SIGNED_IN_OR_SKIPPED] ?: false
    }

    val preferredLanguage: Flow<String> = context.grindlyDataStore.data.map { prefs ->
        prefs[Keys.PREFERRED_LANGUAGE] ?: "system"
    }

    val testProEntitled: Flow<Boolean> = context.grindlyDataStore.data.map { prefs ->
        prefs[Keys.TEST_PRO_ENTITLED] ?: false
    }

    val testProProductId: Flow<String?> = context.grindlyDataStore.data.map { prefs ->
        prefs[Keys.TEST_PRO_PRODUCT_ID]
    }

    suspend fun getActiveUidSnapshot(): String = activeUid.first()

    suspend fun setActiveSession(uid: String, isGuest: Boolean) {
        context.grindlyDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_UID] = uid
            prefs[Keys.IS_GUEST_MODE] = isGuest
            prefs[Keys.HAS_SIGNED_IN_OR_SKIPPED] = true
        }
    }

    suspend fun clearSession() {
        context.grindlyDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_UID] = UserProfileEntity.LOCAL_GUEST_UID
            prefs[Keys.IS_GUEST_MODE] = true
            prefs[Keys.HAS_SIGNED_IN_OR_SKIPPED] = false
            prefs.remove(Keys.TEST_PRO_ENTITLED)
            prefs.remove(Keys.TEST_PRO_PRODUCT_ID)
        }
    }

    suspend fun setPreferredLanguage(languageTag: String) {
        context.grindlyDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_LANGUAGE] = languageTag
        }
    }

    suspend fun setTestProEntitlement(entitled: Boolean, productId: String?) {
        context.grindlyDataStore.edit { prefs ->
            prefs[Keys.TEST_PRO_ENTITLED] = entitled
            if (productId != null) {
                prefs[Keys.TEST_PRO_PRODUCT_ID] = productId
            } else {
                prefs.remove(Keys.TEST_PRO_PRODUCT_ID)
            }
        }
    }
}
