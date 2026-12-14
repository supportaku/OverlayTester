package com.testing.overlaymenu

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            setPadding(60, 120, 60, 60)
        }

        val btnOverlay = Button(this).apply {
            text = "1. AKTIFKAN & TAMPILKAN POPUP MENU"
            setOnClickListener {
                checkOverlayPermissionAndStart()
            }
        }

        val btnAccessibility = Button(this).apply {
            text = "2. PENGATURAN GESTUR LAYAR (OPSIONAL)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        layout.addView(btnOverlay)
        layout.addView(btnAccessibility)
        setContentView(layout)
    }

    private fun checkOverlayPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Izinkan 'Tampilkan di atas aplikasi lain'", Toast.LENGTH_LONG).show()
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } else {
            startService(Intent(this, FloatingMenuService::class.java))
            Toast.makeText(this, "Popup Menu Aktif! Tekan SEMBUNYIKAN untuk mode mini.", Toast.LENGTH_SHORT).show()
        }
    }
}