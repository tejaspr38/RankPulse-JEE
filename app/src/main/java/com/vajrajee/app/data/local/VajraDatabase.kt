package com.vajrajee.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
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

@Database(
    entities = [
        StudySessionEntity::class,
        BacklogItemEntity::class,
        RevisionReminderEntity::class,
        QuizQuestionEntity::class,
        QuoteEntity::class,
        BlockedAppEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class VajraDatabase : RoomDatabase() {
    abstract fun studySessionDao(): StudySessionDao
    abstract fun backlogDao(): BacklogDao
    abstract fun revisionDao(): RevisionDao
    abstract fun quizDao(): QuizDao
    abstract fun quoteDao(): QuoteDao
    abstract fun blockedAppDao(): BlockedAppDao
}
