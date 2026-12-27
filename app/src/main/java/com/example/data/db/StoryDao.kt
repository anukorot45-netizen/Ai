package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StoryDao {
    @Query("SELECT * FROM stories ORDER BY createdAt DESC")
    fun observeStories(): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories ORDER BY createdAt DESC LIMIT 2")
    fun observeLatestStories(): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories WHERE id = :storyId LIMIT 1")
    suspend fun getStoryById(storyId: Long): StoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: StoryEntity): Long

    @Query("DELETE FROM stories WHERE id = :storyId")
    suspend fun deleteStory(storyId: Long)

    @Query("SELECT * FROM scenes WHERE storyId = :storyId ORDER BY sceneNumber ASC")
    fun observeScenesForStory(storyId: Long): Flow<List<SceneEntity>>

    @Query("SELECT * FROM scenes WHERE storyId = :storyId ORDER BY sceneNumber ASC")
    suspend fun getScenesForStory(storyId: Long): List<SceneEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScenes(scenes: List<SceneEntity>)

    @Query("UPDATE scenes SET imagePath = :imagePath, isSamplePreview = :isSamplePreview WHERE storyId = :storyId AND sceneNumber = :sceneNumber")
    suspend fun updateSceneImage(
        storyId: Long,
        sceneNumber: Int,
        imagePath: String?,
        isSamplePreview: Boolean
    )

    @Query("SELECT * FROM gallery_media WHERE type = 'IMAGE' ORDER BY createdAt DESC")
    fun observeGalleryImages(): Flow<List<GalleryMediaEntity>>

    @Query("SELECT * FROM gallery_media WHERE type = 'VIDEO' ORDER BY createdAt DESC")
    fun observeGalleryVideos(): Flow<List<GalleryMediaEntity>>

    @Query("SELECT * FROM gallery_media ORDER BY createdAt DESC")
    fun observeAllGalleryMedia(): Flow<List<GalleryMediaEntity>>

    @Query("SELECT * FROM gallery_media WHERE id = :mediaId LIMIT 1")
    suspend fun getMediaById(mediaId: Long): GalleryMediaEntity?

    @Query("SELECT * FROM gallery_media WHERE filePath = :path LIMIT 1")
    suspend fun getMediaByPath(path: String): GalleryMediaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: GalleryMediaEntity): Long

    @Query("UPDATE gallery_media SET fileName = :fileName, filePath = :filePath, title = :title WHERE id = :id")
    suspend fun renameMedia(id: Long, fileName: String, filePath: String, title: String)

    @Query("UPDATE gallery_media SET uploadApproved = :approved WHERE id = :id")
    suspend fun updateUploadApproved(id: Long, approved: Boolean)

    @Query("DELETE FROM gallery_media WHERE id = :id")
    suspend fun deleteMediaById(id: Long)

    @Query("DELETE FROM gallery_media WHERE type = :type")
    suspend fun deleteMediaByType(type: String)

    @Query("DELETE FROM gallery_media")
    suspend fun deleteAllMedia()

    @Query("SELECT * FROM daily_reel_prompts ORDER BY dateKey DESC, createdAt DESC")
    fun observeDailyReelPrompts(): Flow<List<DailyReelPromptEntity>>

    @Query("SELECT * FROM daily_reel_prompts WHERE dateKey = :dateKey ORDER BY createdAt DESC")
    suspend fun getPromptsForDate(dateKey: String): List<DailyReelPromptEntity>

    @Query("SELECT title FROM daily_reel_prompts")
    suspend fun getAllPromptTitles(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyReelPrompts(prompts: List<DailyReelPromptEntity>)

    @Query("DELETE FROM daily_reel_prompts WHERE id = :id")
    suspend fun deleteReelPromptById(id: Long)
}
