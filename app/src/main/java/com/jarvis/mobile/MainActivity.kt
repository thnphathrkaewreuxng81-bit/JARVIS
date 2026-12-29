package com.jarvis.mobile

import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private lateinit var status: TextView
    private lateinit var screenButton: Button

    private val capturePermission = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val serviceIntent = Intent(this, ScreenCaptureService::class.java).apply {
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, result.data)
            }
            ContextCompat.startForegroundService(this, serviceIntent)
            showActiveState()
        } else {
            status.text = getString(R.string.status_permission_denied)
            screenButton.text = getString(R.string.start_screen_awareness)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.jarvis_background))
        }

        val title = TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 30f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.jarvis_text))
        }
        val subtitle = TextView(this).apply {
            text = getString(R.string.home_subtitle)
            textSize = 15f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.jarvis_muted))
            setPadding(0, 8, 0, 28)
        }
        val statusTitle = TextView(this).apply {
            text = getString(R.string.system_status)
            textSize = 18f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.jarvis_text))
        }
        status = TextView(this).apply {
            text = getString(R.string.status_capture_stopped)
            textSize = 14f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.jarvis_muted))
            setPadding(0, 10, 0, 24)
        }
        screenButton = Button(this).apply {
            text = getString(R.string.start_screen_awareness)
            setOnClickListener { toggleScreenCapture() }
        }
        val note = TextView(this).apply {
            text = getString(R.string.capture_privacy_note)
            textSize = 13f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.jarvis_muted))
            setPadding(0, 28, 0, 0)
        }

        page.addView(title)
        page.addView(subtitle)
        page.addView(statusTitle)
        page.addView(status)
        page.addView(screenButton)
        page.addView(note)
        setContentView(ScrollView(this).apply { addView(page) })
    }

    override fun onResume() {
        super.onResume()
        if (ScreenCaptureService.isRunning) showActiveState()
    }

    private fun toggleScreenCapture() {
        if (ScreenCaptureService.isRunning) {
            stopService(Intent(this, ScreenCaptureService::class.java))
            status.text = getString(R.string.status_capture_stopped)
            screenButton.text = getString(R.string.start_screen_awareness)
            return
        }

        val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        capturePermission.launch(manager.createScreenCaptureIntent())
    }

    private fun showActiveState() {
        status.text = getString(R.string.status_capture_active)
        screenButton.text = getString(R.string.stop_screen_awareness)
    }
}
