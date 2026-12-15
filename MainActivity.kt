package com.bubu.squishypet

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.Manifest
import android.content.pm.PackageManager
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 40, 36, 40)
            setBackgroundColor(0xFFFFF7F2.toInt())
        }
        val title = TextView(this).apply {
            text = "🐶  BUBU"
            textSize = 34f
            setTextColor(0xFF68483F.toInt())
            gravity = Gravity.CENTER
        }
        val intro = TextView(this).apply {
            text = "Tu Frenchie squishy está esperando un apretón.\n\nActiva a Bubu y aparecerá de vez en cuando sobre tus aplicaciones. Tócalo para escuchar su sonido y hacerlo desaparecer."
            textSize = 17f
            setTextColor(0xFF5E514D.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 28)
        }
        val start = Button(this).apply {
            text = "Activar a Bubu"
            setOnClickListener { activateBubu() }
        }
        val stop = Button(this).apply {
            text = "Esconder a Bubu"
            setOnClickListener {
                stopService(Intent(this@MainActivity, BubuOverlayService::class.java))
                Toast.makeText(this@MainActivity, "Bubu se fue a dormir 💤", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(title); root.addView(intro); root.addView(start); root.addView(stop)
        setContentView(root)
    }

    private fun activateBubu() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
            Toast.makeText(this, "Autoriza «Mostrar sobre otras aplicaciones» y vuelve a BUBU.", Toast.LENGTH_LONG).show()
            return
        }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 42)
        }
        val intent = Intent(this, BubuOverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
        Toast.makeText(this, "¡Bubu está jugando! 🐾", Toast.LENGTH_SHORT).show()
    }
}
