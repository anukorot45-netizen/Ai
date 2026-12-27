package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.StoryCategory
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.PreviewModeNoticeBanner
import com.example.ui.components.StoryTopBar
import com.example.ui.theme.AdventureBottom
import com.example.ui.theme.AdventureTop
import com.example.ui.theme.AllStoriesBottom
import com.example.ui.theme.AllStoriesTop
import com.example.ui.theme.EmotionalBottom
import com.example.ui.theme.EmotionalTop
import com.example.ui.theme.FamilyBottom
import com.example.ui.theme.FamilyTop
import com.example.ui.theme.MoralBottom
import com.example.ui.theme.MoralTop
import com.example.ui.theme.MysteryBottom
import com.example.ui.theme.MysteryTop
import com.example.ui.theme.SoftMutedLavender
import com.example.ui.theme.SuspenseBottom
import com.example.ui.theme.SuspenseTop
import com.example.ui.theme.VillageBottom
import com.example.ui.theme.VillageTop

@Composable
fun CategorySelectionScreen(
    onBack: () -> Unit,
    onSelectCategory: (StoryCategory) -> Unit
) {
    AtmosphericBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            StoryTopBar(title = "Select Category", onBack = onBack)

            PreviewModeNoticeBanner(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                text = "Tap any category to generate 2 Hindi stories (15–30s, 5 scenes each). Sample preview mode active."
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(18.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                items(StoryCategory.entries, key = { it.id }) { category ->
                    val (top, bottom, icon) = categoryStyle(category)
                    Box(
                        modifier = Modifier
                            .aspectRatio(1.05f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Brush.verticalGradient(listOf(top, bottom)))
                            .border(1.2.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                            .clickable { onSelectCategory(category) }
                            .testTag("category_card_${category.id}")
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = category.labelEn,
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = category.labelEn,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = category.labelHi,
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftMutedLavender,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun categoryStyle(category: StoryCategory): Triple<Color, Color, ImageVector> = when (category) {
    StoryCategory.EMOTIONAL -> Triple(EmotionalTop, EmotionalBottom, Icons.Rounded.Favorite)
    StoryCategory.SUSPENSE -> Triple(SuspenseTop, SuspenseBottom, Icons.Rounded.Visibility)
    StoryCategory.MYSTERY -> Triple(MysteryTop, MysteryBottom, Icons.Rounded.Search)
    StoryCategory.VILLAGE -> Triple(VillageTop, VillageBottom, Icons.Rounded.Home)
    StoryCategory.FAMILY -> Triple(FamilyTop, FamilyBottom, Icons.Rounded.Groups)
    StoryCategory.MORAL -> Triple(MoralTop, MoralBottom, Icons.Rounded.Balance)
    StoryCategory.ADVENTURE -> Triple(AdventureTop, AdventureBottom, Icons.Rounded.Explore)
    StoryCategory.ALL -> Triple(AllStoriesTop, AllStoriesBottom, Icons.Rounded.AutoStories)
}
