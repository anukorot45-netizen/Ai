package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.BottomSafeSpacer
import com.example.ui.components.CrownEmblem
import com.example.ui.components.GlassCard
import com.example.ui.components.PreviewModeNoticeBanner
import com.example.ui.components.StoryTopBar
import com.example.ui.theme.SoftMutedLavender

@Composable
fun HelpAboutScreen(onBack: () -> Unit) {
    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            StoryTopBar(title = "Help & About", onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CrownEmblem(size = 64.dp)
                Text(
                    text = "My Automatic Story AI",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Version 1.0 • Create Hindi Stories & 9:16 Shorts",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftMutedLavender,
                    textAlign = TextAlign.Center
                )

                PreviewModeNoticeBanner(
                    text = "Firebase AI Logic is currently disabled, so live Gemini story and image generation return clearly labeled sample preview content. Enable Firebase AI Logic in AI Studio to connect live Gemini models with zero API keys."
                )

                InfoSectionCard(
                    title = "Help & How To Use",
                    body = "1. Tap Generate 2 Stories on Home and choose any category.\n" +
                        "2. Open a story to hear Hindi voice narration and inspect the 5 consistent scenes.\n" +
                        "3. Generate all 5 scene previews into MyAIGallery/Images or reuse your own photos.\n" +
                        "4. Tap Create Video to render a real vertical 9:16 MP4 Short with transitions, Hindi subtitles, and ambient music.\n" +
                        "5. Preview your Short and confirm manually at \"क्या अब Video Upload कर दूँ?\" before sharing."
                )

                InfoSectionCard(
                    title = "Private Storage Guarantee",
                    body = "All generated images and videos are stored strictly inside the app-private folders:\n" +
                        "• MyAIGallery/Images\n" +
                        "• MyAIGallery/Videos\n\n" +
                        "Your media is NEVER saved automatically to your phone's public Gallery and stays safe when navigating between screens or restarting the app."
                )

                InfoSectionCard(
                    title = "Privacy Policy & Upload Safety",
                    body = "• No broad storage permissions are requested. Photo import uses the zero-permission Android Photo Picker.\n" +
                        "• Videos are NEVER uploaded automatically. Explicit YES confirmation is always required before launching the Android share sheet.\n" +
                        "• Daily reminders run locally on-device using Android AlarmManager."
                )

                Spacer(modifier = Modifier.height(4.dp))
                BottomSafeSpacer()
            }
        }
    }
}

@Composable
private fun InfoSectionCard(title: String, body: String) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = SoftMutedLavender
            )
        }
    }
}
