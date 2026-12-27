package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.GenerationStatus
import com.example.data.StoryCategory
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.PreviewModeNoticeBanner
import com.example.ui.components.PulsingAiOrb
import com.example.ui.components.StoryTopBar
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftMutedLavender

@Composable
fun StoryGenerationScreen(
    category: StoryCategory,
    status: GenerationStatus,
    onBack: () -> Unit,
    onRetry: () -> Unit
) {
    val progress = (status as? GenerationStatus.Working)?.progress ?: 0.35f
    val statusText = when (status) {
        is GenerationStatus.Working -> status.statusMessage
        is GenerationStatus.Error -> status.message
        else -> "Preparing 2 original Hindi stories..."
    }

    AtmosphericBackdrop(modifier = Modifier.testTag("story_generation_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StoryTopBar(title = "Generating Stories...", onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                PulsingAiOrb(size = 190.dp)
                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "Creating 2 ${category.labelEn}\nHindi Stories",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (status is GenerationStatus.Error) MaterialTheme.colorScheme.error else SoftMutedLavender,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(26.dp))
                if (status is GenerationStatus.Error) {
                    NeonGradientButton(
                        text = "Try Again",
                        onClick = onRetry,
                        testTag = "retry_generation_button"
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.12f)),
                        color = NeonPurple,
                        trackColor = Color.Transparent
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${(progress * 100).toInt()}% complete • 5 scenes per story",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftMutedLavender
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))
                PreviewModeNoticeBanner()
            }
        }
    }
}
