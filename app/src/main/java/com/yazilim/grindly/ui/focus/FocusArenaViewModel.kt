package com.yazilim.grindly.ui.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yazilim.grindly.data.local.entity.FocusSessionEntity
import com.yazilim.grindly.domain.engine.ComputedReward
import com.yazilim.grindly.domain.engine.RewardOutcome
import com.yazilim.grindly.domain.engine.RpgEngine
import com.yazilim.grindly.domain.model.StatCategory
import com.yazilim.grindly.domain.repository.FocusRepository
import com.yazilim.grindly.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

enum class FocusTimerStatus {
    IDLE,
    RUNNING,
    PAUSED
}

data class FocusCompletionBanner(
    val durationMinutes: Int,
    val outcome: RewardOutcome
)

data class FocusArenaUiState(
    val selectedMinutes: Int = RpgEngine.BASE_FOCUS_MINUTES,
    val remainingSeconds: Int = RpgEngine.BASE_FOCUS_MINUTES * 60,
    val totalSeconds: Int = RpgEngine.BASE_FOCUS_MINUTES * 60,
    val status: FocusTimerStatus = FocusTimerStatus.IDLE,
    val previewReward: ComputedReward = ComputedReward(
        xp = RpgEngine.BASE_FOCUS_XP,
        gold = RpgEngine.BASE_FOCUS_GOLD,
        statCategory = StatCategory.FOC,
        statPoints = RpgEngine.BASE_FOCUS_FOC,
        weekendBonusApplied = false
    ),
    val totalFocusMinutes: Int = 0,
    val recentSessions: List<FocusSessionEntity> = emptyList(),
    val showExitWarningDialog: Boolean = false,
    val completionBanner: FocusCompletionBanner? = null
) {
    val isRunning: Boolean get() = status == FocusTimerStatus.RUNNING
    val isSessionActive: Boolean get() = status != FocusTimerStatus.IDLE
    val progress: Float
        get() = if (totalSeconds <= 0) 0f else {
            ((totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
        }
}

@HiltViewModel
class FocusArenaViewModel @Inject constructor(
    userRepository: UserRepository,
    private val focusRepository: FocusRepository,
    private val rpgEngine: RpgEngine,
    private val clock: Clock
) : ViewModel() {

    private val selectedMinutes = MutableStateFlow(RpgEngine.BASE_FOCUS_MINUTES)
    private val remainingSeconds = MutableStateFlow(RpgEngine.BASE_FOCUS_MINUTES * 60)
    private val status = MutableStateFlow(FocusTimerStatus.IDLE)
    private val showExitWarning = MutableStateFlow(false)
    private val completionBanner = MutableStateFlow<FocusCompletionBanner?>(null)

    private var timerJob: Job? = null

    val uiState: StateFlow<FocusArenaUiState> = combine(
        combine(selectedMinutes, remainingSeconds, status) { mins, rem, st -> Triple(mins, rem, st) },
        combine(showExitWarning, completionBanner) { warn, done -> warn to done },
        userRepository.observeActiveProfile(),
        focusRepository.observeTotalFocusMinutes(),
        focusRepository.observeFocusSessions()
    ) { timerTriple, modals, profile, totalMinutes, sessions ->
        val mins = timerTriple.first
        val reward = rpgEngine.calculateFocusReward(
            durationMinutes = mins,
            isPro = profile?.isPro ?: false,
            date = LocalDate.now(clock)
        )
        FocusArenaUiState(
            selectedMinutes = mins,
            remainingSeconds = timerTriple.second,
            totalSeconds = mins * 60,
            status = timerTriple.third,
            previewReward = reward,
            totalFocusMinutes = totalMinutes,
            recentSessions = sessions.take(6),
            showExitWarningDialog = modals.first,
            completionBanner = modals.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FocusArenaUiState()
    )

    fun selectPreset(minutes: Int) {
        if (status.value != FocusTimerStatus.IDLE) return
        selectedMinutes.value = minutes
        remainingSeconds.value = minutes * 60
    }

    fun startOrResume() {
        if (status.value == FocusTimerStatus.RUNNING) return
        if (status.value == FocusTimerStatus.IDLE) {
            remainingSeconds.value = selectedMinutes.value * 60
        }
        status.value = FocusTimerStatus.RUNNING
        startTicker()
    }

    fun pause() {
        if (status.value != FocusTimerStatus.RUNNING) return
        timerJob?.cancel()
        status.value = FocusTimerStatus.PAUSED
    }

    fun requestAbandon() {
        if (status.value != FocusTimerStatus.IDLE) {
            showExitWarning.value = true
        }
    }

    fun dismissExitWarning() {
        showExitWarning.value = false
    }

    fun confirmAbandonSession() {
        timerJob?.cancel()
        showExitWarning.value = false
        status.value = FocusTimerStatus.IDLE
        remainingSeconds.value = selectedMinutes.value * 60
    }

    fun dismissCompletionBanner() {
        completionBanner.value = null
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (remainingSeconds.value > 0 && status.value == FocusTimerStatus.RUNNING) {
                delay(1_000L)
                if (status.value == FocusTimerStatus.RUNNING) {
                    val next = (remainingSeconds.value - 1).coerceAtLeast(0)
                    remainingSeconds.value = next
                    if (next == 0) {
                        onTimerFinished()
                    }
                }
            }
        }
    }

    private suspend fun onTimerFinished() {
        val duration = selectedMinutes.value
        status.value = FocusTimerStatus.IDLE
        remainingSeconds.value = duration * 60
        val outcome = focusRepository.completeFocusSession(duration)
        if (outcome != null) {
            completionBanner.value = FocusCompletionBanner(
                durationMinutes = duration,
                outcome = outcome
            )
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
