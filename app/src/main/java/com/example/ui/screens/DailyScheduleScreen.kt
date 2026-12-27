package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.SettingsState
import com.example.schedule.DailyStoryScheduler
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.BottomSafeSpacer
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.StoryTopBar
import com.example.ui.theme.GalleryGreenEnd
import com.example.ui.theme.GalleryGreenStart
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.LocalStoryAiPalette
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftMutedLavender
import com.example.ui.theme.SuccessGreenBright
import com.example.ui.theme.VividPurple

@Composable
fun DailyScheduleScreen(
    settings: SettingsState,
    onBack: () -> Unit,
    onToggleSchedule: (Boolean) -> Unit,
    onChangeTime: (hour: Int, minute: Int) -> Unit,
    onToggleAutoStories: (Boolean) -> Unit,
    onToggleAutoVideos: (Boolean) -> Unit,
    onToggleNotifyWhenReady: (Boolean) -> Unit,
    onTestNotification: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalStoryAiPalette.current
    val formatted = DailyStoryScheduler.formatTime(settings.scheduleHour, settings.scheduleMinute)

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onTestNotification()
    }

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            StoryTopBar(title = "Daily Schedule", onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Featured 6:00 PM clock card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF3B0764), palette.cardBg)
                            )
                        )
                        .border(1.5.dp, palette.neonGlow.copy(alpha = 0.7f), RoundedCornerShape(26.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Daily Schedule",
                            tint = Color.White,
                            modifier = Modifier.size(60.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = formatted,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = GoldCrown
                        )
                        Text(
                            text = if (settings.scheduleEnabled) "Every Day • Active" else "Schedule Paused",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Last run: ${settings.lastScheduledRunText}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftMutedLavender
                        )
                    }
                }

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ScheduleToggleRow(
                            title = "Daily Reminder Enabled",
                            subtitle = "Alarm schedules daily at $formatted",
                            checked = settings.scheduleEnabled,
                            onCheckedChange = onToggleSchedule,
                            testTag = "schedule_master_switch"
                        )
                        ScheduleToggleRow(
                            title = "Prepare 2 Stories Daily",
                            subtitle = "Targets 2 Hindi stories per day when opened",
                            checked = settings.autoGenerateStories,
                            onCheckedChange = onToggleAutoStories,
                            testTag = "schedule_auto_stories_switch"
                        )
                        ScheduleToggleRow(
                            title = "Auto-Ready Shorts Mode",
                            subtitle = "Keep 9:16 template ready after scenes save",
                            checked = settings.autoCreateVideos,
                            onCheckedChange = onToggleAutoVideos,
                            testTag = "schedule_auto_videos_switch"
                        )
                        ScheduleToggleRow(
                            title = "Notify Me When Ready",
                            subtitle = "Send local notification alert",
                            checked = settings.notifyWhenReady,
                            onCheckedChange = onToggleNotifyWhenReady,
                            testTag = "schedule_notify_switch"
                        )
                    }
                }

                NeonGradientButton(
                    text = "Change Time",
                    icon = Icons.Rounded.Schedule,
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, hourOfDay, minute ->
                                onChangeTime(hourOfDay, minute)
                            },
                            settings.scheduleHour,
                            settings.scheduleMinute,
                            false
                        ).show()
                    },
                    startColor = VividPurple,
                    endColor = NeonPurple,
                    height = 56.dp,
                    testTag = "change_schedule_time_button"
                )

                NeonGradientButton(
                    text = "Test Notification Now",
                    icon = Icons.Rounded.NotificationsActive,
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) onTestNotification()
                            else notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onTestNotification()
                        }
                    },
                    startColor = GalleryGreenStart,
                    endColor = GalleryGreenEnd,
                    height = 50.dp,
                    testTag = "test_notification_button"
                )

                BottomSafeSpacer()
            }
        }
    }
}

@Composable
private fun ScheduleToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = if (checked) SuccessGreenBright else SoftMutedLavender.copy(alpha = 0.4f),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = SoftMutedLavender)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = VividPurple),
            modifier = Modifier.testTag(testTag)
        )
    }
}
