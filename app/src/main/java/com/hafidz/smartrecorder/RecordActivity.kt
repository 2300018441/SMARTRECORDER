package com.hafidz.smartrecorder

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File

class RecordActivity : AppCompatActivity() {

    // ===============================
    // REQUEST CODE (STEP 2 + STEP 3)
    // ===============================
    private val REQ_AUDIO_PERMISSION = 100
    private val REQ_CAMERA_PERMISSION = 101
    private val REQ_IMAGE = 201
    private val REQ_VIDEO = 202

    // ===============================
    // AUDIO
    // ===============================
    private lateinit var recorder: MediaRecorder
    private lateinit var audioPath: String
    private var isRecording = false

    // ===============================
    // PHOTO / VIDEO
    // ===============================
    private lateinit var photoFile: File
    private lateinit var videoFile: File

    // ===============================
    // PERMISSION CHECK
    // ===============================
    private fun hasAudioPermission() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED

    private fun hasCameraPermission() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_record)

        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnStop = findViewById<Button>(R.id.btnStop)
        val btnPhoto = findViewById<Button>(R.id.btnPhoto)
        val btnVideo = findViewById<Button>(R.id.btnVideo)

        // ===============================
        // STEP 2: AUDIO RECORD
        // ===============================
        btnStart.setOnClickListener {
            if (!hasAudioPermission()) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.RECORD_AUDIO),
                    REQ_AUDIO_PERMISSION
                )
            } else if (!isRecording) {
                startRecording(btnStart)
            }
        }

        btnStop.setOnClickListener {
            if (isRecording) stopRecording(btnStart)
        }

        // ===============================
        // STEP 3: PHOTO & VIDEO
        // ===============================
        btnPhoto.setOnClickListener {
            if (!hasCameraPermission()) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CAMERA),
                    REQ_CAMERA_PERMISSION
                )
            } else {
                openCameraPhoto()
            }
        }

        btnVideo.setOnClickListener {
            if (!hasCameraPermission()) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CAMERA),
                    REQ_CAMERA_PERMISSION
                )
            } else {
                openCameraVideo()
            }
        }
    }

    // ===============================
    // AUDIO (ANDROID 14 SAFE)
    // ===============================
    private fun startRecording(btn: Button) {
        try {
            audioPath =
                "${externalCacheDir?.absolutePath}/audio_${System.currentTimeMillis()}.m4a"

            recorder = MediaRecorder(this).apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(audioPath)
                prepare()
                start()
            }

            isRecording = true
            btn.text = "Recording..."
            Toast.makeText(this, "Recording started", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopRecording(btn: Button) {
        try {
            recorder.stop()
            recorder.release()
            isRecording = false
            btn.text = "Start Recording"

            Toast.makeText(this, "Recording stopped", Toast.LENGTH_SHORT).show()
            CloudinaryHelper.uploadFile(audioPath, "audio")

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ===============================
    // CAMERA PHOTO
    // ===============================
    private fun openCameraPhoto() {
        photoFile = File(
            getExternalFilesDir(null),
            "photo_${System.currentTimeMillis()}.jpg"
        )

        val uri: Uri = FileProvider.getUriForFile(
            this,
            "${packageName}.provider",
            photoFile
        )

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, uri)
        startActivityForResult(intent, REQ_IMAGE)
    }

    // ===============================
    // CAMERA VIDEO
    // ===============================
    private fun openCameraVideo() {
        videoFile = File(
            getExternalFilesDir(null),
            "video_${System.currentTimeMillis()}.mp4"
        )

        val uri: Uri = FileProvider.getUriForFile(
            this,
            "${packageName}.provider",
            videoFile
        )

        val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, uri)
        startActivityForResult(intent, REQ_VIDEO)
    }

    // ===============================
    // RESULT PHOTO & VIDEO
    // ===============================
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK) {
            when (requestCode) {
                REQ_IMAGE -> {
                    CloudinaryHelper.uploadFile(photoFile.absolutePath, "photo")
                }
                REQ_VIDEO -> {
                    CloudinaryHelper.uploadFile(videoFile.absolutePath, "video")
                }
            }
        }
    }
}
