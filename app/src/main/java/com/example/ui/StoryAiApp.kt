package com.example.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.CategorySelectionScreen
import com.example.ui.screens.CreateVideoScreen
import com.example.ui.screens.DailyScheduleScreen
import com.example.ui.screens.DailyViralPromptsScreen
import com.example.ui.screens.FiveScenesGalleryScreen
import com.example.ui.screens.HelpAboutScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.ImagePreviewScreen
import com.example.ui.screens.MyAiGalleryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StoryDetailScreen
import com.example.ui.screens.StoryGenerationScreen
import com.example.ui.screens.TwoStoriesResultScreen
import com.example.ui.screens.UploadApprovalScreen
import com.example.ui.screens.VideoPreviewScreen
import com.example.ui.theme.MyAutomaticStoryAITheme

object AppRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val CATEGORY_SELECT = "category_select"
    const val GENERATING = "generating"
    const val TWO_STORIES = "two_stories"
    const val STORY_DETAIL = "story_detail"
    const val SCENES_GALLERY = "scenes_gallery"
    const val IMAGE_PREVIEW = "image_preview/{index}"
    const val CREATE_VIDEO = "create_video"
    const val VIDEO_PREVIEW = "video_preview"
    const val UPLOAD_APPROVAL = "upload_approval"
    const val MY_AI_GALLERY = "my_ai_gallery/{tab}"
    const val DAILY_SCHEDULE = "daily_schedule"
    const val VIRAL_PROMPTS = "viral_prompts"
    const val SETTINGS = "settings"
    const val HELP_ABOUT = "help_about"

    fun imagePreview(index: Int) = "image_preview/$index"
    fun gallery(tab: Int) = "my_ai_gallery/$tab"
}

