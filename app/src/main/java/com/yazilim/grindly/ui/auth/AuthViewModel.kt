package com.yazilim.grindly.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yazilim.grindly.domain.repository.AuthRepository
import com.yazilim.grindly.domain.repository.AuthResult
import com.yazilim.grindly.domain.repository.UserRepository
import com.yazilim.grindly.domain.validation.EmailValidationError
import com.yazilim.grindly.domain.validation.InputValidators
import com.yazilim.grindly.domain.validation.PasswordValidationError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AuthMode {
    SIGN_IN,
    SIGN_UP
}

enum class AuthMessageKey {
    FIREBASE_NOT_CONFIGURED,
    WEB_CLIENT_MISSING,
    NO_GOOGLE_CREDENTIAL
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val emailError: EmailValidationError? = null,
    val passwordError: PasswordValidationError? = null,
    val confirmPasswordMismatch: Boolean = false,
    val isLoading: Boolean = false,
    val isFirebaseConfigured: Boolean = false,
    val errorText: String? = null,
    val errorKey: AuthMessageKey? = null
)

sealed interface AuthNavEvent {
    data object NavigateToHeroCreation : AuthNavEvent
    data object NavigateToMainApp : AuthNavEvent
    data object LinkedBackToApp : AuthNavEvent
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(isFirebaseConfigured = authRepository.isFirebaseConfigured)
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _events = Channel<AuthNavEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun setMode(mode: AuthMode) {
        _uiState.update {
            it.copy(
                mode = mode,
                emailError = null,
                passwordError = null,
                confirmPasswordMismatch = false,
                errorText = null,
                errorKey = null
            )
        }
    }

    fun onEmailChanged(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                emailError = null,
                errorText = null,
                errorKey = null
            )
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                confirmPasswordMismatch = false,
                errorText = null,
                errorKey = null
            )
        }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update {
            it.copy(
                confirmPassword = value,
                confirmPasswordMismatch = false,
                errorText = null,
                errorKey = null
            )
        }
    }

    fun submitEmailAuth(isLinkingGuest: Boolean) {
        val state = _uiState.value
        val emailErr = InputValidators.validateEmail(state.email)
        val passErr = InputValidators.validatePassword(state.password)
        val needsConfirm = isLinkingGuest || state.mode == AuthMode.SIGN_UP
        val confirmMismatch = needsConfirm && !InputValidators.validateConfirmPassword(
            state.password,
            state.confirmPassword
        )

        if (emailErr != null || passErr != null || confirmMismatch) {
            _uiState.update {
                it.copy(
                    emailError = emailErr,
                    passwordError = passErr,
                    confirmPasswordMismatch = confirmMismatch
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorText = null, errorKey = null) }
            val result = when {
                isLinkingGuest -> authRepository.linkGuestWithEmail(state.email, state.password)
                state.mode == AuthMode.SIGN_IN -> authRepository.signInWithEmail(state.email, state.password)
                else -> authRepository.signUpWithEmail(state.email, state.password)
            }
            handleAuthResult(result, isLinkingGuest)
        }
    }

    fun onGoogleTokenResult(tokenResult: GoogleTokenResult, isLinkingGuest: Boolean) {
        when (tokenResult) {
            is GoogleTokenResult.Token -> {
                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true, errorText = null, errorKey = null) }
                    val result = if (isLinkingGuest) {
                        authRepository.linkGuestWithGoogleIdToken(tokenResult.idToken)
                    } else {
                        authRepository.signInWithGoogleIdToken(tokenResult.idToken)
                    }
                    handleAuthResult(result, isLinkingGuest)
                }
            }

            GoogleTokenResult.MissingWebClientId -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorText = null,
                        errorKey = AuthMessageKey.WEB_CLIENT_MISSING
                    )
                }
            }

            GoogleTokenResult.NoGoogleCredential -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorText = null,
                        errorKey = AuthMessageKey.NO_GOOGLE_CREDENTIAL
                    )
                }
            }

            GoogleTokenResult.Cancelled -> {
                _uiState.update { it.copy(isLoading = false) }
            }

            is GoogleTokenResult.Error -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorText = tokenResult.message,
                        errorKey = null
                    )
                }
            }
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorText = null, errorKey = null) }
            val result = authRepository.continueAsGuest()
            handleAuthResult(result, isLinkingGuest = false)
        }
    }

    private suspend fun handleAuthResult(result: AuthResult, isLinkingGuest: Boolean) {
        when (result) {
            is AuthResult.Success -> {
                _uiState.update { it.copy(isLoading = false) }
                if (isLinkingGuest) {
                    _events.send(AuthNavEvent.LinkedBackToApp)
                } else {
                    val profile = userRepository.getActiveProfile()
                    if (profile?.isOnboardingComplete == true) {
                        _events.send(AuthNavEvent.NavigateToMainApp)
                    } else {
                        _events.send(AuthNavEvent.NavigateToHeroCreation)
                    }
                }
            }

            AuthResult.FirebaseNotConfigured -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorText = null,
                        errorKey = AuthMessageKey.FIREBASE_NOT_CONFIGURED
                    )
                }
            }

            AuthResult.Cancelled -> {
                _uiState.update { it.copy(isLoading = false) }
            }

            is AuthResult.Error -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorText = result.message,
                        errorKey = null
                    )
                }
            }
        }
    }
}
