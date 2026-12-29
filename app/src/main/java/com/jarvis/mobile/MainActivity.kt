package com.jarvis.mobile

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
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
        val status = TextView(this).apply {
            text = getString(R.string.status_not_connected)
            textSize = 14f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.jarvis_muted))
            setPadding(0, 10, 0, 24)
        }
        val screenButton = Button(this).apply {
            text = getString(R.string.screen_awareness_coming_soon)
            isEnabled = false
            contentDescription = getString(R.string.screen_awareness_description)
        }
        val note = TextView(this).apply {
            text = getString(R.string.first_build_note)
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
}
