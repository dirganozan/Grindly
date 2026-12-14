package com.yazilim.grindly.ui.onboarding

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.domain.repository.AuthRepository
import com.yazilim.grindly.domain.repository.QuestRepository
import com.yazilim.grindly.domain.repository.ShopRepository
import com.yazilim.grindly.domain.repository.UserRepository
import com.yazilim.grindly.domain.validation.HeroNameValidationError
import com.yazilim.grindly.domain.validation.InputValidators
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HeroCreationUiState(
    val heroName: String = "",
    val heroNameError: HeroNameValidationError? = null,
    val selectedAvatarId: Int = 0,
    val selectedGoal: FocusGoalOption = FocusGoalOption.STUDY_CODING,
    val addStarterQuests: Boolean = true,
    val isSubmitting: Boolean = false
)

sealed interface HeroCreationEvent {
    data object Completed : HeroCreationEvent
}

@HiltViewModel
class HeroCreationViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val questRepository: QuestRepository,
    private val shopRepository: ShopRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HeroCreationUiState())
    val uiState: StateFlow<HeroCreationUiState> = _uiState.asStateFlow()

    private val _events = Channel<HeroCreationEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val currentUser = authRepository.getCurrentUser()
            val suggestedName = currentUser?.displayName
                ?.take(InputValidators.MAX_HERO_NAME_LENGTH)
                .orEmpty()
            if (suggestedName.isNotBlank() && _uiState.value.heroName.isBlank()) {
                _uiState.update { it.copy(heroName = suggestedName) }
            }
        }
    }

    fun onHeroNameChanged(name: String) {
        _uiState.update {
            it.copy(
                heroName = name.take(InputValidators.MAX_HERO_NAME_LENGTH + 4),
                heroNameError = null
            )
        }
    }

    fun onAvatarSelected(avatarId: Int) {
        _uiState.update { it.copy(selectedAvatarId = avatarId) }
    }

    fun onGoalSelected(goal: FocusGoalOption) {
        _uiState.update { it.copy(selectedGoal = goal) }
    }

    fun onToggleStarterQuests(enabled: Boolean) {
        _uiState.update { it.copy(addStarterQuests = enabled) }
    }

    fun createHero() {
        val state = _uiState.value
        val nameError = InputValidators.validateHeroName(state.heroName)
        if (nameError != null) {
            _uiState.update { it.copy(heroNameError = nameError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val currentUser = authRepository.getCurrentUser()
            val uid = currentUser?.uid ?: UserProfileEntity.LOCAL_GUEST_UID

            userRepository.createOrUpdateHero(
                uid = uid,
                heroName = state.heroName,
                avatarId = state.selectedAvatarId,
                focusGoal = state.selectedGoal.id,
                email = currentUser?.email
            )
            shopRepository.ensureCatalogSeeded()

            if (state.addStarterQuests) {
                state.selectedGoal.starterQuests.forEach { template ->
                    questRepository.addQuest(
                        title = context.getString(template.titleRes),
                        description = context.getString(template.descriptionRes),
                        type = template.type,
                        difficulty = template.difficulty,
                        statCategory = template.statCategory,
                        reminderTime = null
                    )
                }
            }

            if (currentUser != null && !currentUser.isGuest && userRepository.isCloudSyncAvailable) {
                userRepository.syncWithCloud()
            }

            _uiState.update { it.copy(isSubmitting = false) }
            _events.send(HeroCreationEvent.Completed)
        }
    }
}
