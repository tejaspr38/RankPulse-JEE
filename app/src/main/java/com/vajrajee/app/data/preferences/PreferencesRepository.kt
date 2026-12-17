package com.vajrajee.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vajrajee.app.domain.model.Subject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "vajra_prefs")

data class UserPreferences(
    val dailyGoalHours: Float = 8.0f,
    val jeeMainEpochDay: Long = LocalDate.now().plusDays(42).toEpochDay(),
    val jeeAdvancedEpochDay: Long = LocalDate.now().plusDays(148).toEpochDay(),
    val lastSubject: Subject = Subject.PHYSICS,
    val strictModeEnabled: Boolean = false,
    val aspirantName: String = "Aspirant"
)

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val DAILY_GOAL_HOURS = floatPreferencesKey("daily_goal_hours")
        val JEE_MAIN_EPOCH_DAY = longPreferencesKey("jee_main_epoch_day")
        val JEE_ADV_EPOCH_DAY = longPreferencesKey("jee_adv_epoch_day")
        val LAST_SUBJECT = stringPreferencesKey("last_subject")
        val STRICT_MODE = booleanPreferencesKey("strict_mode")
        val ASPIRANT_NAME = stringPreferencesKey("aspirant_name")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val defaultMain = LocalDate.now().plusDays(42).toEpochDay()
        val defaultAdv = LocalDate.now().plusDays(148).toEpochDay()
        UserPreferences(
            dailyGoalHours = prefs[Keys.DAILY_GOAL_HOURS] ?: 8.0f,
            jeeMainEpochDay = prefs[Keys.JEE_MAIN_EPOCH_DAY] ?: defaultMain,
            jeeAdvancedEpochDay = prefs[Keys.JEE_ADV_EPOCH_DAY] ?: defaultAdv,
            lastSubject = runCatching {
                Subject.valueOf(prefs[Keys.LAST_SUBJECT] ?: Subject.PHYSICS.name)
            }.getOrDefault(Subject.PHYSICS),
            strictModeEnabled = prefs[Keys.STRICT_MODE] ?: false,
            aspirantName = prefs[Keys.ASPIRANT_NAME] ?: "Aspirant"
        )
    }

    suspend fun setDailyGoalHours(hours: Float) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_HOURS] = hours.coerceIn(1f, 16f) }
    }

    suspend fun setTargetDates(mainEpochDay: Long, advEpochDay: Long) {
        context.dataStore.edit {
            it[Keys.JEE_MAIN_EPOCH_DAY] = mainEpochDay
            it[Keys.JEE_ADV_EPOCH_DAY] = advEpochDay
        }
    }

    suspend fun setLastSubject(subject: Subject) {
        context.dataStore.edit { it[Keys.LAST_SUBJECT] = subject.name }
    }

    suspend fun setStrictMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.STRICT_MODE] = enabled }
    }
}
