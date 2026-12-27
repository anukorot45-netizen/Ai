package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Stop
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StoryItem
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.BottomSafeSpacer
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.PreviewModeNoticeBanner
import com.example.ui.components.StoryTopBar
import com.example.ui.theme.ActionBlueEnd
import com.example.ui.theme.ActionBlueStart
import com.example.ui.theme.HindiFontFamily
import com.example.ui.theme.LocalStoryAiPalette
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftMutedLavender
import com.example.ui.theme.VividPurple

@Composable
fun TwoStoriesResultScreen(
    stories: List<StoryItem>,
    isSpeaking: Boolean,
    voiceStatusMessage: String?,
    onBack: () -> Unit,
    onReadStory: (StoryItem) -> Unit,
    onSpeakBoth: () -> Unit,
    onStopSpeaking: () -> Unit,
    onGenerateNewPair: () -> Unit
) {
    val palette = LocalStoryAiPalette.current

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            StoryTopBar(title = "Your Stories Ready!", onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PreviewModeNoticeBanner()

                if (!voiceStatusMessage.isNullOrBlank()) {
                    Text(
                        text = voiceStatusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.noticeText,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                if (stories.isEmpty()) {
                    GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = NeonPurple,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No stories generated yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            NeonGradientButton(
                                text = "Generate 2 Hindi Stories",
                                onClick = onGenerateNewPair,
                                testTag = "empty_generate_stories_button"
                            )
                        }
                    }
                } else {
                    stories.forEachIndexed { index, story ->
                        StoryResultCard(
                            index = index + 1,
                            story = story,
                            onRead = { onReadStory(story) }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    NeonGradientButton(
                        text = if (isSpeaking) "STOP NARRATION" else "SPEAK STORIES",
                        icon = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                        onClick = if (isSpeaking) onStopSpeaking else onSpeakBoth,
                        startColor = if (isSpeaking) Color(0xFFB91C1C) else VividPurple,
                        endColor = if (isSpeaking) Color(0xFFEF4444) else NeonPurple,
                        height = 58.dp,
                        testTag = "speak_stories_button"
                    )

                    NeonGradientButton(
                        text = "Generate 2 More Stories",
                        onClick = onGenerateNewPair,
                        startColor = ActionBlueStart,
                        endColor = ActionBlueEnd,
                        height = 50.dp,
                        testTag = "generate_more_stories_button"
                    )
                }

                BottomSafeSpacer()
            }
        }
    }
}

@Composable
private fun StoryResultCard(
    index: Int,
    story: StoryItem,
    onRead: () -> Unit
) {
    val palette = LocalStoryAiPalette.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("story_result_card_$index"),
        onClick = onRead
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.horizontalGradient(listOf(VividPurple, NeonPurple)))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Story $index • ${story.category.labelEn}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                Text(
                    text = "${story.durationSeconds}s • 5 Scenes",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftMutedLavender
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF3B0764), Color(0xFF6D28D9))
                            )
                        )
                        .border(1.dp, palette.neonGlow.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = story.titleHindi,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = story.titleHindi,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = HindiFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = story.summaryHindi,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = HindiFontFamily),
                        color = SoftMutedLavender,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (story.isSamplePreview) "SAMPLE PREVIEW" else "Saved Story",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (story.isSamplePreview) palette.noticeText else NeonPurple
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(VividPurple)
                        .clickable(onClick = onRead)
                        .testTag("read_story_button_$index")
                        .padding(horizontal = 22.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Read",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}
