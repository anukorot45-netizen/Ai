package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.AppThemePreset
import com.example.data.SettingsState
import com.example.tts.VoiceOption
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.BottomSafeSpacer
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.PreviewModeNoticeBanner
import com.example.ui.components.StoryTopBar
import com.example.ui.components.formatFileSize
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GalleryGreenEnd
import com.example.ui.theme.GalleryGreenStart
import com.example.ui.theme.LocalStoryAiPalette
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftMutedLavender
import com.example.ui.theme.VividPurple

@Composable
fun SettingsScreen(
    settings: SettingsState,
    availableVoices: List<VoiceOption>,
    isHindiAvailable: Boolean,
    storageBytes: Long,
    imagesCount: Int,
    videosCount: Int,
    onBack: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppThemePreset) -> Unit,
    onSelectVoice: (String) -> Unit,
    onSpeechRateChange: (Float) -> Unit,
    onTestHindiVoice: () -> Unit,
    onOpenGallery: () -> Unit,
    onClearAllGallery: () -> Unit,
    onOpenHelpAbout: () -> Unit
) {
    val palette = LocalStoryAiPalette.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showVoiceDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            StoryTopBar(title = "Settings", onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PreviewModeNoticeBanner(
                    text = "AI Service Status: Offline Preview Mode. Enable Firebase AI Logic to unlock live Gemini story & image generation (no API key needed)."
                )

                // Core Toggles
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        SettingSwitchItem(
                            icon = Icons.Rounded.Notifications,
                            title = "Notifications",
                            subtitle = "Daily 6:00 PM story reminder & video alerts",
                            checked = settings.notificationsEnabled,
                            onCheckedChange = onToggleNotifications,
                            testTag = "settings_notifications_switch"
                        )
                        SettingSwitchItem(
                            icon = Icons.Rounded.CloudOff,
                            title = "Auto Upload (Locked OFF)",
                            subtitle = "Always asks: क्या अब Video Upload कर दूँ?",
                            checked = false,
                            enabled = false,
                            onCheckedChange = {},
                            testTag = "settings_auto_upload_switch"
                        )
                        SettingNavItem(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "AI Engine Mode",
                            value = "Preview Mode (Firebase Req.)",
                            onClick = onOpenHelpAbout,
                            testTag = "settings_ai_mode_row"
                        )
                    }
                }

                // Language & Theme
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        SettingNavItem(
                            icon = Icons.Rounded.Language,
                            title = "Language",
                            value = settings.language.displayName,
                            onClick = { showLanguageDialog = true },
                            testTag = "settings_language_row"
                        )
                        SettingNavItem(
                            icon = Icons.Rounded.DarkMode,
                            title = "Theme",
                            value = settings.themePreset.label,
                            onClick = { showThemeDialog = true },
                            testTag = "settings_theme_row"
                        )
                    }
                }

                // Hindi Voice Selection & Speed
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SettingNavItem(
                            icon = Icons.Rounded.RecordVoiceOver,
                            title = "Hindi Voice Selection",
                            value = if (settings.selectedVoiceName.isBlank()) {
                                if (isHindiAvailable) "Default Hindi (hi-IN)" else "No Hindi Pack"
                            } else {
                                availableVoices.firstOrNull { it.name == settings.selectedVoiceName }?.displayLabel
                                    ?: "Selected Voice"
                            },
                            onClick = { showVoiceDialog = true },
                            testTag = "settings_voice_row"
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Voice Speed: ${String.format("%.2fx", settings.speechRate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftMutedLavender
                        )
                        Slider(
                            value = settings.speechRate,
                            onValueChange = onSpeechRateChange,
                            valueRange = 0.65f..1.4f,
                            colors = SliderDefaults.colors(
                                thumbColor = NeonPurple,
                                activeTrackColor = VividPurple
                            ),
                            modifier = Modifier.testTag("settings_speech_rate_slider")
                        )
                        NeonGradientButton(
                            text = "Test Hindi Voice",
                            icon = Icons.Rounded.VolumeUp,
                            onClick = onTestHindiVoice,
                            startColor = GalleryGreenStart,
                            endColor = GalleryGreenEnd,
                            height = 48.dp,
                            testTag = "settings_test_voice_button"
                        )
                    }
                }

                // Private Gallery Management
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingNavItem(
                            icon = Icons.Rounded.Collections,
                            title = "My AI Gallery Management",
                            value = "$imagesCount imgs • $videosCount vids (${formatFileSize(storageBytes)})",
                            onClick = onOpenGallery,
                            testTag = "settings_gallery_row"
                        )
                        NeonGradientButton(
                            text = "Clear All Private Gallery Files",
                            icon = Icons.Rounded.DeleteSweep,
                            onClick = { showClearDialog = true },
                            startColor = Color(0xFF7F1D1D),
                            endColor = DangerRed,
                            height = 48.dp,
                            testTag = "settings_clear_gallery_button"
                        )
                    }
                }

                // Help & About
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        SettingNavItem(
                            icon = Icons.Rounded.Info,
                            title = "About App, Help & Privacy Policy",
                            value = "v1.0",
                            onClick = onOpenHelpAbout,
                            testTag = "settings_help_about_row"
                        )
                    }
                }

                BottomSafeSpacer()
            }
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = palette.cardElevated,
            title = { Text("Choose Language", color = Color.White) },
            text = {
                Column {
                    AppLanguage.entries.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectLanguage(lang)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.language == lang,
                                onClick = {
                                    onSelectLanguage(lang)
                                    showLanguageDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(lang.displayName, color = Color.White)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("Close") }
            }
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            containerColor = palette.cardElevated,
            title = { Text("Choose Dark Theme", color = Color.White) },
            text = {
                Column {
                    AppThemePreset.entries.forEach { preset ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectTheme(preset)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.themePreset == preset,
                                onClick = {
                                    onSelectTheme(preset)
                                    showThemeDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(preset.label, color = Color.White)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text("Close") }
            }
        )
    }

    if (showVoiceDialog) {
        AlertDialog(
            onDismissRequest = { showVoiceDialog = false },
            containerColor = palette.cardElevated,
            title = { Text("Select Hindi Voice", color = Color.White) },
            text = {
                Column {
                    if (availableVoices.isEmpty()) {
                        Text(
                            text = "No extra voices reported by your device TTS engine yet. Install Hindi voice data in Android Text-to-Speech settings.",
                            color = SoftMutedLavender
                        )
                    } else {
                        availableVoices.take(8).forEach { voice ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectVoice(voice.name)
                                        showVoiceDialog = false
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = settings.selectedVoiceName == voice.name,
                                    onClick = {
                                        onSelectVoice(voice.name)
                                        showVoiceDialog = false
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(voice.displayLabel, color = Color.White)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVoiceDialog = false }) { Text("Close") }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = palette.cardElevated,
            title = { Text("Clear Entire Private Gallery?", color = Color.White) },
            text = {
                Text(
                    "This deletes all files from MyAIGallery/Images and MyAIGallery/Videos permanently.",
                    color = SoftMutedLavender
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onClearAllGallery()
                    showClearDialog = false
                }) {
                    Text("Clear All", color = DangerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SoftMutedLavender)
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = VividPurple),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingNavItem(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(value, style = MaterialTheme.typography.bodySmall, color = SoftMutedLavender)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = SoftMutedLavender
        )
    }
}
