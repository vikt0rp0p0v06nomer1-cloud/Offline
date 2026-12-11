package com.offlinegame.port

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        val title = TextView(this).apply {
            text = "Красно-Синий лидер 2 — Offline"
            textSize = 22f
            gravity = Gravity.CENTER
        }
        val status = TextView(this).apply {
            text = "Загрузчик ресурсов подготовлен. Каталог Addressables ещё нужно разобрать."
            textSize = 16f
            gravity = Gravity.CENTER
        }
        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = false
            max = 100
            progress = 0
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
            addView(title)
            addView(status)
            addView(progress)
        })
    }
}
