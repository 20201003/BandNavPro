package com.bandnav.pro.service

import android.graphics.Bitmap
import com.bandnav.pro.model.Maneuver
import com.bandnav.pro.model.NavigationInstruction
import java.util.Locale

object MapsNotificationParser {

    private val distanceRegex = Regex(
        """(\d+(?:[.,]\d+)?)\s*(km|m|mi|ft)\b""",
        RegexOption.IGNORE_CASE
    )

    private val exitRegex = Regex(
        """(?:keluar(?:an)?\s*(?:ke[- ]?)?|exit\s*(?:no\.?\s*)?)(\d+)""",
        RegexOption.IGNORE_CASE
    )

    private val durationRegex = Regex(
        """(?:\d+\s*(?:jam|j|hr|hrs|h)\s*)?\d+\s*(?:mnt|menit|min|mins|mnt\.)\b""",
        RegexOption.IGNORE_CASE
    )

    private val arrivalClockRegex = Regex(
        """\b([01]?\d|2[0-3])[:.]([0-5]\d)(?:\s*(?:AM|PM|WIB|WITA|WIT))?\b""",
        RegexOption.IGNORE_CASE
    )

    fun parse(
        title: String?,
        text: String?,
        subText: String?,
        largeIcon: Bitmap?,
        enableBitmapDetection: Boolean
    ): NavigationInstruction? {
        val rawTitle = title?.trim().orEmpty()
        val rawText = text?.trim().orEmpty()
        val rawSub = subText?.trim().orEmpty()

        if (rawTitle.isBlank() && rawText.isBlank()) return null

        val combined = listOf(rawTitle, rawText, rawSub)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
        val lower = combined.lowercase(Locale.ROOT)

        // Ignore non-navigation Maps notifications (e.g., reviews, traffic alerts)
        val distanceMatch = distanceRegex.find(combined)
        val hasNavKeyword = containsNavigationCue(lower)
        if (distanceMatch == null && !hasNavKeyword) {
            return null
        }

        val distanceText = distanceMatch?.let { formatDistanceText(it.groupValues[1], it.groupValues[2]) } ?: ""
        val distanceMeters = distanceMatch?.let { toMeters(it.groupValues[1], it.groupValues[2]) }
        val exitNumber = exitRegex.find(lower)?.groupValues?.getOrNull(1)?.toIntOrNull()

        val textManeuver = detectManeuverFromText(lower)
        val maneuver = textManeuver
            ?: (if (enableBitmapDetection && largeIcon != null) MapsIconClassifier.classify(largeIcon) else null)
            ?: Maneuver.STRAIGHT

        val streetName = extractStreetName(rawTitle, rawText, distanceMatch?.value)
        val etaText = extractEta(rawSub, rawText, rawTitle)
        val isToll = lower.contains("tol") || lower.contains("toll") || lower.contains("highway") || lower.contains("jalan layang")

        return NavigationInstruction(
            distanceText = distanceText,
            distanceMeters = distanceMeters,
            maneuver = maneuver,
            streetName = streetName,
            exitNumber = exitNumber,
            etaText = etaText,
            isTollOrHighway = isToll
        )
    }

    private fun containsNavigationCue(lower: String): Boolean {
        val cues = listOf(
            "belok", "kiri", "kanan", "lurus", "putar", "bundaran", "serong",
            "tiba", "tujuan", "keluar", "gabung", "tetap", "jl.", "jalan",
            "turn", "left", "right", "straight", "u-turn", "roundabout",
            "arrive", "destination", "exit", "merge", "keep", "head"
        )
        return cues.any { lower.contains(it) }
    }

