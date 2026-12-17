package com.vajrajee.app.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vajrajee.app.data.local.entity.BacklogItemEntity
import com.vajrajee.app.data.local.entity.QuoteEntity
import com.vajrajee.app.data.preferences.PreferencesRepository
import com.vajrajee.app.data.repository.VajraRepository
import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.domain.model.SubjectHours
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

data class TodayUiState(
    val greeting: String = "Good Morning, Aspirant",
    val daysToJeeMain: Long = 42,
    val daysToJeeAdvanced: Long = 148,
    val jeeMainEpochDay: Long = LocalDate.now().plusDays(42).toEpochDay(),
    val jeeAdvancedEpochDay: Long = LocalDate.now().plusDays(148).toEpochDay(),
    val dailyQuote: QuoteEntity? = null,
    val todaySubjectHours: SubjectHours = SubjectHours(),
    val dailyGoalHours: Float = 8.0f,
    val lastSubject: Subject = Subject.PHYSICS,
    val dueBacklogs: List<BacklogItemEntity> = emptyList(),
    val mistakeCount: Int = 0
)

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val repository: VajraRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<TodayUiState> = combine(
        preferencesRepository.preferencesFlow,
        repository.observeTodaySessions(),
        repository.observeAllQuotes(),
        repository.observeDueBacklogs(),
        repository.observeMistakeQuestions()
    ) { prefs, todaySessions, quotes, dueBacklogs, mistakes ->
        val todayEpoch = LocalDate.now().toEpochDay()
        val phyMins = todaySessions.filter { it.subject == Subject.PHYSICS }.sumOf { it.durationMinutes }
        val chemMins = todaySessions.filter { it.subject == Subject.CHEMISTRY }.sumOf { it.durationMinutes }
        val mathMins = todaySessions.filter { it.subject == Subject.MATHEMATICS }.sumOf { it.durationMinutes }

        val quote = if (quotes.isNotEmpty()) {
            quotes[(todayEpoch % quotes.size).toInt()]
        } else null

        val hour = LocalTime.now().hour
        val timeGreeting = when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }

        TodayUiState(
            greeting = "$timeGreeting, ${prefs.aspirantName}",
            daysToJeeMain = (prefs.jeeMainEpochDay - todayEpoch).coerceAtLeast(0),
            daysToJeeAdvanced = (prefs.jeeAdvancedEpochDay - todayEpoch).coerceAtLeast(0),
            jeeMainEpochDay = prefs.jeeMainEpochDay,
            jeeAdvancedEpochDay = prefs.jeeAdvancedEpochDay,
            dailyQuote = quote,
            todaySubjectHours = SubjectHours(
                physicsHours = phyMins / 60f,
                chemistryHours = chemMins / 60f,
                mathHours = mathMins / 60f
            ),
            dailyGoalHours = prefs.dailyGoalHours,
            lastSubject = prefs.lastSubject,
            dueBacklogs = dueBacklogs,
            mistakeCount = mistakes.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState()
    )

    fun updateTargetDates(mainDaysFromNow: Long, advDaysFromNow: Long) {
        val today = LocalDate.now().toEpochDay()
        viewModelScope.launch {
            preferencesRepository.setTargetDates(
                mainEpochDay = today + mainDaysFromNow.coerceAtLeast(1),
                advEpochDay = today + advDaysFromNow.coerceAtLeast(1)
            )
        }
    }

    fun updateDailyGoal(hours: Float) {
        viewModelScope.launch {
            preferencesRepository.setDailyGoalHours(hours)
        }
    }
}
