package com.vajrajee.app.ui.screens.focus

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vajrajee.app.data.local.entity.BlockedAppEntity
import com.vajrajee.app.data.preferences.PreferencesRepository
import com.vajrajee.app.data.repository.VajraRepository
import com.vajrajee.app.domain.model.InstalledAppInfo
import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.domain.model.TimerMode
import com.vajrajee.app.service.FocusTimerService
import com.vajrajee.app.service.FocusTimerState
import com.vajrajee.app.service.FocusTimerStateHolder
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FocusUiState(
    val timerState: FocusTimerState = FocusTimerState(),
    val blockedApps: List<BlockedAppEntity> = emptyList(),
    val installedApps: List<InstalledAppInfo> = emptyList()
)

@HiltViewModel
class FocusViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: VajraRepository,
    private val preferencesRepository: PreferencesRepository,
    private val stateHolder: FocusTimerStateHolder
) : ViewModel() {

    private val installedAppsFlow = MutableStateFlow<List<InstalledAppInfo>>(emptyList())

    val uiState: StateFlow<FocusUiState> = combine(
        stateHolder.state,
        repository.observeBlockedApps(),
        installedAppsFlow
    ) { timerState, blockedApps, installed ->
        stateHolder.updateBlockedPackages(blockedApps.filter { it.isBlocked }.map { it.packageName }.toSet())
        val blockedSet = blockedApps.filter { it.isBlocked }.map { it.packageName }.toSet()
        val mergedInstalled = installed.map { it.copy(isBlocked = blockedSet.contains(it.packageName)) }
        FocusUiState(
            timerState = timerState,
            blockedApps = blockedApps,
            installedApps = mergedInstalled
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FocusUiState()
    )

    init {
        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val pm = context.packageManager
            val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
                .filter { app ->
                    (app.flags and ApplicationInfo.FLAG_SYSTEM) == 0 && app.packageName != context.packageName
                }
                .map { app ->
                    InstalledAppInfo(
                        packageName = app.packageName,
                        appName = pm.getApplicationLabel(app).toString(),
                        isBlocked = false
                    )
                }
                .sortedBy { it.appName }
            installedAppsFlow.value = packages
        }
    }

    fun selectSubject(subject: Subject) {
        stateHolder.selectSubject(subject)
        viewModelScope.launch {
            preferencesRepository.setLastSubject(subject)
        }
    }

    fun selectMode(mode: TimerMode) {
        stateHolder.selectMode(mode)
    }

    fun toggleStrictMode(enabled: Boolean) {
        stateHolder.setStrictMode(enabled)
        viewModelScope.launch {
            preferencesRepository.setStrictMode(enabled)
        }
    }

    fun toggleBlockedApp(packageName: String, appName: String, isBlocked: Boolean) {
        if (stateHolder.state.value.isRunning && stateHolder.state.value.strictMode && !isBlocked) {
            return
        }
        viewModelScope.launch {
            repository.toggleBlockedApp(packageName, appName, isBlocked)
        }
    }

    fun startTimer() {
        FocusTimerService.sendAction(context, FocusTimerService.ACTION_START)
    }

    fun pauseTimer() {
        FocusTimerService.sendAction(context, FocusTimerService.ACTION_PAUSE)
    }

    fun resumeTimer() {
        FocusTimerService.sendAction(context, FocusTimerService.ACTION_RESUME)
    }

    fun stopAndSaveTimer() {
        FocusTimerService.sendAction(context, FocusTimerService.ACTION_STOP)
    }
}
