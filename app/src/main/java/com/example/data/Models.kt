package com.example.data

enum class StoryCategory(
    val id: String,
    val labelEn: String,
    val labelHi: String
) {
    EMOTIONAL("emotional", "Emotional", "भावुक"),
    SUSPENSE("suspense", "Suspense", "सस्पेंस"),
    MYSTERY("mystery", "Mystery", "रहस्य"),
    VILLAGE("village", "Village", "गाँव की कहानी"),
    FAMILY("family", "Family", "परिवार"),
    MORAL("moral", "Moral", "शिक्षाप्रद"),
    ADVENTURE("adventure", "Adventure", "रोमांच"),
    ALL("all", "All Stories", "सभी कहानियाँ");

    companion object {
        fun fromId(id: String): StoryCategory =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: ALL
    }
}

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी (Hindi)"),
    HINGLISH("hi-en", "Hinglish")
}

enum class AppThemePreset(val id: String, val label: String) {
    MIDNIGHT_NEON("midnight", "Midnight Neon Purple"),
    ROYAL_VIOLET("royal", "Royal Violet Dark"),
    DEEP_OBSIDIAN("obsidian", "Pure Obsidian Black")
}

enum class TransitionStyle(val id: String, val label: String) {
    CROSSFADE("crossfade", "Smooth Crossfade"),
    ZOOM_IN("zoom", "Ken Burns Zoom"),
    SLIDE_UP("slide", "Vertical Slide")
}

data class StoryScene(
    val id: Long = 0,
    val storyId: Long,
    val sceneNumber: Int,
    val hindiCaption: String,
    val imagePrompt: String,
    val durationSeconds: Int,
    val imagePath: String? = null,
    val isSamplePreview: Boolean = true
)

data class StoryItem(
    val id: Long = 0,
    val titleHindi: String,
    val summaryHindi: String,
    val narrationHindi: String,
    val category: StoryCategory,
    val characterProfile: String,
    val durationSeconds: Int,
    val youtubeTitle: String,
    val youtubeDescription: String,
    val youtubeHashtags: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isSamplePreview: Boolean = true,
    val scenes: List<StoryScene> = emptyList()
)

enum class MediaType {
    IMAGE,
    VIDEO
}

data class GalleryMediaItem(
    val id: Long = 0,
    val type: MediaType,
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

data class SettingsState(
    val notificationsEnabled: Boolean = true,
    val scheduleEnabled: Boolean = true,
    val scheduleHour: Int = 18,
    val scheduleMinute: Int = 0,
    val autoGenerateStories: Boolean = true,
    val autoCreateVideos: Boolean = true,
    val notifyWhenReady: Boolean = true,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themePreset: AppThemePreset = AppThemePreset.MIDNIGHT_NEON,
    val selectedVoiceName: String = "",
    val speechRate: Float = 0.95f,
    val includeBackgroundMusic: Boolean = true,
    val includeVoiceNarration: Boolean = true,
    val transitionStyle: TransitionStyle = TransitionStyle.CROSSFADE,
    val lastScheduledRunText: String = "Not triggered yet"
)

sealed interface GenerationStatus {
    data object Idle : GenerationStatus
    data class Working(val progress: Float, val statusMessage: String) : GenerationStatus
    data class Ready(val stories: List<StoryItem>) : GenerationStatus
    data class Error(val message: String) : GenerationStatus
}

data class DailyReelPrompt(
    val id: Long = 0,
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
