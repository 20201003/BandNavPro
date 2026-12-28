package com.bandnav.pro.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.bandnav.pro.R
import com.bandnav.pro.engine.ArrowArtEngine
import com.bandnav.pro.model.BandNavSettings
import com.bandnav.pro.model.NavigationInstruction

object BandNotificationDispatcher {

    const val CHANNEL_ID = "bandnav_pro_nav_channel"
    private const val NAV_NOTIFICATION_ID = 8081
    private const val DOUBLE_PING_NOTIFICATION_ID = 8082
    private val mainHandler = Handler(Looper.getMainLooper())

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Navigasi Huawei Band 8",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifikasi arah panah blok raksasa untuk diteruskan ke Huawei Band 8"
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 180, 90, 180)
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasPostPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun dispatch(
        context: Context,
        instruction: NavigationInstruction,
        settings: BandNavSettings,
        forceDoubleVibrate: Boolean = false
    ): Boolean {
        ensureChannel(context)
        if (!hasPostPermission(context)) return false

        val header = instruction.headerLine()
        val body = ArrowArtEngine.formatNotificationBody(instruction, settings)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bandnav_notif)
            .setContentTitle(header)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
            .setOnlyAlertOnce(false)
            .setAutoCancel(true)
            .setWhen(System.currentTimeMillis())

        val manager = NotificationManagerCompat.from(context)
        // Cancel previous briefly so Huawei Health treats it as a fresh alert & vibrates cleanly
        manager.cancel(NAV_NOTIFICATION_ID)
        manager.notify(NAV_NOTIFICATION_ID, builder.build())

        val shouldDoubleVibrate = forceDoubleVibrate || (
            settings.doubleVibrateNearTurn &&
                (instruction.distanceMeters != null && instruction.distanceMeters <= 100)
            )

        if (shouldDoubleVibrate) {
            mainHandler.removeCallbacksAndMessages(null)
            mainHandler.postDelayed({
                if (hasPostPermission(context)) {
                    val secondPing = NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_bandnav_notif)
                        .setContentTitle(header)
                        .setContentText(body)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
                        .setAutoCancel(true)
                        .setTimeoutAfter(1500)
                        .build()
                    manager.notify(DOUBLE_PING_NOTIFICATION_ID, secondPing)
                }
            }, 650L)
        }

        return true
    }
}
