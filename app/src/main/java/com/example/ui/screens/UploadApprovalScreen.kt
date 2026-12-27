package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GalleryMediaItem
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.StoryTopBar
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedBright
import com.example.ui.theme.HindiFontFamily
import com.example.ui.theme.LocalStoryAiPalette
import com.example.ui.theme.SoftMutedLavender
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBright

@Composable
fun UploadApprovalScreen(
    video: GalleryMediaItem?,
    onBack: () -> Unit,
    onApproveYes: (GalleryMediaItem) -> Unit,
    onDeclineNo: () -> Unit
) {
    val palette = LocalStoryAiPalette.current

    AtmosphericBackdrop(modifier = Modifier.testTag("upload_approval_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter)
        ) {
            StoryTopBar(title = "Upload Approval", onBack = onBack)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(24.dp, RoundedCornerShape(30.dp), spotColor = palette.neonGlow)
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color(0xFFFDFBFF))
                        .border(2.dp, palette.neonGlow, RoundedCornerShape(30.dp))
                        .padding(horizontal = 24.dp, vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(SuccessGreenBright),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Approval check",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Exact required Hindi confirmation question
                    Text(
                        text = stringResource(R.string.upload_approval_question),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = HindiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            lineHeight = 34.sp
                        ),
                        color = Color(0xFF130826),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("upload_question_text")
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = video?.youtubeTitle?.ifBlank { video.title } ?: "Selected Video",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = HindiFontFamily),
                        color = Color(0xFF4C3A6B),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Videos are NEVER uploaded automatically. Tapping YES opens Android's share sheet with your video and YouTube details ready.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF6B5A87),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(26.dp))

                    NeonGradientButton(
                        text = "YES – Upload",
                        icon = Icons.Rounded.Check,
                        enabled = video != null,
                        onClick = { video?.let(onApproveYes) },
                        startColor = SuccessGreen,
                        endColor = SuccessGreenBright,
                        height = 56.dp,
                        testTag = "upload_approval_yes_button"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    NeonGradientButton(
                        text = "NO – Don't Upload",
                        icon = Icons.Rounded.Close,
                        onClick = onDeclineNo,
                        startColor = DangerRed,
                        endColor = DangerRedBright,
                        height = 56.dp,
                        testTag = "upload_approval_no_button"
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Your video stays safely in private MyAIGallery/Videos.",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftMutedLavender.copy(alpha = 0.85f).takeIf { false } ?: Color(0xFF6D28D9),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
