package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.MediaType
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.BottomSafeSpacer
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.StoryTopBar
import com.example.ui.components.formatFileSize
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GalleryGreenEnd
import com.example.ui.theme.GalleryGreenStart
import com.example.ui.theme.HindiFontFamily
import com.example.ui.theme.LocalStoryAiPalette
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftMutedLavender
import com.example.ui.theme.SuccessGreenBright
import com.example.ui.theme.VividPurple
import java.io.File

@Composable
fun MyAiGalleryScreen(
    initialTab: Int,
    images: List<GalleryMediaItem>,
    videos: List<GalleryMediaItem>,
    onBack: () -> Unit,
    onImportPhoto: (android.net.Uri) -> Unit,
    onSelectVideo: (GalleryMediaItem) -> Unit,
    onRenameMedia: (GalleryMediaItem, String) -> Unit,
    onDeleteMedia: (GalleryMediaItem) -> Unit,
    onClearTab: (MediaType) -> Unit,
    onShareImage: (GalleryMediaItem) -> Unit
) {
    val palette = LocalStoryAiPalette.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var previewImage by remember { mutableStateOf<GalleryMediaItem?>(null) }
    var renameTarget by remember { mutableStateOf<GalleryMediaItem?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<GalleryMediaItem?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportPhoto(uri)
    }

    val activeType = if (selectedTab == 0) MediaType.IMAGE else MediaType.VIDEO
    val activeItems = if (selectedTab == 0) images else videos

    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            StoryTopBar(
                title = "MY AI GALLERY",
                onBack = onBack,
                trailing = {
                    if (selectedTab == 0) {
                        IconButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .testTag("gallery_import_photo_button")
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(GalleryGreenStart, GalleryGreenEnd)))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = "Import image into private gallery",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                // Separate Images & Videos Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.cardBg)
                        .border(1.dp, palette.neonBorder, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GalleryTabButton(
                        label = "Images (${images.size})",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        testTag = "gallery_tab_images",
                        modifier = Modifier.weight(1f)
                    )
                    GalleryTabButton(
                        label = "Videos (${videos.size})",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        testTag = "gallery_tab_videos",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Private folder badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.cardElevated.copy(alpha = 0.7f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = NeonPurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (selectedTab == 0) {
                            "Private Folder: MyAIGallery/Images (Hidden from Phone Gallery)"
                        } else {
                            "Private Folder: MyAIGallery/Videos (Hidden from Phone Gallery)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftMutedLavender
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (activeItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (selectedTab == 0) Icons.Rounded.Image else Icons.Rounded.VideoLibrary,
                                contentDescription = null,
                                tint = NeonPurple.copy(alpha = 0.7f),
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (selectedTab == 0) {
                                    "No saved images yet"
                                } else {
                                    "No saved Shorts videos yet"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (selectedTab == 0) {
                                    "Generate story scenes or tap + to import privately."
                                } else {
                                    "Create a 9:16 YouTube Short from any story to save it here."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftMutedLavender
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(activeItems, key = { it.id }) { item ->
                            GalleryMediaCard(
                                item = item,
                                onClick = {
                                    if (item.type == MediaType.IMAGE) previewImage = item
                                    else onSelectVideo(item)
                                },
                                onRename = {
                                    renameTarget = item
                                    renameText = item.title
                                },
                                onDelete = { deleteTarget = item }
                            )
                        }
                    }
                }

                if (activeItems.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    NeonGradientButton(
                        text = "Clear ${if (selectedTab == 0) "Images" else "Videos"} Folder",
                        icon = Icons.Rounded.Delete,
                        onClick = { showClearConfirm = true },
                        startColor = Color(0xFF7F1D1D),
                        endColor = DangerRed,
                        height = 48.dp,
                        testTag = "clear_gallery_button"
                    )
                }

                BottomSafeSpacer()
            }
        }
    }

    // Full-screen Image Preview Dialog
    previewImage?.let { img ->
        AlertDialog(
            onDismissRequest = { previewImage = null },
            containerColor = palette.cardElevated,
            title = {
                Text(
                    text = img.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = HindiFontFamily),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AsyncImage(
                        model = File(img.filePath),
                        contentDescription = img.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(9f / 14f)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${img.fileName} • ${formatFileSize(img.fileSizeBytes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftMutedLavender
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onShareImage(img)
                    previewImage = null
                }) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share")
                }
            },
            dismissButton = {
                TextButton(onClick = { previewImage = null }) {
                    Text("Close", color = SoftMutedLavender)
                }
            }
        )
    }

    // Rename Dialog
    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = palette.cardElevated,
            title = { Text("Rename File", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("New name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("rename_media_input")
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameMedia(target, renameText)
                    renameTarget = null
                }) {
                    Text("Save", color = NeonPurple)
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text("Cancel", color = SoftMutedLavender)
                }
            }
        )
    }

    // Delete single item dialog
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = palette.cardElevated,
            title = { Text("Delete from My AI Gallery?", color = Color.White) },
            text = {
                Text(
                    text = "This permanently removes \"${target.fileName}\" from your private app folder.",
                    color = SoftMutedLavender
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteMedia(target)
                    deleteTarget = null
                }) {
                    Text("Delete", color = DangerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancel", color = SoftMutedLavender)
                }
            }
        )
    }

    // Clear tab folder dialog
    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = palette.cardElevated,
            title = { Text("Clear ${if (selectedTab == 0) "Images" else "Videos"}?", color = Color.White) },
            text = {
                Text(
                    text = "All saved files inside MyAIGallery/${if (selectedTab == 0) "Images" else "Videos"} will be permanently deleted.",
                    color = SoftMutedLavender
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onClearTab(activeType)
                    showClearConfirm = false
                }) {
                    Text("Clear All", color = DangerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = SoftMutedLavender)
                }
            }
        )
    }
}

@Composable
private fun GalleryTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) Brush.horizontalGradient(listOf(VividPurple, NeonPurple))
                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else SoftMutedLavender
        )
    }
}

@Composable
private fun GalleryMediaCard(
    item: GalleryMediaItem,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalStoryAiPalette.current
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.cardBg)
            .border(1.dp, palette.neonBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("gallery_item_${item.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 11f)
                .background(Color(0xFF160B2C)),
            contentAlignment = Alignment.Center
        ) {
            if (item.type == MediaType.IMAGE) {
                AsyncImage(
                    model = File(item.filePath),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(VividPurple, NeonPurple))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play video",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${(item.durationMs / 1000).coerceAtLeast(1)}s • 9:16 MP4",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
                if (item.uploadApproved) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SuccessGreenBright)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Approved", style = MaterialTheme.typography.labelSmall, color = Color.Black)
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = HindiFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = formatFileSize(item.fileSizeBytes),
                style = MaterialTheme.typography.labelSmall,
                color = SoftMutedLavender
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onRename,
                    modifier = Modifier.testTag("rename_item_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Rename",
                        tint = NeonPurple,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_item_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Delete",
                        tint = DangerRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
