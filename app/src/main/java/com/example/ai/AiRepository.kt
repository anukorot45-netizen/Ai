package com.example.ai

import android.graphics.Bitmap
import com.example.data.DailyReelPrompt
import com.example.data.StoryCategory
import com.example.data.StoryItem
import com.example.data.StoryScene

/**
 * Single AI gateway interface for story, scene-image, and daily viral reel prompt generation.
 * Live Gemini / Firebase AI Logic calls can be plugged in behind this interface
 * if Firebase setup is later enabled.
 */
interface AiRepository {
    val isLiveAiEnabled: Boolean
    val statusNotice: String

    suspend fun generateTwoHindiStories(
        category: StoryCategory,
        onProgress: suspend (progress: Float, message: String) -> Unit = { _, _ -> }
    ): List<StoryItem>

    suspend fun generateSceneImage(
        story: StoryItem,
        scene: StoryScene
    ): Bitmap

    suspend fun generateTwoDailyViralReelPrompts(
        dateKey: String,
        excludeTitles: Set<String>
    ): List<DailyReelPrompt>
}
