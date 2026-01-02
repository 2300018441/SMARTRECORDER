package com.hafidz.smartrecorder

import android.content.Context
import android.media.MediaRecorder

class RecorderHelper(private val context: Context) {

    private lateinit var recorder: MediaRecorder
    private lateinit var outputFile: String

    fun startRecording() {
        outputFile = "${context.externalCacheDir?.absolutePath}/audio_${System.currentTimeMillis()}.mp3"

        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(outputFile)
            prepare()
            start()
        }
    }

    fun stopRecording(): String {
        recorder.stop()
        recorder.release()
        return outputFile
    }
}
