package com.example.ui.screens

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.GalleryMediaItem
import com.example.data.StoryItem
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.BottomSafeSpacer
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.StoryTopBar
import com.example.ui.components.formatFileSize
import com.example.ui.theme.GalleryGreenEnd
import com.example.ui.theme.GalleryGreenStart
import com.example.ui.theme.HindiFontFamily
import com.example.ui.theme.LocalStoryAiPalette
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftMutedLavender
import com.example.ui.theme.SuccessGreenBright
import com.example.ui.theme.VividPurple
import java.io.File

@Suppress("DEPRECATION")
@Composable
fun VideoPreviewScreen(
    video: GalleryMediaItem?,
    story: StoryItem?,
    isSpeaking: Boolean,
    includeVoiceSync: Boolean,
    onBack: () -> Unit,
    onSpeakNarration: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onOpenUploadApproval: () -> Unit,
    onCopiedNotice: (String) -> Unit
) {
    val palette = LocalStoryAiPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val videoView = remember(video?.filePath) {
        VideoView(context).apply {
            val controller = MediaController(context)
            controller.setAnchorView(this)
            setMediaController(controller)
        }
    }

    DisposableEffect(video?.filePath) {
        val path = video?.filePath
        if (!path.isNullOrBlank() && File(path).exists()) {
            videoView.setVideoURI(Uri.fromFile(File(path)))
            videoView.setOnPreparedListener { mp ->
                mp.isLooping = false
                videoView.start()
                if (includeVoiceSync && story != null) {
                    onSpeakNarration(story.narrationHindi)
                }
            }
        }
        onDispose {
            try {
                videoView.stopPlayback()
            } catch (_: Exception) {}
            onStopSpeaking()
        }
    }

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            StoryTopBar(title = "Video Preview", onBack = onBack)

            if (video == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Video not found in My AI Gallery.", color = SoftMutedLavender)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Real VideoView playback inside vertical 9:16 frame
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(410.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.Black)
                            .border(1.5.dp, palette.neonGlow.copy(alpha = 0.7f), RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        AndroidView(
                            factory = { videoView },
                            modifier = Modifier
                                .aspectRatio(9f / 16f)
                                .fillMaxSize()
                                .testTag("shorts_video_player")
                        )
                    }

                    // Voice narration sync control
                    NeonGradientButton(
                        text = if (isSpeaking) "Stop Hindi Voice Narration" else "Play Hindi Voice With Video",
                        icon = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                        onClick = {
                            if (isSpeaking) onStopSpeaking()
                            else story?.narrationHindi?.let(onSpeakNarration)
                        },
                        startColor = GalleryGreenStart,
                        endColor = GalleryGreenEnd,
                        height = 48.dp,
                        enabled = story != null,
                        testTag = "video_preview_voice_button"
                    )

                    // Metadata Card: Title, Description & Hashtags
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "YouTube Shorts Details",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                IconButton(
                                    onClick = {
                                        val allMeta = buildString {
                                            appendLine(video.youtubeTitle.ifBlank { video.title })
                                            appendLine(video.youtubeDescription)
                                            append(video.youtubeHashtags)
                                        }.trim()
                                        clipboard.setText(AnnotatedString(allMeta))
                                        onCopiedNotice("Title, description & hashtags copied")
                                    },
                                    modifier = Modifier.testTag("copy_youtube_meta_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy YouTube details",
                                        tint = NeonPurple,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "TITLE",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonPurple
                            )
                            Text(
                                text = video.youtubeTitle.ifBlank { video.title },
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = HindiFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "DESCRIPTION",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonPurple
                            )
                            Text(
                                text = video.youtubeDescription.ifBlank { "Created with My Automatic Story AI" },
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = HindiFontFamily),
                                color = Color(0xFFEDE9FE)
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "HASHTAGS",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonPurple
                            )
                            Text(
                                text = video.youtubeHashtags.ifBlank { "#HindiStory #YouTubeShorts" },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD8B4FE)
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "MyAIGallery/Videos • ${formatFileSize(video.fileSizeBytes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftMutedLavender
                                )
                                if (video.uploadApproved) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = SuccessGreenBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "User Approved",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SuccessGreenBright
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Mandatory explicit approval step before any upload/share
                    NeonGradientButton(
                        text = "Upload Approval",
                        icon = Icons.Rounded.CloudUpload,
                        onClick = onOpenUploadApproval,
                        startColor = VividPurple,
                        endColor = NeonPurple,
                        height = 58.dp,
                        testTag = "open_upload_approval_button"
                    )

                    BottomSafeSpacer()
                }
            }
        }
    }
}
