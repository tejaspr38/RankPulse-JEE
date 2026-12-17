package com.vajrajee.app.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vajrajee.app.data.repository.VajraRepository
import com.vajrajee.app.domain.model.DailySubjectBar
import com.vajrajee.app.domain.model.StatsRange
import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.domain.model.SubjectHours
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

data class StatsUiState(
    val selectedRange: StatsRange = StatsRange.THIS_WEEK,
    val subjectHours: SubjectHours = SubjectHours(),
    val weeklyBars: List<DailySubjectBar> = emptyList(),
    val heatmapHoursByDay: Map<Long, Float> = emptyMap(), // epochDay -> totalHours for 90 days
    val currentStreakDays: Int = 0
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    repository: VajraRepository
) : ViewModel() {

    private val rangeFlow = MutableStateFlow(StatsRange.THIS_WEEK)

    val uiState: StateFlow<StatsUiState> = combine(
        rangeFlow,
        repository.observeAllSessions()
    ) { range, sessions ->
        val today = LocalDate.now()
        val todayEpoch = today.toEpochDay()

        val rangeSessions = when (range) {
            StatsRange.TODAY -> sessions.filter { it.epochDay == todayEpoch }
            StatsRange.THIS_WEEK -> sessions.filter { it.epochDay >= todayEpoch - 6 }
            StatsRange.ALL_TIME -> sessions
        }

        val subjectHours = SubjectHours(
            physicsHours = rangeSessions.filter { it.subject == Subject.PHYSICS }.sumOf { it.durationMinutes } / 60f,
            chemistryHours = rangeSessions.filter { it.subject == Subject.CHEMISTRY }.sumOf { it.durationMinutes } / 60f,
            mathHours = rangeSessions.filter { it.subject == Subject.MATHEMATICS }.sumOf { it.durationMinutes } / 60f
        )

        val byDay = sessions.groupBy { it.epochDay }
        val weeklyBars = (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val epoch = date.toEpochDay()
            val daySessions = byDay[epoch].orEmpty()
            DailySubjectBar(
                dayLabel = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).take(3),
                dateEpochDay = epoch,
                physicsHours = daySessions.filter { it.subject == Subject.PHYSICS }.sumOf { it.durationMinutes } / 60f,
                chemistryHours = daySessions.filter { it.subject == Subject.CHEMISTRY }.sumOf { it.durationMinutes } / 60f,
                mathHours = daySessions.filter { it.subject == Subject.MATHEMATICS }.sumOf { it.durationMinutes } / 60f
            )
        }

        val heatmap = (89 downTo 0).associate { offset ->
            val epoch = todayEpoch - offset
            val mins = byDay[epoch].orEmpty().sumOf { it.durationMinutes }
            epoch to (mins / 60f)
        }

        var streak = 0
        for (offset in 0..89) {
            val hrs = heatmap[todayEpoch - offset] ?: 0f
            if (hrs >= 0.5f) streak++ else if (offset > 0) break
        }

        StatsUiState(
            selectedRange = range,
            subjectHours = subjectHours,
            weeklyBars = weeklyBars,
            heatmapHoursByDay = heatmap,
            currentStreakDays = streak
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )

    fun setRange(range: StatsRange) {
        rangeFlow.value = range
    }
}
