package com.example.video

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.StoryItem
import com.example.data.TransitionStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders a real vertical 9:16 (720x1280) MP4 YouTube Shorts video combining
 * 5 scene images, animated transitions, Hindi subtitle overlays, and an
 * optional synthesized ambient musical audio track (AAC) using native Android
 * MediaCodec + MediaMuxer.
 */
class ShortsVideoCreator {

    companion object {
        private const val VIDEO_WIDTH = 720
        private const val VIDEO_HEIGHT = 1280
        private const val FPS = 15
        private const val VIDEO_BITRATE = 2_600_000
        private const val AUDIO_SAMPLE_RATE = 44100
        private const val AUDIO_BITRATE = 96_000
    }

    data class VideoResult(
        val file: File,
        val durationMs: Long
    )

    suspend fun createShortVideo(
        story: StoryItem,
        sceneBitmaps: List<Bitmap>,
        outputFile: File,
        transitionStyle: TransitionStyle,
        includeBackgroundMusic: Boolean,
        onProgress: suspend (progress: Float, stage: String) -> Unit
    ): VideoResult = withContext(Dispatchers.Default) {
        require(sceneBitmaps.isNotEmpty()) { "At least one scene image is required." }

        val scenes = if (story.scenes.isNotEmpty()) story.scenes else emptyList()
        val sceneCount = min(5, sceneBitmaps.size)
        val perSceneSeconds = (story.durationSeconds / sceneCount).coerceIn(3, 5)
        val totalDurationSeconds = perSceneSeconds * sceneCount
        val totalFrames = totalDurationSeconds * FPS
        val transitionFrames = (FPS * 0.6f).toInt().coerceAtLeast(4)

        // Pre-scale bitmaps to 720x1280 cover once for fast smooth encoding
        val prepared = (0 until sceneCount).map { idx ->
            scaleCenterCrop(sceneBitmaps[idx], VIDEO_WIDTH, VIDEO_HEIGHT)
        }

        val videoFormat = MediaFormat.createVideoFormat(
            MediaFormat.MIMETYPE_VIDEO_AVC, VIDEO_WIDTH, VIDEO_HEIGHT
        ).apply {
            setInteger(
                MediaFormat.KEY_COLOR_FORMAT,
                MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface
            )
            setInteger(MediaFormat.KEY_BIT_RATE, VIDEO_BITRATE)
            setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val videoEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        videoEncoder.configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        val inputSurface = videoEncoder.createInputSurface()
        videoEncoder.start()

        val muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var videoTrackIndex = -1
        var audioTrackIndex = -1
        var muxerStarted = false

        val audioEncoder: MediaCodec? = if (includeBackgroundMusic) {
            try {
                val audioFormat = MediaFormat.createAudioFormat(
                    MediaFormat.MIMETYPE_AUDIO_AAC, AUDIO_SAMPLE_RATE, 1
                ).apply {
                    setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                    setInteger(MediaFormat.KEY_BIT_RATE, AUDIO_BITRATE)
                    setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
                }
                MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC).also {
                    it.configure(audioFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                    it.start()
                }
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }

        val videoBufferInfo = MediaCodec.BufferInfo()
        val audioBufferInfo = MediaCodec.BufferInfo()
        val frameDurationUs = 1_000_000L / FPS
        val totalSamples = AUDIO_SAMPLE_RATE * totalDurationSeconds
        var samplesQueued = 0

        try {
            onProgress(0.05f, "Encoding 9:16 video frames...")

            // First wait until format change from video encoder registers video track
            for (frameIdx in 0 until totalFrames) {
                val sceneIdx = (frameIdx / (perSceneSeconds * FPS)).coerceIn(0, sceneCount - 1)
                val frameInScene = frameIdx % (perSceneSeconds * FPS)
                val sceneProgress = frameInScene.toFloat() / (perSceneSeconds * FPS).coerceAtLeast(1)

                val canvas = inputSurface.lockCanvas(null)
                try {
                    drawVideoFrame(
                        canvas = canvas,
                        prepared = prepared,
                        sceneIdx = sceneIdx,
                        sceneCount = sceneCount,
                        frameInScene = frameInScene,
                        framesPerScene = perSceneSeconds * FPS,
                        transitionFrames = transitionFrames,
                        sceneProgress = sceneProgress,
                        transitionStyle = transitionStyle,
                        titleHindi = story.titleHindi,
                        captionHindi = scenes.getOrNull(sceneIdx)?.hindiCaption ?: story.summaryHindi
                    )
                } finally {
                    inputSurface.unlockCanvasAndPost(canvas)
                }

                // Drain video encoder output
                drainEncoder(
                    encoder = videoEncoder,
                    bufferInfo = videoBufferInfo,
                    endOfStream = false
                ) { info, encodedData ->
                    if (info == null) {
                        if (videoTrackIndex == -1) {
                            videoTrackIndex = muxer.addTrack(videoEncoder.outputFormat)
                            if (audioEncoder == null && !muxerStarted) {
                                muxer.start()
                                muxerStarted = true
                            }
                        }
                    } else if (muxerStarted && info.size > 0 && videoTrackIndex >= 0) {
                        val fixedPts = info.presentationTimeUs
                        info.presentationTimeUs = if (fixedPts >= 0) fixedPts else frameIdx * frameDurationUs
                        encodedData.position(info.offset)
                        encodedData.limit(info.offset + info.size)
                        muxer.writeSampleData(videoTrackIndex, encodedData, info)
                    }
                }

                // Queue ambient audio chunks alongside video so both tracks interleave cleanly
                if (audioEncoder != null && !muxerStarted && videoTrackIndex != -1) {
                    feedAmbientAudio(audioEncoder, AUDIO_SAMPLE_RATE, samplesQueued, 1024, totalSamples)
                    samplesQueued += 1024
                    drainEncoder(audioEncoder, audioBufferInfo, endOfStream = false) { info, _ ->
                        if (info == null && audioTrackIndex == -1) {
                            audioTrackIndex = muxer.addTrack(audioEncoder.outputFormat)
                            if (videoTrackIndex != -1 && !muxerStarted) {
                                muxer.start()
                                muxerStarted = true
                            }
                        }
                    }
                } else if (audioEncoder != null && muxerStarted && samplesQueued < totalSamples) {
                    val targetSamples = (((frameIdx + 1).toDouble() / FPS) * AUDIO_SAMPLE_RATE).toInt()
                    while (samplesQueued < targetSamples && samplesQueued < totalSamples) {
                        val chunk = min(1024, totalSamples - samplesQueued)
                        feedAmbientAudio(audioEncoder, AUDIO_SAMPLE_RATE, samplesQueued, chunk, totalSamples)
                        samplesQueued += chunk
                        drainEncoder(audioEncoder, audioBufferInfo, endOfStream = false) { info, encodedData ->
                            if (info != null && info.size > 0 && audioTrackIndex >= 0) {
                                encodedData.position(info.offset)
                                encodedData.limit(info.offset + info.size)
                                muxer.writeSampleData(audioTrackIndex, encodedData, info)
                            }
                        }
                    }
                }

                if (frameIdx % FPS == 0) {
                    val p = 0.08f + (frameIdx.toFloat() / totalFrames) * 0.82f
                    onProgress(p, "Rendering Scene ${sceneIdx + 1}/$sceneCount (${frameIdx / FPS}s/${totalDurationSeconds}s)...")
                }
            }

            onProgress(0.92f, "Finalizing MP4 & saving to MyAIGallery/Videos...")
            videoEncoder.signalEndOfInputStream()
            drainEncoder(videoEncoder, videoBufferInfo, endOfStream = true) { info, encodedData ->
                if (info == null) {
                    if (videoTrackIndex == -1) {
                        videoTrackIndex = muxer.addTrack(videoEncoder.outputFormat)
                        if (audioEncoder == null && !muxerStarted) {
                            muxer.start()
                            muxerStarted = true
                        }
                    }
                } else if (muxerStarted && info.size > 0 && videoTrackIndex >= 0) {
                    encodedData.position(info.offset)
                    encodedData.limit(info.offset + info.size)
                    muxer.writeSampleData(videoTrackIndex, encodedData, info)
                }
            }

            if (audioEncoder != null) {
                while (samplesQueued < totalSamples) {
                    val chunk = min(1024, totalSamples - samplesQueued)
                    feedAmbientAudio(audioEncoder, AUDIO_SAMPLE_RATE, samplesQueued, chunk, totalSamples)
                    samplesQueued += chunk
                }
                val inIdx = audioEncoder.dequeueInputBuffer(10_000)
                if (inIdx >= 0) {
                    audioEncoder.queueInputBuffer(
                        inIdx, 0, 0,
                        (samplesQueued.toLong() * 1_000_000L) / AUDIO_SAMPLE_RATE,
                        MediaCodec.BUFFER_FLAG_END_OF_STREAM
                    )
                }
                drainEncoder(audioEncoder, audioBufferInfo, endOfStream = true) { info, encodedData ->
                    if (info != null && info.size > 0 && muxerStarted && audioTrackIndex >= 0) {
                        encodedData.position(info.offset)
                        encodedData.limit(info.offset + info.size)
                        muxer.writeSampleData(audioTrackIndex, encodedData, info)
                    }
                }
            }

            onProgress(1.0f, "Video saved in MyAIGallery/Videos!")
        } finally {
            prepared.forEach { if (!it.isRecycled) it.recycle() }
            try {
                videoEncoder.stop()
                videoEncoder.release()
            } catch (_: Exception) {}
            try {
                audioEncoder?.stop()
                audioEncoder?.release()
            } catch (_: Exception) {}
            try {
                inputSurface.release()
            } catch (_: Exception) {}
            try {
                if (muxerStarted) muxer.stop()
                muxer.release()
            } catch (_: Exception) {}
        }

        VideoResult(
            file = outputFile,
            durationMs = totalDurationSeconds * 1000L
        )
    }

    private fun drainEncoder(
        encoder: MediaCodec,
        bufferInfo: MediaCodec.BufferInfo,
        endOfStream: Boolean,
        onOutput: (info: MediaCodec.BufferInfo?, data: ByteBuffer) -> Unit
    ) {
        val timeoutUs = if (endOfStream) 10_000L else 2_000L
        var eosAttempts = 0
        while (true) {
            val outIndex = encoder.dequeueOutputBuffer(bufferInfo, timeoutUs)
            when {
                outIndex == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream || eosAttempts++ > 12) return
                }
                outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    onOutput(null, ByteBuffer.allocate(0))
                }
                outIndex >= 0 -> {
                    val encodedData = encoder.getOutputBuffer(outIndex) ?: continue
                    val isConfig = (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0
                    if (!isConfig && bufferInfo.size > 0) {
                        onOutput(bufferInfo, encodedData)
                    }
                    encoder.releaseOutputBuffer(outIndex, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        return
                    }
                }
            }
        }
    }

