package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.GalleryMediaItem
import com.example.data.SettingsState
import com.example.data.StoryItem
import com.example.data.TransitionStyle
import com.example.ui.VideoCreationState
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.BottomSafeSpacer
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.StoryTopBar
import com.example.ui.theme.GalleryGreenEnd
import com.example.ui.theme.GalleryGreenStart
import com.example.ui.theme.HindiFontFamily
import com.example.ui.theme.LocalStoryAiPalette
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftMutedLavender
import com.example.ui.theme.SuccessGreenBright
import com.example.ui.theme.VividPurple
import java.io.File

@Composable
fun CreateVideoScreen(
    story: StoryItem?,
    settings: SettingsState,
    videoState: VideoCreationState,
    onBack: () -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleVoice: (Boolean) -> Unit,
    onSelectTransition: (TransitionStyle) -> Unit,
    onCreateVideo: (StoryItem) -> Unit,
    onPreviewFinishedVideo: (GalleryMediaItem) -> Unit
) {
    val palette = LocalStoryAiPalette.current

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            StoryTopBar(title = "Create Video", onBack = onBack)

            if (story == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Please select a story first.", color = SoftMutedLavender)
                }
            } else {
                val thumbPath = story.scenes.firstOrNull { !it.imagePath.isNullOrBlank() }?.imagePath

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Vertical 9:16 video preview frame mockup
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFF0E061D))
                            .border(1.2.dp, palette.neonGlow.copy(alpha = 0.65f), RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (thumbPath != null) {
                            AsyncImage(
                                model = File(thumbPath),
                                contentDescription = story.titleHindi,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .aspectRatio(9f / 16f)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.MovieCreation,
                                    contentDescription = null,
                                    tint = NeonPurple,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "9:16 YouTube Shorts (720×1280)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = "5 scenes will auto-render if not generated yet",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftMutedLavender
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(VividPurple.copy(alpha = 0.9f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "9:16 HD • ${story.durationSeconds}s",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = story.titleHindi,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = HindiFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Combines 5 scene images, transitions, Hindi subtitles & ambient music. Saves privately to MyAIGallery/Videos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftMutedLavender
                            )
                        }
                    }

                    // Audio & Narration toggles
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = NeonPurple)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Background Music", style = MaterialTheme.typography.titleSmall, color = Color.White)
                                    Text("Soft cinematic AAC ambient track", style = MaterialTheme.typography.bodySmall, color = SoftMutedLavender)
                                }
                                Switch(
                                    checked = settings.includeBackgroundMusic,
                                    onCheckedChange = onToggleMusic,
                                    colors = SwitchDefaults.colors(checkedTrackColor = VividPurple),
                                    modifier = Modifier.testTag("toggle_bg_music")
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = NeonPurple)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Sync Hindi Voice in Preview", style = MaterialTheme.typography.titleSmall, color = Color.White)
                                    Text("Plays device Hindi TTS alongside video", style = MaterialTheme.typography.bodySmall, color = SoftMutedLavender)
                                }
                                Switch(
                                    checked = settings.includeVoiceNarration,
                                    onCheckedChange = onToggleVoice,
                                    colors = SwitchDefaults.colors(checkedTrackColor = VividPurple),
                                    modifier = Modifier.testTag("toggle_voice_sync")
                                )
                            }
                        }
                    }

                    // Transition Style Selector
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Scene Transition",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TransitionStyle.entries.forEach { style ->
                                    val selected = settings.transitionStyle == style
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (selected) Brush.horizontalGradient(listOf(VividPurple, NeonPurple))
                                                else Brush.horizontalGradient(listOf(Color(0xFF1F113B), Color(0xFF1F113B)))
                                            )
                                            .border(
                                                1.dp,
                                                if (selected) Color.White.copy(alpha = 0.4f) else palette.neonBorder,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { onSelectTransition(style) }
                                            .testTag("transition_${style.id}")
                                            .padding(horizontal = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = style.label.substringBefore(" "),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (videoState.isCreating) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = NeonPurple
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = videoState.stageMessage,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { videoState.progress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.12f)),
                                    color = NeonPurple,
                                    trackColor = Color.Transparent
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${(videoState.progress * 100).toInt()}% rendered",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftMutedLavender
                                )
                            }
                        }
                    }

                    if (!videoState.errorMessage.isNullOrBlank()) {
                        Text(
                            text = "Error: ${videoState.errorMessage}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    videoState.finishedVideo?.let { doneVideo ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = SuccessGreenBright
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessGreenBright,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Video Ready!", style = MaterialTheme.typography.titleSmall, color = Color.White)
                                    Text("Saved in MyAIGallery/Videos/${doneVideo.fileName}", style = MaterialTheme.typography.bodySmall, color = SoftMutedLavender)
                                }
                            }
                        }
                        NeonGradientButton(
                            text = "Preview Video & Approval",
                            icon = Icons.Rounded.VideoLibrary,
                            onClick = { onPreviewFinishedVideo(doneVideo) },
                            startColor = GalleryGreenStart,
                            endColor = GalleryGreenEnd,
                            testTag = "preview_created_video_button"
                        )
                    }

                    NeonGradientButton(
                        text = if (videoState.isCreating) "Creating 9:16 Short..." else "Create Video",
                        icon = Icons.Rounded.MovieCreation,
                        enabled = !videoState.isCreating,
                        onClick = { onCreateVideo(story) },
                        startColor = VividPurple,
                        endColor = NeonPurple,
                        height = 58.dp,
                        testTag = "create_video_action_button"
                    )

                    BottomSafeSpacer()
                }
            }
        }
    }
}
