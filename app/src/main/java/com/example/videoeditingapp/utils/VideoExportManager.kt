package com.example.videoeditingapp.utils

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Contrast
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.RgbAdjustment
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import java.io.File

data class SubtitleItem(val text: String, val startTimeMs: Long, val endTimeMs: Long)

@OptIn(UnstableApi::class)
class VideoExportManager(private val context: Context) {

    fun exportVideo(
        videoUri: Uri,
        filterName: String,
        audioUri: Uri? = null,
        voiceoverUri: Uri? = null,
        startTimeMs: Long = 0,
        endTimeMs: Long = 0,
        speed: Float = 1.0f,
        additionalClips: List<Uri> = emptyList(),
        subtitles: List<SubtitleItem> = emptyList(),
        useTransitions: Boolean = false,
        onFinished: () -> Unit = {}
    ) {
        val outputPath = File(context.cacheDir, "pro_export_${System.currentTimeMillis()}.mp4").absolutePath
        
        val transformer = Transformer.Builder(context)
            .build()

        val globalEffects = mutableListOf<Effect>()
        
        // Add Filter Effects
        when (filterName) {
            "Mono" -> globalEffects.add(RgbAdjustment.Builder().setRedScale(0.3f).setGreenScale(0.59f).setBlueScale(0.11f).build())
            "Vivid" -> globalEffects.add(Contrast(0.2f))
            "Warm" -> globalEffects.add(RgbAdjustment.Builder().setRedScale(1.1f).setBlueScale(0.9f).build())
            "Cool" -> globalEffects.add(RgbAdjustment.Builder().setRedScale(0.9f).setBlueScale(1.1f).build())
            "Vintage" -> globalEffects.add(HslAdjustment.Builder().adjustSaturation(-0.5f).build())
        }

        val videoItems = mutableListOf<EditedMediaItem>()
        
        // Main Clip
        val mainMediaItem = MediaItem.fromUri(videoUri).buildUpon().apply {
            if (endTimeMs > startTimeMs) {
                setClippingConfiguration(MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(startTimeMs)
                    .setEndPositionMs(endTimeMs)
                    .build())
            }
        }.build()
        
        videoItems.add(EditedMediaItem.Builder(mainMediaItem)
            .setEffects(Effects(listOf(), globalEffects))
            .setRemoveAudio(audioUri != null || voiceoverUri != null)
            .build())

        // Additional Clips
        for (clipUri in additionalClips) {
            videoItems.add(EditedMediaItem.Builder(MediaItem.fromUri(clipUri))
                .setEffects(Effects(listOf(), globalEffects))
                .build())
        }

        val sequences = mutableListOf<EditedMediaItemSequence>()
        
        // Use the non-deprecated Builder(Set)
        val videoSeq = EditedMediaItemSequence.Builder(setOf(C.TRACK_TYPE_VIDEO, C.TRACK_TYPE_AUDIO))
            .addItems(videoItems)
            .build()
        sequences.add(videoSeq)

        // Music
        if (audioUri != null) {
            val audioItem = EditedMediaItem.Builder(MediaItem.fromUri(audioUri)).build()
            val musicSeq = EditedMediaItemSequence.Builder(setOf(C.TRACK_TYPE_AUDIO))
                .addItem(audioItem)
                .build()
            sequences.add(musicSeq)
        }
        
        // Voiceover
        if (voiceoverUri != null) {
            val voiceoverItem = EditedMediaItem.Builder(MediaItem.fromUri(voiceoverUri)).build()
            val voiceSeq = EditedMediaItemSequence.Builder(setOf(C.TRACK_TYPE_AUDIO))
                .addItem(voiceoverItem)
                .build()
            sequences.add(voiceSeq)
        }

        val composition = Composition.Builder(sequences).build()

        transformer.addListener(object : Transformer.Listener {
            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                onFinished()
                Toast.makeText(context, "Export Successful!", Toast.LENGTH_LONG).show()
            }

            override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                onFinished()
                Toast.makeText(context, "Export Failed: ${exportException.message}", Toast.LENGTH_SHORT).show()
            }
        })

        try {
            transformer.start(composition, outputPath)
            Toast.makeText(context, "Processing...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            onFinished()
            Toast.makeText(context, "Critical Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
