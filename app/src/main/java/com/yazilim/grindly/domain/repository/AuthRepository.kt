package com.yazilim.grindly.domain.repository

import kotlinx.coroutines.flow.Flow

data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String?,
    val isGuest: Boolean
)

sealed interface AuthResult {
    data class Success(val user: AuthUser) : AuthResult
    data object FirebaseNotConfigured : AuthResult
    data object Cancelled : AuthResult
    data class Error(val message: String) : AuthResult
}

sealed interface DeleteAccountResult {
    data object Deleted : DeleteAccountResult
    data object RecentLoginRequired : DeleteAccountResult
    data class Error(val message: String) : DeleteAccountResult
}

interface AuthRepository {
    val isFirebaseConfigured: Boolean

    fun observeCurrentUser(): Flow<AuthUser?>
    suspend fun getCurrentUser(): AuthUser?

    suspend fun continueAsGuest(): AuthResult
    suspend fun signInWithEmail(email: String, password: String): AuthResult
    suspend fun signUpWithEmail(email: String, password: String): AuthResult
    suspend fun signInWithGoogleIdToken(idToken: String): AuthResult

    suspend fun linkGuestWithEmail(email: String, password: String): AuthResult
    suspend fun linkGuestWithGoogleIdToken(idToken: String): AuthResult

    suspend fun signOut()
    suspend fun deleteAccountAndData(): DeleteAccountResult
}
