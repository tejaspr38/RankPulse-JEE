package com.vajrajee.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.vajrajee.app.domain.model.BacklogStatus
import com.vajrajee.app.domain.model.Priority
import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.domain.model.TaskType

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: Subject,
    val durationMinutes: Int,
    val modeName: String,
    val completedAtMillis: Long,
    val epochDay: Long
)

@Entity(tableName = "backlog_items")
data class BacklogItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: Subject,
    val chapterName: String,
    val taskType: TaskType,
    val priority: Priority,
    val status: BacklogStatus,
    val targetEpochDay: Long,
    val estimatedHours: Float,
    val completedAtMillis: Long? = null
)

@Entity(
    tableName = "revision_reminders",
    foreignKeys = [
        ForeignKey(
            entity = BacklogItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["backlogId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("backlogId")]
)
data class RevisionReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val backlogId: Long,
    val chapterName: String,
    val subject: Subject,
    val offsetDays: Int, // 1, 7, or 21
    val dueEpochDay: Long,
    val isDone: Boolean = false
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: Subject,
    val topic: String,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOptionIndex: Int, // 0..3
    val explanation: String,
    val isMistake: Boolean = false,
    val lastAttemptedMillis: Long? = null
)

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val author: String
)

@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val isBlocked: Boolean = true
)
