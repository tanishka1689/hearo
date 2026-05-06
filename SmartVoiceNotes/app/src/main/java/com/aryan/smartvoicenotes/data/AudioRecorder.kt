package com.aryan.smartvoicenotes.data

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.io.IOException

class AudioRecorder(
    private val context: Context
) {
    private var mediaRecorder: MediaRecorder? = null
    private var outputFile: File? = null

    @Throws(IOException::class)
    fun start() {
        if (mediaRecorder != null) {
            throw IllegalStateException("Recording already in progress.")
        }

        val targetFile = File.createTempFile("recording_", ".m4a", context.cacheDir)
        val recorder = createRecorder(targetFile)

        try {
            recorder.prepare()
            recorder.start()
            mediaRecorder = recorder
            outputFile = targetFile
        } catch (exception: Exception) {
            recorder.release()
            if (targetFile.exists()) {
                targetFile.delete()
            }
            throw IOException("Unable to start audio recording.", exception)
        }
    }

    @Throws(IOException::class)
    fun stop(): File {
        val recorder = mediaRecorder ?: throw IllegalStateException("No active recording found.")
        val recordedFile = outputFile ?: throw IOException("Recording file is missing.")

        try {
            recorder.stop()
        } catch (exception: RuntimeException) {
            if (recordedFile.exists()) {
                recordedFile.delete()
            }
            throw IOException("Recording failed before completion.", exception)
        } finally {
            recorder.release()
            mediaRecorder = null
            outputFile = null
        }

        return recordedFile
    }

    fun cancel() {
        val recorder = mediaRecorder
        val currentFile = outputFile

        mediaRecorder = null
        outputFile = null

        if (recorder != null) {
            try {
                recorder.stop()
            } catch (_: Exception) {
                // Ignore stop failures during cancellation.
            } finally {
                recorder.release()
            }
        }

        if (currentFile != null && currentFile.exists()) {
            currentFile.delete()
        }
    }

    private fun createRecorder(targetFile: File): MediaRecorder {
        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            MediaRecorder()
        }

        recorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioSamplingRate(16000)
            setAudioEncodingBitRate(96000)
            setOutputFile(targetFile.absolutePath)
        }

        return recorder
    }
}
