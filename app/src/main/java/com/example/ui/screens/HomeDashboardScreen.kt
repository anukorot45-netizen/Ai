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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SettingsState
import com.example.schedule.DailyStoryScheduler
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.BottomSafeSpacer
import com.example.ui.components.CrownEmblem
import com.example.ui.components.PreviewModeNoticeBanner
import com.example.ui.theme.ActionBlueEnd
import com.example.ui.theme.ActionBlueStart
import com.example.ui.theme.GalleryGreenEnd
import com.example.ui.theme.GalleryGreenStart
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.LocalStoryAiPalette
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SettingsPurpleEnd
import com.example.ui.theme.SettingsPurpleStart
import com.example.ui.theme.SoftMutedLavender
import com.example.ui.theme.VideoOrangeEnd
import com.example.ui.theme.VideoOrangeStart
import com.example.ui.theme.VividPurple
import com.example.ui.theme.YouTubeRed

@Composable
fun HomeDashboardScreen(
    settings: SettingsState,
    storiesCount: Int,
    imagesCount: Int,
    videosCount: Int,
    todayPromptsCount: Int,
    onGenerateStoriesClick: () -> Unit,
    onOpenGalleryClick: () -> Unit,
    onOpenSavedVideosClick: () -> Unit,
    onOpenScheduleClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onOpenRecentStoriesClick: () -> Unit,
    onOpenViralPromptsClick: () -> Unit
) {
    val palette = LocalStoryAiPalette.current
    val scheduleText = DailyStoryScheduler.formatTime(settings.scheduleHour, settings.scheduleMinute)

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Top row with subtle gear icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onOpenSettingsClick,
                    modifier = Modifier
                        .testTag("home_settings_icon")
                        .clip(CircleShape)
                        .background(palette.cardElevated.copy(alpha = 0.8f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            CrownEmblem(size = 56.dp)
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "My Automatic\nStory AI",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 30.sp,
                    lineHeight = 35.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your Personal AI Story Creator",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftMutedLavender
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Glowing Daily Schedule Pill Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(14.dp, RoundedCornerShape(22.dp), spotColor = NeonPurple)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF4C1D95), VividPurple, Color(0xFF7E22CE))))
                    .border(1.2.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenScheduleClick)
                    .testTag("home_schedule_card")
                    .padding(vertical = 16.dp, horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Daily Schedule",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Daily Schedule",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = if (settings.scheduleEnabled) "$scheduleText • Active Daily" else "Paused • Tap to enable",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFFF3E8FF)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Daily Viral Reel AI Prompts Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFFEC4899))
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF831843), Color(0xFF9333EA), Color(0xFF4C1D95))))
                    .border(1.2.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenViralPromptsClick)
                    .testTag("home_viral_prompts_card")
                    .padding(vertical = 14.dp, horizontal = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Viral Reel Prompts",
                            tint = GoldCrown,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Viral Reel Prompts",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "$todayPromptsCount fresh AI video prompts ready today",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFCE7F3)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(GoldCrown)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "NEW",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF1A0826)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 2x2 Action Tile Grid matching reference dashboard
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DashboardActionTile(
                    title = "Generate\n2 Stories",
                    badge = "Hindi • 5 Scenes",
                    icon = Icons.Rounded.AutoAwesome,
                    startColor = ActionBlueStart,
                    endColor = ActionBlueEnd,
                    testTag = "home_generate_stories_tile",
                    onClick = onGenerateStoriesClick,
                    modifier = Modifier.weight(1f)
                )
                DashboardActionTile(
                    title = "My AI\nGallery",
                    badge = "$imagesCount Images",
                    icon = Icons.Rounded.Collections,
                    startColor = GalleryGreenStart,
                    endColor = GalleryGreenEnd,
                    testTag = "home_gallery_tile",
                    onClick = onOpenGalleryClick,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DashboardActionTile(
                    title = "Saved\nVideos",
                    badge = "$videosCount Shorts",
                    icon = Icons.Rounded.VideoLibrary,
                    startColor = VideoOrangeStart,
                    endColor = VideoOrangeEnd,
                    testTag = "home_saved_videos_tile",
                    onClick = onOpenSavedVideosClick,
                    modifier = Modifier.weight(1f)
                )
                DashboardActionTile(
                    title = "Settings\n& Voice",
                    badge = "Theme • Help",
                    icon = Icons.Rounded.Settings,
                    startColor = SettingsPurpleStart,
                    endColor = SettingsPurpleEnd,
                    testTag = "home_settings_tile",
                    onClick = onOpenSettingsClick,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // YouTube Shorts Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.cardBg.copy(alpha = 0.92f))
                    .border(1.dp, palette.neonBorder, RoundedCornerShape(18.dp))
                    .clickable(onClick = if (storiesCount > 0) onOpenRecentStoriesClick else onGenerateStoriesClick)
                    .testTag("home_shorts_banner")
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(YouTubeRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = "YouTube Shorts",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Create Amazing YouTube Shorts!",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White
                        )
                        Text(
                            text = if (storiesCount > 0) "$storiesCount stories saved • Tap to open recent" else "Vertical 9:16 • Music • Hindi Voice • Manual YES upload",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftMutedLavender
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            PreviewModeNoticeBanner()
            BottomSafeSpacer()
        }
    }
}

@Composable
private fun DashboardActionTile(
    title: String,
    badge: String,
    icon: ImageVector,
    startColor: Color,
    endColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1.02f)
            .shadow(12.dp, RoundedCornerShape(24.dp), spotColor = endColor.copy(alpha = 0.55f))
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(startColor, endColor)))
            .border(1.2.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }
    }
}
