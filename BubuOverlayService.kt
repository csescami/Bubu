package com.bubu.squishypet

import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.widget.ImageView
import kotlin.random.Random

class BubuOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private var petView: ImageView? = null
    private var soundPool: SoundPool? = null
    private var squishSound = 0
    private var soundReady = false
    private val channelId = "bubu_companion"
    private val spawnTask = Runnable { showBubu() }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotification()
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        soundPool = SoundPool.Builder().setMaxStreams(2).setAudioAttributes(attrs).build()
        squishSound = soundPool!!.load(assets.openFd("squish.wav"), 1)
        soundPool!!.setOnLoadCompleteListener { _, _, status -> soundReady = status == 0 }
        scheduleNext()
    }

    private fun createNotification() {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(channelId, "BUBU", NotificationManager.IMPORTANCE_LOW))
        }
        val stopIntent = PendingIntent.getService(this, 1, Intent(this, BubuOverlayService::class.java).setAction("STOP"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("BUBU está despierto 🐶")
            .setContentText("Aparecerá de vez en cuando. Tócalo para darle un squish.")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .addAction(Notification.Action.Builder(null, "Apagar", stopIntent).build())
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(7, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else startForeground(7, notification)
    }

    private fun scheduleNext() {
        handler.removeCallbacks(spawnTask)
        handler.postDelayed(spawnTask, Random.nextLong(20_000, 55_000))
    }

    private fun showBubu() {
        if (petView != null) return
        val image = ImageView(this).apply {
            setImageBitmap(BitmapFactory.decodeStream(assets.open("bubu.png")))
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Bubu, tócame para darle un apretón"
            setOnClickListener { squishAndHide() }
        }
        val params = WindowManager.LayoutParams(
            dp(142), dp(158),
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            val metrics = resources.displayMetrics
            x = Random.nextInt(0, (metrics.widthPixels - dp(142)).coerceAtLeast(1))
            y = Random.nextInt(dp(70), (metrics.heightPixels - dp(220)).coerceAtLeast(dp(71)))
        }
        petView = image
        try { windowManager.addView(image, params) } catch (_: Exception) { petView = null; scheduleNext() }
    }

    private fun squishAndHide() {
        val view = petView ?: return
        view.animate().scaleX(1.18f).scaleY(0.68f).setDuration(110).withEndAction {
            view.animate().scaleX(1f).scaleY(1f).alpha(0f).setDuration(150).withEndAction {
                removePet()
                scheduleNext()
            }.start()
        }.start()
        if (soundReady) soundPool?.play(squishSound, 1f, 1f, 1, 0, 1f)
    }

    private fun removePet() {
        petView?.let { try { windowManager.removeView(it) } catch (_: Exception) {} }
        petView = null
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") { stopSelf(); return START_NOT_STICKY }
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        removePet()
        soundPool?.release()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
