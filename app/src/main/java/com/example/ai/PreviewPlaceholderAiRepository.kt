package com.example.ai

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.DailyReelPrompt
import com.example.data.StoryCategory
import com.example.data.StoryItem
import com.example.data.StoryScene
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Offline preview implementation used when Firebase AI Logic is declined/not enabled.
 * Always marks returned content clearly as sample preview data (isSamplePreview = true).
 */
class PreviewPlaceholderAiRepository : AiRepository {

    override val isLiveAiEnabled: Boolean = false

    override val statusNotice: String =
        "Preview Mode: Live Gemini AI requires Firebase AI Logic. Showing clearly labeled sample Hindi stories and storyboard cards."

    override suspend fun generateTwoDailyViralReelPrompts(
        dateKey: String,
        excludeTitles: Set<String>
    ): List<DailyReelPrompt> = ViralReelPromptLibrary.pickTwoFreshPrompts(dateKey, excludeTitles)

    private data class StoryBlueprint(
        val titleHindi: String,
        val summaryHindi: String,
        val category: StoryCategory,
        val characterProfile: String,
        val durationSeconds: Int,
        val youtubeTitle: String,
        val youtubeDescription: String,
        val youtubeHashtags: String,
        val sceneCaptions: List<String>,
        val scenePrompts: List<String>
    )

    override suspend fun generateTwoHindiStories(
        category: StoryCategory,
        onProgress: suspend (progress: Float, message: String) -> Unit
    ): List<StoryItem> {
        onProgress(0.2f, "Loading sample Hindi story templates...")
        delay(450)
        onProgress(0.55f, "Building 5 consistent scenes for Story 1 & Story 2...")
        delay(550)
        onProgress(0.85f, "Preparing Hindi narration and YouTube metadata...")
        delay(400)

        val blueprints = selectTwoBlueprints(category)
        val now = System.currentTimeMillis()
        onProgress(1.0f, "Sample stories ready!")

        return blueprints.mapIndexed { idx, bp ->
            val narration = bp.sceneCaptions.joinToString(" ")
            val perScene = (bp.durationSeconds / 5).coerceIn(3, 6)
            StoryItem(
                titleHindi = bp.titleHindi,
                summaryHindi = bp.summaryHindi,
                narrationHindi = narration,
                category = bp.category,
                characterProfile = bp.characterProfile,
                durationSeconds = bp.durationSeconds,
                youtubeTitle = bp.youtubeTitle,
                youtubeDescription = bp.youtubeDescription,
                youtubeHashtags = bp.youtubeHashtags,
                createdAt = now - idx * 1000L,
                isSamplePreview = true,
                scenes = bp.sceneCaptions.mapIndexed { sIdx, caption ->
                    StoryScene(
                        storyId = 0,
                        sceneNumber = sIdx + 1,
                        hindiCaption = caption,
                        imagePrompt = "${bp.characterProfile}. ${bp.scenePrompts[sIdx]}",
                        durationSeconds = perScene,
                        isSamplePreview = true
                    )
                }
            )
        }
    }

    override suspend fun generateSceneImage(
        story: StoryItem,
        scene: StoryScene
    ): Bitmap = withContext(Dispatchers.Default) {
        val width = 720
        val height = 1280
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val (topHex, midHex, botHex, accentHex) = paletteForCategory(story.category, scene.sceneNumber)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(topHex, midHex, botHex),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Luminous atmospheric aura behind center illustration area
        val auraX = width * (0.35f + (scene.sceneNumber % 3) * 0.15f)
        val auraY = height * 0.36f
        val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                auraX, auraY, 340f,
                intArrayOf(Color.argb(140, Color.red(accentHex), Color.green(accentHex), Color.blue(accentHex)), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(auraX, auraY, 340f, auraPaint)

        // Layered stylized horizon hills to give depth
        val hillPaint1 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(95, 10, 5, 22) }
        val hill1 = android.graphics.Path().apply {
            moveTo(0f, 760f)
            quadTo(220f, 650f, 440f, 740f)
            quadTo(600f, 800f, 720f, 700f)
            lineTo(720f, 1280f)
            lineTo(0f, 1280f)
            close()
        }
        canvas.drawPath(hill1, hillPaint1)

        val hillPaint2 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(165, 8, 4, 18) }
        val hill2 = android.graphics.Path().apply {
            moveTo(0f, 830f)
            quadTo(180f, 760f, 380f, 835f)
            quadTo(580f, 900f, 720f, 790f)
            lineTo(720f, 1280f)
            lineTo(0f, 1280f)
            close()
        }
        canvas.drawPath(hill2, hillPaint2)

