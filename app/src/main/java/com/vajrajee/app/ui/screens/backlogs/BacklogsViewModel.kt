package com.vajrajee.app.ui.screens.backlogs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vajrajee.app.data.local.entity.BacklogItemEntity
import com.vajrajee.app.data.local.entity.RevisionReminderEntity
import com.vajrajee.app.data.repository.VajraRepository
import com.vajrajee.app.domain.model.BacklogStatus
import com.vajrajee.app.domain.model.Priority
import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.domain.model.TaskType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class BacklogsUiState(
    val selectedSubject: Subject? = null, // null = All
    val selectedStatus: BacklogStatus? = null, // null = All
    val items: List<BacklogItemEntity> = emptyList(),
    val pendingRevisions: List<RevisionReminderEntity> = emptyList()
)

@HiltViewModel
class BacklogsViewModel @Inject constructor(
    private val repository: VajraRepository
) : ViewModel() {

    private val subjectFilter = MutableStateFlow<Subject?>(null)
    private val statusFilter = MutableStateFlow<BacklogStatus?>(null)

    val uiState: StateFlow<BacklogsUiState> = combine(
        subjectFilter,
        statusFilter,
        repository.observeAllBacklogs(),
        repository.observePendingRevisions()
    ) { subject, status, allItems, revisions ->
        val filtered = allItems.filter { item ->
            (subject == null || item.subject == subject) &&
                (status == null || item.status == status)
        }
        BacklogsUiState(
            selectedSubject = subject,
            selectedStatus = status,
            items = filtered,
            pendingRevisions = revisions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BacklogsUiState()
    )

    fun setSubjectFilter(subject: Subject?) {
        subjectFilter.value = subject
    }

    fun setStatusFilter(status: BacklogStatus?) {
        statusFilter.value = status
    }

    fun cycleOrSetStatus(item: BacklogItemEntity, newStatus: BacklogStatus) {
        viewModelScope.launch {
            repository.updateBacklogStatus(item, newStatus)
        }
    }

    fun addBacklog(
        subject: Subject,
        chapterName: String,
        taskType: TaskType,
        priority: Priority,
        daysFromToday: Long,
        estimatedHours: Float
    ) {
        if (chapterName.isBlank()) return
        viewModelScope.launch {
            repository.addBacklog(
                subject = subject,
                chapterName = chapterName,
                taskType = taskType,
                priority = priority,
                targetEpochDay = LocalDate.now().toEpochDay() + daysFromToday,
                estimatedHours = estimatedHours
            )
        }
    }

    fun deleteBacklog(id: Long) {
        viewModelScope.launch {
            repository.deleteBacklog(id)
        }
    }

    fun markRevisionDone(id: Long) {
        viewModelScope.launch {
            repository.markRevisionDone(id)
        }
    }
}
