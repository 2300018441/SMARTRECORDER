package com.hafidz.smartrecorder

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 🔥 INIT CLOUDINARY (WAJIB, SEKALI SAJA)
        CloudinaryHelper.init(this)

        findViewById<Button>(R.id.btnRecord).setOnClickListener {
            startActivity(Intent(this, RecordActivity::class.java))
        }

        findViewById<Button>(R.id.btnHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }
}
