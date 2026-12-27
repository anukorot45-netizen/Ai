package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.GalleryMediaItem
import com.example.data.StoryItem
import com.example.data.StoryScene
import com.example.ui.ImageGenState
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.BottomSafeSpacer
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
fun FiveScenesGalleryScreen(
    story: StoryItem?,
    scenes: List<StoryScene>,
    galleryImages: List<GalleryMediaItem>,
    imageGenState: ImageGenState,
    onBack: () -> Unit,
    onGenerateAllImages: (StoryItem) -> Unit,
    onPreviewScene: (Int) -> Unit,
    onReuseGalleryImage: (storyId: Long, sceneNumber: Int, imagePath: String) -> Unit,
    onCreateVideo: () -> Unit
) {
    val palette = LocalStoryAiPalette.current
    var pickerForScene by remember { mutableStateOf<Int?>(null) }

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            StoryTopBar(title = "5 Scenes Gallery", onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                PreviewModeNoticeBanner(
                    text = "Preview Mode: Generating 5 scene storyboard PNGs directly inside private MyAIGallery/Images. Live AI art requires Firebase AI Logic."
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (imageGenState.isGenerating) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.cardElevated)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = NeonPurple,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = imageGenState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                if (!imageGenState.errorMessage.isNullOrBlank()) {
                    Text(
                        text = imageGenState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(scenes, key = { it.sceneNumber }) { scene ->
                        SceneCard(
                            scene = scene,
                            onPreview = { onPreviewScene(scene.sceneNumber - 1) },
                            onPickFromGallery = { pickerForScene = scene.sceneNumber }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NeonGradientButton(
                        text = if (imageGenState.isGenerating) "Generating..." else "Generate Images",
                        icon = Icons.Rounded.Image,
                        enabled = story != null && !imageGenState.isGenerating,
                        onClick = { story?.let(onGenerateAllImages) },
                        startColor = VividPurple,
                        endColor = NeonPurple,
                        testTag = "generate_5_images_button",
                        modifier = Modifier.weight(1f)
                    )
                    NeonGradientButton(
                        text = "Create Video",
                        icon = Icons.Rounded.MovieCreation,
                        enabled = story != null && !imageGenState.isGenerating,
                        onClick = onCreateVideo,
                        startColor = VideoOrangeStart,
                        endColor = VideoOrangeEnd,
                        testTag = "scenes_create_video_button",
                        modifier = Modifier.weight(1f)
                    )
                }

                BottomSafeSpacer()
            }
        }
    }

    // Reuse saved image from My AI Gallery dialog
    pickerForScene?.let { sceneNum ->
        AlertDialog(
            onDismissRequest = { pickerForScene = null },
            containerColor = palette.cardElevated,
            title = {
                Text(
                    text = "Reuse Image for Scene $sceneNum",
                    color = Color.White
                )
            },
            text = {
                if (galleryImages.isEmpty()) {
                    Text(
                        text = "MyAIGallery/Images is empty right now. Tap Generate Images or import a photo in My AI Gallery first.",
                        color = SoftMutedLavender
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(260.dp)
                    ) {
                        items(galleryImages, key = { it.id }) { img ->
                            AsyncImage(
                                model = File(img.filePath),
                                contentDescription = img.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .aspectRatio(9f / 16f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, NeonPurple, RoundedCornerShape(10.dp))
                                    .clickable {
                                        story?.let { s ->
                                            onReuseGalleryImage(s.id, sceneNum, img.filePath)
                                        }
                                        pickerForScene = null
                                    }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickerForScene = null }) {
                    Text("Close", color = NeonPurple)
                }
            }
        )
    }
}

@Composable
private fun SceneCard(
    scene: StoryScene,
    onPreview: () -> Unit,
    onPickFromGallery: () -> Unit
) {
    val palette = LocalStoryAiPalette.current
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.cardBg)
            .border(1.dp, palette.neonBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onPreview)
            .testTag("scene_card_${scene.sceneNumber}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 12f)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF2E1065), Color(0xFF150A2B)))
                ),
            contentAlignment = Alignment.Center
        ) {
            if (!scene.imagePath.isNullOrBlank()) {
                AsyncImage(
                    model = File(scene.imagePath),
                    contentDescription = "Scene ${scene.sceneNumber}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = SoftMutedLavender,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap Generate",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftMutedLavender
                    )
                }
            }

            // Number badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(VividPurple),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${scene.sceneNumber}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            // Reuse from gallery button (48dp touch target preserved via IconButton)
            IconButton(
                onClick = onPickFromGallery,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("reuse_gallery_scene_${scene.sceneNumber}")
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(GalleryGreenStart, GalleryGreenEnd))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Collections,
                        contentDescription = "Reuse saved image",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Text(
            text = scene.hindiCaption,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = HindiFontFamily),
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(10.dp)
        )
    }
}
