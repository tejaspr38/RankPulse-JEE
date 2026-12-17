package com.vajrajee.app.ui.screens.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vajrajee.app.data.local.entity.QuizQuestionEntity
import com.vajrajee.app.data.repository.VajraRepository
import com.vajrajee.app.domain.model.Subject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizSessionState(
    val filterMistakesOnly: Boolean = false,
    val filterSubject: Subject? = null,
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isSubmitted: Boolean = false,
    val questionElapsedSeconds: Int = 0,
    val totalScore: Int = 0, // +4 / -1
    val attemptedCount: Int = 0,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0
)

data class QuizUiState(
    val questions: List<QuizQuestionEntity> = emptyList(),
    val mistakeCount: Int = 0,
    val session: QuizSessionState = QuizSessionState()
) {
    val currentQuestion: QuizQuestionEntity?
        get() = questions.getOrNull(session.currentIndex)
}

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val repository: VajraRepository
) : ViewModel() {

    private val sessionState = MutableStateFlow(QuizSessionState())

    val uiState: StateFlow<QuizUiState> = combine(
        repository.observeAllQuizQuestions(),
        sessionState
    ) { allQuestions, session ->
        val filtered = allQuestions.filter { q ->
            (!session.filterMistakesOnly || q.isMistake) &&
                (session.filterSubject == null || q.subject == session.filterSubject)
        }
        val safeIndex = if (filtered.isEmpty()) 0 else session.currentIndex.coerceIn(0, filtered.lastIndex)
        QuizUiState(
            questions = filtered,
            mistakeCount = allQuestions.count { it.isMistake },
            session = session.copy(currentIndex = safeIndex)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = QuizUiState()
    )

    init {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = sessionState.value
                if (!current.isSubmitted && uiState.value.questions.isNotEmpty()) {
                    sessionState.update { it.copy(questionElapsedSeconds = it.questionElapsedSeconds + 1) }
                }
            }
        }
    }

    fun toggleMistakeFilter(mistakesOnly: Boolean) {
        sessionState.update {
            it.copy(
                filterMistakesOnly = mistakesOnly,
                currentIndex = 0,
                selectedOptionIndex = null,
                isSubmitted = false,
                questionElapsedSeconds = 0
            )
        }
    }

    fun setSubjectFilter(subject: Subject?) {
        sessionState.update {
            it.copy(
                filterSubject = subject,
                currentIndex = 0,
                selectedOptionIndex = null,
                isSubmitted = false,
                questionElapsedSeconds = 0
            )
        }
    }

    fun selectOption(index: Int) {
        if (sessionState.value.isSubmitted) return
        sessionState.update { it.copy(selectedOptionIndex = index) }
    }

    fun submitAnswer() {
        val question = uiState.value.currentQuestion ?: return
        val selected = sessionState.value.selectedOptionIndex ?: return
        if (sessionState.value.isSubmitted) return

        val isCorrect = selected == question.correctOptionIndex
        val delta = if (isCorrect) 4 else -1

        sessionState.update {
            it.copy(
                isSubmitted = true,
                totalScore = it.totalScore + delta,
                attemptedCount = it.attemptedCount + 1,
                correctCount = it.correctCount + if (isCorrect) 1 else 0,
                incorrectCount = it.incorrectCount + if (!isCorrect) 1 else 0
            )
        }

        viewModelScope.launch {
            repository.recordQuizAttempt(question.id, isCorrect)
        }
    }

    fun nextQuestion() {
        val total = uiState.value.questions.size
        if (total == 0) return
        sessionState.update {
            it.copy(
                currentIndex = (it.currentIndex + 1) % total,
                selectedOptionIndex = null,
                isSubmitted = false,
                questionElapsedSeconds = 0
            )
        }
    }
}
