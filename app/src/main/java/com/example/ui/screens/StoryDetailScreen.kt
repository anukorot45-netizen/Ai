package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.StoryItem
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.BottomSafeSpacer
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.PreviewModeNoticeBanner
import com.example.ui.components.StoryTopBar
import com.example.ui.theme.GalleryGreenEnd
import com.example.ui.theme.GalleryGreenStart
import com.example.ui.theme.HindiFontFamily
import com.example.ui.theme.LocalStoryAiPalette
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftMutedLavender
import com.example.ui.theme.VideoOrangeEnd
import com.example.ui.theme.VideoOrangeStart
import com.example.ui.theme.VividPurple
import java.io.File

@Composable
fun StoryDetailScreen(
    story: StoryItem?,
    isSpeaking: Boolean,
    onBack: () -> Unit,
    onSpeakNarration: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onViewScenes: () -> Unit,
    onOpenVideoCreator: () -> Unit
) {
    val palette = LocalStoryAiPalette.current

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            StoryTopBar(title = "Story Details", onBack = onBack)

            if (story == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Loading story...", color = SoftMutedLavender)
                }
            } else {
                val heroPath = story.scenes.firstOrNull { !it.imagePath.isNullOrBlank() }?.imagePath

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Hero artwork / saved scene thumbnail
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF2E1065), Color(0xFF6D28D9), Color(0xFF1E1B4B))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (heroPath != null) {
                            AsyncImage(
                                model = File(heroPath),
                                contentDescription = story.titleHindi,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${story.category.labelEn} • ${story.durationSeconds}s",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    if (story.isSamplePreview) {
                        PreviewModeNoticeBanner(
                            text = "Sample Preview Story: Enable Firebase AI Logic to generate live Gemini Hindi stories."
                        )
                    }

                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = story.titleHindi,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = HindiFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = story.narrationHindi,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = HindiFontFamily,
                                    lineHeight = 25.sp
                                ),
                                color = Color(0xFFEDE9FE)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetaChip("Scenes: ${story.scenes.size}")
                                MetaChip("Duration: ${story.durationSeconds}s")
                                MetaChip(story.category.labelEn)
                            }
                        }
                    }

                    // Consistent Character Lock Card
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = palette.neonGlow.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Consistent character",
                                tint = NeonPurple,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Character Consistency Lock (All 5 Scenes)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = story.characterProfile,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftMutedLavender
                                )
                            }
                        }
                    }

                    NeonGradientButton(
                        text = if (isSpeaking) "Stop Hindi Voice" else "Play Hindi Voice",
                        icon = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                        onClick = {
                            if (isSpeaking) onStopSpeaking() else onSpeakNarration(story.narrationHindi)
                        },
                        startColor = GalleryGreenStart,
                        endColor = GalleryGreenEnd,
                        testTag = "story_detail_play_voice_button"
                    )

                    NeonGradientButton(
                        text = "View 5 Scenes & Images",
                        icon = Icons.Rounded.ViewCarousel,
                        onClick = onViewScenes,
                        startColor = VividPurple,
                        endColor = NeonPurple,
                        testTag = "story_detail_view_scenes_button"
                    )

                    NeonGradientButton(
                        text = "Create 9:16 YouTube Short",
                        icon = Icons.Rounded.MovieCreation,
                        onClick = onOpenVideoCreator,
                        startColor = VideoOrangeStart,
                        endColor = VideoOrangeEnd,
                        testTag = "story_detail_create_video_button"
                    )

                    BottomSafeSpacer()
                }
            }
        }
    }
}

@Composable
private fun MetaChip(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
        )
    }
}