    private fun feedAmbientAudio(
        audioEncoder: MediaCodec,
        sampleRate: Int,
        startSample: Int,
        sampleCount: Int,
        totalSamples: Int
    ) {
        val inIndex = audioEncoder.dequeueInputBuffer(5_000)
        if (inIndex < 0) return
        val inputBuffer = audioEncoder.getInputBuffer(inIndex) ?: return
        inputBuffer.clear()
        inputBuffer.order(ByteOrder.LITTLE_ENDIAN)

        // Peaceful cinematic ambient chord progression (A minor -> F -> C -> G)
        val chords = arrayOf(
            doubleArrayOf(220.0, 261.63, 329.63),
            doubleArrayOf(174.61, 220.0, 261.63),
            doubleArrayOf(196.0, 261.63, 329.63),
            doubleArrayOf(196.0, 246.94, 293.66)
        )
        for (i in 0 until sampleCount) {
            val s = startSample + i
            val t = s.toDouble() / sampleRate
            val chordIdx = ((t / 4.0).toInt()) % chords.size
            val freqs = chords[chordIdx]
            var wave = 0.0
            for (f in freqs) {
                wave += sin(2.0 * PI * f * t) * 0.14
            }
            // Soft chime overtone pulsing every 2 seconds
            val beatPos = t % 2.0
            val chimeEnv = Math.exp(-beatPos * 2.2)
            wave += sin(2.0 * PI * freqs[2] * 2.0 * t) * 0.07 * chimeEnv

            // Smooth fade in/out across whole video
            val fadeIn = (t / 0.8).coerceIn(0.0, 1.0)
            val fadeOut = ((totalSamples - s).toDouble() / (sampleRate * 1.2)).coerceIn(0.0, 1.0)
            val sampleVal = (wave * fadeIn * fadeOut * Short.MAX_VALUE * 0.55)
                .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            inputBuffer.putShort(sampleVal)
        }
        val ptsUs = (startSample.toLong() * 1_000_000L) / sampleRate
        audioEncoder.queueInputBuffer(inIndex, 0, sampleCount * 2, ptsUs, 0)
    }

