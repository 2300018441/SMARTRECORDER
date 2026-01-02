package com.hafidz.smartrecorder

import android.content.Context
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.google.firebase.firestore.FirebaseFirestore

object CloudinaryHelper {

    fun init(context: Context) {
        val config = mapOf(
            "cloud_name" to "decldzdqd",
            "api_key" to "721551515729211",
            "api_secret" to "uXHBwQgeZF0ivMw0fTwMrkD2c4E"
        )
        MediaManager.init(context, config)
    }

    fun uploadFile(filePath: String, type: String) {
        MediaManager.get().upload(filePath)
            .option(
                "resource_type",
                when (type) {
                    "photo" -> "image"
                    "video" -> "video"
                    "audio" -> "video"
                    else -> "auto"
                }
            )
            .callback(object : UploadCallback {

                override fun onSuccess(requestId: String?, resultData: Map<*, *>) {
                    val url = resultData["secure_url"].toString()
                    saveToFirebase(url, type)
                }

                override fun onError(requestId: String?, error: ErrorInfo?) {
                    error?.let { println("Cloudinary error: ${it.description}") }
                }

                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
                override fun onReschedule(requestId: String?, error: ErrorInfo?) {}
                override fun onStart(requestId: String?) {}
            })
            .dispatch()
    }

    private fun saveToFirebase(url: String, type: String) {
        FirebaseFirestore.getInstance()
            .collection("recordings")
            .add(
                mapOf(
                    "mediaUrl" to url,
                    "type" to type,
                    "timestamp" to System.currentTimeMillis()
                )
            )
    }
}
