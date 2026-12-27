package com.example.ui

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiRepository
import com.example.ai.PreviewPlaceholderAiRepository
import com.example.data.AppLanguage
import com.example.data.AppThemePreset
import com.example.data.DailyReelPrompt
import com.example.data.GalleryMediaItem
import com.example.data.GenerationStatus
import com.example.data.MediaType
import com.example.data.PreferencesRepository
import com.example.data.PrivateGalleryManager
import com.example.data.SettingsState
import com.example.data.StoryCategory
import com.example.data.StoryItem
import com.example.data.StoryRepository
import com.example.data.StoryScene
import com.example.data.TransitionStyle
import com.example.data.db.AppDatabase
import com.example.schedule.DailyStoryScheduler
import com.example.tts.HindiVoiceManager
import com.example.tts.VoiceOption
import com.example.video.ShortsVideoCreator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VideoCreationState(
    val isCreating: Boolean = false,
    val progress: Float = 0f,
    val stageMessage: String = "",
    val finishedVideo: GalleryMediaItem? = null,
    val errorMessage: String? = null
)

data class ImageGenState(
    val isGenerating: Boolean = false,
    val currentScene: Int = 0,
    val totalScenes: Int = 5,
    val message: String = "",
    val errorMessage: String? = null
)

class StoryAiViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    val galleryManager = PrivateGalleryManager(application)
    private val repository = StoryRepository(db.storyDao(), galleryManager)
    private val prefs = PreferencesRepository(application)
    val aiRepository: AiRepository = PreviewPlaceholderAiRepository()
    val voiceManager = HindiVoiceManager(application)
    private val videoCreator = ShortsVideoCreator()

    val settings: StateFlow<SettingsState> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsState())

    val allStories: StateFlow<List<StoryItem>> = repository.observeStories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val galleryImages: StateFlow<List<GalleryMediaItem>> = repository.observeGalleryImages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val galleryVideos: StateFlow<List<GalleryMediaItem>> = repository.observeGalleryVideos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyReelPrompts: StateFlow<List<DailyReelPrompt>> = repository.observeDailyReelPrompts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isGeneratingReelPrompts = MutableStateFlow(false)
    val isGeneratingReelPrompts: StateFlow<Boolean> = _isGeneratingReelPrompts.asStateFlow()

    val todayDateKey: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val isSpeaking: StateFlow<Boolean> = voiceManager.isSpeaking
    val isHindiVoiceAvailable: StateFlow<Boolean> = voiceManager.isHindiAvailable
    val availableVoices: StateFlow<List<VoiceOption>> = voiceManager.availableVoices
    val voiceStatusMessage: StateFlow<String?> = voiceManager.statusMessage

    private val _selectedCategory = MutableStateFlow(StoryCategory.ALL)
    val selectedCategory: StateFlow<StoryCategory> = _selectedCategory.asStateFlow()

    private val _generationStatus = MutableStateFlow<GenerationStatus>(GenerationStatus.Idle)
    val generationStatus: StateFlow<GenerationStatus> = _generationStatus.asStateFlow()

    private val _latestTwoStories = MutableStateFlow<List<StoryItem>>(emptyList())
    val latestTwoStories: StateFlow<List<StoryItem>> = _latestTwoStories.asStateFlow()

    private val _activeStory = MutableStateFlow<StoryItem?>(null)
    val activeStory: StateFlow<StoryItem?> = _activeStory.asStateFlow()

    private val _activeScenes = MutableStateFlow<List<StoryScene>>(emptyList())
    val activeScenes: StateFlow<List<StoryScene>> = _activeScenes.asStateFlow()

    private val _imageGenState = MutableStateFlow(ImageGenState())
    val imageGenState: StateFlow<ImageGenState> = _imageGenState.asStateFlow()

    private val _videoState = MutableStateFlow(VideoCreationState())
    val videoState: StateFlow<VideoCreationState> = _videoState.asStateFlow()

    private val _selectedVideo = MutableStateFlow<GalleryMediaItem?>(null)
    val selectedVideo: StateFlow<GalleryMediaItem?> = _selectedVideo.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _storageBytes = MutableStateFlow(0L)
    val storageBytes: StateFlow<Long> = _storageBytes.asStateFlow()

    init {
        refreshStorageBytes()
        ensureTodayViralReelPrompts()
        viewModelScope.launch {
            DailyStoryScheduler.ensureNotificationChannel(application)
            val s = settings.value
            if (s.scheduleEnabled) {
                DailyStoryScheduler.scheduleDaily(application, s.scheduleHour, s.scheduleMinute)
            }
        }
    }

    fun ensureTodayViralReelPrompts() {
        viewModelScope.launch {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val existingToday = repository.getPromptsForDate(today)
            if (existingToday.size < 2) {
                generateFreshViralReelPrompts(silent = true)
            }
        }
    }

    fun generateFreshViralReelPrompts(silent: Boolean = false) {
        if (_isGeneratingReelPrompts.value) return
        viewModelScope.launch {
            _isGeneratingReelPrompts.value = true
            try {
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val usedTitles = repository.getAllPromptTitles()
                val newPair = aiRepository.generateTwoDailyViralReelPrompts(today, usedTitles)
                repository.saveDailyReelPrompts(newPair)
                if (!silent) {
                    _toastMessage.value = "Generated 2 brand-new viral AI video prompts!"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!silent) {
                    _toastMessage.value = e.localizedMessage ?: "Could not generate prompts."
                }
            } finally {
                _isGeneratingReelPrompts.value = false
            }
        }
    }

    fun deleteReelPrompt(id: Long) {
        viewModelScope.launch {
            repository.deleteReelPrompt(id)
            _toastMessage.value = "Prompt removed"
        }
    }

    fun selectCategory(category: StoryCategory) {
        _selectedCategory.value = category
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun refreshStorageBytes() {
        _storageBytes.value = galleryManager.computeTotalBytes()
    }

    fun generateTwoStories(category: StoryCategory, onComplete: () -> Unit) {
        _selectedCategory.value = category
        viewModelScope.launch {
            _generationStatus.value = GenerationStatus.Working(0.08f, "Starting story creator...")
            try {
                val drafts = aiRepository.generateTwoHindiStories(category) { p, msg ->
                    _generationStatus.value = GenerationStatus.Working(p, msg)
                }
                val saved = repository.saveGeneratedStories(drafts)
                _latestTwoStories.value = saved
                _generationStatus.value = GenerationStatus.Ready(saved)
                if (saved.isNotEmpty()) {
                    loadStory(saved.first().id)
                }
                onComplete()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _generationStatus.value = GenerationStatus.Error(
                    e.localizedMessage ?: "Failed to generate stories."
                )
            }
        }
    }

    fun resetGenerationState() {
        _generationStatus.value = GenerationStatus.Idle
    }

    fun loadStory(storyId: Long) {
        viewModelScope.launch {
            val story = repository.getStoryWithScenes(storyId)
            _activeStory.value = story
            if (story != null) {
                _activeScenes.value = story.scenes
            }
        }
    }

    fun openVideo(video: GalleryMediaItem) {
        _selectedVideo.value = video
        video.storyId?.let { loadStory(it) }
    }

    fun loadVideoById(videoId: Long) {
        viewModelScope.launch {
            val item = repository.getMediaById(videoId)
            if (item != null) {
                _selectedVideo.value = item
                item.storyId?.let { loadStory(it) }
            }
        }
    }

    fun generateAllFiveImages(story: StoryItem) {
        if (_imageGenState.value.isGenerating) return
        viewModelScope.launch {
            _imageGenState.value = ImageGenState(
                isGenerating = true,
                currentScene = 0,
                totalScenes = story.scenes.size.coerceAtLeast(5),
                message = "Creating 5 scene previews in MyAIGallery/Images..."
            )
            try {
                val scenes = story.scenes
                scenes.forEachIndexed { idx, scene ->
                    _imageGenState.value = ImageGenState(
                        isGenerating = true,
                        currentScene = idx + 1,
                        totalScenes = scenes.size,
                        message = "Saving Scene ${idx + 1}/${scenes.size} to private gallery..."
                    )
                    val bitmap = aiRepository.generateSceneImage(story, scene)
                    repository.saveSceneImageToGallery(
                        storyId = story.id,
                        sceneNumber = scene.sceneNumber,
                        title = "${story.titleHindi} - Scene ${scene.sceneNumber}",
                        bitmap = bitmap,
                        isSamplePreview = true
                    )
                    if (!bitmap.isRecycled) bitmap.recycle()
                }
                val updated = repository.getStoryWithScenes(story.id)
                _activeStory.value = updated
                _activeScenes.value = updated?.scenes.orEmpty()
                refreshStorageBytes()
                _imageGenState.value = ImageGenState(isGenerating = false)
                _toastMessage.value = "All 5 scenes saved privately in MyAIGallery/Images"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _imageGenState.value = ImageGenState(
                    isGenerating = false,
                    errorMessage = e.localizedMessage ?: "Image generation failed."
                )
            }
        }
    }

    fun assignSavedImageToScene(storyId: Long, sceneNumber: Int, imagePath: String) {
        viewModelScope.launch {
            repository.assignGalleryImageToScene(storyId, sceneNumber, imagePath)
            val updated = repository.getStoryWithScenes(storyId)
            _activeStory.value = updated
            _activeScenes.value = updated?.scenes.orEmpty()
            _toastMessage.value = "Scene $sceneNumber updated from My AI Gallery"
        }
    }

    fun importImageToPrivateGallery(uri: Uri) {
        viewModelScope.launch {
            val saved = repository.importPhotoToPrivateGallery(uri)
            if (saved != null) {
                refreshStorageBytes()
                _toastMessage.value = "Imported into MyAIGallery/Images"
            } else {
                _toastMessage.value = "Could not import selected photo"
            }
        }
    }

    fun speakText(text: String) {
        val current = settings.value
        voiceManager.speakHindi(text, current.selectedVoiceName, current.speechRate)
    }

    fun speakTwoStories() {
        val stories = _latestTwoStories.value.ifEmpty { allStories.value.take(2) }
        if (stories.isEmpty()) {
            _toastMessage.value = "Generate stories first to play narration."
            return
        }
        val combined = stories.mapIndexed { idx, s ->
            "कहानी ${idx + 1}. ${s.titleHindi}. ${s.narrationHindi}"
        }.joinToString(" ... ")
        speakText(combined)
    }

    fun stopSpeaking() {
        voiceManager.stop()
    }

    fun createShortsVideo(
        story: StoryItem,
        transitionStyle: TransitionStyle,
        includeMusic: Boolean,
        onCreated: (GalleryMediaItem) -> Unit
    ) {
        if (_videoState.value.isCreating) return
        viewModelScope.launch {
            _videoState.value = VideoCreationState(
                isCreating = true,
                progress = 0.04f,
                stageMessage = "Preparing 5 scene images..."
            )
            val bitmaps = mutableListOf<Bitmap>()
            try {
                val scenes = story.scenes
                if (scenes.isEmpty()) {
                    throw IllegalStateException("Story scenes are missing.")
                }
                for (scene in scenes) {
                    val loaded = scene.imagePath?.let { videoCreator.loadBitmapFromFile(it) }
                    if (loaded != null) {
                        bitmaps.add(loaded)
                    } else {
                        val generated = aiRepository.generateSceneImage(story, scene)
                        repository.saveSceneImageToGallery(
                            storyId = story.id,
                            sceneNumber = scene.sceneNumber,
                            title = "${story.titleHindi} - Scene ${scene.sceneNumber}",
                            bitmap = generated,
                            isSamplePreview = true
                        )
                        bitmaps.add(generated)
                    }
                }
                val updated = repository.getStoryWithScenes(story.id)
                _activeStory.value = updated
                _activeScenes.value = updated?.scenes.orEmpty()

                val outputFile = galleryManager.createVideoFile(story.titleHindi)
                val result = videoCreator.createShortVideo(
                    story = updated ?: story,
                    sceneBitmaps = bitmaps,
                    outputFile = outputFile,
                    transitionStyle = transitionStyle,
                    includeBackgroundMusic = includeMusic
                ) { p, stage ->
                    _videoState.value = VideoCreationState(
                        isCreating = true,
                        progress = p,
                        stageMessage = stage
                    )
                }

                val savedMedia = repository.saveFinishedVideo(
                    story = updated ?: story,
                    videoFile = result.file,
                    durationMs = result.durationMs
                )
                _selectedVideo.value = savedMedia
                _videoState.value = VideoCreationState(
                    isCreating = false,
                    progress = 1f,
                    stageMessage = "Saved in MyAIGallery/Videos",
                    finishedVideo = savedMedia
                )
                refreshStorageBytes()

                if (settings.value.notificationsEnabled && settings.value.notifyWhenReady) {
                    DailyStoryScheduler.showStoryReadyNotification(
                        getApplication(),
                        "Your 9:16 Short is Ready!",
                        "${story.titleHindi} is saved inside My AI Gallery."
                    )
                }
                onCreated(savedMedia)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _videoState.value = VideoCreationState(
                    isCreating = false,
                    errorMessage = e.localizedMessage ?: "Video creation failed."
                )
            } finally {
                bitmaps.forEach { if (!it.isRecycled) it.recycle() }
            }
        }
    }

    fun resetVideoCreationState() {
        _videoState.value = VideoCreationState()
    }

    fun renameMedia(item: GalleryMediaItem, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            val ok = repository.renameMedia(item, newTitle)
            if (ok) {
                _toastMessage.value = "Renamed successfully"
                if (_selectedVideo.value?.id == item.id) {
                    _selectedVideo.value = repository.getMediaById(item.id)
                }
            } else {
                _toastMessage.value = "Could not rename file"
            }
        }
    }

    fun deleteMedia(item: GalleryMediaItem) {
        viewModelScope.launch {
            repository.deleteMedia(item)
            refreshStorageBytes()
            if (_selectedVideo.value?.id == item.id) {
                _selectedVideo.value = null
            }
            _toastMessage.value = "Removed from My AI Gallery"
        }
    }

    fun clearGallery(type: MediaType?) {
        viewModelScope.launch {
            when (type) {
                MediaType.IMAGE -> repository.clearGalleryImages()
                MediaType.VIDEO -> repository.clearGalleryVideos()
                null -> repository.clearAllGallery()
            }
            refreshStorageBytes()
            _toastMessage.value = when (type) {
                MediaType.IMAGE -> "All images cleared from MyAIGallery/Images"
                MediaType.VIDEO -> "All videos cleared from MyAIGallery/Videos"
                null -> "Private My AI Gallery cleared"
            }
        }
    }

    fun approveAndBuildShareIntent(video: GalleryMediaItem): Intent? {
        return try {
            viewModelScope.launch {
                repository.setVideoUploadApproved(video.id, true)
                _selectedVideo.value = video.copy(uploadApproved = true)
            }
            val uri = galleryManager.getShareUri(video.filePath)
            val description = buildString {
                if (video.youtubeTitle.isNotBlank()) appendLine(video.youtubeTitle)
                if (video.youtubeDescription.isNotBlank()) appendLine(video.youtubeDescription)
                if (video.youtubeHashtags.isNotBlank()) append(video.youtubeHashtags)
            }.trim()

            Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, video.youtubeTitle.ifBlank { video.title })
                putExtra(Intent.EXTRA_TEXT, description)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (e: Exception) {
            _toastMessage.value = "Could not open share sheet: ${e.localizedMessage}"
            null
        }
    }

    fun shareImageIntent(image: GalleryMediaItem): Intent? {
        return try {
            val uri = galleryManager.getShareUri(image.filePath)
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, image.title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (e: Exception) {
            _toastMessage.value = "Could not share image: ${e.localizedMessage}"
            null
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setNotificationsEnabled(enabled) }
    }

    fun setScheduleEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setScheduleEnabled(enabled)
            val s = settings.value
            if (enabled) {
                DailyStoryScheduler.scheduleDaily(getApplication(), s.scheduleHour, s.scheduleMinute)
                _toastMessage.value = "Daily reminder scheduled for ${DailyStoryScheduler.formatTime(s.scheduleHour, s.scheduleMinute)}"
            } else {
                DailyStoryScheduler.cancelDaily(getApplication())
                _toastMessage.value = "Daily schedule paused"
            }
        }
    }

    fun setScheduleTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            prefs.setScheduleTime(hour, minute)
            if (settings.value.scheduleEnabled) {
                DailyStoryScheduler.scheduleDaily(getApplication(), hour, minute)
            }
            _toastMessage.value = "Daily time set to ${DailyStoryScheduler.formatTime(hour, minute)}"
        }
    }

    fun setAutoGenerateStories(enabled: Boolean) {
        viewModelScope.launch { prefs.setAutoGenerateStories(enabled) }
    }

    fun setAutoCreateVideos(enabled: Boolean) {
        viewModelScope.launch { prefs.setAutoCreateVideos(enabled) }
    }

    fun setNotifyWhenReady(enabled: Boolean) {
        viewModelScope.launch { prefs.setNotifyWhenReady(enabled) }
    }

    fun sendTestNotification() {
        DailyStoryScheduler.showStoryReadyNotification(
            getApplication(),
            "My Automatic Story AI • 6:00 PM Reminder",
            "Time to create today's 2 Hindi stories and save your vertical Shorts in My AI Gallery!"
        )
        _toastMessage.value = "Reminder notification sent"
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefs.setLanguage(language) }
    }

    fun setThemePreset(preset: AppThemePreset) {
        viewModelScope.launch { prefs.setThemePreset(preset) }
    }

    fun setSelectedVoice(voiceName: String) {
        viewModelScope.launch {
            prefs.setSelectedVoiceName(voiceName)
            voiceManager.applyVoiceSettings(voiceName, settings.value.speechRate)
        }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch {
            prefs.setSpeechRate(rate)
            voiceManager.applyVoiceSettings(settings.value.selectedVoiceName, rate)
        }
    }

    fun setIncludeBackgroundMusic(enabled: Boolean) {
        viewModelScope.launch { prefs.setIncludeBackgroundMusic(enabled) }
    }

    fun setIncludeVoiceNarration(enabled: Boolean) {
        viewModelScope.launch { prefs.setIncludeVoiceNarration(enabled) }
    }

    fun setTransitionStyle(style: TransitionStyle) {
        viewModelScope.launch { prefs.setTransitionStyle(style) }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.shutdown()
    }
}
