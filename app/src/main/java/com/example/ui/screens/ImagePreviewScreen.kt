package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.StoryScene
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.BottomSafeSpacer
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.StoryTopBar
import com.example.ui.theme.GalleryGreenEnd
import com.example.ui.theme.GalleryGreenStart
import com.example.ui.theme.HindiFontFamily
import com.example.ui.theme.LocalStoryAiPalette
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftMutedLavender
import com.example.ui.theme.VividPurple
import java.io.File

@Composable
fun ImagePreviewScreen(
    scenes: List<StoryScene>,
    initialIndex: Int,
    onBack: () -> Unit,
    onOpenGallery: () -> Unit,
    onShareImagePath: (String, String) -> Unit
) {
    val palette = LocalStoryAiPalette.current
    var currentIndex by remember(initialIndex, scenes.size) {
        mutableIntStateOf(initialIndex.coerceIn(0, (scenes.size - 1).coerceAtLeast(0)))
    }
    val scene = scenes.getOrNull(currentIndex)

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            StoryTopBar(title = "AI Images Preview", onBack = onBack)

            if (scene == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No scenes available", color = SoftMutedLavender)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Main vertical 9:16 preview image frame
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(palette.cardBg)
                            .border(1.2.dp, palette.neonGlow.copy(alpha = 0.6f), RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!scene.imagePath.isNullOrBlank()) {
                            AsyncImage(
                                model = File(scene.imagePath),
                                contentDescription = "Scene ${scene.sceneNumber} preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = NeonPurple,
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Not generated yet.\nReturn to 5 Scenes Gallery and tap Generate Images.",
                                    color = SoftMutedLavender,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Carousel pager controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (currentIndex > 0) currentIndex-- },
                            enabled = currentIndex > 0,
                            modifier = Modifier
                                .testTag("prev_scene_button")
                                .clip(CircleShape)
                                .background(palette.cardElevated)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                                contentDescription = "Previous scene",
                                tint = if (currentIndex > 0) Color.White else SoftMutedLavender.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${currentIndex + 1} / ${scenes.size}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Stored in MyAIGallery/Images",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftMutedLavender
                            )
                        }

                        IconButton(
                            onClick = { if (currentIndex < scenes.lastIndex) currentIndex++ },
                            enabled = currentIndex < scenes.lastIndex,
                            modifier = Modifier
                                .testTag("next_scene_button")
                                .clip(CircleShape)
                                .background(palette.cardElevated)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                contentDescription = "Next scene",
                                tint = if (currentIndex < scenes.lastIndex) Color.White else SoftMutedLavender.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = scene.hindiCaption,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = HindiFontFamily),
                        color = Color(0xFFEDE9FE),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NeonGradientButton(
                            text = "Share / Export",
                            icon = Icons.Rounded.Share,
                            enabled = !scene.imagePath.isNullOrBlank(),
                            onClick = {
                                scene.imagePath?.let { path ->
                                    onShareImagePath(path, scene.hindiCaption)
                                }
                            },
                            startColor = GalleryGreenStart,
                            endColor = GalleryGreenEnd,
                            testTag = "share_scene_image_button",
                            modifier = Modifier.weight(1f)
                        )
                        NeonGradientButton(
                            text = "My Gallery",
                            icon = Icons.Rounded.Collections,
                            onClick = onOpenGallery,
                            startColor = VividPurple,
                            endColor = NeonPurple,
                            testTag = "open_my_gallery_button",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    BottomSafeSpacer()
                }
            }
        }
    }
}
