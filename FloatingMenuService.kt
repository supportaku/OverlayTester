package com.testing.overlaymenu

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.TextView
import androidx.appcompat.view.ContextThemeWrapper
import androidx.appcompat.widget.SwitchCompat
import androidx.core.app.NotificationCompat
import kotlin.math.abs

class FloatingMenuService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var floatingView: View
    private lateinit var crosshairView: View
    private var isViewsAdded = false

    // State seluruh fitur menu
    private val featureStates = mutableMapOf(
        "aimbot" to false,
        "aimlock" to false,
        "aimhead" to false,
        "aimcheat" to false,
        "fastwall" to false,
        "sensi" to false,
        "macro" to false,
        "optimizer" to false
    )

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onCreate() {
        super.onCreate()
        startForegroundNotification()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        // 1. Setup Crosshair Presisi di Tengah Layar (Tidak menghalangi sentuhan)
        setupCenterCrosshair(layoutFlag)

        // 2. Bungkus Context dengan Tema AppCompat agar SwitchCompat tidak crash
        val themedContext = ContextThemeWrapper(this, androidx.appcompat.R.style.Theme_AppCompat_NoActionBar)
        floatingView = LayoutInflater.from(themedContext).inflate(R.layout.layout_floating_menu, null)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 60
            y = 120
        }

        try {
            windowManager.addView(floatingView, params)
            isViewsAdded = true
        } catch (e: Exception) {
            stopSelf()
            return
        }

        // Hubungkan semua 8 tombol
        setupSwitch(R.id.swAimbot, R.id.txtAimbot, "SUPER AIMBOT", "aimbot")
        setupSwitch(R.id.swAimlock, R.id.txtAimlock, "SUPER AIMLOCK", "aimlock")
        setupSwitch(R.id.swAimHead, R.id.txtAimHead, "AIM HEAD", "aimhead")
        setupSwitch(R.id.swAimCheat, R.id.txtAimCheat, "AIM CHEAT", "aimcheat")
        setupSwitch(R.id.swFastWall, R.id.txtFastWall, "FAST GLLOWAL", "fastwall")
        setupSwitch(R.id.swSensi, R.id.txtSensi, "SENSI MAX VIP", "sensi")
        setupSwitch(R.id.swMacro, R.id.txtMacro, "MACRO HACK", "macro")
        setupSwitch(R.id.swOptimizer, R.id.txtOptimizer, "OPTIMIZER SCREEN", "optimizer")

        val layoutMainMenu = floatingView.findViewById<View>(R.id.layoutMainMenu)
        val btnBubbleIcon = floatingView.findViewById<TextView>(R.id.btnBubbleIcon)

        // Sembunyikan ke mode ikon kecil
        floatingView.findViewById<TextView>(R.id.btnHideMenu).setOnClickListener {
            layoutMainMenu.visibility = View.GONE
            btnBubbleIcon.visibility = View.VISIBLE
        }

        // Keluar dan hentikan service
        floatingView.findViewById<TextView>(R.id.btnCloseMenu).setOnClickListener {
            stopSelf()
        }

        // Geser menu utama lewat header
        val header = floatingView.findViewById<TextView>(R.id.tvDragHeader)
        header.setOnTouchListener(createDragTouchListener(params, onClick = null))

        // Geser atau buka kembali dari ikon mini
        btnBubbleIcon.setOnTouchListener(createDragTouchListener(params) {
            btnBubbleIcon.visibility = View.GONE
            layoutMainMenu.visibility = View.VISIBLE
        })
    }

    private fun startForegroundNotification() {
        val channelId = "overlay_service_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Overlay Menu Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Overlay Tester Aktif")
            .setContentText("Jendela menu melayang sedang berjalan")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(1001, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1001, notification)
        }
    }

    private fun setupCenterCrosshair(layoutFlag: Int) {
        crosshairView = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.RED)
                setStroke(2, Color.WHITE)
            }
            visibility = View.GONE
        }

        val chParams = WindowManager.LayoutParams(
            18, 18,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }
        try {
            windowManager.addView(crosshairView, chParams)
        } catch (_: Exception) {
        }
    }

    private fun setupSwitch(switchId: Int, textId: Int, label: String, key: String) {
        val sw = floatingView.findViewById<SwitchCompat>(switchId)
        val tv = floatingView.findViewById<TextView>(textId)
        sw.setOnCheckedChangeListener { _, isChecked ->
            featureStates[key] = isChecked
            tv.text = if (isChecked) "$label : ON" else "$label : OFF"
            updateVisualHelpers()
        }
    }

    private fun updateVisualHelpers() {
        val anyAimActive = featureStates["aimbot"] == true ||
                featureStates["aimlock"] == true ||
                featureStates["aimhead"] == true ||
                featureStates["aimcheat"] == true

        crosshairView.visibility = if (anyAimActive) View.VISIBLE else View.GONE

        val params = crosshairView.layoutParams as WindowManager.LayoutParams
        params.y = if (featureStates["aimhead"] == true) -14 else 0
        if (isViewsAdded) {
            windowManager.updateViewLayout(crosshairView, params)
        }
    }

    private fun createDragTouchListener(
        params: WindowManager.LayoutParams,
        onClick: (() -> Unit)?
    ): View.OnTouchListener {
        return object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f
            private var moved = false

            override fun onTouch(v: View?, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        moved = false
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - initialTouchX).toInt()
                        val dy = (event.rawY - initialTouchY).toInt()
                        if (abs(dx) > 8 || abs(dy) > 8) {
                            moved = true
                            params.x = initialX + dx
                            params.y = initialY + dy
                            if (isViewsAdded) {
                                windowManager.updateViewLayout(floatingView, params)
                            }
                        }
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!moved) onClick?.invoke()
                        return true
                    }
                }
                return false
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isViewsAdded) {
            try {
                if (::floatingView.isInitialized) windowManager.removeView(floatingView)
                if (::crosshairView.isInitialized) windowManager.removeView(crosshairView)
            } catch (_: Exception) {
            }
            isViewsAdded = false
        }
    }
}
