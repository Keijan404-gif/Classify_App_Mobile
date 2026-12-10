package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.ClassifyThemeOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "student_hub_preferences")

data class StudentPreferences(
    val hasSeenWelcome: Boolean = false,
    val isLoggedIn: Boolean = false,
    val loggedInEmail: String = "",
    val userName: String = "Pelajar",
    val studentClass: String = "",
    val classCashTotal: Long = 0L,
    val themeOption: ClassifyThemeOption = ClassifyThemeOption.PASTEL_LAVENDER_LIGHT,
    val language: AppLanguage = AppLanguage.ID,
    val use24HourFormat: Boolean = true,
    val includeSaturdaySchool: Boolean = false,
    val activeWeekParity: WeekType = WeekType.GANJIL,
    val eveningReminderEnabled: Boolean = true,
    val eveningReminderHour: Int = 19,
    val eveningReminderMinute: Int = 0,
    val taskReminderEnabled: Boolean = true,
    val examReminderEnabled: Boolean = true,
    val cashReminderEnabled: Boolean = true,
    val tomorrowCashPlanAmount: Long = 0L,
    val tomorrowCashPlanDateKey: String = "",
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val HAS_SEEN_WELCOME = booleanPreferencesKey("has_seen_welcome")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val LOGGED_IN_EMAIL = stringPreferencesKey("logged_in_email")
        val USER_NAME = stringPreferencesKey("user_name")
        val STUDENT_CLASS = stringPreferencesKey("student_class")
        val CLASS_CASH_TOTAL = longPreferencesKey("class_cash_total")
        val THEME_OPTION = stringPreferencesKey("classify_theme_option")
        val LANGUAGE = stringPreferencesKey("app_language")
        val USE_24H = booleanPreferencesKey("use_24h")
        val INCLUDE_SAT = booleanPreferencesKey("include_saturday")
        val WEEK_PARITY = stringPreferencesKey("week_parity")
        val EVENING_ENABLED = booleanPreferencesKey("evening_reminder_enabled")
        val EVENING_HOUR = intPreferencesKey("evening_reminder_hour")
        val EVENING_MINUTE = intPreferencesKey("evening_reminder_minute")
        val TASK_REMINDER = booleanPreferencesKey("task_reminder_enabled")
        val EXAM_REMINDER = booleanPreferencesKey("exam_reminder_enabled")
        val CASH_REMINDER = booleanPreferencesKey("cash_reminder_enabled")
        val TOMORROW_CASH_AMOUNT = longPreferencesKey("tomorrow_cash_plan_amount")
        val TOMORROW_CASH_DATE = stringPreferencesKey("tomorrow_cash_plan_date")
    }

    val preferences: Flow<StudentPreferences> = context.dataStore.data.map { prefs ->
        val rawParity = prefs[Keys.WEEK_PARITY] ?: WeekType.GANJIL.name
        val parity = if (rawParity == WeekType.GENAP.name) WeekType.GENAP else WeekType.GANJIL
        val lang = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.ID.name)
        val defaultName = if (lang == AppLanguage.EN) "Student" else "Pelajar"
        StudentPreferences(
            hasSeenWelcome = prefs[Keys.HAS_SEEN_WELCOME] ?: false,
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            loggedInEmail = prefs[Keys.LOGGED_IN_EMAIL] ?: "",
            userName = prefs[Keys.USER_NAME]?.takeIf { it.isNotBlank() } ?: defaultName,
            studentClass = prefs[Keys.STUDENT_CLASS] ?: "",
            classCashTotal = prefs[Keys.CLASS_CASH_TOTAL] ?: 0L,
            themeOption = ClassifyThemeOption.fromName(
                prefs[Keys.THEME_OPTION] ?: ClassifyThemeOption.PASTEL_LAVENDER_LIGHT.name
            ),
            language = lang,
            use24HourFormat = prefs[Keys.USE_24H] ?: true,
            includeSaturdaySchool = prefs[Keys.INCLUDE_SAT] ?: false,
            activeWeekParity = parity,
            eveningReminderEnabled = prefs[Keys.EVENING_ENABLED] ?: true,
            eveningReminderHour = prefs[Keys.EVENING_HOUR] ?: 19,
            eveningReminderMinute = prefs[Keys.EVENING_MINUTE] ?: 0,
            taskReminderEnabled = prefs[Keys.TASK_REMINDER] ?: true,
            examReminderEnabled = prefs[Keys.EXAM_REMINDER] ?: true,
            cashReminderEnabled = prefs[Keys.CASH_REMINDER] ?: true,
            tomorrowCashPlanAmount = prefs[Keys.TOMORROW_CASH_AMOUNT] ?: 0L,
            tomorrowCashPlanDateKey = prefs[Keys.TOMORROW_CASH_DATE] ?: "",
        )
    }

    suspend fun setHasSeenWelcome(seen: Boolean) {
        context.dataStore.edit { it[Keys.HAS_SEEN_WELCOME] = seen }
    }

    suspend fun setLoggedInSession(firstName: String, studentClass: String, email: String, classCashTotal: Long = 0L) {
        context.dataStore.edit {
            it[Keys.HAS_SEEN_WELCOME] = true
            it[Keys.IS_LOGGED_IN] = true
            it[Keys.USER_NAME] = firstName.trim().ifEmpty { "Pelajar" }
            it[Keys.STUDENT_CLASS] = studentClass.trim()
            it[Keys.LOGGED_IN_EMAIL] = email.trim()
            it[Keys.CLASS_CASH_TOTAL] = classCashTotal.coerceAtLeast(0L)
        }
    }

    suspend fun logout() {
        context.dataStore.edit {
            it[Keys.IS_LOGGED_IN] = false
            it[Keys.CLASS_CASH_TOTAL] = 0L
        }
    }

    suspend fun clearSessionOnDeleteAccount() {
        context.dataStore.edit {
            it[Keys.IS_LOGGED_IN] = false
            it[Keys.HAS_SEEN_WELCOME] = false
            it[Keys.LOGGED_IN_EMAIL] = ""
            it.remove(Keys.USER_NAME)
            it.remove(Keys.STUDENT_CLASS)
            it.remove(Keys.CLASS_CASH_TOTAL)
            it.remove(Keys.TOMORROW_CASH_AMOUNT)
            it.remove(Keys.TOMORROW_CASH_DATE)
        }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim().ifEmpty { "Pelajar" } }
    }

    suspend fun setThemeOption(option: ClassifyThemeOption) {
        context.dataStore.edit { it[Keys.THEME_OPTION] = option.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setUse24HourFormat(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_24H] = enabled }
    }

    suspend fun setIncludeSaturdaySchool(enabled: Boolean) {
        context.dataStore.edit { it[Keys.INCLUDE_SAT] = enabled }
    }

    suspend fun setWeekParity(parity: WeekType) {
        context.dataStore.edit { it[Keys.WEEK_PARITY] = parity.name }
    }

    suspend fun setEveningReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.EVENING_ENABLED] = enabled
            it[Keys.EVENING_HOUR] = hour.coerceIn(0, 23)
            it[Keys.EVENING_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setAlertToggles(task: Boolean, exam: Boolean, cash: Boolean) {
        context.dataStore.edit {
            it[Keys.TASK_REMINDER] = task
            it[Keys.EXAM_REMINDER] = exam
            it[Keys.CASH_REMINDER] = cash
        }
    }

    suspend fun setTomorrowCashPlan(amount: Long, dateKey: String) {
        context.dataStore.edit {
            it[Keys.TOMORROW_CASH_AMOUNT] = amount.coerceAtLeast(0L)
            it[Keys.TOMORROW_CASH_DATE] = dateKey
        }
    }

    suspend fun setClassCashTotal(amount: Long) {
        context.dataStore.edit { it[Keys.CLASS_CASH_TOTAL] = amount.coerceAtLeast(0L) }
    }
}
