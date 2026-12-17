package com.vajrajee.app.service

import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.domain.model.TimerMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

data class FocusTimerState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val selectedSubject: Subject = Subject.PHYSICS,
    val selectedMode: TimerMode = TimerMode.POMODORO_50_10,
    val remainingSeconds: Int = TimerMode.POMODORO_50_10.focusMinutes * 60,
    val elapsedSeconds: Int = 0,
    val strictMode: Boolean = false,
    val blockerActive: Boolean = false
)

@Singleton
class FocusTimerStateHolder @Inject constructor() {
    private val _state = MutableStateFlow(FocusTimerState())
    val state: StateFlow<FocusTimerState> = _state.asStateFlow()

    private val _blockedPackages = MutableStateFlow<Set<String>>(emptySet())
    val blockedPackages: StateFlow<Set<String>> = _blockedPackages.asStateFlow()

    fun updateBlockedPackages(packages: Set<String>) {
        _blockedPackages.value = packages
    }

    fun selectSubject(subject: Subject) {
        if (_state.value.isRunning) return
        _state.update { it.copy(selectedSubject = subject) }
    }

    fun selectMode(mode: TimerMode) {
        if (_state.value.isRunning) return
        _state.update {
            it.copy(
                selectedMode = mode,
                remainingSeconds = mode.focusMinutes * 60,
                elapsedSeconds = 0
            )
        }
    }

    fun setStrictMode(enabled: Boolean) {
        if (_state.value.isRunning && _state.value.strictMode && !enabled) return
        _state.update { it.copy(strictMode = enabled) }
    }

    fun updateState(transform: (FocusTimerState) -> FocusTimerState) {
        _state.update(transform)
    }
}
