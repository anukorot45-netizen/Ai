package com.example.data

import android.graphics.Bitmap
import android.net.Uri
import com.example.data.db.DailyReelPromptEntity
import com.example.data.db.GalleryMediaEntity
import com.example.data.db.SceneEntity
import com.example.data.db.StoryDao
import com.example.data.db.StoryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

class StoryRepository(
    private val dao: StoryDao,
    val galleryManager: PrivateGalleryManager
) {

    fun observeStories(): Flow<List<StoryItem>> =
        dao.observeStories().map { list ->
            list.map { entity -> entity.toDomain(emptyList()) }
        }

    fun observeScenes(storyId: Long): Flow<List<StoryScene>> =
        dao.observeScenesForStory(storyId).map { list ->
            list.map { it.toDomain() }
        }

    fun observeGalleryImages(): Flow<List<GalleryMediaItem>> =
        dao.observeGalleryImages().map { list ->
            list.filter { File(it.filePath).exists() }.map { it.toDomain() }
        }

    fun observeGalleryVideos(): Flow<List<GalleryMediaItem>> =
        dao.observeGalleryVideos().map { list ->
            list.filter { File(it.filePath).exists() }.map { it.toDomain() }
        }

    fun observeDailyReelPrompts(): Flow<List<DailyReelPrompt>> =
        dao.observeDailyReelPrompts().map { list -> list.map { it.toDomain() } }

    suspend fun getPromptsForDate(dateKey: String): List<DailyReelPrompt> =
        dao.getPromptsForDate(dateKey).map { it.toDomain() }

    suspend fun getAllPromptTitles(): Set<String> =
        dao.getAllPromptTitles().toSet()

    suspend fun saveDailyReelPrompts(prompts: List<DailyReelPrompt>) {
        dao.insertDailyReelPrompts(
            prompts.map { p ->
                DailyReelPromptEntity(
                    dateKey = p.dateKey,
                    title = p.title,
                    trendStyle = p.trendStyle,
                    hookLine = p.hookLine,
                    fullVideoPrompt = p.fullVideoPrompt,
                    curiosityPayoff = p.curiosityPayoff,
                    visualStyleTags = p.visualStyleTags,
                    hashtags = p.hashtags,
                    createdAt = p.createdAt,
                    isSamplePreview = p.isSamplePreview
                )
            }
        )
    }

    suspend fun deleteReelPrompt(id: Long) = dao.deleteReelPromptById(id)

    suspend fun getStoryWithScenes(storyId: Long): StoryItem? {
        val story = dao.getStoryById(storyId) ?: return null
        val scenes = dao.getScenesForStory(storyId).map { it.toDomain() }
        return story.toDomain(scenes)
    }

    suspend fun saveGeneratedStories(stories: List<StoryItem>): List<StoryItem> {
        return stories.map { draft ->
            val storyId = dao.insertStory(
                StoryEntity(
                    titleHindi = draft.titleHindi,
                    summaryHindi = draft.summaryHindi,
                    narrationHindi = draft.narrationHindi,
                    categoryId = draft.category.id,
                    characterProfile = draft.characterProfile,
                    durationSeconds = draft.durationSeconds,
                    youtubeTitle = draft.youtubeTitle,
                    youtubeDescription = draft.youtubeDescription,
                    youtubeHashtags = draft.youtubeHashtags,
                    createdAt = draft.createdAt,
                    isSamplePreview = draft.isSamplePreview
                )
            )
            val sceneEntities = draft.scenes.map { scene ->
                SceneEntity(
                    storyId = storyId,
                    sceneNumber = scene.sceneNumber,
                    hindiCaption = scene.hindiCaption,
                    imagePrompt = scene.imagePrompt,
                    durationSeconds = scene.durationSeconds,
                    imagePath = scene.imagePath,
                    isSamplePreview = scene.isSamplePreview
                )
            }
            dao.insertScenes(sceneEntities)
            val savedScenes = dao.getScenesForStory(storyId).map { it.toDomain() }
            draft.copy(id = storyId, scenes = savedScenes)
        }
    }

    suspend fun saveSceneImageToGallery(
        storyId: Long,
        sceneNumber: Int,
        title: String,
        bitmap: Bitmap,
        isSamplePreview: Boolean
    ): GalleryMediaItem {
        val file = galleryManager.saveBitmapToImages(
            bitmap = bitmap,
            baseName = "story_${storyId}_scene_${sceneNumber}"
        )
        dao.updateSceneImage(storyId, sceneNumber, file.absolutePath, isSamplePreview)
        val id = dao.insertMedia(
            GalleryMediaEntity(
                type = MediaType.IMAGE.name,
                fileName = file.name,
                filePath = file.absolutePath,
                title = title,
                storyId = storyId,
                sceneNumber = sceneNumber,
                fileSizeBytes = file.length(),
                createdAt = System.currentTimeMillis(),
                isSamplePreview = isSamplePreview
            )
        )
        return GalleryMediaItem(
            id = id,
            type = MediaType.IMAGE,
            fileName = file.name,
            filePath = file.absolutePath,
            title = title,
            storyId = storyId,
            sceneNumber = sceneNumber,
            fileSizeBytes = file.length(),
            isSamplePreview = isSamplePreview
        )
    }

    suspend fun importPhotoToPrivateGallery(uri: Uri): GalleryMediaItem? {
        val file = galleryManager.importImageFromUri(uri, "imported_${System.currentTimeMillis()}")
            ?: return null
        val id = dao.insertMedia(
            GalleryMediaEntity(
                type = MediaType.IMAGE.name,
                fileName = file.name,
                filePath = file.absolutePath,
                title = "Imported Image",
                fileSizeBytes = file.length(),
                createdAt = System.currentTimeMillis(),
                isSamplePreview = false
            )
        )
        return GalleryMediaItem(
            id = id,
            type = MediaType.IMAGE,
            fileName = file.name,
            filePath = file.absolutePath,
            title = "Imported Image",
            fileSizeBytes = file.length(),
            isSamplePreview = false
        )
    }

    suspend fun assignGalleryImageToScene(
        storyId: Long,
        sceneNumber: Int,
        imagePath: String
    ) {
        dao.updateSceneImage(storyId, sceneNumber, imagePath, isSamplePreview = false)
    }

    suspend fun saveFinishedVideo(
        story: StoryItem,
        videoFile: File,
        durationMs: Long
    ): GalleryMediaItem {
        val entity = GalleryMediaEntity(
            type = MediaType.VIDEO.name,
            fileName = videoFile.name,
            filePath = videoFile.absolutePath,
            title = story.titleHindi,
            storyId = story.id,
            youtubeTitle = story.youtubeTitle,
            youtubeDescription = story.youtubeDescription,
            youtubeHashtags = story.youtubeHashtags,
            uploadApproved = false,
            durationMs = durationMs,
            fileSizeBytes = videoFile.length(),
            createdAt = System.currentTimeMillis(),
            isSamplePreview = story.isSamplePreview
        )
        val id = dao.insertMedia(entity)
        return entity.copy(id = id).toDomain()
    }

    suspend fun getMediaById(id: Long): GalleryMediaItem? =
        dao.getMediaById(id)?.toDomain()

    suspend fun renameMedia(item: GalleryMediaItem, newTitle: String): Boolean {
        val renamed = galleryManager.renameFile(item.filePath, newTitle) ?: return false
        dao.renameMedia(item.id, renamed.name, renamed.absolutePath, newTitle.trim())
        return true
    }

    suspend fun deleteMedia(item: GalleryMediaItem) {
        galleryManager.deleteFile(item.filePath)
        dao.deleteMediaById(item.id)
    }

    suspend fun setVideoUploadApproved(videoId: Long, approved: Boolean) {
        dao.updateUploadApproved(videoId, approved)
    }

    suspend fun clearGalleryImages() {
        galleryManager.clearImages()
        dao.deleteMediaByType(MediaType.IMAGE.name)
    }

    suspend fun clearGalleryVideos() {
        galleryManager.clearVideos()
        dao.deleteMediaByType(MediaType.VIDEO.name)
    }

    suspend fun clearAllGallery() {
        galleryManager.clearAll()
        dao.deleteAllMedia()
    }

    private fun StoryEntity.toDomain(scenes: List<StoryScene>) = StoryItem(
        id = id,
        titleHindi = titleHindi,
        summaryHindi = summaryHindi,
        narrationHindi = narrationHindi,
        category = StoryCategory.fromId(categoryId),
        characterProfile = characterProfile,
        durationSeconds = durationSeconds,
        youtubeTitle = youtubeTitle,
        youtubeDescription = youtubeDescription,
        youtubeHashtags = youtubeHashtags,
        createdAt = createdAt,
        isSamplePreview = isSamplePreview,
        scenes = scenes
    )

    private fun SceneEntity.toDomain() = StoryScene(
        id = id,
        storyId = storyId,
        sceneNumber = sceneNumber,
        hindiCaption = hindiCaption,
        imagePrompt = imagePrompt,
        durationSeconds = durationSeconds,
        imagePath = imagePath?.takeIf { File(it).exists() },
        isSamplePreview = isSamplePreview
    )

    private fun GalleryMediaEntity.toDomain() = GalleryMediaItem(
        id = id,
        type = if (type == MediaType.VIDEO.name) MediaType.VIDEO else MediaType.IMAGE,
        fileName = fileName,
        filePath = filePath,
        title = title,
        storyId = storyId,
        sceneNumber = sceneNumber,
        youtubeTitle = youtubeTitle,
        youtubeDescription = youtubeDescription,
        youtubeHashtags = youtubeHashtags,
        uploadApproved = uploadApproved,
        durationMs = durationMs,
        fileSizeBytes = fileSizeBytes,
        createdAt = createdAt,
        isSamplePreview = isSamplePreview
    )

    private fun DailyReelPromptEntity.toDomain() = DailyReelPrompt(
        id = id,
        dateKey = dateKey,
        title = title,
        trendStyle = trendStyle,
        hookLine = hookLine,
        fullVideoPrompt = fullVideoPrompt,
        curiosityPayoff = curiosityPayoff,
        visualStyleTags = visualStyleTags,
        hashtags = hashtags,
        createdAt = createdAt,
        isSamplePreview = isSamplePreview
    )
}
