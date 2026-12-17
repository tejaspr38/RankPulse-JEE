package com.vajrajee.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.vajrajee.app.data.local.entity.BacklogItemEntity
import com.vajrajee.app.data.local.entity.BlockedAppEntity
import com.vajrajee.app.data.local.entity.QuizQuestionEntity
import com.vajrajee.app.data.local.entity.QuoteEntity
import com.vajrajee.app.data.local.entity.RevisionReminderEntity
import com.vajrajee.app.data.local.entity.StudySessionEntity
import com.vajrajee.app.domain.model.BacklogStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {
    @Query("SELECT * FROM study_sessions ORDER BY completedAtMillis DESC")
    fun observeAllSessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE epochDay = :epochDay")
    fun observeSessionsForDay(epochDay: Long): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE epochDay >= :startEpochDay ORDER BY epochDay ASC")
    fun observeSessionsSince(startEpochDay: Long): Flow<List<StudySessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<StudySessionEntity>)
}

@Dao
interface BacklogDao {
    @Query("SELECT * FROM backlog_items ORDER BY targetEpochDay ASC, priority ASC")
    fun observeAllBacklogs(): Flow<List<BacklogItemEntity>>

    @Query("SELECT * FROM backlog_items WHERE status != :masteredStatus ORDER BY targetEpochDay ASC LIMIT 6")
    fun observeDueBacklogs(masteredStatus: BacklogStatus = BacklogStatus.MASTERED): Flow<List<BacklogItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBacklog(item: BacklogItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<BacklogItemEntity>)

    @Update
    suspend fun updateBacklog(item: BacklogItemEntity)

    @Query("DELETE FROM backlog_items WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface RevisionDao {
    @Query("SELECT * FROM revision_reminders WHERE isDone = 0 ORDER BY dueEpochDay ASC")
    fun observePendingRevisions(): Flow<List<RevisionReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reminders: List<RevisionReminderEntity>)

    @Query("UPDATE revision_reminders SET isDone = 1 WHERE id = :id")
    suspend fun markRevisionDone(id: Long)

    @Query("DELETE FROM revision_reminders WHERE backlogId = :backlogId")
    suspend fun deleteForBacklog(backlogId: Long)
}

@Dao
interface QuizDao {
    @Query("SELECT * FROM quiz_questions ORDER BY id ASC")
    fun observeAllQuestions(): Flow<List<QuizQuestionEntity>>

    @Query("SELECT * FROM quiz_questions WHERE isMistake = 1 ORDER BY lastAttemptedMillis DESC")
    fun observeMistakes(): Flow<List<QuizQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuizQuestionEntity>)

    @Query("UPDATE quiz_questions SET isMistake = :isMistake, lastAttemptedMillis = :timestamp WHERE id = :id")
    suspend fun updateMistakeFlag(id: Long, isMistake: Boolean, timestamp: Long)
}

@Dao
interface QuoteDao {
    @Query("SELECT * FROM quotes ORDER BY id ASC")
    fun observeAllQuotes(): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes ORDER BY id ASC")
    suspend fun getAllQuotesOnce(): List<QuoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(quotes: List<QuoteEntity>)
}

@Dao
interface BlockedAppDao {
    @Query("SELECT * FROM blocked_apps ORDER BY appName ASC")
    fun observeBlockedApps(): Flow<List<BlockedAppEntity>>

    @Query("SELECT packageName FROM blocked_apps WHERE isBlocked = 1")
    suspend fun getBlockedPackageNamesOnce(): List<String>

    @Query("SELECT packageName FROM blocked_apps WHERE isBlocked = 1")
    fun observeBlockedPackageNames(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBlockedApp(app: BlockedAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(apps: List<BlockedAppEntity>)

    @Query("DELETE FROM blocked_apps WHERE packageName = :packageName")
    suspend fun removeApp(packageName: String)
}