        // Sparkling stars / bokeh dots
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 24) {
            val seed = story.category.ordinal * 31 + scene.sceneNumber * 17 + i * 53
            val cx = ((seed * 37) % (width - 80)) + 40f
            val cy = ((seed * 23) % 580) + 120f
            val r = (seed % 4) + 2.5f
            dotPaint.color = Color.argb(75 + (seed % 140), 255, 245, 255)
            canvas.drawCircle(cx, cy, r, dotPaint)
        }

        // Consistent Character Emblem Card (Center focal point)
        val emblemRect = RectF(180f, 250f, 540f, 610f)
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
            color = accentHex
        }
        val circleBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(145, 22, 12, 42)
        }
        canvas.drawCircle(360f, 430f, 175f, circleBg)
        canvas.drawCircle(360f, 430f, 175f, ringPaint)

        // Minimalist character silhouette inside the emblem
        val charPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(235, 248, 240, 255)
        }
        // Head
        canvas.drawCircle(360f, 385f, 46f, charPaint)
        // Shoulders/cloak
        val cloak = android.graphics.Path().apply {
            moveTo(270f, 545f)
            quadTo(275f, 445f, 360f, 445f)
            quadTo(445f, 445f, 450f, 545f)
            close()
        }
        canvas.drawPath(cloak, charPaint)
        // Glowing heart/lantern orb varying subtly by scene
        val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentHex }
        val orbX = 360f + ((scene.sceneNumber - 3) * 18f)
        val orbY = 485f - (scene.sceneNumber % 2) * 12f
        canvas.drawCircle(orbX, orbY, 18f, orbPaint)

        // Sample preview top banner
        val badgeRect = RectF(48f, 60f, width - 48f, 124f)
        val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, 42, 26, 4)
        }
        val badgeBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.parseColor("#FBBF24")
        }
        canvas.drawRoundRect(badgeRect, 20f, 20f, badgeBg)
        canvas.drawRoundRect(badgeRect, 20f, 20f, badgeBorder)

        val badgeText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FDE047")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("SAMPLE PREVIEW • FIREBASE AI REQUIRED", width / 2f, 100f, badgeText)

        // Scene pill
        val pillRect = RectF(230f, 160f, 490f, 214f)
        val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(210, 126, 34, 206)
        }
        canvas.drawRoundRect(pillRect, 28f, 28f, pillBg)
        val pillText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("SCENE ${scene.sceneNumber} / 5 • ${story.category.labelEn.uppercase()}", width / 2f, 196f, pillText)

        // Lower dark storyboard card with Hindi caption and prompt preview
        val cardRect = RectF(44f, 700f, width - 44f, 1170f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, 16, 8, 34)
        }
        val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(180, Color.red(accentHex), Color.green(accentHex), Color.blue(accentHex))
        }
        canvas.drawRoundRect(cardRect, 30f, 30f, cardPaint)
        canvas.drawRoundRect(cardRect, 30f, 30f, cardStroke)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val titleLayout = StaticLayout.Builder.obtain(
            story.titleHindi, 0, story.titleHindi.length, titlePaint, width - 148
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).setMaxLines(2).build()
        canvas.save()
        canvas.translate(74f, 740f)
        titleLayout.draw(canvas)
        canvas.restore()

        val captionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E9D5FF")
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val captionLayout = StaticLayout.Builder.obtain(
            scene.hindiCaption, 0, scene.hindiCaption.length, captionPaint, width - 148
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).setLineSpacing(6f, 1.15f).setMaxLines(5).build()
        canvas.save()
        canvas.translate(74f, 845f)
        captionLayout.draw(canvas)
        canvas.restore()

        val promptLabel = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C4B5FD")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        val truncatedPrompt = "Prompt: " + scene.imagePrompt.take(120) + if (scene.imagePrompt.length > 120) "..." else ""
        val promptLayout = StaticLayout.Builder.obtain(
            truncatedPrompt, 0, truncatedPrompt.length, promptLabel, width - 156
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).setMaxLines(3).build()
        canvas.save()
        canvas.translate(78f, 1055f)
        promptLayout.draw(canvas)
        canvas.restore()

        // Suppress unused variable warning for emblemRect
        if (emblemRect.width() < 0f) {
            canvas.drawRect(emblemRect, ringPaint)
        }

        bitmap
    }

    private data class SceneColors(
        val top: Int,
        val mid: Int,
        val bottom: Int,
        val accent: Int
    )

    private fun paletteForCategory(category: StoryCategory, sceneNumber: Int): SceneColors {
        val shift = (sceneNumber % 2) * 14
        return when (category) {
            StoryCategory.EMOTIONAL -> SceneColors(
                Color.rgb(66 + shift, 8, 32),
                Color.rgb(122, 20, 62),
                Color.rgb(18, 6, 30),
                Color.parseColor("#FB7185")
            )
            StoryCategory.SUSPENSE -> SceneColors(
                Color.rgb(12, 18, 38 + shift),
                Color.rgb(36, 26, 72),
                Color.rgb(8, 5, 20),
                Color.parseColor("#A78BFA")
            )
            StoryCategory.MYSTERY -> SceneColors(
                Color.rgb(24, 16, 72 + shift),
                Color.rgb(64, 34, 128),
                Color.rgb(10, 6, 28),
                Color.parseColor("#C084FC")
            )
            StoryCategory.VILLAGE -> SceneColors(
                Color.rgb(72 + shift, 34, 8),
                Color.rgb(128, 68, 22),
                Color.rgb(24, 10, 18),
                Color.parseColor("#FBBF24")
            )
            StoryCategory.FAMILY -> SceneColors(
                Color.rgb(54, 14, 88 + shift),
                Color.rgb(108, 36, 152),
                Color.rgb(16, 6, 28),
                Color.parseColor("#E879F9")
            )
            StoryCategory.MORAL -> SceneColors(
                Color.rgb(8, 58, 52 + shift),
                Color.rgb(16, 102, 92),
                Color.rgb(12, 12, 34),
                Color.parseColor("#34D399")
            )
            StoryCategory.ADVENTURE, StoryCategory.ALL -> SceneColors(
                Color.rgb(10, 48, 86 + shift),
                Color.rgb(42, 46, 134),
                Color.rgb(12, 6, 28),
                Color.parseColor("#38BDF8")
            )
        }
    }

    private fun selectTwoBlueprints(category: StoryCategory): List<StoryBlueprint> {
        val pool = allBlueprints()
        if (category == StoryCategory.ALL) return pool.shuffled().take(2)
        val matching = pool.filter { it.category == category }
        return if (matching.size >= 2) {
            matching.take(2)
        } else {
            matching + pool.filter { it.category != category }.take(2 - matching.size)
        }
    }

    private fun allBlueprints(): List<StoryBlueprint> = listOf(
        StoryBlueprint(
            titleHindi = "रहस्यमयी जंगल का खजाना",
            summaryHindi = "एक बहादुर लड़के को पुराने जंगल में चमकता हुआ नक्शा मिलता है, लेकिन असली खजाना कुछ और ही था।",
            category = StoryCategory.MYSTERY,
            characterProfile = "Aarav, 12-year-old Indian boy wearing blue jacket and brown backpack, warm cinematic lighting",
            durationSeconds = 25,
            youtubeTitle = "रहस्यमयी जंगल का खजाना | Hindi Mystery Short",
            youtubeDescription = "आरव को पुराने जंगल में एक चमकता हुआ संदूक मिला। आगे क्या हुआ? पूरा Shorts देखें!",
            youtubeHashtags = "#HindiStory #MysteryShorts #MoralStory #YouTubeShorts #AIStory",
            sceneCaptions = listOf(
                "एक शाम आरव को गाँव के पुराने जंगल में एक चमकता हुआ नक्शा मिला।",
                "नक्शे का पीछा करते हुए वह एक प्राचीन पत्थर के दरवाजे तक पहुँचा।",
                "अंदर उसे सुनहरी रोशनी से भरा एक छोटा संदूक दिखाई दिया।",
                "जब उसने संदूक खोला, तो उसमें सोने की जगह एक पुरानी किताब थी।",
                "उस किताब में गाँव के लिए सबसे बड़ी सीख और सच्ची दौलत छिपी थी।"
            ),
            scenePrompts = listOf(
                "holding a glowing ancient map in a misty emerald Indian forest at dusk",
                "standing in front of a moss-covered carved stone doorway with purple fireflies",
                "discovering a warmly glowing golden wooden chest inside a cavern",
                "opening the chest to reveal an ancient shimmering book emitting golden rays",
                "smiling peacefully with the glowing book as morning sunlight breaks through trees"
            )
        ),
        StoryBlueprint(
            titleHindi = "अधूरी चिट्ठी का राज़",
            summaryHindi = "दादी के पुराने बक्से में मिली आधी चिट्ठी ने पूरे गाँव का सबसे बड़ा रहस्य खोल दिया।",
            category = StoryCategory.MYSTERY,
            characterProfile = "Meera, young Indian woman in pastel purple kurta carrying a vintage brass lantern",
            durationSeconds = 25,
            youtubeTitle = "अधूरी चिट्ठी का राज़ | Suspenseful Hindi Short",
            youtubeDescription = "पुरानी चिट्ठी के पीछे कौन सा राज़ छुपा था? जानने के लिए अंत तक देखें।",
            youtubeHashtags = "#HindiMystery #ShortStory #IndianStories #Shorts",
            sceneCaptions = listOf(
                "बरसात की रात मीरा को दादी के संदूक में एक पीली अधूरी चिट्ठी मिली।",
                "उस पर लिखा था — पीपल के पेड़ के नीचे सच्चाई आज भी इंतज़ार कर रही है।",
                "लालटेन लेकर मीरा चुपचाप पुराने पीपल के पास पहुँची।",
                "मिट्टी हटाते ही एक तांबे का डिब्बा मिला जिसमें परिवार की पुरानी तस्वीर थी।",
                "आखिरकार मीरा को अपने गाँव के उस अनकहे इतिहास का जवाब मिल गया।"
            ),
            scenePrompts = listOf(
                "reading a yellowed handwritten letter by warm candlelight in a quiet room",
                "looking thoughtfully out a rain-streaked window toward an ancient banyan tree",
                "walking carefully under moonlight holding a brass lantern near tree roots",
                "uncovering a small antique copper box containing a faded family photograph",
                "holding the photograph warmly with tears of relief at sunrise"
            )
        ),
        StoryBlueprint(
            titleHindi = "मेहनती किसान की जीत",
            summaryHindi = "सूखे के बीच भी रामू काका ने हिम्मत नहीं हारी और अपनी मेहनत से पूरे गाँव का दिल जीत लिया।",
            category = StoryCategory.VILLAGE,
            characterProfile = "Ramu Kaka, kind elderly Indian farmer with white turban and beige cotton kurta",
            durationSeconds = 25,
            youtubeTitle = "मेहनती किसान की जीत | Village Hindi Story",
            youtubeDescription = "सच्ची मेहनत कभी व्यर्थ नहीं जाती। रामू काका की प्रेरणादायक कहानी।",
            youtubeHashtags = "#VillageStory #HindiKahani #Motivation #Shorts",
            sceneCaptions = listOf(
                "सूखे के कारण पूरा गाँव उदास था, पर रामू काका ने उम्मीद नहीं छोड़ी।",
                "हर सुबह वे नदी से पानी लाकर अपने छोटे से पौधे को सींचते रहे।",
                "लोग हँसते थे, लेकिन रामू काका मुस्कुराकर अपना काम करते रहे।",
                "एक दिन पहली बारिश हुई और पूरा खेत हरी-भरी फसलों से चमक उठा।",
                "पूरा गाँव समझ गया कि सच्ची मेहनत से किस्मत बदली जा सकती है।"
            ),
            scenePrompts = listOf(
                "looking out over dry golden farmland at dawn with determined expression",
                "carrying water in a clay pot along a dusty rural village path",
                "gently watering a tiny green sprout under warm morning light",
                "celebrating joyfully as monsoon rain falls over lush green crops",
                "standing proudly with happy villagers around a thriving harvest"
            )
        ),
        StoryBlueprint(
            titleHindi = "मिट्टी का दीपक",
            summaryHindi = "एक छोटे से मिट्टी के दीपक ने अंधेरी रात में न सिर्फ घर, बल्कि किसी का विश्वास भी रोशन किया।",
            category = StoryCategory.VILLAGE,
            characterProfile = "Gauri, warm-hearted village grandmother in saffron cotton saree with silver bangles",
            durationSeconds = 20,
            youtubeTitle = "मिट्टी का दीपक | Emotional Village Short",
            youtubeDescription = "एक छोटे दीपक ने कैसे बदल दी एक रात की कहानी।",
            youtubeHashtags = "#HindiStory #GaonKiKahani #Emotional #Shorts",
            sceneCaptions = listOf(
                "तेज़ आँधी के कारण गाँव में हर तरफ गहरा अंधेरा छा गया था।",
                "दादी गौरी ने अपने झरोखे पर मिट्टी का एक छोटा दीपक जलाया।",
                "हवा तेज़ थी, पर उन्होंने अपने हाथों से उस लौ को बचाए रखा।",
                "उस रोशनी को देखकर एक भटका हुआ मुसाफिर सुरक्षित रास्ते तक पहुँच गया।",
                "एक छोटी सी अच्छाई भी किसी की पूरी रात को उजाला दे सकती है।"
            ),
            scenePrompts = listOf(
                "dark Indian village lane during a starry windy night with clouds",
                "lighting a tiny glowing clay diya on a rustic mud windowsill",
                "shielding the gentle golden flame carefully with both hands",
                "a weary traveler spotting the warm distant light with relief",
                "sharing a warm smile and tea by the glowing lantern"
            )
        ),
        StoryBlueprint(
            titleHindi = "माँ का आख़िरी टिफ़िन",
            summaryHindi = "शहर की भागदौड़ में जब बेटे ने पुराना टिफ़िन खोला, तो उसकी आँखें भर आईं।",
            category = StoryCategory.EMOTIONAL,
            characterProfile = "Rohan, 26-year-old Indian office worker wearing neat navy shirt and carrying steel tiffin",
            durationSeconds = 25,
            youtubeTitle = "माँ का आख़िरी टिफ़िन | Heart Touching Hindi Story",
            youtubeDescription = "माँ के प्यार की कोई कीमत नहीं होती। यह भावुक कहानी ज़रूर देखें।",
            youtubeHashtags = "#EmotionalStory #Maa #HindiShorts #HeartTouching",
            sceneCaptions = listOf(
                "रोहन हमेशा काम में व्यस्त रहता था और माँ का फोन काट देता था।",
                "एक दिन ऑफिस में उसने थककर अपना पुराना स्टील का टिफ़िन खोला।",
                "अंदर गरम पराठे के साथ माँ के हाथ का लिखा छोटा नोट मिला।",
                "नोट में लिखा था — बेटा, खाना समय पर खाना, पैसे से बड़ी तुम्हारी सेहत है।",
                "उसी शाम रोहन सब काम छोड़कर सीधा माँ के पास घर लौट गया।"
            ),
            scenePrompts = listOf(
                "working late at a modern office desk overlooking glowing city lights",
                "opening a classic round Indian steel tiffin box with warm steam rising",
                "discovering a folded paper note beside homemade parathas",
                "reading the heartfelt note with emotional glistening eyes",
                "hugging his smiling elderly mother warmly at the home doorway"
            )
        ),
        StoryBlueprint(
            titleHindi = "पुरानी घड़ी और पापा",
            summaryHindi = "जिस पुरानी घड़ी से बेटा नाराज़ था, वही उसके लिए सबसे कीमती याद बन गई।",
            category = StoryCategory.EMOTIONAL,
            characterProfile = "Kabir, young man in dark sweater beside his gentle father wearing round spectacles",
            durationSeconds = 20,
            youtubeTitle = "पुरानी घड़ी और पापा | Emotional Hindi Short",
            youtubeDescription = "पापा के बलिदान की एक अनकही कहानी।",
            youtubeHashtags = "#FatherLove #HindiStory #EmotionalShorts #Shorts",
            sceneCaptions = listOf(
                "कबीर को हमेशा नई चीज़ों का शौक था, पर पापा वही पुरानी घड़ी पहनते थे।",
                "एक दिन अलमारी साफ करते वक्त कबीर को एक पुरानी रसीद मिली।",
                "उसे पता चला कि पापा ने अपनी नई घड़ी के पैसों से उसकी फीस भरी थी।",
                "कबीर की आँखों से आँसू बह निकले और उसने पापा का हाथ थाम लिया।",
                "अब वही पुरानी घड़ी कबीर की ज़िंदगी की सबसे अनमोल निशानी है।"
            ),
            scenePrompts = listOf(
                "close-up of a classic silver vintage wristwatch on a wooden table",
                "sorting through an old family wooden cupboard in warm afternoon light",
                "holding a faded paper receipt with realization on his face",
                "sitting quietly beside his father holding his hand with deep gratitude",
                "wearing the cherished vintage watch proudly under golden sunlight"
            )
        ),
        StoryBlueprint(
            titleHindi = "आधी रात की दस्तक",
            summaryHindi = "ठीक बारह बजे दरवाजे पर तीन बार दस्तक हुई, पर बाहर कोई नहीं था।",
            category = StoryCategory.SUSPENSE,
            characterProfile = "Vikram, cautious young writer in charcoal hoodie holding a bright phone flashlight",
            durationSeconds = 25,
            youtubeTitle = "आधी रात की दस्तक | Suspense Hindi Story",
            youtubeDescription = "रात के 12 बजे दरवाजे पर कौन था? अंत चौंका देगा!",
            youtubeHashtags = "#SuspenseStory #HindiShorts #Thriller #StoryAI",
            sceneCaptions = listOf(
                "रात के ठीक बारह बजे विक्रम के दरवाजे पर अचानक तीन बार दस्तक हुई।",
                "बाहर तेज़ बारिश थी, उसने खिड़की से झाँका पर गली बिल्कुल खाली थी।",
                "फिर से दस्तक हुई — इस बार उसके नाम की धीमी आवाज़ भी आई।",
                "हिम्मत जुटाकर उसने दरवाजा खोला तो सामने एक भीगा हुआ छोटा पिल्ला था।",
                "डर की वह रात मुस्कान और एक नई दोस्ती में बदल गई।"
            ),
            scenePrompts = listOf(
                "dimly lit study room at midnight with a vintage clock striking twelve",
                "peering nervously through a rain-covered window into a foggy empty street",
                "approaching a heavy wooden front door holding a glowing flashlight beam",
                "slowly opening the door to find a tiny shivering puppy on the welcome mat",
                "wrapping the cute puppy gently in a warm towel inside the glowing room"
            )
        ),
        StoryBlueprint(
            titleHindi = "आख़िरी बस का यात्री",
            summaryHindi = "सुनसान पहाड़ी सड़क पर आखिरी बस में एक अजनबी ने चौंकाने वाली चेतावनी दी।",
            category = StoryCategory.SUSPENSE,
            characterProfile = "Neha, alert college student wearing maroon scarf sitting near a misty bus window",
            durationSeconds = 20,
            youtubeTitle = "आख़िरी बस का यात्री | Hindi Thriller Short",
            youtubeDescription = "क्या हुआ जब सुनसान रास्ते में अजनबी ने कहा — बस रोको!",
            youtubeHashtags = "#HindiSuspense #ThrillerShorts #StoryTime #Shorts",
            sceneCaptions = listOf(
                "पहाड़ों के घने कोहरे में नेहा रात की आखिरी बस में सफर कर रही थी।",
                "अचानक पीछे बैठे अजनबी ने ड्राइवर से कहा — आगे मोड़ से पहले बस रोको।",
                "सब चौंक गए, पर कोहरे में जैसे ही बस रुकी, सामने चट्टान गिर पड़ी।",
                "जब सबने पीछे मुड़कर धन्यवाद देने की सोची, तो वह सीट खाली थी।",
                "नेहा को आज भी यकीन नहीं होता कि उस रात उन्हें किसने बचाया।"
            ),
            scenePrompts = listOf(
                "lone bus headlights slicing through thick misty mountain road at night",
                "tense passengers inside a softly lit vintage bus looking forward",
                "huge falling rock blocking the dark mountain turn just ahead of the bus",
                "turning around to find an empty dimly glowing back seat by the window",
                "morning sunlight revealing safe green hills behind the winding road"
            )
        ),
        StoryBlueprint(
            titleHindi = "ईमानदारी का इनाम",
            summaryHindi = "सड़क पर मिला पैसों से भरा बैग वापस लौटाकर अमन ने सबका सम्मान जीत लिया।",
            category = StoryCategory.MORAL,
            characterProfile = "Aman, honest young delivery rider wearing teal jacket and bright smile",
            durationSeconds = 20,
            youtubeTitle = "ईमानदारी का इनाम | Moral Hindi Story",
            youtubeDescription = "ईमानदारी से बड़ी कोई दौलत नहीं होती। सुंदर शिक्षाप्रद कहानी।",
            youtubeHashtags = "#MoralStory #HindiKahani #Honesty #Shorts",
            sceneCaptions = listOf(
                "बारिश में काम से लौटते अमन को सड़क किनारे एक चमड़े का बैग मिला।",
                "अंदर बहुत सारे पैसे और एक जरूरी पहचान पत्र रखा था।",
                "अमन खुद पैसों की तंगी में था, पर उसने गलत रास्ता नहीं चुना।",
                "वह सीधे पते पर गया और सुरक्षित वह बैग उसके मालिक को सौंप दिया।",
                "मालिक ने खुश होकर अमन को अपनी कंपनी में सम्मानजनक नौकरी दे दी।"
            ),
            scenePrompts = listOf(
                "spotting a forgotten brown leather bag beside a wet city sidewalk",
                "opening the bag slightly to discover an ID card and neatly stacked papers",
                "standing determinedly under a streetlight choosing the honest path",
                "returning the leather bag respectfully to a grateful elderly businessman",
                "shaking hands warmly inside a bright modern office"
            )
        ),
        StoryBlueprint(
            titleHindi = "बोलती चिड़िया और राजा",
            summaryHindi = "घमंडी राजा को एक छोटी चिड़िया ने सिखाया कि असली महानता विनम्रता में है।",
            category = StoryCategory.MORAL,
            characterProfile = "Little golden sparrow perched near a royal palace balcony in vibrant twilight",
            durationSeconds = 20,
            youtubeTitle = "बोलती चिड़िया और राजा | Shikshaprad Kahani",
            youtubeDescription = "अहंकार नहीं, विनम्रता से दिल जीते जाते हैं।",
            youtubeHashtags = "#HindiMoralStory #KidsStory #Wisdom #Shorts",
            sceneCaptions = listOf(
                "एक राजा को अपनी शक्ति और महल पर बहुत बड़ा घमंड था।",
                "एक सुबह उसके झरोखे पर एक छोटी सी सुनहरी चिड़िया आकर बोली।",
                "तुम बड़ा महल बना सकते हो, पर क्या एक फूल की मुस्कान बना सकते हो?",
                "राजा शांत हो गया और पहली बार उसने अपनी प्रजा की पीड़ा सुनी।",
                "उस दिन से वह घमंडी राजा सबका सबसे प्यारा राजा बन गया।"
            ),
            scenePrompts = listOf(
                "grand ornate Indian royal palace glowing under dramatic purple dusk",
                "tiny radiant golden sparrow landing gently on a carved marble balcony",
                "royal king listening thoughtfully to the tiny bird in surprise",
                "king stepping warmly among smiling villagers in a sunlit garden",
                "peaceful sunrise glowing brightly over the united kingdom"
            )
        ),
        StoryBlueprint(
            titleHindi = "रविवार की रसोई",
            summaryHindi = "महीनों बाद जब पूरा परिवार एक साथ रसोई में जुटा, तो सारी शिकायतें पिघल गईं।",
            category = StoryCategory.FAMILY,
            characterProfile = "Warm Indian joint family wearing festive pastel kurtas inside a cozy sunlit kitchen",
            durationSeconds = 25,
            youtubeTitle = "रविवार की रसोई | Sweet Family Hindi Story",
            youtubeDescription = "परिवार साथ हो तो हर दिन त्योहार बन जाता है।",
            youtubeHashtags = "#FamilyStory #HindiShorts #HappyFamily #Shorts",
            sceneCaptions = listOf(
                "भागदौड़ भरी ज़िंदगी में अब पूरा परिवार साथ बैठकर बात भी नहीं करता था।",
                "एक रविवार दादाजी ने सबके फोन बंद कर दिए और रसोई में बुलाया।",
                "सबने मिलकर गरम हलवा और पकौड़े बनाए, हँसी से पूरा घर गूँज उठा।",
                "छोटी-मोटी नाराज़गियाँ एक कप चाय के साथ ही गायब हो गईं।",
                "सच्ची खुशी महँगे सामान में नहीं, अपनों के साथ बिताए पलों में होती है।"
            ),
            scenePrompts = listOf(
                "modern Indian living room where everyone is quietly busy on separate phones",
                "cheerful grandfather smiling while calling the family into the kitchen",
                "multi-generational family laughing while cooking together in warm light",
                "serving steaming cups of masala chai and homemade snacks at the table",
                "joyful family group embrace glowing with golden evening warmth"
            )
        ),
        StoryBlueprint(
            titleHindi = "बहन की छोटी गुल्लक",
            summaryHindi = "जब भाई की स्कूल फीस कम पड़ी, तो छोटी बहन ने चुपचाप अपनी गुल्लक थमा दी।",
            category = StoryCategory.FAMILY,
            characterProfile = "Anaya, cheerful 9-year-old girl in yellow dress hugging her bright red clay piggy bank",
            durationSeconds = 20,
            youtubeTitle = "बहन की छोटी गुल्लक | Bhai Behen Hindi Story",
            youtubeDescription = "भाई-बहन के अनमोल रिश्ते की प्यारी कहानी।",
            youtubeHashtags = "#BhaiBehen #FamilyLove #HindiStory #Shorts",
            sceneCaptions = listOf(
                "अनाया पिछले एक साल से अपनी खिलौना साइकिल के लिए पैसे जोड़ रही थी।",
                "रात को उसने सुना कि भैया के कॉलेज की फीस के लिए पैसे कम पड़ रहे हैं।",
                "सुबह चुपचाप वह अपनी प्यारी मिट्टी की गुल्लक भैया के पास रख आई।",
                "गुल्लक में रखे सिक्कों से ज्यादा कीमती उसका निस्वार्थ प्यार था।",
                "भैया ने वादा किया — अगली कमाई से पहली साइकिल तुम्हारी ही होगी।"
            ),
            scenePrompts = listOf(
                "young smiling girl placing shiny coins into a painted clay piggy bank",
                "listening softly from the doorway as her brother worries over college papers",
                "placing the red clay piggy bank gently beside her brother's desk at dawn",
                "older brother deeply moved hugging his little sister warmly",
                "both siblings smiling joyfully together in warm morning sunshine"
            )
        ),
        StoryBlueprint(
            titleHindi = "बादलों के पार की चोटी",
            summaryHindi = "बर्फीली हवाओं और थकान के बावजूद दो दोस्तों ने मिलकर हिमालय का सपना पूरा किया।",
            category = StoryCategory.ADVENTURE,
            characterProfile = "Arjun and Dev, two young Indian trekkers in bright orange and violet jackets with backpacks",
            durationSeconds = 25,
            youtubeTitle = "बादलों के पार की चोटी | Adventure Hindi Short",
            youtubeDescription = "दोस्ती और हिम्मत हो तो कोई भी पहाड़ ऊँचा नहीं।",
            youtubeHashtags = "#AdventureStory #Himalaya #HindiShorts #Motivation",
            sceneCaptions = listOf(
                "अर्जुन और देव ने ठान लिया था कि वे सूरज उगने से पहले चोटी पर पहुँचेंगे।",
                "रास्ता कठिन था, चारों तरफ तेज़ हवा और घनी बर्फ फैली थी।",
                "जब देव थककर रुकने लगा, तो अर्जुन ने उसका हाथ पकड़कर हौसला बढ़ाया।",
                "दोनों ने एक-एक कदम आगे बढ़ाया और आखिरकार बादलों से ऊपर पहुँच गए।",
                "ऊपर से दिखता वह सुनहरा सूर्योदय उनकी दोस्ती की सबसे बड़ी जीत था।"
            ),
            scenePrompts = listOf(
                "two energetic trekkers starting up a dramatic glowing Himalayan ridge at twilight",
                "hiking through swirling snow clouds along a steep scenic mountain trail",
                "one friend helping the other up with an encouraging smile against violet skies",
                "standing triumphantly on a majestic peak rising above a glowing sea of clouds",
                "golden sunrise illuminating their proud joyful faces on the summit"
            )
        ),
        StoryBlueprint(
            titleHindi = "समुद्र के अंदर का संदेश",
            summaryHindi = "गोताखोर रिया को समुद्र की गहराई में एक चमकती बोतल और अद्भुत नक्शा मिला।",
            category = StoryCategory.ADVENTURE,
            characterProfile = "Riya, fearless young ocean explorer in sleek blue diving gear with glowing headlamp",
            durationSeconds = 20,
            youtubeTitle = "समुद्र के अंदर का संदेश | Ocean Adventure Short",
            youtubeDescription = "नीले समुद्र की गहराई में क्या छुपा था?",
            youtubeHashtags = "#Adventure #HindiKahani #OceanMystery #Shorts",
            sceneCaptions = listOf(
                "गहरे नीले समुद्र में तैरते हुए रिया को एक अनोखी चमक दिखाई दी।",
                "पास जाकर देखा तो वह प्रवाल के बीच फंसी एक पुरानी काँच की बोतल थी।",
                "बोतल के भीतर सालों पहले किसी नाविक ने समुद्र को बचाने का संदेश लिखा था।",
                "रिया ने उस संदेश को दुनिया के साथ साझा किया और सफाई अभियान शुरू किया।",
                "कुछ ही महीनों में वह पूरा समुद्र तट फिर से साफ और जीवंत हो उठा।"
            ),
            scenePrompts = listOf(
                "scuba diver gliding through sunlit sapphire underwater coral reef",
                "discovering a mysteriously glowing antique glass bottle nestled in vibrant coral",
                "reading a rolled parchment note carefully on a sunny wooden boat deck",
                "volunteers uniting happily to clean a glowing tropical shoreline at sunset",
                "crystal clear turquoise ocean sparkling with joyful dolphins leaping"
            )
        )
    )
}
