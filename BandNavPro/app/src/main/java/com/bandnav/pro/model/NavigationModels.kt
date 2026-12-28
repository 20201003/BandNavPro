package com.bandnav.pro.model

enum class Maneuver(val labelId: String, val shortBadge: String) {
    STRAIGHT("LURUS", "↑"),
    TURN_LEFT("KIRI", "←"),
    TURN_RIGHT("KANAN", "→"),
    SLIGHT_LEFT("SERONG KIRI", "↖"),
    SLIGHT_RIGHT("SERONG KANAN", "↗"),
    SHARP_LEFT("TAJAM KIRI", "↙"),
    SHARP_RIGHT("TAJAM KANAN", "↘"),
    U_TURN_LEFT("PUTAR BALIK", "↶"),
    U_TURN_RIGHT("PUTAR KANAN", "↷"),
    ROUNDABOUT("BUNDARAN", "↻"),
    KEEP_LEFT("TETAP KIRI", "↰"),
    KEEP_RIGHT("TETAP KANAN", "↱"),
    MERGE("GABUNG", "⑂"),
    ARRIVE("TIBA", "◎")
}

enum class ArrowStyle(val displayName: String, val subtitle: String) {
    NEO_GEOMETRIC("Neo-Geometric Pro", "Panah blok bevel 45° tajam & proporsional"),
    CYBER_BOLD("Cyber Pixel Bold", "Blok tebal kontras tinggi untuk siang hari"),
    COMPACT_HUD("Compact Minimal", "Ikon ringkas + bar jarak cepat dibaca")
}

enum class SpaceCalibration(val displayName: String, val char: String, val hint: String) {
    BRAILLE_BLANK("Braille Blank (Default)", "\u2800", "Paling rapi di font HarmonyOS Band 8"),
    EM_SPACE("Em Space", "\u2003", "Lebar setara 1 kotak penuh"),
    IDEOGRAPHIC("Full-Width Space", "\u3000", "Alternatif jika Braille terlihat sempit"),
    MICRO_DOT("Subtle Dot Grid", "·", "Grid titik halus agar 100% presisi")
}

data class NavigationInstruction(
    val distanceText: String,
    val distanceMeters: Int?,
    val maneuver: Maneuver,
    val streetName: String,
    val exitNumber: Int? = null,
    val etaText: String? = null,
    val isTollOrHighway: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
) {
    fun headerLine(): String {
        val action = if (maneuver == Maneuver.ROUNDABOUT && exitNumber != null) {
            "EXIT $exitNumber"
        } else {
            maneuver.labelId
        }
        return if (distanceText.isNotBlank()) {
            "$distanceText · $action"
        } else {
            action
        }
    }
}

data class BandNavSettings(
    val serviceEnabled: Boolean = true,
    val arrowStyle: ArrowStyle = ArrowStyle.NEO_GEOMETRIC,
    val spaceCalibration: SpaceCalibration = SpaceCalibration.BRAILLE_BLANK,
    val doubleVibrateNearTurn: Boolean = true,
    val bitmapIconDetection: Boolean = true,
    val ecoTollMode: Boolean = true,
    val showProgressBar: Boolean = false,
    val showEta: Boolean = true
)
