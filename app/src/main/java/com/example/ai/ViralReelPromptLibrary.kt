package com.example.ai

import com.example.data.DailyReelPrompt
import kotlinx.coroutines.delay

/**
 * Curated offline preview pool of 16 unique viral AI video Reel prompts
 * designed around high-retention hooks, curiosity gaps, and visually rich
 * trending AI styles (9:16 vertical Reels / Shorts).
 */
object ViralReelPromptLibrary {

    private data class PromptBlueprint(
        val title: String,
        val trendStyle: String,
        val hookLine: String,
        val fullVideoPrompt: String,
        val curiosityPayoff: String,
        val visualStyleTags: String,
        val hashtags: String
    )

    suspend fun pickTwoFreshPrompts(
        dateKey: String,
        excludeTitles: Set<String>
    ): List<DailyReelPrompt> {
        delay(350)
        val unused = allBlueprints.filterNot { it.title in excludeTitles }
        val pool = if (unused.size >= 2) unused else allBlueprints
        val picked = pool.shuffled().take(2)
        val now = System.currentTimeMillis()
        return picked.mapIndexed { idx, bp ->
            DailyReelPrompt(
                dateKey = dateKey,
                title = bp.title,
                trendStyle = bp.trendStyle,
                hookLine = bp.hookLine,
                fullVideoPrompt = bp.fullVideoPrompt,
                curiosityPayoff = bp.curiosityPayoff,
                visualStyleTags = bp.visualStyleTags,
                hashtags = bp.hashtags,
                createdAt = now - idx * 500L,
                isSamplePreview = true
            )
        }
    }

