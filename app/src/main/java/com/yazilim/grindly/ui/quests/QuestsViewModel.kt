package com.yazilim.grindly.ui.quests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yazilim.grindly.data.local.entity.QuestEntity
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.domain.engine.RewardOutcome
import com.yazilim.grindly.domain.engine.RpgEngine
import com.yazilim.grindly.domain.model.Difficulty
import com.yazilim.grindly.domain.model.QuestType
import com.yazilim.grindly.domain.model.StatCategory
import com.yazilim.grindly.domain.repository.AddQuestResult
import com.yazilim.grindly.domain.repository.QuestRepository
import com.yazilim.grindly.domain.repository.QuestToggleResult
import com.yazilim.grindly.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

enum class QuestFilter {
    ALL,
    DAILY,
    ONE_TIME,
    COMPLETED
}

data class LevelUpBannerState(
    val newLevel: Int,
    val levelsGained: Int
)

data class QuestsUiState(
    val profile: UserProfileEntity? = null,
    val requiredXp: Int = 100,
    val isProWeekendActive: Boolean = false,
    val selectedFilter: QuestFilter = QuestFilter.ALL,
    val filteredQuests: List<QuestEntity> = emptyList(),
    val activeDailyCount: Int = 0,
    val freeDailyLimit: Int = RpgEngine.FREE_DAILY_QUEST_LIMIT,
    val showAddQuestSheet: Boolean = false,
    val showProLimitDialog: Boolean = false,
    val levelUpState: LevelUpBannerState? = null
)

sealed interface QuestsToastEvent {
    data class RewardEarned(val outcome: RewardOutcome) : QuestsToastEvent
    data object QuestReverted : QuestsToastEvent
}

@HiltViewModel
class QuestsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val questRepository: QuestRepository,
    private val rpgEngine: RpgEngine,
    private val clock: Clock
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(QuestFilter.ALL)
    private val showAddQuestSheet = MutableStateFlow(false)
    private val showProLimitDialog = MutableStateFlow(false)
    private val levelUpState = MutableStateFlow<LevelUpBannerState?>(null)

    private val _toastEvents = Channel<QuestsToastEvent>(Channel.BUFFERED)
    val toastEvents = _toastEvents.receiveAsFlow()

    val uiState: StateFlow<QuestsUiState> = combine(
        userRepository.observeActiveProfile(),
        questRepository.observeQuests(),
        questRepository.observeDailyQuestCount(),
        selectedFilter,
        combine(showAddQuestSheet, showProLimitDialog, levelUpState) { addSheet, proDialog, levelUp ->
            Triple(addSheet, proDialog, levelUp)
        }
    ) { profile, quests, dailyCount, filter, modals ->
        val filtered = when (filter) {
            QuestFilter.ALL -> quests
            QuestFilter.DAILY -> quests.filter { it.type == QuestType.DAILY }
            QuestFilter.ONE_TIME -> quests.filter { it.type == QuestType.ONE_TIME }
            QuestFilter.COMPLETED -> quests.filter { it.isCompletedToday }
        }
        val today = LocalDate.now(clock)
        QuestsUiState(
            profile = profile,
            requiredXp = rpgEngine.requiredXpForLevel(profile?.level ?: 1),
            isProWeekendActive = rpgEngine.isProWeekendBonusActive(profile?.isPro ?: false, today),
            selectedFilter = filter,
            filteredQuests = filtered,
            activeDailyCount = dailyCount,
            freeDailyLimit = RpgEngine.FREE_DAILY_QUEST_LIMIT,
            showAddQuestSheet = modals.first,
            showProLimitDialog = modals.second,
            levelUpState = modals.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = QuestsUiState()
    )

    fun selectFilter(filter: QuestFilter) {
        selectedFilter.value = filter
    }

    fun openAddQuestSheet() {
        showAddQuestSheet.value = true
    }

    fun dismissAddQuestSheet() {
        showAddQuestSheet.value = false
    }

    fun dismissProLimitDialog() {
        showProLimitDialog.value = false
    }

    fun dismissLevelUpDialog() {
        levelUpState.value = null
    }

    fun addQuest(
        title: String,
        description: String?,
        type: QuestType,
        difficulty: Difficulty,
        statCategory: StatCategory,
        reminderTime: String?
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            when (
                questRepository.addQuest(
                    title = title,
                    description = description,
                    type = type,
                    difficulty = difficulty,
                    statCategory = statCategory,
                    reminderTime = reminderTime
                )
            ) {
                is AddQuestResult.Success -> {
                    showAddQuestSheet.value = false
                }

                AddQuestResult.FreeDailyLimitReached -> {
                    showAddQuestSheet.value = false
                    showProLimitDialog.value = true
                }
            }
        }
    }

    fun toggleQuest(questId: String) {
        viewModelScope.launch {
            when (val result = questRepository.toggleQuestCompletion(questId)) {
                is QuestToggleResult.Completed -> {
                    _toastEvents.send(QuestsToastEvent.RewardEarned(result.outcome))
                    if (result.outcome.didLevelUp) {
                        levelUpState.value = LevelUpBannerState(
                            newLevel = result.outcome.updatedProfile.level,
                            levelsGained = result.outcome.levelsGained
                        )
                    }
                }

                is QuestToggleResult.Reverted -> {
                    _toastEvents.send(QuestsToastEvent.QuestReverted)
                }

                QuestToggleResult.NotFound -> Unit
            }
        }
    }

    fun deleteQuest(questId: String) {
        viewModelScope.launch {
            questRepository.deleteQuest(questId)
        }
    }
}
