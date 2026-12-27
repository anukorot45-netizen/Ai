package com.example.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.ai.PreviewPlaceholderAiRepository
import com.example.data.PreferencesRepository
import com.example.data.PrivateGalleryManager
import com.example.data.StoryRepository
import com.example.data.db.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DailyStoryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesRepository(appContext)
                val settings = prefs.settingsFlow.first()
                val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

                // Automatically ensure 2 brand-new daily viral Reel AI prompts are saved
                try {
                    val repo = StoryRepository(
                        AppDatabase.getInstance(appContext).storyDao(),
                        PrivateGalleryManager(appContext)
                    )
                    if (repo.getPromptsForDate(todayKey).size < 2) {
                        val ai = PreviewPlaceholderAiRepository()
                        val newPair = ai.generateTwoDailyViralReelPrompts(
                            todayKey,
                            repo.getAllPromptTitles()
                        )
                        repo.saveDailyReelPrompts(newPair)
                    }
                } catch (_: Exception) {
                    // Continue to notification gracefully
                }

                if (settings.scheduleEnabled && settings.notificationsEnabled) {
                    DailyStoryScheduler.showStoryReadyNotification(
                        context = appContext,
                        title = "2 New Viral Reel AI Prompts Ready!",
                        message = "Tap My Automatic Story AI to view today's 2 trending AI video prompts & generate Hindi stories."
                    )
                    val stamp = SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date())
                    prefs.setLastScheduledRun("Prompts ready • $stamp")
                }
                if (settings.scheduleEnabled) {
                    DailyStoryScheduler.scheduleDaily(
                        appContext,
                        settings.scheduleHour,
                        settings.scheduleMinute
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = PreferencesRepository(appContext).settingsFlow.first()
                if (settings.scheduleEnabled) {
                    DailyStoryScheduler.scheduleDaily(
                        appContext,
                        settings.scheduleHour,
                        settings.scheduleMinute
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