    private fun drawVideoFrame(
        canvas: Canvas,
        prepared: List<Bitmap>,
        sceneIdx: Int,
        sceneCount: Int,
        frameInScene: Int,
        framesPerScene: Int,
        transitionFrames: Int,
        sceneProgress: Float,
        transitionStyle: TransitionStyle,
        titleHindi: String,
        captionHindi: String
    ) {
        val current = prepared[sceneIdx]
        val previous = if (sceneIdx > 0) prepared[sceneIdx - 1] else null

        canvas.drawColor(Color.parseColor("#07030F"))

        val inTransition = previous != null && frameInScene < transitionFrames
        val t = if (inTransition) frameInScene.toFloat() / transitionFrames else 1f

        when (transitionStyle) {
            TransitionStyle.ZOOM_IN -> {
                val scale = 1.0f + sceneProgress * 0.08f
                drawZoomed(canvas, current, scale, alpha = 255)
                if (inTransition && previous != null) {
                    drawZoomed(canvas, previous, 1.08f, alpha = ((1f - t) * 255).toInt())
                }
            }
            TransitionStyle.SLIDE_UP -> {
                if (inTransition && previous != null) {
                    val offset = (1f - t) * VIDEO_HEIGHT
                    canvas.drawBitmap(previous, 0f, -t * VIDEO_HEIGHT * 0.3f, null)
                    canvas.drawBitmap(current, 0f, offset, null)
                } else {
                    drawZoomed(canvas, current, 1.0f + sceneProgress * 0.04f, alpha = 255)
                }
            }
            TransitionStyle.CROSSFADE -> {
                drawZoomed(canvas, current, 1.0f + sceneProgress * 0.04f, alpha = 255)
                if (inTransition && previous != null) {
                    drawZoomed(canvas, previous, 1.04f, alpha = ((1f - t) * 255).toInt())
                }
            }
        }

        // Subtle dark gradient scrim at top and bottom for crisp subtitle legibility
        val topScrim = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, 220f,
                Color.argb(175, 7, 3, 15), Color.TRANSPARENT, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, VIDEO_WIDTH.toFloat(), 220f, topScrim)

