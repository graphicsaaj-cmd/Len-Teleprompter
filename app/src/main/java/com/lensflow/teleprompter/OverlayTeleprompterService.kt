package com.lensflow.teleprompter

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.app.NotificationCompat

class OverlayTeleprompterService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: LinearLayout
    private lateinit var scrollView: ScrollView
    private lateinit var scriptTextView: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var isScrolling = false
    private var wpm = 140

    private val scrollRunnable = object : Runnable {
        override fun run() {
            if (isScrolling) {
                val pixelsPerTick = (wpm / 60f).coerceAtLeast(1f).toInt()
                scrollView.smoothScrollBy(0, pixelsPerTick)
                handler.postDelayed(this, 30L)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val script = intent?.getStringExtra("SCRIPT_TEXT") ?: "Enter your script..."
        wpm = intent?.getIntExtra("WPM", 140) ?: 140

        startForegroundNotification()
        setupOverlayWindow(script)
        return START_NOT_STICKY
    }

    private fun startForegroundNotification() {
        val channelId = "teleprompter_overlay_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Teleprompter Overlay",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("LensFlow Teleprompter Active")
            .setContentText("Floating script overlay is running over your camera.")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build()
        startForeground(101, notification)
    }

    private fun setupOverlayWindow(script: String) {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        overlayView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.argb(195, 15, 23, 42))
            setPadding(28, 20, 28, 20)
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val playPauseBtn = Button(this).apply {
            text = "Play"
            setOnClickListener {
                isScrolling = !isScrolling
                text = if (isScrolling) "Pause" else "Play"
                if (isScrolling) handler.post(scrollRunnable)
            }
        }

        val closeBtn = Button(this).apply {
            text = "Close"
            setOnClickListener { stopSelf() }
        }

        controls.addView(playPauseBtn)
        controls.addView(closeBtn)

        scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                420
            )
        }

        scriptTextView = TextView(this).apply {
            text = "\n\n$script\n\n\n\n"
            textSize = 22f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setLineSpacing(10f, 1.2f)
        }
        scrollView.addView(scriptTextView)

        overlayView.addView(controls)
        overlayView.addView(scrollView)

        val params = WindowManager.LayoutParams(
            (resources.displayMetrics.widthPixels * 0.92).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 60
        }

        var initialY = 0
        var initialTouchY = 0f
        overlayView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialY = params.y
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(overlayView, params)
                    true
                }
                else -> false
            }
        }

        windowManager.addView(overlayView, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        isScrolling = false
        handler.removeCallbacks(scrollRunnable)
        if (::overlayView.isInitialized) {
            windowManager.removeView(overlayView)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
