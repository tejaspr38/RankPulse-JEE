package com.vajrajee.app.data.repository

import com.vajrajee.app.data.local.SeedData
import com.vajrajee.app.data.local.dao.BacklogDao
import com.vajrajee.app.data.local.dao.BlockedAppDao
import com.vajrajee.app.data.local.dao.QuizDao
import com.vajrajee.app.data.local.dao.QuoteDao
import com.vajrajee.app.data.local.dao.RevisionDao
import com.vajrajee.app.data.local.dao.StudySessionDao
import com.vajrajee.app.data.local.entity.BacklogItemEntity
import com.vajrajee.app.data.local.entity.BlockedAppEntity
import com.vajrajee.app.data.local.entity.QuizQuestionEntity
import com.vajrajee.app.data.local.entity.QuoteEntity
import com.vajrajee.app.data.local.entity.RevisionReminderEntity
import com.vajrajee.app.data.local.entity.StudySessionEntity
import com.vajrajee.app.domain.model.BacklogStatus
import com.vajrajee.app.domain.model.Priority
import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.domain.model.TaskType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VajraRepository @Inject constructor(
    private val studySessionDao: StudySessionDao,
    private val backlogDao: BacklogDao,
    private val revisionDao: RevisionDao,
    private val quizDao: QuizDao,
    private val quoteDao: QuoteDao,
    private val blockedAppDao: BlockedAppDao
) {
    fun observeAllSessions(): Flow<List<StudySessionEntity>> = studySessionDao.observeAllSessions()

    fun observeTodaySessions(): Flow<List<StudySessionEntity>> =
        studySessionDao.observeSessionsForDay(LocalDate.now().toEpochDay())

    fun observeAllBacklogs(): Flow<List<BacklogItemEntity>> = backlogDao.observeAllBacklogs()

    fun observeDueBacklogs(): Flow<List<BacklogItemEntity>> = backlogDao.observeDueBacklogs()

    fun observePendingRevisions(): Flow<List<RevisionReminderEntity>> = revisionDao.observePendingRevisions()

    fun observeAllQuizQuestions(): Flow<List<QuizQuestionEntity>> = quizDao.observeAllQuestions()

    fun observeMistakeQuestions(): Flow<List<QuizQuestionEntity>> = quizDao.observeMistakes()

    fun observeAllQuotes(): Flow<List<QuoteEntity>> = quoteDao.observeAllQuotes()

    fun observeBlockedApps(): Flow<List<BlockedAppEntity>> = blockedAppDao.observeBlockedApps()

    suspend fun logStudySession(subject: Subject, durationMinutes: Int, modeName: String) {
        if (durationMinutes <= 0) return
        val now = System.currentTimeMillis()
        studySessionDao.insertSession(
            StudySessionEntity(
                subject = subject,
                durationMinutes = durationMinutes,
                modeName = modeName,
                completedAtMillis = now,
                epochDay = LocalDate.now().toEpochDay()
            )
        )
    }

    suspend fun addBacklog(
        subject: Subject,
        chapterName: String,
        taskType: TaskType,
        priority: Priority,
        targetEpochDay: Long,
        estimatedHours: Float
    ) {
        backlogDao.insertBacklog(
            BacklogItemEntity(
                subject = subject,
                chapterName = chapterName.trim(),
                taskType = taskType,
                priority = priority,
                status = BacklogStatus.PENDING,
                targetEpochDay = targetEpochDay,
                estimatedHours = estimatedHours
            )
        )
    }

    suspend fun updateBacklogStatus(item: BacklogItemEntity, newStatus: BacklogStatus) {
        val now = System.currentTimeMillis()
        val updated = item.copy(
            status = newStatus,
            completedAtMillis = if (newStatus == BacklogStatus.MASTERED) now else null
        )
        backlogDao.updateBacklog(updated)

        if (newStatus == BacklogStatus.MASTERED && item.status != BacklogStatus.MASTERED) {
            val today = LocalDate.now().toEpochDay()
            val reminders = listOf(1, 7, 21).map { offset ->
                RevisionReminderEntity(
                    backlogId = item.id,
                    chapterName = item.chapterName,
                    subject = item.subject,
                    offsetDays = offset,
                    dueEpochDay = today + offset
                )
            }
            revisionDao.insertAll(reminders)
        } else if (newStatus != BacklogStatus.MASTERED && item.status == BacklogStatus.MASTERED) {
            revisionDao.deleteForBacklog(item.id)
        }
    }

    suspend fun deleteBacklog(id: Long) = backlogDao.deleteById(id)

    suspend fun markRevisionDone(id: Long) = revisionDao.markRevisionDone(id)

    suspend fun recordQuizAttempt(questionId: Long, isCorrect: Boolean) {
        quizDao.updateMistakeFlag(
            id = questionId,
            isMistake = !isCorrect,
            timestamp = System.currentTimeMillis()
        )
    }

    suspend fun toggleBlockedApp(packageName: String, appName: String, isBlocked: Boolean) {
        blockedAppDao.upsertBlockedApp(
            BlockedAppEntity(packageName = packageName, appName = appName, isBlocked = isBlocked)
        )
    }

    suspend fun seedDatabaseIfNeeded() {
        if (quoteDao.getAllQuotesOnce().isEmpty()) {
            val today = LocalDate.now().toEpochDay()
            quoteDao.insertAll(SeedData.quotes())
            backlogDao.insertAll(SeedData.backlogs(today))
            quizDao.insertAll(SeedData.starterQuizQuestions())
            blockedAppDao.insertAll(SeedData.defaultBlockedApps())
            studySessionDao.insertAll(SeedData.starterStudySessions(today))
        }
    }
}