@Composable
fun StoryAiApp(viewModel: StoryAiViewModel = viewModel()) {
    val context = LocalContext.current
    val navController = rememberNavController()

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allStories by viewModel.allStories.collectAsStateWithLifecycle()
    val latestTwoStories by viewModel.latestTwoStories.collectAsStateWithLifecycle()
    val galleryImages by viewModel.galleryImages.collectAsStateWithLifecycle()
    val galleryVideos by viewModel.galleryVideos.collectAsStateWithLifecycle()
    val dailyReelPrompts by viewModel.dailyReelPrompts.collectAsStateWithLifecycle()
    val isGeneratingReelPrompts by viewModel.isGeneratingReelPrompts.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val generationStatus by viewModel.generationStatus.collectAsStateWithLifecycle()
    val activeStory by viewModel.activeStory.collectAsStateWithLifecycle()
    val activeScenes by viewModel.activeScenes.collectAsStateWithLifecycle()
    val imageGenState by viewModel.imageGenState.collectAsStateWithLifecycle()
    val videoState by viewModel.videoState.collectAsStateWithLifecycle()
    val selectedVideo by viewModel.selectedVideo.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val isHindiAvailable by viewModel.isHindiVoiceAvailable.collectAsStateWithLifecycle()
    val availableVoices by viewModel.availableVoices.collectAsStateWithLifecycle()
    val voiceStatusMessage by viewModel.voiceStatusMessage.collectAsStateWithLifecycle()
    val storageBytes by viewModel.storageBytes.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    MyAutomaticStoryAITheme(preset = settings.themePreset) {
        NavHost(
            navController = navController,
            startDestination = AppRoutes.SPLASH,
            enterTransition = { fadeIn() + slideInHorizontally { it / 8 } },
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() },
            popExitTransition = { fadeOut() + slideOutHorizontally { it / 8 } }
        ) {
            composable(AppRoutes.SPLASH) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(AppRoutes.HOME) {
                            popUpTo(AppRoutes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(AppRoutes.HOME) {
                val todayCount = dailyReelPrompts.count { it.dateKey == viewModel.todayDateKey }
                HomeDashboardScreen(
                    settings = settings,
                    storiesCount = allStories.size,
                    imagesCount = galleryImages.size,
                    videosCount = galleryVideos.size,
                    todayPromptsCount = todayCount,
                    onGenerateStoriesClick = { navController.navigate(AppRoutes.CATEGORY_SELECT) },
                    onOpenGalleryClick = { navController.navigate(AppRoutes.gallery(0)) },
                    onOpenSavedVideosClick = { navController.navigate(AppRoutes.gallery(1)) },
                    onOpenScheduleClick = { navController.navigate(AppRoutes.DAILY_SCHEDULE) },
                    onOpenSettingsClick = { navController.navigate(AppRoutes.SETTINGS) },
                    onOpenRecentStoriesClick = { navController.navigate(AppRoutes.TWO_STORIES) },
                    onOpenViralPromptsClick = { navController.navigate(AppRoutes.VIRAL_PROMPTS) }
                )
            }

            composable(AppRoutes.VIRAL_PROMPTS) {
                DailyViralPromptsScreen(
                    todayDateKey = viewModel.todayDateKey,
                    prompts = dailyReelPrompts,
                    isGenerating = isGeneratingReelPrompts,
                    onBack = { navController.popBackStack() },
                    onGenerateFreshPair = { viewModel.generateFreshViralReelPrompts() },
                    onDeletePrompt = { viewModel.deleteReelPrompt(it) },
                    onCopiedMessage = { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                )
            }

            composable(AppRoutes.CATEGORY_SELECT) {
                CategorySelectionScreen(
                    onBack = { navController.popBackStack() },
                    onSelectCategory = { category ->
                        navController.navigate(AppRoutes.GENERATING)
                        viewModel.generateTwoStories(category) {
                            navController.navigate(AppRoutes.TWO_STORIES) {
                                popUpTo(AppRoutes.GENERATING) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(AppRoutes.GENERATING) {
                StoryGenerationScreen(
                    category = selectedCategory,
                    status = generationStatus,
                    onBack = {
                        viewModel.resetGenerationState()
                        navController.popBackStack()
                    },
                    onRetry = {
                        viewModel.generateTwoStories(selectedCategory) {
                            navController.navigate(AppRoutes.TWO_STORIES) {
                                popUpTo(AppRoutes.GENERATING) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(AppRoutes.TWO_STORIES) {
                val storiesToShow = latestTwoStories.ifEmpty { allStories.take(2) }
                TwoStoriesResultScreen(
                    stories = storiesToShow,
                    isSpeaking = isSpeaking,
                    voiceStatusMessage = voiceStatusMessage,
                    onBack = { navController.popBackStack() },
                    onReadStory = { story ->
                        viewModel.loadStory(story.id)
                        navController.navigate(AppRoutes.STORY_DETAIL)
                    },
                    onSpeakBoth = { viewModel.speakTwoStories() },
                    onStopSpeaking = { viewModel.stopSpeaking() },
                    onGenerateNewPair = { navController.navigate(AppRoutes.CATEGORY_SELECT) }
                )
            }

            composable(AppRoutes.STORY_DETAIL) {
                StoryDetailScreen(
                    story = activeStory,
                    isSpeaking = isSpeaking,
                    onBack = {
                        viewModel.stopSpeaking()
                        navController.popBackStack()
                    },
                    onSpeakNarration = { viewModel.speakText(it) },
                    onStopSpeaking = { viewModel.stopSpeaking() },
                    onViewScenes = { navController.navigate(AppRoutes.SCENES_GALLERY) },
                    onOpenVideoCreator = {
                        viewModel.resetVideoCreationState()
                        navController.navigate(AppRoutes.CREATE_VIDEO)
                    }
                )
            }

            composable(AppRoutes.SCENES_GALLERY) {
                FiveScenesGalleryScreen(
                    story = activeStory,
                    scenes = activeScenes,
                    galleryImages = galleryImages,
                    imageGenState = imageGenState,
                    onBack = { navController.popBackStack() },
                    onGenerateAllImages = { viewModel.generateAllFiveImages(it) },
                    onPreviewScene = { idx ->
                        navController.navigate(AppRoutes.imagePreview(idx))
                    },
                    onReuseGalleryImage = { storyId, sceneNumber, path ->
                        viewModel.assignSavedImageToScene(storyId, sceneNumber, path)
                    },
                    onCreateVideo = {
                        viewModel.resetVideoCreationState()
                        navController.navigate(AppRoutes.CREATE_VIDEO)
                    }
                )
            }

            composable(
                route = AppRoutes.IMAGE_PREVIEW,
                arguments = listOf(navArgument("index") { type = NavType.IntType })
            ) { entry ->
                val idx = entry.arguments?.getInt("index") ?: 0
                ImagePreviewScreen(
                    scenes = activeScenes,
                    initialIndex = idx,
                    onBack = { navController.popBackStack() },
                    onOpenGallery = { navController.navigate(AppRoutes.gallery(0)) },
                    onShareImagePath = { path, title ->
                        val temp = com.example.data.GalleryMediaItem(
                            type = com.example.data.MediaType.IMAGE,
                            fileName = java.io.File(path).name,
                            filePath = path,
                            title = title
                        )
                        viewModel.shareImageIntent(temp)?.let { intent ->
                            context.startActivity(Intent.createChooser(intent, "Share Scene Image"))
                        }
                    }
                )
            }

            composable(AppRoutes.CREATE_VIDEO) {
                CreateVideoScreen(
                    story = activeStory,
                    settings = settings,
                    videoState = videoState,
                    onBack = { navController.popBackStack() },
                    onToggleMusic = { viewModel.setIncludeBackgroundMusic(it) },
                    onToggleVoice = { viewModel.setIncludeVoiceNarration(it) },
                    onSelectTransition = { viewModel.setTransitionStyle(it) },
                    onCreateVideo = { story ->
                        viewModel.createShortsVideo(
                            story = story,
                            transitionStyle = settings.transitionStyle,
                            includeMusic = settings.includeBackgroundMusic
                        ) { _ ->
                            // Finished video banner appears with Preview button
                        }
                    },
                    onPreviewFinishedVideo = { video ->
                        viewModel.openVideo(video)
                        navController.navigate(AppRoutes.VIDEO_PREVIEW)
                    }
                )
            }

            composable(AppRoutes.VIDEO_PREVIEW) {
                VideoPreviewScreen(
                    video = selectedVideo,
                    story = activeStory,
                    isSpeaking = isSpeaking,
                    includeVoiceSync = settings.includeVoiceNarration,
                    onBack = { navController.popBackStack() },
                    onSpeakNarration = { viewModel.speakText(it) },
                    onStopSpeaking = { viewModel.stopSpeaking() },
                    onOpenUploadApproval = { navController.navigate(AppRoutes.UPLOAD_APPROVAL) },
                    onCopiedNotice = {
                        Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                    }
                )
            }

            composable(AppRoutes.UPLOAD_APPROVAL) {
                UploadApprovalScreen(
                    video = selectedVideo,
                    onBack = { navController.popBackStack() },
                    onApproveYes = { video ->
                        viewModel.approveAndBuildShareIntent(video)?.let { shareIntent ->
                            context.startActivity(
                                Intent.createChooser(shareIntent, "Upload / Share to YouTube")
                            )
                        }
                        Toast.makeText(
                            context,
                            "Approval confirmed. Opening share sheet.",
                            Toast.LENGTH_SHORT
                        ).show()
                        navController.popBackStack()
                    },
                    onDeclineNo = {
                        Toast.makeText(
                            context,
                            "Upload cancelled. Video stays private in My AI Gallery.",
                            Toast.LENGTH_SHORT
                        ).show()
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = AppRoutes.MY_AI_GALLERY,
                arguments = listOf(navArgument("tab") { type = NavType.IntType })
            ) { entry ->
                val tab = entry.arguments?.getInt("tab") ?: 0
                MyAiGalleryScreen(
                    initialTab = tab,
                    images = galleryImages,
                    videos = galleryVideos,
                    onBack = { navController.popBackStack() },
                    onImportPhoto = { uri -> viewModel.importImageToPrivateGallery(uri) },
                    onSelectVideo = { video ->
                        viewModel.openVideo(video)
                        navController.navigate(AppRoutes.VIDEO_PREVIEW)
                    },
                    onRenameMedia = { item, newName -> viewModel.renameMedia(item, newName) },
                    onDeleteMedia = { item -> viewModel.deleteMedia(item) },
                    onClearTab = { type -> viewModel.clearGallery(type) },
                    onShareImage = { img ->
                        viewModel.shareImageIntent(img)?.let { shareIntent ->
                            context.startActivity(Intent.createChooser(shareIntent, "Share Image"))
                        }
                    }
                )
            }

            composable(AppRoutes.DAILY_SCHEDULE) {
                DailyScheduleScreen(
                    settings = settings,
                    onBack = { navController.popBackStack() },
                    onToggleSchedule = { viewModel.setScheduleEnabled(it) },
                    onChangeTime = { h, m -> viewModel.setScheduleTime(h, m) },
                    onToggleAutoStories = { viewModel.setAutoGenerateStories(it) },
                    onToggleAutoVideos = { viewModel.setAutoCreateVideos(it) },
                    onToggleNotifyWhenReady = { viewModel.setNotifyWhenReady(it) },
                    onTestNotification = { viewModel.sendTestNotification() }
                )
            }

            composable(AppRoutes.SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    availableVoices = availableVoices,
                    isHindiAvailable = isHindiAvailable,
                    storageBytes = storageBytes,
                    imagesCount = galleryImages.size,
                    videosCount = galleryVideos.size,
                    onBack = { navController.popBackStack() },
                    onToggleNotifications = { viewModel.setNotificationsEnabled(it) },
                    onSelectLanguage = { viewModel.setLanguage(it) },
                    onSelectTheme = { viewModel.setThemePreset(it) },
                    onSelectVoice = { viewModel.setSelectedVoice(it) },
                    onSpeechRateChange = { viewModel.setSpeechRate(it) },
                    onTestHindiVoice = {
                        viewModel.speakText("नमस्ते! माय ऑटोमैटिक स्टोरी एआई में आपका स्वागत है।")
                    },
                    onOpenGallery = { navController.navigate(AppRoutes.gallery(0)) },
                    onClearAllGallery = { viewModel.clearGallery(null) },
                    onOpenHelpAbout = { navController.navigate(AppRoutes.HELP_ABOUT) }
                )
            }

            composable(AppRoutes.HELP_ABOUT) {
                HelpAboutScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
