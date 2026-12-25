package com.photobeat.app.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultAssetLoaderFactory
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import com.photobeat.app.domain.export.ExportPlanBuilder
import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.domain.model.PlannedSlot
import com.photobeat.app.domain.model.SlotTiming
import com.photobeat.app.domain.model.Transition
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Turns the planned photos plus one song into a single MP4 using Media3 Transformer.
 * No ffmpeg, no network, no server: everything happens on the phone.
 */
@UnstableApi
class VideoComposer(private val context: Context) {

    private var running: Transformer? = null
    private var runningFile: File? = null

    suspend fun compose(
        slots: List<PlannedSlot>,
        audio: Uri,
        settings: AppSettings,
        onProgress: (Int) -> Unit
    ): File {
        require(slots.isNotEmpty()) { "no photos to export" }
        val shareFolder = File(context.cacheDir, "share").apply { mkdirs() }
        val outputFile = File(shareFolder, "photobeat-${System.currentTimeMillis()}.mp4")
        val width = settings.videoSize.width
        val height = settings.videoSize.height
        val presentation = Presentation.createForWidthAndHeight(
            width,
            height,
            Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP
        )

        val timings = slots.map { SlotTiming(it.startMs, it.durationMs, it.zoomIn) }
        val items = ExportPlanBuilder.build(timings, settings.transition)
        val bitmapLoader = ExifScaledBitmapLoader(
            context = context,
            maxDimensionPx = maxOf(width, height),
            videoWidth = width,
            videoHeight = height,
            settings = settings
        )
        val blendFolder = File(context.cacheDir, "blends").apply { mkdirs() }

        val videoItems = ArrayList<EditedMediaItem>(items.size)
        var cursorUs = 0L
        for (item in items) {
            val durationUs = item.durationMs * 1000L
            val uri = if (item.isFadeFrame) {
                // A dissolve between the two photos that meet: both are decoded at the video
                // size and mixed, so the transition never passes through black.
                val from = loadPhoto(bitmapLoader, slots[item.photoIndex].photo.uri)
                val to = loadPhoto(bitmapLoader, slots[item.nextPhotoIndex].photo.uri)
                if (from == null || to == null) {
                    continue
                }
                val blended = blendFile(from, to, item.blend, width, height, blendFolder)
                from.recycle()
                to.recycle()
                blended?.let { Uri.fromFile(it) } ?: continue
            } else {
                slots[item.photoIndex].photo.uri
            }
            videoItems += imageItem(
                uri = uri,
                startUs = cursorUs,
                durationMs = item.durationMs,
                zoomIn = item.zoomIn,
                settings = settings,
                presentation = presentation,
                kenBurns = settings.kenBurns && !item.isFadeFrame
            )
            cursorUs += durationUs
        }
        require(videoItems.isNotEmpty()) { "no usable photos" }

        val videoSequence = EditedMediaItemSequence.Builder().addItems(videoItems).build()
        val audioItem = EditedMediaItem.Builder(MediaItem.fromUri(audio)).build()
        val audioSequence = EditedMediaItemSequence.Builder().addItem(audioItem).build()
        val composition = Composition.Builder(videoSequence, audioSequence).build()

        val outcome = CompletableDeferred<Result<Unit>>()
        val holder = ProgressHolder()
        // Photos barely move, so a phone-camera bitrate wastes tens of megabytes. Roughly
        // 1.5-2 Mbit/s at 720p keeps the video small without visible loss on still images.
        val encoderFactory = DefaultEncoderFactory.Builder(context)
            .setRequestedVideoEncoderSettings(
                VideoEncoderSettings.Builder()
                    .setBitrate(bitrateFor(width, height))
                    .build()
            )
            .build()
        val transformer = Transformer.Builder(context)
            .setAssetLoaderFactory(DefaultAssetLoaderFactory(context, bitmapLoader))
            .setEncoderFactory(encoderFactory)
            .setVideoMimeType(MimeTypes.VIDEO_H264)
            .setAudioMimeType(MimeTypes.AUDIO_AAC)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    outcome.complete(Result.success(Unit))
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    outcome.complete(Result.failure(exportException))
                }
            })
            .build()

        runningFile = outputFile
        try {
            withContext(Dispatchers.Main) {
                running = transformer
                val poller = launch {
                    while (isActive && !outcome.isCompleted) {
                        val state = transformer.getProgress(holder)
                        if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                            onProgress(holder.progress.coerceIn(0, 100))
                        }
                        delay(250)
                    }
                }
                try {
                    transformer.start(composition, outputFile.absolutePath)
                    outcome.await().getOrThrow()
                } finally {
                    poller.cancel()
                }
            }
            onProgress(100)
            return outputFile
        } catch (error: Exception) {
            outputFile.delete()
            throw error
        } finally {
            running = null
            runningFile = null
            blendFolder.deleteRecursively()
        }
    }

    /** Stops an export that is already running and removes its half written file. */
    fun cancel() {
        running?.cancel()
        runningFile?.delete()
    }

    private fun imageItem(
        uri: Uri,
        startUs: Long,
        durationMs: Long,
        zoomIn: Boolean,
        settings: AppSettings,
        presentation: Presentation,
        kenBurns: Boolean
    ): EditedMediaItem {
        val mimeType = try {
            context.contentResolver.getType(uri)
        } catch (error: Exception) {
            null
        }
        val mediaItem = MediaItem.Builder()
            .setUri(uri)
            .setMimeType(mimeType ?: "image/*")
            .setImageDurationMs(durationMs)
            .build()
        val videoEffects = ArrayList<androidx.media3.common.Effect>(2)
        videoEffects += presentation
        if (kenBurns && settings.zoomSpeed.delta > 0f &&
            durationMs >= com.photobeat.app.domain.schedule.AdaptiveScheduler.KEN_BURNS_THRESHOLD_MS
        ) {
            videoEffects += KenBurnsEffect(
                startUs = startUs,
                durationUs = durationMs * 1000L,
                zoomIn = zoomIn,
                scaleDelta = settings.zoomSpeed.delta
            )
        }
        return EditedMediaItem.Builder(mediaItem)
            .setFrameRate(settings.fps)
            .setEffects(Effects(emptyList(), videoEffects))
            .build()
    }

    private fun loadPhoto(loader: ExifScaledBitmapLoader, uri: Uri): Bitmap? = try {
        loader.loadBitmap(uri).get()
    } catch (error: Exception) {
        null
    }

    /** Mixes two photos into one frame: the fade the user asked for, without any black. */
    private fun blendFile(
        from: Bitmap,
        to: Bitmap,
        blend: Float,
        width: Int,
        height: Int,
        folder: File
    ): File? = try {
        val frame = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(frame)
        drawCropped(canvas, from, width, height, Paint())
        drawCropped(canvas, to, width, height, Paint().apply { alpha = (blend * 255).toInt() })
        val file = File(folder, "blend-${System.nanoTime()}.jpg")
        FileOutputStream(file).use { frame.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        frame.recycle()
        file
    } catch (error: Exception) {
        null
    }

    private fun drawCropped(canvas: Canvas, bitmap: Bitmap, width: Int, height: Int, paint: Paint) {
        val scale = maxOf(width.toFloat() / bitmap.width, height.toFloat() / bitmap.height)
        val drawnWidth = bitmap.width * scale
        val drawnHeight = bitmap.height * scale
        val left = (width - drawnWidth) / 2f
        val top = (height - drawnHeight) / 2f
        canvas.drawBitmap(bitmap, null, RectF(left, top, left + drawnWidth, top + drawnHeight), paint)
    }

    /** Bit rate sized to the frame, not to a phone camera. */
    private fun bitrateFor(width: Int, height: Int): Int {
        val pixels = width.toLong() * height.toLong()
        val reference = 1280L * 720L
        val scaled = (1_800_000.0 * pixels / reference).toLong()
        return scaled.coerceIn(1_200_000L, 2_500_000L).toInt()
    }

}
