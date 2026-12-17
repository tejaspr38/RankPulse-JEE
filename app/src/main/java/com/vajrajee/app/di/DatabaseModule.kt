package com.vajrajee.app.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.vajrajee.app.data.local.VajraDatabase
import com.vajrajee.app.data.local.dao.BacklogDao
import com.vajrajee.app.data.local.dao.BlockedAppDao
import com.vajrajee.app.data.local.dao.QuizDao
import com.vajrajee.app.data.local.dao.QuoteDao
import com.vajrajee.app.data.local.dao.RevisionDao
import com.vajrajee.app.data.local.dao.StudySessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideVajraDatabase(
        @ApplicationContext context: Context
    ): VajraDatabase {
        return Room.databaseBuilder(
            context,
            VajraDatabase::class.java,
            "vajra_jee.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides fun provideStudySessionDao(db: VajraDatabase): StudySessionDao = db.studySessionDao()
    @Provides fun provideBacklogDao(db: VajraDatabase): BacklogDao = db.backlogDao()
    @Provides fun provideRevisionDao(db: VajraDatabase): RevisionDao = db.revisionDao()
    @Provides fun provideQuizDao(db: VajraDatabase): QuizDao = db.quizDao()
    @Provides fun provideQuoteDao(db: VajraDatabase): QuoteDao = db.quoteDao()
    @Provides fun provideBlockedAppDao(db: VajraDatabase): BlockedAppDao = db.blockedAppDao()
}