        val bottomScrim = Paint().apply {
            shader = LinearGradient(
                0f, VIDEO_HEIGHT - 360f, 0f, VIDEO_HEIGHT.toFloat(),
                Color.TRANSPARENT, Color.argb(235, 7, 3, 15), Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, VIDEO_HEIGHT - 360f, VIDEO_WIDTH.toFloat(), VIDEO_HEIGHT.toFloat(), bottomScrim)

        // Top Shorts Progress Bars (1..5)
        val barGap = 10f
        val marginX = 36f
        val totalBarWidth = VIDEO_WIDTH - marginX * 2 - barGap * (sceneCount - 1)
        val barWidth = totalBarWidth / sceneCount
        val barBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(110, 255, 255, 255) }
        val barFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C084FC") }

        for (i in 0 until sceneCount) {
            val left = marginX + i * (barWidth + barGap)
            val rect = RectF(left, 44f, left + barWidth, 52f)
            canvas.drawRoundRect(rect, 4f, 4f, barBg)
            val fillFrac = when {
                i < sceneIdx -> 1f
                i == sceneIdx -> frameInScene.toFloat() / framesPerScene.coerceAtLeast(1)
                else -> 0f
            }
            if (fillFrac > 0f) {
                canvas.drawRoundRect(RectF(left, 44f, left + barWidth * fillFrac, 52f), 4f, 4f, barFill)
            }
        }

        // Story title tag top-left
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(6f, 0f, 2f, Color.BLACK)
        }
        canvas.drawText(titleHindi.take(32), 40f, 96f, titlePaint)

        // Hindi subtitle card at bottom
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(8f, 0f, 3f, Color.BLACK)
        }
        val layout = StaticLayout.Builder.obtain(
            captionHindi, 0, captionHindi.length, subPaint, VIDEO_WIDTH - 96
        ).setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(6f, 1.15f)
            .setMaxLines(4)
            .build()

        canvas.save()
        canvas.translate(48f, VIDEO_HEIGHT - 140f - layout.height)
        layout.draw(canvas)
        canvas.restore()

        // Watermark pill
        val tagPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E9D5FF")
            textSize = 20f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        canvas.drawText("My Automatic Story AI • 9:16 Short", VIDEO_WIDTH / 2f, VIDEO_HEIGHT - 44f, tagPaint)
    }

    private fun drawZoomed(canvas: Canvas, bitmap: Bitmap, scale: Float, alpha: Int) {
        val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha.coerceIn(0, 255) }
        val drawW = VIDEO_WIDTH * scale
        val drawH = VIDEO_HEIGHT * scale
        val left = (VIDEO_WIDTH - drawW) / 2f
        val top = (VIDEO_HEIGHT - drawH) / 2f
        canvas.drawBitmap(bitmap, null, RectF(left, top, left + drawW, top + drawH), paint)
    }

    private fun scaleCenterCrop(src: Bitmap, targetW: Int, targetH: Int): Bitmap {
        val srcRatio = src.width.toFloat() / src.height.toFloat()
        val targetRatio = targetW.toFloat() / targetH.toFloat()
        val scaledW: Int
        val scaledH: Int
        if (srcRatio > targetRatio) {
            scaledH = targetH
            scaledW = (targetH * srcRatio).toInt()
        } else {
            scaledW = targetW
            scaledH = (targetW / srcRatio).toInt()
        }
        val resized = Bitmap.createScaledBitmap(src, scaledW, scaledH, true)
        val x = ((scaledW - targetW) / 2).coerceAtLeast(0)
        val y = ((scaledH - targetH) / 2).coerceAtLeast(0)
        val cropped = Bitmap.createBitmap(
            resized,
            x,
            y,
            min(targetW, resized.width - x),
            min(targetH, resized.height - y)
        )
        if (resized != cropped && resized != src) resized.recycle()
        return cropped
    }

    fun loadBitmapFromFile(path: String): Bitmap? = try {
        BitmapFactory.decodeFile(path)
    } catch (_: Exception) {
        null
    }
}
