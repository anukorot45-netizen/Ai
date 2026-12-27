package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.CrownEmblem
import com.example.ui.theme.ElectricLavender
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftMutedLavender
import com.example.ui.theme.VividPurple
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val fade = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        fade.animateTo(1f, tween(500))
        progress.animateTo(1f, tween(1350))
        delay(200)
        onFinished()
    }

    AtmosphericBackdrop(modifier = Modifier.testTag("splash_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .widthIn(max = 480.dp)
                .align(Alignment.Center)
                .alpha(fade.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CrownEmblem(size = 54.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Glowing Open Storybook + Play Orb Canvas illustration
            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Warm cosmic aura
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                NeonPurple.copy(alpha = 0.55f),
                                GoldCrown.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.5f, h * 0.45f),
                            radius = w * 0.52f
                        )
                    )

                    // Open book outer cover
                    val cover = Path().apply {
                        moveTo(w * 0.08f, h * 0.62f)
                        quadraticTo(w * 0.30f, h * 0.50f, w * 0.50f, h * 0.64f)
                        quadraticTo(w * 0.70f, h * 0.50f, w * 0.92f, h * 0.62f)
                        lineTo(w * 0.92f, h * 0.80f)
                        quadraticTo(w * 0.70f, h * 0.68f, w * 0.50f, h * 0.83f)
                        quadraticTo(w * 0.30f, h * 0.68f, w * 0.08f, h * 0.80f)
                        close()
                    }
                    drawPath(
                        cover,
                        brush = Brush.horizontalGradient(listOf(VividPurple, ElectricLavender, VividPurple))
                    )

                    // Left glowing page
                    val leftPage = Path().apply {
                        moveTo(w * 0.12f, h * 0.59f)
                        quadraticTo(w * 0.31f, h * 0.48f, w * 0.49f, h * 0.61f)
                        lineTo(w * 0.49f, h * 0.77f)
                        quadraticTo(w * 0.31f, h * 0.64f, w * 0.12f, h * 0.74f)
                        close()
                    }
                    drawPath(leftPage, Color(0xFFF5F3FF))

                    // Right glowing page
                    val rightPage = Path().apply {
                        moveTo(w * 0.88f, h * 0.59f)
                        quadraticTo(w * 0.69f, h * 0.48f, w * 0.51f, h * 0.61f)
                        lineTo(w * 0.51f, h * 0.77f)
                        quadraticTo(w * 0.69f, h * 0.64f, w * 0.88f, h * 0.74f)
                        close()
                    }
                    drawPath(rightPage, Color(0xFFEDE9FE))

                    // Central play orb
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFC084FC), VividPurple, Color(0xFF3B0764)),
                            center = Offset(w * 0.48f, h * 0.36f),
                            radius = w * 0.18f
                        ),
                        radius = w * 0.16f,
                        center = Offset(w * 0.50f, h * 0.40f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.7f),
                        radius = w * 0.16f,
                        center = Offset(w * 0.50f, h * 0.40f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                    )
                    val playTri = Path().apply {
                        moveTo(w * 0.46f, h * 0.32f)
                        lineTo(w * 0.58f, h * 0.40f)
                        lineTo(w * 0.46f, h * 0.48f)
                        close()
                    }
                    drawPath(playTri, Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "My Automatic\nStory AI",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 38.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Create • Generate • Watch",
                style = MaterialTheme.typography.titleMedium,
                color = SoftMutedLavender,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(40.dp))

            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.12f)),
                color = NeonPurple,
                trackColor = Color.Transparent
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Loading Studio...",
                style = MaterialTheme.typography.bodySmall,
                color = SoftMutedLavender
            )
        }
    }
}