    private val allBlueprints: List<PromptBlueprint> = listOf(
        PromptBlueprint(
            title = "Tiny Chef & The Giant Chai Storm",
            trendStyle = "Miniature Diorama",
            hookLine = "क्या आपने कभी 2 इंच के शेफ को तूफ़ानी चाय बनाते देखा है? अंत तक देखो!",
            fullVideoPrompt = "Vertical 9:16 hyper-detailed cinematic macro video. A tiny 2-inch adorable Indian chef wearing a crisp white hat stands on the rim of a steaming brass kettle during a cozy rainy evening. Dramatic slow-motion shot as he tosses glowing cinnamon stars and giant swirling tea leaves into a golden vortex of boiling masala chai. Warm amber kitchen bokeh, volumetric steam rays, crisp 4K tilt-shift miniature depth of field, seamless tracking zoom. Final 2 seconds reveal a miniature floating teacup village glowing underneath the froth.",
            curiosityPayoff = "Final reveal uncovers a secret tiny village lit by fairy lanterns hiding inside the chai foam.",
            visualStyleTags = "9:16 • Macro Tilt-Shift • Volumetric Steam • Cozy Gold",
            hashtags = "#AIVideo #MiniatureWorld #ViralReels #AIArt #TrendingShorts #ChaiLovers"
        ),
        PromptBlueprint(
            title = "Midnight Train Above Neon Clouds",
            trendStyle = "Surreal Fantasy",
            hookLine = "रात के 3 बजे ये ट्रेन पटरी पर नहीं, बादलों के ऊपर चलती है...",
            fullVideoPrompt = "Vertical 9:16 dreamy ultra-cinematic AI video. An antique glowing Indian steam locomotive glides silently along translucent violet tracks suspended above a vast sea of silver storm clouds. Electric purple lightning illuminates softly floating sky lanterns around the carriages. Smooth FPV drone push-in through a frosted window showing warm golden chandeliers and passengers staring in awe at floating whales made of stardust. Rich obsidian-purple color grading, shimmering particle dust, 24fps film grain, final shot reveals the train entering a giant crescent moon portal.",
            curiosityPayoff = "Ending cliffhanger shows the entire train disappearing smoothly inside a glowing moon doorway.",
            visualStyleTags = "9:16 • FPV Drone • Neon Purple • Film Grain",
            hashtags = "#SurrealAI #Dreamcore #ViralAI #TrendingReels #NeonAesthetic #Shorts"
        ),
        PromptBlueprint(
            title = "Old Banyan Tree Opens a Secret Door",
            trendStyle = "Hyper-Real Discovery",
            hookLine = "इस 500 साल पुराने बरगद के नीचे आज भी एक दरवाज़ा खुलता है...",
            fullVideoPrompt = "Vertical 9:16 handheld documentary-style mystery video transitioning into breathtaking fantasy. Camera walks slowly toward massive twisted roots of an ancient Indian banyan tree wrapped in glowing purple fireflies during misty twilight. Suddenly the bark parts open like carved temple doors revealing a floating marble staircase descending into an underground bioluminescent library. Dramatic golden rim lighting, drifting mist, shallow depth of field, heart-racing ambient buildup. Final frame shows a glowing open book rising slowly toward the camera.",
            curiosityPayoff = "Viewers stay hooked to see what hidden room sits behind the glowing wooden bark door.",
            visualStyleTags = "9:16 • POV Mystery • Fireflies • Photorealistic",
            hashtags = "#MysteryReels #AIVideo #HiddenWorld #StoryAI #ViralShorts #Discovery"
        ),
        PromptBlueprint(
            title = "Living Rangoli Comes Alive in 10 Seconds",
            trendStyle = "Time-Lapse Morph",
            hookLine = "सिर्फ 1 सेकंड रुको... जब ये रंगोली अचानक उड़ने लगेगी!",
            fullVideoPrompt = "Vertical 9:16 overhead-to-3D orbiting AI time-lapse video. Colorful festival rangoli powder begins swirling automatically on a dark stone courtyard floor, drawing an intricate golden peacock and lotus mandala in rapid hypnotic symmetry. Midway through, the flat colored sand magically lifts upward into three-dimensional glowing crystal butterflies and flowing liquid silk ribbons that spiral gracefully toward the camera around flickering clay diyas. Vibrant magenta, gold, and violet neon reflections, silky smooth 60fps morph transition, stunning ending burst of golden petals.",
            curiosityPayoff = "Flat colored powder transforming into flying 3D glowing butterflies creates instant replay value.",
            visualStyleTags = "9:16 • Liquid Morph • Festival Gold • 60fps Smooth",
            hashtags = "#RangoliAI #SatisfyingVideo #ViralTrend #AIReels #MagicalTransition #Shorts"
        ),
        PromptBlueprint(
            title = "Jaipur 2099: Flying Palaces in Rain",
            trendStyle = "Cyberpunk Heritage",
            hookLine = "अगर 2099 में भारत के पुराने महल हवा में तैरने लगें तो कैसा दिखेगा?",
            fullVideoPrompt = "Vertical 9:16 breathtaking futuristic sci-fi video blending heritage architecture with neon aesthetics. Rain pours over glowing pink sandstone arches of a floating palace hovering above wet neon-lit streets of Jaipur in 2099. Sleek holographic rickshaws weave past purple laser reflections and floating golden temple bells. Ultra-wide ascending crane shot climbing through soft fog into a violet aurora sky with distant crescent moons. Crisp wet-surface reflections, high contrast HDR lighting, dramatic final pull-back showing an entire sky-city.",
            curiosityPayoff = "Viewers watch to the soaring wide shot revealing the full floating futuristic skyline.",
            visualStyleTags = "9:16 • Sci-Fi Heritage • Wet Neon • HDR Crane Shot",
            hashtags = "#FutureIndia #CyberpunkAI #ViralVideo #ReelsTrend #ConceptArt #Shorts"
        ),
        PromptBlueprint(
            title = "Time-Freeze Raindrop Street Walk",
            trendStyle = "Frozen Time VFX",
            hookLine = "जब पूरी दुनिया के लिए वक़्त एक सेकंड के लिए रुक गया...",
            fullVideoPrompt = "Vertical 9:16 ultra-smooth bullet-time AI video. Every raindrop, splashing puddle, fluttering sparrow, and glowing neon sign on a bustling twilight market street is frozen mid-air like floating diamonds. The camera glides swiftly between suspended droplets reflecting violet and gold street lights, weaving past a mid-stride traveler holding an open umbrella. Sudden dramatic drop in the final 3 seconds as time snaps back to full speed with a massive splash and glowing light trail burst.",
            curiosityPayoff = "Anticipation builds throughout the frozen glide for the explosive snap-back to normal time.",
            visualStyleTags = "9:16 • Bullet-Time • Frozen Rain • Dramatic Lighting",
            hashtags = "#BulletTime #AIVFX #TimeFreeze #TrendingNow #ReelsViral #CinematicAI"
        ),
        PromptBlueprint(
            title = "Origami Bird Turns Real Mid-Flight",
            trendStyle = "Seamless Transformation",
            hookLine = "एक कागज़ के टुकड़े से बनी ये चीज़ आखिरी सेकंड में बदल जाएगी!",
            fullVideoPrompt = "Vertical 9:16 close-up-to-sky sweeping cinematic video. On a sunlit wooden windowsill, a crisp white origami paper bird begins breathing and gently unfolding its creases by itself. Soft purple shimmer races along the paper edges as it leaps out into a warm golden monsoon breeze. Mid-flight, crisp paper texture seamlessly morphs frame-by-frame into iridescent sapphire feathers and real outstretched wings soaring past mountain clouds. Shallow depth of field, radiant lens flare, hopeful uplifting pacing.",
            curiosityPayoff = "Satisfying tactile morph from flat folded paper to living soaring feathers keeps eyes glued.",
            visualStyleTags = "9:16 • Tactile Morph • Golden Hour • Uplifting",
            hashtags = "#OrigamiMagic #AITransformation #SatisfyingReels #ViralAI #Shorts"
        ),
        PromptBlueprint(
            title = "3 AM Toy Kingdom Secret Parade",
            trendStyle = "Whimsical Night Story",
            hookLine = "जब आप सो जाते हैं, तो कमरे के खिलौने चुपचाप क्या करते हैं?",
            fullVideoPrompt = "Vertical 9:16 Pixar-quality atmospheric night video. Soft moonlight streams across a dark wooden bedroom floor at 3:00 AM. Tiny vintage wooden elephants, brass wind-up robots, and glowing paper astronauts quietly hop down from shelves holding glowing star-jar lanterns to march in a magical parade across a rug turned into a winding silver river. Low-angle miniature tracking camera, warm cozy tungsten-versus-moonlight contrast, charming final twist as one toy waves shyly toward the camera lens before freezing when morning light peeks in.",
            curiosityPayoff = "Playful final freeze-frame twist when the bedroom light clicks softly on.",
            visualStyleTags = "9:16 • 3D Stylized • Moonlight • Cozy Twist",
            hashtags = "#3AMStory #CuteAI #AnimationReels #ViralShorts #NightMagic #AIArt"
        ),
        PromptBlueprint(
            title = "Glass Ocean Wave at Sunset",
            trendStyle = "Crystal Aesthetic",
            hookLine = "ये लहर पानी की नहीं... असली चमकते काँच की बनी है!",
            fullVideoPrompt = "Vertical 9:16 ultra-aesthetic ASMR-style visual loop video. A giant slow-motion curling ocean wave made entirely of translucent blown crystal glass and shimmering violet quartz rises gracefully over a dark mirror-black beach at twilight. Sunset gold refracts brilliantly inside every glass crest as tiny crystalline foam beads chime and shatter gently across smooth wet obsidian sand. Crisp reflections, hyper-clean minimal composition, hypnotic slow camera orbit, perfect seamless ending loop.",
            curiosityPayoff = "Mesmerizing glass refraction and seamless loop drive massive repeat watches.",
            visualStyleTags = "9:16 • Crystal ASMR • Seamless Loop • Ultra HDR",
            hashtags = "#ASMRVisual #GlassArt #SatisfyingAI #ViralLoop #ReelsAesthetic #Shorts"
        ),
        PromptBlueprint(
            title = "Desert Turns Into Bioluminescent Oasis",
            trendStyle = "Nature Time-Lapse",
            hookLine = "सिर्फ एक बूँद पानी ने इस सूखे रेगिस्तान को कैसे बदल दिया?",
            fullVideoPrompt = "Vertical 9:16 epic sweeping aerial time-lapse. A single shimmering raindrop falls in crisp macro slow-motion onto cracked golden desert sand under purple dusk skies. The instant it touches down, radiant cyan-and-violet ripples spread outward as lush emerald grass, glowing lotus ponds, blooming night orchids, and towering waterfalls sprout rapidly across miles of dunes in 12 exhilarating seconds. Cinematic drone pullback rising into a starry Milky Way horizon glowing above the transformed paradise.",
            curiosityPayoff = "Fast explosive transformation from barren desert to glowing paradise delivers constant reward.",
            visualStyleTags = "9:16 • Aerial Time-Lapse • Bioluminescent • Epic Scale",
            hashtags = "#NatureAI #BeforeAfter #TimeLapse #ViralReels #FantasyWorld #Shorts"
        ),
        PromptBlueprint(
            title = "Street Puppy's Secret Guardian POV",
            trendStyle = "Emotional POV",
            hookLine = "इस बारिश में भीगे पिल्ले ने अचानक एक ऐसा काम किया कि सब रो पड़े...",
            fullVideoPrompt = "Vertical 9:16 heart-melting realistic cinematic video from a gentle low POV. A small golden stray puppy shivers beside a glowing roadside tea stall in heavy evening rain. When a tired traveler leaves his umbrella behind on a bench, the puppy carefully drags the umbrella edge with his tiny paws to shield an elderly sleeping sparrow nestled in a cardboard box. Warm bokeh streetlights, expressive glistening eyes, soft shallow focus, emotional final smile as the traveler returns and wraps both in his warm shawl.",
            curiosityPayoff = "Emotional kindness reveal in the final seconds drives high shares and comments.",
            visualStyleTags = "9:16 • Emotional POV • Rain Bokeh • Heartwarming",
            hashtags = "#HeartTouching #PuppyStory #EmotionalReels #AIVideo #Kindness #Shorts"
        ),
        PromptBlueprint(
            title = "Mirror World Portal Step-Through",
            trendStyle = "Reality Transition",
            hookLine = "शीशे में अपनी परछाई पर भरोसा मत करना... ये दरवाज़ा दूसरी दुनिया का है!",
            fullVideoPrompt = "Vertical 9:16 clever optical-illusion one-take AI video. A creator stands calmly before a tall ornate antique mirror inside a dark purple-lit room. As her hand touches the glass surface, liquid silver ripples explode softly outward and the camera pushes smoothly RIGHT THROUGH the mirror into an upside-down floating garden filled with giant luminous violet waterfalls and glowing golden koi fish swimming effortlessly through the air. Crisp motion match cut, dreamlike volumetric lighting, awe-inspiring vertigo ending.",
            curiosityPayoff = "Seamless push-through portal illusion triggers double-takes and instant re-watches.",
            visualStyleTags = "9:16 • Match-Cut Portal • Liquid Mirror • Mind-Bending",
            hashtags = "#OpticalIllusion #PortalTransition #MindBlowing #AIVideo #ViralReels"
        ),
        PromptBlueprint(
            title = "Floating Lantern City Transformation",
            trendStyle = "Glow Transformation",
            hookLine = "एक छोटे दीये से पूरे शहर की रात कैसे बदल गई — ध्यान से देखो!",
            fullVideoPrompt = "Vertical 9:16 poetic aerial transformation video. Beginning on a dark silent rooftop balcony where a lone hand releases a single glowing paper sky lantern into indigo night air. As the camera chases the rising ember upward, dozens, then hundreds, then tens of thousands of radiant gold and neon-purple lanterns ignite across narrow alleys, lakes, and mountain bridges below, illuminating an entire festival valley. Swelling cinematic sense of scale, shimmering water reflections, breathtaking overhead finale.",
            curiosityPayoff = "Escalating visual scale from one tiny spark to ten thousand glowing lanterns hooks until finale.",
            visualStyleTags = "9:16 • Aerial Ascent • Warm Gold & Violet • Cinematic",
            hashtags = "#LanternFestival #AIVisuals #CinematicReels #ViralShorts #MagicalNight"
        ),
        PromptBlueprint(
            title = "Shadow Puppet Palace Mystery",
            trendStyle = "Dark Aesthetic Story",
            hookLine = "दीवार पर दिखती इन परछाइयों में एक राजा का अनसुलझा राज़ छुपा है...",
            fullVideoPrompt = "Vertical 9:16 striking artistic chiaroscuro video. Inside a candlelit sandstone palace corridor, traditional intricate Indian shadow puppets cast towering dramatic silhouettes onto the carved wall. As the brass oil lamp flickers subtly, the shadow figures suddenly break free from their strings, stepping gracefully out of the flat stone wall as shimmering golden-outlined spirits carrying a floating royal crown toward a hidden archway. Deep obsidian shadows, crisp amber candlelight, ultra-stylish ending cliffhanger.",
            curiosityPayoff = "Shadows stepping alive off the stone wall delivers a memorable eerie visual surprise.",
            visualStyleTags = "9:16 • Chiaroscuro • Cultural Mystery • Stylish Gold",
            hashtags = "#ShadowArt #IndianMystery #StoryReels #TrendingAI #DarkAesthetic"
        ),
        PromptBlueprint(
            title = "Pocket Universe Inside a Snow Globe",
            trendStyle = "Infinite Zoom",
            hookLine = "इस काँच के गोले को ज़ूम करते रहो... अंदर एक पूरी दुनिया छिपी है!",
            fullVideoPrompt = "Vertical 9:16 endless hypnotic infinite-zoom AI video. Starts resting in a traveler's palm holding a crystal snow globe glowing purple inside. Camera dives smoothly through the curved glass dome over snowy miniature pine peaks, straight into a lit cozy cabin window, through a tiny brass telescope, revealing a starry cosmic nebula spinning inside which rests yet another glowing snow globe on a celestial pedestal. Crisp silky continuity, jewel-toned lighting, zero jitter, dazzling loopable finale.",
            curiosityPayoff = "Infinite nested zoom keeps curiosity spiking every two seconds from start to loop.",
            visualStyleTags = "9:16 • Infinite Zoom • Cosmic Glass • Loopable",
            hashtags = "#InfiniteZoom #MindBlowingAI #SnowGlobe #ViralReels #LoopVideo #Shorts"
        ),
        PromptBlueprint(
            title = "Ancient Library Books Taking Flight",
            trendStyle = "Cozy Dark Academia",
            hookLine = "अगर दुनिया की सारी पुरानी किताबें एक रात अचानक जाग उठें...",
            fullVideoPrompt = "Vertical 9:16 atmospheric dark-academia fantasy video. Towering spiral wooden bookshelves inside a candlelit midnight library fade softly into purple starlight high above. Suddenly golden dust swirls as leather-bound books gently flutter off the shelves like graceful luminous birds, swirling into a massive spiraling river of glowing Hindi and mythic runes orbiting a floating reading desk. Smooth upward corkscrew camera movement, rich warm mahogany and violet tones, tranquil mesmerizing final frame.",
            curiosityPayoff = "Grand spiral flock of glowing books forming a starlight river feels magical right to the last beat.",
            visualStyleTags = "9:16 • Dark Academia • Flying Books • Corkscrew Cam",
            hashtags = "#BookMagic #DarkAcademia #FantasyAI #ViralReels #AestheticShorts #AIArt"
        )
    )
}