    private fun detectManeuverFromText(lower: String): Maneuver? {
        return when {
            lower.contains("tiba") || lower.contains("tujuan") || lower.contains("arrive") || lower.contains("destination") ->
                Maneuver.ARRIVE

            lower.contains("bundaran") || lower.contains("roundabout") || lower.contains("rotary") ->
                Maneuver.ROUNDABOUT

            lower.contains("putar balik") || lower.contains("u-turn") || lower.contains("make a u") || lower.contains("putar") ->
                if (lower.contains("kanan") || lower.contains("right")) Maneuver.U_TURN_RIGHT else Maneuver.U_TURN_LEFT

            lower.contains("tajam kiri") || lower.contains("sharp left") ->
                Maneuver.SHARP_LEFT

            lower.contains("tajam kanan") || lower.contains("sharp right") ->
                Maneuver.SHARP_RIGHT

            lower.contains("serong kiri") || lower.contains("slight left") || lower.contains("bear left") ->
                Maneuver.SLIGHT_LEFT

            lower.contains("serong kanan") || lower.contains("slight right") || lower.contains("bear right") ->
                Maneuver.SLIGHT_RIGHT

            lower.contains("tetap di kiri") || lower.contains("ambil jalur kiri") || lower.contains("keep left") ->
                Maneuver.KEEP_LEFT

            lower.contains("tetap di kanan") || lower.contains("ambil jalur kanan") || lower.contains("keep right") ->
                Maneuver.KEEP_RIGHT

            lower.contains("gabung") || lower.contains("merge") ->
                Maneuver.MERGE

            lower.contains("belok kiri") || lower.contains("turn left") || Regex("""\bkiri\b""").containsMatchIn(lower) ->
                Maneuver.TURN_LEFT

            lower.contains("belok kanan") || lower.contains("turn right") || Regex("""\bkanan\b""").containsMatchIn(lower) ->
                Maneuver.TURN_RIGHT

            lower.contains("lurus") || lower.contains("straight") || lower.contains("continue") || lower.contains("terus") ->
                Maneuver.STRAIGHT

            else -> null
        }
    }

    private fun extractEta(subText: String, text: String, title: String): String? {
        val sources = listOf(subText, text, title).filter { it.isNotBlank() }
        var duration: String? = null
        var arrivalClock: String? = null

        for (src in sources) {
            if (duration == null) {
                duration = durationRegex.find(src)?.value
                    ?.replace(Regex("""\b(menit|mins?|mnt\.)\b""", RegexOption.IGNORE_CASE), "mnt")
                    ?.replace(Regex("""\b(hrs?|h)\b""", RegexOption.IGNORE_CASE), "jam")
                    ?.trim()
            }
            if (arrivalClock == null) {
                arrivalClock = arrivalClockRegex.find(src)?.value?.trim()
            }
        }

        return when {
            duration != null && arrivalClock != null -> "$duration · $arrivalClock"
            duration != null -> duration
            arrivalClock != null -> "Tiba $arrivalClock"
            else -> null
        }
    }

    private fun extractStreetName(title: String, text: String, distanceToken: String?): String {
        val candidate = when {
            text.isNotBlank() && !distanceRegex.matches(text.trim()) -> text
            title.isNotBlank() -> title
            else -> ""
        }
        var cleaned = candidate
        if (!distanceToken.isNullOrBlank()) {
            cleaned = cleaned.replace(distanceToken, "", ignoreCase = true)
        }
        cleaned = cleaned
            .replace(Regex("""^(ke|menuju|onto|toward|towards|di|on)\s+""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""^[·\-–—:\s]+"""), "")
            .trim()
        return cleaned.ifBlank { "Ikuti rute" }
    }

    private fun formatDistanceText(value: String, unit: String): String {
        return "$value ${unit.lowercase(Locale.ROOT)}"
    }

    private fun toMeters(value: String, unit: String): Int? {
        val number = value.replace(',', '.').toDoubleOrNull() ?: return null
        return when (unit.lowercase(Locale.ROOT)) {
            "km" -> (number * 1000.0).toInt()
            "m" -> number.toInt()
            "mi" -> (number * 1609.34).toInt()
            "ft" -> (number * 0.3048).toInt()
            else -> null
        }
    }
}
