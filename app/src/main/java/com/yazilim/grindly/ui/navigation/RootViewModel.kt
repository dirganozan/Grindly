package com.yazilim.grindly.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yazilim.grindly.domain.repository.AuthRepository
import com.yazilim.grindly.domain.repository.QuestRepository
import com.yazilim.grindly.domain.repository.ShopRepository
import com.yazilim.grindly.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface StartupState {
    data object Loading : StartupState
    data object RequireAuth : StartupState
    data object RequireHeroCreation : StartupState
    data object ReadyForMainApp : StartupState
}

@HiltViewModel
class RootViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val questRepository: QuestRepository,
    private val shopRepository: ShopRepository
) : ViewModel() {

    private val _startupState = MutableStateFlow<StartupState>(StartupState.Loading)
    val startupState: StateFlow<StartupState> = _startupState.asStateFlow()

    init {
        resolveSession()
    }

    fun resolveSession() {
        viewModelScope.launch {
            _startupState.value = StartupState.Loading
            shopRepository.ensureCatalogSeeded()

            val currentUser = authRepository.getCurrentUser()
            if (currentUser == null) {
                _startupState.value = StartupState.RequireAuth
                return@launch
            }

            val profile = userRepository.getActiveProfile()
            if (profile == null || !profile.isOnboardingComplete) {
                _startupState.value = StartupState.RequireHeroCreation
                return@launch
            }

            // Safely catch up on midnight reset if the device was asleep at 00:00
            questRepository.performMidnightResetIfNeeded()
            _startupState.value = StartupState.ReadyForMainApp
        }
    }
}
