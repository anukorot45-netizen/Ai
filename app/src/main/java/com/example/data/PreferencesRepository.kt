package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "story_ai_preferences")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val SCHEDULE_ENABLED = booleanPreferencesKey("schedule_enabled")
        val SCHEDULE_HOUR = intPreferencesKey("schedule_hour")
        val SCHEDULE_MINUTE = intPreferencesKey("schedule_minute")
        val AUTO_GENERATE = booleanPreferencesKey("auto_generate")
        val AUTO_CREATE_VIDEOS = booleanPreferencesKey("auto_create_videos")
        val NOTIFY_WHEN_READY = booleanPreferencesKey("notify_when_ready")
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val VOICE_NAME = stringPreferencesKey("voice_name")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val BG_MUSIC = booleanPreferencesKey("bg_music")
        val VOICE_NARRATION = booleanPreferencesKey("voice_narration")
        val TRANSITION_STYLE = stringPreferencesKey("transition_style")
        val LAST_SCHEDULED_RUN = stringPreferencesKey("last_scheduled_run")
    }

    val settingsFlow: Flow<SettingsState> = context.dataStore.data.map { prefs ->
        SettingsState(
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            scheduleEnabled = prefs[Keys.SCHEDULE_ENABLED] ?: true,
            scheduleHour = prefs[Keys.SCHEDULE_HOUR] ?: 18,
            scheduleMinute = prefs[Keys.SCHEDULE_MINUTE] ?: 0,
            autoGenerateStories = prefs[Keys.AUTO_GENERATE] ?: true,
            autoCreateVideos = prefs[Keys.AUTO_CREATE_VIDEOS] ?: true,
            notifyWhenReady = prefs[Keys.NOTIFY_WHEN_READY] ?: true,
            language = AppLanguage.entries.firstOrNull { it.code == prefs[Keys.LANGUAGE] }
                ?: AppLanguage.ENGLISH,
            themePreset = AppThemePreset.entries.firstOrNull { it.id == prefs[Keys.THEME_PRESET] }
                ?: AppThemePreset.MIDNIGHT_NEON,
            selectedVoiceName = prefs[Keys.VOICE_NAME] ?: "",
            speechRate = prefs[Keys.SPEECH_RATE] ?: 0.95f,
            includeBackgroundMusic = prefs[Keys.BG_MUSIC] ?: true,
            includeVoiceNarration = prefs[Keys.VOICE_NARRATION] ?: true,
            transitionStyle = TransitionStyle.entries.firstOrNull { it.id == prefs[Keys.TRANSITION_STYLE] }
                ?: TransitionStyle.CROSSFADE,
            lastScheduledRunText = prefs[Keys.LAST_SCHEDULED_RUN] ?: "Not triggered yet"
        )
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setScheduleEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SCHEDULE_ENABLED] = enabled }
    }

    suspend fun setScheduleTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.SCHEDULE_HOUR] = hour
            it[Keys.SCHEDULE_MINUTE] = minute
        }
    }

    suspend fun setAutoGenerateStories(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_GENERATE] = enabled }
    }

    suspend fun setAutoCreateVideos(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_CREATE_VIDEOS] = enabled }
    }

    suspend fun setNotifyWhenReady(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_WHEN_READY] = enabled }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemePreset(preset: AppThemePreset) {
        context.dataStore.edit { it[Keys.THEME_PRESET] = preset.id }
    }

    suspend fun setSelectedVoiceName(voiceName: String) {
        context.dataStore.edit { it[Keys.VOICE_NAME] = voiceName }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.dataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.5f) }
    }

    suspend fun setIncludeBackgroundMusic(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BG_MUSIC] = enabled }
    }

    suspend fun setIncludeVoiceNarration(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOICE_NARRATION] = enabled }
    }

    suspend fun setTransitionStyle(style: TransitionStyle) {
        context.dataStore.edit { it[Keys.TRANSITION_STYLE] = style.id }
    }

    suspend fun setLastScheduledRun(text: String) {
        context.dataStore.edit { it[Keys.LAST_SCHEDULED_RUN] = text }
    }
}
