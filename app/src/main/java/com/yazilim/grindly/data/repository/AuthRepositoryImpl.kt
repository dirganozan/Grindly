package com.yazilim.grindly.data.repository

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.GoogleAuthProvider
import com.yazilim.grindly.BuildConfig
import com.yazilim.grindly.data.local.ActiveSessionStore
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.domain.repository.AuthRepository
import com.yazilim.grindly.domain.repository.AuthResult
import com.yazilim.grindly.domain.repository.AuthUser
import com.yazilim.grindly.domain.repository.DeleteAccountResult
import com.yazilim.grindly.domain.repository.UserRepository
import com.yazilim.grindly.worker.GrindlyWorkScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Hybrid Authentication repository supporting Firebase Email/Password,
 * Google Sign-In (Credential Manager ID token), and Offline Guest Mode.
 * Safely degrades to Offline Guest Mode when google-services.json is absent.
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val sessionStore: ActiveSessionStore,
    private val userRepository: UserRepository,
    private val workScheduler: GrindlyWorkScheduler
) : AuthRepository {

    override val isFirebaseConfigured: Boolean
        get() = BuildConfig.HAS_GOOGLE_SERVICES && runCatching {
            FirebaseApp.getApps(context).isNotEmpty()
        }.getOrDefault(false)

    private fun firebaseAuthOrNull(): FirebaseAuth? {
        if (!isFirebaseConfigured) return null
        return runCatching { FirebaseAuth.getInstance() }.getOrNull()
    }

    override fun observeCurrentUser(): Flow<AuthUser?> =
        combine(
            sessionStore.hasEnteredSession,
            sessionStore.activeUid,
            sessionStore.isGuestMode
        ) { hasEntered, uid, isGuest ->
            val fbUser = firebaseAuthOrNull()?.currentUser
            when {
                fbUser != null -> AuthUser(
                    uid = fbUser.uid,
                    email = fbUser.email,
                    displayName = fbUser.displayName,
                    isGuest = false
                )

                hasEntered -> AuthUser(
                    uid = uid,
                    email = null,
                    displayName = null,
                    isGuest = isGuest
                )

                else -> null
            }
        }

    override suspend fun getCurrentUser(): AuthUser? {
        val fbUser = firebaseAuthOrNull()?.currentUser
        if (fbUser != null) {
            if (sessionStore.getActiveUidSnapshot() != fbUser.uid) {
                sessionStore.setActiveSession(uid = fbUser.uid, isGuest = false)
            }
            return AuthUser(
                uid = fbUser.uid,
                email = fbUser.email,
                displayName = fbUser.displayName,
                isGuest = false
            )
        }
        return observeCurrentUser().first()
    }

    override suspend fun continueAsGuest(): AuthResult {
        sessionStore.setActiveSession(
            uid = UserProfileEntity.LOCAL_GUEST_UID,
            isGuest = true
        )
        return AuthResult.Success(
            AuthUser(
                uid = UserProfileEntity.LOCAL_GUEST_UID,
                email = null,
                displayName = null,
                isGuest = true
            )
        )
    }

    override suspend fun signInWithEmail(email: String, password: String): AuthResult {
        val auth = firebaseAuthOrNull() ?: return AuthResult.FirebaseNotConfigured
        return runCatching {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val fbUser = result.user ?: error("Authentication succeeded but user is null.")
            sessionStore.setActiveSession(uid = fbUser.uid, isGuest = false)
            userRepository.restoreFromCloud(fbUser.uid)
            AuthResult.Success(
                AuthUser(
                    uid = fbUser.uid,
                    email = fbUser.email,
                    displayName = fbUser.displayName,
                    isGuest = false
                )
            )
        }.getOrElse { error ->
            AuthResult.Error(error.localizedMessage ?: "Sign-in failed.")
        }
    }

    override suspend fun signUpWithEmail(email: String, password: String): AuthResult {
        val auth = firebaseAuthOrNull() ?: return AuthResult.FirebaseNotConfigured
        return runCatching {
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val fbUser = result.user ?: error("Registration succeeded but user is null.")
            sessionStore.setActiveSession(uid = fbUser.uid, isGuest = false)
            AuthResult.Success(
                AuthUser(
                    uid = fbUser.uid,
                    email = fbUser.email,
                    displayName = fbUser.displayName,
                    isGuest = false
                )
            )
        }.getOrElse { error ->
            AuthResult.Error(error.localizedMessage ?: "Registration failed.")
        }
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): AuthResult {
        val auth = firebaseAuthOrNull() ?: return AuthResult.FirebaseNotConfigured
        return runCatching {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val fbUser = result.user ?: error("Google sign-in succeeded but user is null.")
            sessionStore.setActiveSession(uid = fbUser.uid, isGuest = false)
            userRepository.restoreFromCloud(fbUser.uid)
            AuthResult.Success(
                AuthUser(
                    uid = fbUser.uid,
                    email = fbUser.email,
                    displayName = fbUser.displayName,
                    isGuest = false
                )
            )
        }.getOrElse { error ->
            AuthResult.Error(error.localizedMessage ?: "Google sign-in failed.")
        }
    }

    override suspend fun linkGuestWithEmail(email: String, password: String): AuthResult {
        val auth = firebaseAuthOrNull() ?: return AuthResult.FirebaseNotConfigured
        return runCatching {
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val fbUser = result.user ?: error("Account creation succeeded but user is null.")
            userRepository.migrateGuestToAccount(newUid = fbUser.uid, email = fbUser.email)
            userRepository.syncWithCloud()
            AuthResult.Success(
                AuthUser(
                    uid = fbUser.uid,
                    email = fbUser.email,
                    displayName = fbUser.displayName,
                    isGuest = false
                )
            )
        }.getOrElse { error ->
            AuthResult.Error(error.localizedMessage ?: "Failed to link account.")
        }
    }

    override suspend fun linkGuestWithGoogleIdToken(idToken: String): AuthResult {
        val auth = firebaseAuthOrNull() ?: return AuthResult.FirebaseNotConfigured
        return runCatching {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val fbUser = result.user ?: error("Google sign-in succeeded but user is null.")
            userRepository.migrateGuestToAccount(newUid = fbUser.uid, email = fbUser.email)
            userRepository.syncWithCloud()
            AuthResult.Success(
                AuthUser(
                    uid = fbUser.uid,
                    email = fbUser.email,
                    displayName = fbUser.displayName,
                    isGuest = false
                )
            )
        }.getOrElse { error ->
            AuthResult.Error(error.localizedMessage ?: "Failed to link Google account.")
        }
    }

    override suspend fun signOut() {
        workScheduler.cancelAllQuestReminders()
        firebaseAuthOrNull()?.signOut()
        sessionStore.clearSession()
    }

    override suspend fun deleteAccountAndData(): DeleteAccountResult {
        val currentUser = getCurrentUser()
        val uid = currentUser?.uid ?: sessionStore.getActiveUidSnapshot()
        val fbUser = firebaseAuthOrNull()?.currentUser

        // 1. Delete cloud Firestore data first while auth token is still valid
        val purgeResult = userRepository.purgeUserData(
            uid = uid,
            deleteCloudData = fbUser != null
        )
        if (purgeResult.isFailure) {
            return DeleteAccountResult.Error(
                purgeResult.exceptionOrNull()?.localizedMessage ?: "Failed to erase user data."
            )
        }

        // 2. Delete Firebase Auth account if signed in to cloud
        if (fbUser != null) {
            try {
                fbUser.delete().await()
            } catch (_: FirebaseAuthRecentLoginRequiredException) {
                return DeleteAccountResult.RecentLoginRequired
            } catch (e: Exception) {
                return DeleteAccountResult.Error(
                    e.localizedMessage ?: "Failed to delete cloud account."
                )
            }
        }

        // 3. Cancel leftover reminders and wipe local session state
        workScheduler.cancelAllQuestReminders()
        firebaseAuthOrNull()?.signOut()
        sessionStore.clearSession()
        return DeleteAccountResult.Deleted
    }
}
