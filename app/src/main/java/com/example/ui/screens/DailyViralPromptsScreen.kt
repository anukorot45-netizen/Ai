package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyReelPrompt
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.BottomSafeSpacer
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.PreviewModeNoticeBanner
import com.example.ui.components.StoryTopBar
import com.example.ui.theme.GalleryGreenEnd
import com.example.ui.theme.GalleryGreenStart
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.HindiFontFamily
import com.example.ui.theme.LocalStoryAiPalette
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftMutedLavender
import com.example.ui.theme.VideoOrangeEnd
import com.example.ui.theme.VideoOrangeStart
import com.example.ui.theme.VividPurple

@Suppress("DEPRECATION")
@Composable
fun DailyViralPromptsScreen(
    todayDateKey: String,
    prompts: List<DailyReelPrompt>,
    isGenerating: Boolean,
    onBack: () -> Unit,
    onGenerateFreshPair: () -> Unit,
    onDeletePrompt: (Long) -> Unit,
    onCopiedMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val todayPrompts = prompts.filter { it.dateKey == todayDateKey }
    val olderPrompts = prompts.filter { it.dateKey != todayDateKey }

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            StoryTopBar(title = "Daily Viral Reel Prompts", onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PreviewModeNoticeBanner(
                    text = "Preview Mode: Live trend analysis with Gemini requires Firebase AI Logic. Showing curated, unique daily sample AI video prompts."
                )

                // Hero Summary Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF4C1D95), VividPurple, Color(0xFF9D174D))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Viral Trends",
                            tint = GoldCrown,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Today's 2 Viral AI Prompts",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "$todayDateKey • Auto-refreshed every day for Reels & Shorts",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFF3E8FF)
                            )
                        }
                    }
                }

                NeonGradientButton(
                    text = if (isGenerating) "Creating 2 New Prompts..." else "Generate 2 Brand-New Prompts",
                    icon = if (isGenerating) null else Icons.Rounded.Refresh,
                    enabled = !isGenerating,
                    onClick = onGenerateFreshPair,
                    startColor = VideoOrangeStart,
                    endColor = VideoOrangeEnd,
                    height = 52.dp,
                    testTag = "generate_viral_prompts_button"
                )

                if (isGenerating && todayPrompts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NeonPurple)
                    }
                }

                if (todayPrompts.isNotEmpty()) {
                    Text(
                        text = "Today (${todayPrompts.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldCrown
                    )
                    todayPrompts.forEachIndexed { idx, prompt ->
                        ViralPromptCard(
                            badgeText = "Prompt #${idx + 1} Today",
                            prompt = prompt,
                            onCopyFull = {
                                val text = buildString {
                                    appendLine(prompt.title)
                                    appendLine("Trend Style: ${prompt.trendStyle}")
                                    appendLine("Hook (0-2s): ${prompt.hookLine}")
                                    appendLine()
                                    appendLine("AI Video Prompt:")
                                    appendLine(prompt.fullVideoPrompt)
                                    appendLine()
                                    appendLine("Hashtags: ${prompt.hashtags}")
                                }.trim()
                                clipboard.setText(AnnotatedString(text))
                                onCopiedMessage("Full prompt copied to clipboard")
                            },
                            onCopyPromptOnly = {
                                clipboard.setText(AnnotatedString(prompt.fullVideoPrompt))
                                onCopiedMessage("AI video prompt copied")
                            },
                            onShare = {
                                val shareText = buildString {
                                    appendLine("🔥 ${prompt.title} (${prompt.trendStyle})")
                                    appendLine("Hook: ${prompt.hookLine}")
                                    appendLine()
                                    appendLine(prompt.fullVideoPrompt)
                                    appendLine()
                                    append(prompt.hashtags)
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, prompt.title)
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Viral AI Prompt"))
                            },
                            onDelete = { onDeletePrompt(prompt.id) }
                        )
                    }
                }

                if (olderPrompts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Previous Days Archive (${olderPrompts.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftMutedLavender
                    )
                    olderPrompts.forEach { prompt ->
                        ViralPromptCard(
                            badgeText = prompt.dateKey,
                            prompt = prompt,
                            onCopyFull = {
                                clipboard.setText(
                                    AnnotatedString("${prompt.title}\n${prompt.fullVideoPrompt}\n${prompt.hashtags}")
                                )
                                onCopiedMessage("Prompt copied")
                            },
                            onCopyPromptOnly = {
                                clipboard.setText(AnnotatedString(prompt.fullVideoPrompt))
                                onCopiedMessage("AI video prompt copied")
                            },
                            onShare = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${prompt.title}\n\n${prompt.fullVideoPrompt}\n\n${prompt.hashtags}")
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Prompt"))
                            },
                            onDelete = { onDeletePrompt(prompt.id) }
                        )
                    }
                }

                BottomSafeSpacer()
            }
        }
    }
}

@Composable
private fun ViralPromptCard(
    badgeText: String,
    prompt: DailyReelPrompt,
    onCopyFull: () -> Unit,
    onCopyPromptOnly: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalStoryAiPalette.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("viral_prompt_card_${prompt.id}"),
        borderColor = palette.neonGlow.copy(alpha = 0.65f)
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
                        text = "$badgeText • ${prompt.trendStyle}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_prompt_${prompt.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete prompt",
                        tint = SoftMutedLavender,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = prompt.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = prompt.visualStyleTags,
                style = MaterialTheme.typography.labelSmall,
                color = GoldCrown
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 0-2s Scroll-Stopping Hook Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF2D1454))
                    .border(1.dp, NeonPurple.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = GoldCrown,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "0–2s ATTENTION HOOK",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldCrown
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = prompt.hookLine,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = HindiFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Full AI Video Generation Prompt
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = NeonPurple,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "AI VIDEO PROMPT",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = NeonPurple
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = prompt.fullVideoPrompt,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                color = Color(0xFFEDE9FE)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Watch-Until-End Curiosity Payoff
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = null,
                    tint = GalleryGreenEnd,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "End Payoff: ${prompt.curiosityPayoff}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFA7F3D0)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = prompt.hashtags,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD8B4FE)
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeonGradientButton(
                    text = "Copy Prompt",
                    icon = Icons.Rounded.ContentCopy,
                    onClick = onCopyPromptOnly,
                    startColor = GalleryGreenStart,
                    endColor = GalleryGreenEnd,
                    height = 48.dp,
                    testTag = "copy_prompt_${prompt.id}",
                    modifier = Modifier.weight(1f)
                )
                NeonGradientButton(
                    text = "Share All",
                    icon = Icons.Rounded.Share,
                    onClick = onShare,
                    startColor = VividPurple,
                    endColor = NeonPurple,
                    height = 48.dp,
                    testTag = "share_prompt_${prompt.id}",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = if (prompt.isSamplePreview) "SAMPLE PREVIEW" else "AI Generated",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.noticeText
                )
            }
        }
    }
}
