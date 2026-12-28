package com.bandnav.pro.service

import android.app.Notification
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.bandnav.pro.data.BandNavStore
import com.bandnav.pro.model.BandNavSettings
import com.bandnav.pro.model.Maneuver
import com.bandnav.pro.model.NavigationInstruction

class MapsNotificationListenerService : NotificationListenerService() {

    private val supportedPackages = setOf(
        "com.google.android.apps.maps",
        "com.waze"
    )

    private var lastManeuver: Maneuver? = null
    private var lastStreet: String = ""
    private var lastMilestoneBucket: Int = -1
    private var lastDispatchTimeMs: Long = 0L

    override fun onListenerConnected() {
        super.onListenerConnected()
        BandNavStore.init(applicationContext)
        BandNavStore.setListenerConnected(true)
        BandNotificationDispatcher.ensureChannel(applicationContext)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        BandNavStore.setListenerConnected(false)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn?.notification ?: return
        if (sbn.packageName !in supportedPackages) return

        BandNavStore.init(applicationContext)
        val settings = BandNavStore.settings.value
        if (!settings.serviceEnabled) return

        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()

        val largeIconBitmap = if (settings.bitmapIconDetection) {
            extractLargeIconBitmap(notification)
        } else {
            null
        }

        val instruction = MapsNotificationParser.parse(
            title = title,
            text = text,
            subText = subText,
            largeIcon = largeIconBitmap,
            enableBitmapDetection = settings.bitmapIconDetection
        ) ?: return

        BandNavStore.updateLastInstruction(instruction)

        if (shouldDispatch(instruction, settings)) {
            BandNotificationDispatcher.dispatch(applicationContext, instruction, settings)
            lastManeuver = instruction.maneuver
            lastStreet = instruction.streetName
            lastMilestoneBucket = milestoneBucket(instruction.distanceMeters, settings.ecoTollMode, instruction.isTollOrHighway)
            lastDispatchTimeMs = System.currentTimeMillis()
        }
    }

    private fun shouldDispatch(instruction: NavigationInstruction, settings: BandNavSettings): Boolean {
        val now = System.currentTimeMillis()
        val bucket = milestoneBucket(instruction.distanceMeters, settings.ecoTollMode, instruction.isTollOrHighway)

        // Always dispatch immediately if maneuver or street changed
        if (instruction.maneuver != lastManeuver || instruction.streetName != lastStreet) {
            return true
        }

        // Dispatch when crossing a key distance milestone (e.g., 500m -> 200m -> 100m -> 50m)
        if (bucket != lastMilestoneBucket && (now - lastDispatchTimeMs) >= 2500L) {
            return true
        }

        return false
    }

    private fun milestoneBucket(meters: Int?, ecoTollMode: Boolean, isToll: Boolean): Int {
        if (meters == null) return 0
        if (ecoTollMode && isToll && meters > 1500) {
            // Eco toll mode: only ping every 2 km on long straight toll stretches
            return 100 + (meters / 2000)
        }
        return when {
            meters <= 30 -> 1
            meters <= 60 -> 2
            meters <= 110 -> 3
            meters <= 220 -> 4
            meters <= 350 -> 5
            meters <= 550 -> 6
            meters <= 1100 -> 7
            else -> 8
        }
    }

    private fun extractLargeIconBitmap(notification: Notification): Bitmap? {
        return try {
            val icon = notification.getLargeIcon()
            if (icon != null) {
                val drawable = icon.loadDrawable(applicationContext)
                if (drawable is BitmapDrawable) return drawable.bitmap
            }
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                notification.extras.getParcelable(Notification.EXTRA_LARGE_ICON)
            } else {
                notification.extras.getParcelable(Notification.EXTRA_LARGE_ICON, Bitmap::class.java)
            }
        } catch (_: Exception) {
            null
        }
    }
}
