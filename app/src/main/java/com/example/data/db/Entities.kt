package com.example.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titleHindi: String,
    val summaryHindi: String,
    val narrationHindi: String,
    val categoryId: String,
    val characterProfile: String,
    val durationSeconds: Int,
    val youtubeTitle: String,
    val youtubeDescription: String,
    val youtubeHashtags: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isSamplePreview: Boolean = true
)

@Entity(
    tableName = "scenes",
    foreignKeys = [
        ForeignKey(
            entity = StoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["storyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("storyId")]
)
data class SceneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val storyId: Long,
    val sceneNumber: Int,
    val hindiCaption: String,
    val imagePrompt: String,
    val durationSeconds: Int,
    val imagePath: String? = null,
    val isSamplePreview: Boolean = true
)

@Entity(tableName = "gallery_media")
data class GalleryMediaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "IMAGE" or "VIDEO"
    val fileName: String,
    val filePath: String,
    val title: String,
    val storyId: Long? = null,
    val sceneNumber: Int? = null,
    val youtubeTitle: String = "",
    val youtubeDescription: String = "",
    val youtubeHashtags: String = "",
    val uploadApproved: Boolean = false,
    val durationMs: Long = 0L,
    val fileSizeBytes: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val isSamplePreview: Boolean = true
)

@Entity(tableName = "daily_reel_prompts")
data class DailyReelPromptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val title: String,
    val trendStyle: String,
    val hookLine: String,
    val fullVideoPrompt: String,
    val curiosityPayoff: String,
    val visualStyleTags: String,
    val hashtags: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isSamplePreview: Boolean = true
)
