package com.yazilim.grindly.ui.auth

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

sealed interface GoogleTokenResult {
    data class Token(val idToken: String) : GoogleTokenResult
    data object MissingWebClientId : GoogleTokenResult
    data object NoGoogleCredential : GoogleTokenResult
    data object Cancelled : GoogleTokenResult
    data class Error(val message: String) : GoogleTokenResult
}

/**
 * Credential Manager API helper for explicit "Continue with Google" button flows.
 * Uses [GetSignInWithGoogleOption] (recommended for user-initiated buttons) with
 * fallback to [GetGoogleIdOption] and dynamically resolves `default_web_client_id`.
 */
object GoogleSignInHelper {

    @SuppressLint("DiscouragedApi")
    private fun resolveWebClientId(context: Context): String? {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        if (resId == 0) return null
        return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

    suspend fun requestGoogleIdToken(context: Context): GoogleTokenResult {
        val webClientId = resolveWebClientId(context)
            ?: return GoogleTokenResult.MissingWebClientId

        val activityContext: Context = context.findActivity() ?: context
        val credentialManager = CredentialManager.create(activityContext)

        // Primary: explicit Sign-In with Google dialog (handles fresh accounts & avoids One-Tap cooldown)
        val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId).build()
        val primaryRequest = GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()

        return try {
            val response = credentialManager.getCredential(
                context = activityContext,
                request = primaryRequest
            )
            extractGoogleIdToken(response.credential)
        } catch (_: GetCredentialCancellationException) {
            GoogleTokenResult.Cancelled
        } catch (_: NoCredentialException) {
            // Fallback: try non-filtered GetGoogleIdOption in case device provider prefers it
            tryFallbackGoogleIdOption(credentialManager, activityContext, webClientId)
        } catch (e: Exception) {
            GoogleTokenResult.Error(e.localizedMessage ?: "Google Sign-In failed.")
        }
    }

    private suspend fun tryFallbackGoogleIdOption(
        credentialManager: CredentialManager,
        activityContext: Context,
        webClientId: String
    ): GoogleTokenResult {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()

        val fallbackRequest = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val response = credentialManager.getCredential(
                context = activityContext,
                request = fallbackRequest
            )
            extractGoogleIdToken(response.credential)
        } catch (_: GetCredentialCancellationException) {
            GoogleTokenResult.Cancelled
        } catch (_: NoCredentialException) {
            GoogleTokenResult.NoGoogleCredential
        } catch (e: Exception) {
            GoogleTokenResult.Error(e.localizedMessage ?: "Google Sign-In failed.")
        }
    }

    private fun extractGoogleIdToken(credential: androidx.credentials.Credential): GoogleTokenResult {
        return if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
            GoogleTokenResult.Token(googleCred.idToken)
        } else {
            GoogleTokenResult.Error("Unexpected credential type returned.")
        }
    }
}
