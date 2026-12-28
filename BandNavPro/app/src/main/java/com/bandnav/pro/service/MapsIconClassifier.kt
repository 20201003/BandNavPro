package com.bandnav.pro.service

import android.graphics.Bitmap
import android.graphics.Color
import com.bandnav.pro.model.Maneuver
import kotlin.math.abs

/**
 * Classifies Google Maps navigation LargeIcon bitmaps into a Maneuver
 * when the notification text omits explicit turn keywords.
 */
object MapsIconClassifier {

    fun classify(bitmap: Bitmap): Maneuver? {
        val size = 24
        val scaled = Bitmap.createScaledBitmap(bitmap, size, size, true)
        val mask = Array(size) { BooleanArray(size) }

        var totalOn = 0
        for (y in 0 until size) {
            for (x in 0 until size) {
                val pixel = scaled.getPixel(x, y)
                val alpha = Color.alpha(pixel)
                val luminance = (Color.red(pixel) * 299 + Color.green(pixel) * 587 + Color.blue(pixel) * 114) / 1000
                // Google Maps turn arrows are bright white/light foreground on dark/transparent background
                val isForeground = alpha > 120 && luminance > 165
                mask[y][x] = isForeground
                if (isForeground) totalOn++
            }
        }
        if (scaled != bitmap) scaled.recycle()

        if (totalOn < 16) return null

        // Quadrant pixel density analysis
        var topLeft = 0
        var topRight = 0
        var bottomLeft = 0
        var bottomRight = 0
        var centerHoleEmpty = 0
        var centerHoleTotal = 0

        for (y in 0 until size) {
            for (x in 0 until size) {
                val on = mask[y][x]
                if (on) {
                    if (y < size / 2) {
                        if (x < size / 2) topLeft++ else topRight++
                    } else {
                        if (x < size / 2) bottomLeft++ else bottomRight++
                    }
                }
                if (x in 9..14 && y in 9..14) {
                    centerHoleTotal++
                    if (!on) centerHoleEmpty++
                }
            }
        }

        val leftTotal = topLeft + bottomLeft
        val rightTotal = topRight + bottomRight
        val horizontalBias = (rightTotal - leftTotal).toFloat() / totalOn
        val topBias = ((topLeft + topRight) - (bottomLeft + bottomRight)).toFloat() / totalOn
        val centerHollowRatio = centerHoleEmpty.toFloat() / centerHoleTotal.coerceAtLeast(1)

        // Roundabout: balanced left/right & hollow center
        if (centerHollowRatio > 0.72f && abs(horizontalBias) < 0.16f && abs(topBias) < 0.25f) {
            return Maneuver.ROUNDABOUT
        }

        // U-turn: strong dual vertical columns on bottom half with hollow middle
        if (bottomLeft > 14 && bottomRight > 14 && centerHollowRatio > 0.55f) {
            return if (bottomLeft >= bottomRight) Maneuver.U_TURN_LEFT else Maneuver.U_TURN_RIGHT
        }

        // Strong left/right turns
        val topDiff = (topRight - topLeft).toFloat() / (topLeft + topRight).coerceAtLeast(1)
        return when {
            horizontalBias < -0.18f && topDiff < -0.20f -> Maneuver.TURN_LEFT
            horizontalBias > 0.18f && topDiff > 0.20f -> Maneuver.TURN_RIGHT
            topDiff < -0.25f -> Maneuver.SLIGHT_LEFT
            topDiff > 0.25f -> Maneuver.SLIGHT_RIGHT
            else -> Maneuver.STRAIGHT
        }
    }
}
