package com.bandnav.pro.engine

import com.bandnav.pro.model.ArrowStyle
import com.bandnav.pro.model.BandNavSettings
import com.bandnav.pro.model.Maneuver
import com.bandnav.pro.model.NavigationInstruction
import com.bandnav.pro.model.SpaceCalibration

/**
 * Generates crisp, optically-balanced Unicode geometric block arrows
 * specifically proportioned for Huawei Band 8's 1.47" (194x368) AMOLED display.
 */
object ArrowArtEngine {

    private val neoGeometricTemplates: Map<Maneuver, List<String>> = mapOf(
        Maneuver.STRAIGHT to listOf(
            "..◢◣..",
            ".◢■■◣.",
            "◢■■■■◣",
            "..■■..",
            "..■■..",
            "..■■.."
        ),
        Maneuver.TURN_LEFT to listOf(
            "..◢■...",
            ".◢■■■■◣",
            ".◥■■■■■",
            "..◥■.■■",
            ".....■■",
            ".....■■"
        ),
        Maneuver.TURN_RIGHT to listOf(
            "...■◣..",
            "◢■■■■◣.",
            "■■■■■◤.",
            "■■.■◤..",
            "■■.....",
            "■■....."
        ),
        Maneuver.SLIGHT_LEFT to listOf(
            "■■■■◣.",
            "■■■■..",
            "■■.■◣.",
            "◥...■■",
            "....■■",
            "....■■"
        ),
        Maneuver.SLIGHT_RIGHT to listOf(
            ".◢■■■■",
            "..■■■■",
            ".◢■.■■",
            "■■...◤",
            "■■....",
            "■■...."
        ),
        Maneuver.SHARP_LEFT to listOf(
            "...◢■◣",
            "..◢■■■",
            "■◢■.■■",
            "■■..■■",
            "■■■.■■",
            "....■■"
        ),
        Maneuver.SHARP_RIGHT to listOf(
            "◢■◣...",
            "■■■◣..",
            "■■.■◣■",
            "■■..■■",
            "■■.■■■",
            "■■...."
        ),
        Maneuver.U_TURN_LEFT to listOf(
            "..◢■■◣.",
            ".◢■■■■◣",
            ".■■..■■",
            "■■■■.■■",
            "◥■■◤.■■",
            ".◥◤..■■"
        ),
        Maneuver.U_TURN_RIGHT to listOf(
            ".◢■■◣..",
            "◢■■■■◣.",
            "■■..■■.",
            "■■.■■■■",
            "■■.◥■■◤",
            "■■..◥◤."
        ),
        Maneuver.ROUNDABOUT to listOf(
            "..◢■◣..",
            ".◢◤.◥◣.",
            "◢◤...◥◣",
            "◥◣...◢◤",
            ".◥◣.◢◤.",
            "..◥■◤.."
        ),
        Maneuver.KEEP_LEFT to listOf(
            "◢■◣....",
            "■■■....",
            ".■■..▪.",
            "..■■.▪.",
            "...■■..",
            "...■■.."
        ),
        Maneuver.KEEP_RIGHT to listOf(
            "....◢■◣",
            "....■■■",
            ".▪..■■.",
            ".▪.■■..",
            "..■■...",
            "..■■..."
        ),
        Maneuver.MERGE to listOf(
            "..◢◣..",
            ".◢■■◣.",
            "..■■..",
            ".■..■.",
            "■....■",
            "■....■"
        ),
        Maneuver.ARRIVE to listOf(
            "..◢■◣..",
            ".◢■■■◣.",
            ".■◤.◥■.",
            ".◥■■■◤.",
            "..◥■◤..",
            "..━━━.."
        )
    )

    private val cyberBoldTemplates: Map<Maneuver, List<String>> = mapOf(
        Maneuver.STRAIGHT to listOf(
            "..██..",
            ".████.",
            "██████",
            "..██..",
            "..██..",
            "..██.."
        ),
        Maneuver.TURN_LEFT to listOf(
            "..██...",
            ".██████",
            "███████",
            ".██..██",
            "..█..██",
            ".....██"
        ),
        Maneuver.TURN_RIGHT to listOf(
            "...██..",
            "██████.",
            "███████",
            "██..██.",
            "██..█..",
            "██....."
        ),
        Maneuver.SLIGHT_LEFT to listOf(
            "█████.",
            "████..",
            "██.██.",
            "....██",
            "....██",
            "....██"
        ),
        Maneuver.SLIGHT_RIGHT to listOf(
            ".█████",
            "..████",
            ".██.██",
            "██....",
            "██....",
            "██...."
        ),
        Maneuver.SHARP_LEFT to listOf(
            "...███",
            "..████",
            "█.█.██",
            "██..██",
            "███.██",
            "....██"
        ),
        Maneuver.SHARP_RIGHT to listOf(
            "███...",
            "████..",
            "██.█.█",
            "██..██",
            "██.███",
            "██...."
        ),
        Maneuver.U_TURN_LEFT to listOf(
            ".█████.",
            "███████",
            "██...██",
            "████.██",
            ".██..██",
            ".....██"
        ),
        Maneuver.U_TURN_RIGHT to listOf(
            ".█████.",
            "███████",
            "██...██",
            "██.████",
            "██..██.",
            "██....."
        ),
        Maneuver.ROUNDABOUT to listOf(
            "..███..",
            ".██.██.",
            "██...██",
            "██...██",
            ".██.██.",
            "..███.."
        ),
        Maneuver.KEEP_LEFT to listOf(
            "███...",
            "███...",
            ".██.▪.",
            "..██..",
            "..██..",
            "..██.."
        ),
        Maneuver.KEEP_RIGHT to listOf(
            "...███",
            "...███",
            ".▪.██.",
            "..██..",
            "..██..",
            "..██.."
        ),
        Maneuver.MERGE to listOf(
            "..██..",
            ".████.",
            "..██..",
            ".█..█.",
            "█....█",
            "█....█"
        ),
        Maneuver.ARRIVE to listOf(
            ".████.",
            "██..██",
            "██..██",
            ".████.",
            "..██..",
            ".━━━━."
        )
    )

    fun renderArrow(
        maneuver: Maneuver,
        style: ArrowStyle,
        calibration: SpaceCalibration,
        distanceMeters: Int? = null
    ): String {
        if (style == ArrowStyle.COMPACT_HUD) {
            return renderCompactHud(maneuver, distanceMeters)
        }

        val grid = when (style) {
            ArrowStyle.NEO_GEOMETRIC -> neoGeometricTemplates[maneuver]
            ArrowStyle.CYBER_BOLD -> cyberBoldTemplates[maneuver]
            ArrowStyle.COMPACT_HUD -> null
        } ?: neoGeometricTemplates.getValue(Maneuver.STRAIGHT)

        val space = calibration.char
        return grid.joinToString("\n") { row ->
            row.replace(".", space)
        }
    }

    private fun renderCompactHud(maneuver: Maneuver, distanceMeters: Int?): String {
        val bar = buildProximityBar(distanceMeters)
        return "┏━━━━━━━┓\n┃   ${maneuver.shortBadge}   ┃\n┗━━━━━━━┛\n$bar"
    }

    fun buildProximityBar(distanceMeters: Int?): String {
        val filled = when {
            distanceMeters == null -> 4
            distanceMeters <= 30 -> 7
            distanceMeters <= 60 -> 6
            distanceMeters <= 120 -> 5
            distanceMeters <= 250 -> 4
            distanceMeters <= 500 -> 3
            distanceMeters <= 1000 -> 2
            else -> 1
        }
        return "■".repeat(filled) + "□".repeat(7 - filled)
    }

    /**
     * Formats the complete notification body for Huawei Band 8.
     * Title -> e.g. "200 m · KIRI"
     * Body  -> Giant geometric arrow + street name (+ optional proximity bar)
     */
    fun formatNotificationBody(
        instruction: NavigationInstruction,
        settings: BandNavSettings
    ): String {
        val arrow = renderArrow(
            maneuver = instruction.maneuver,
            style = settings.arrowStyle,
            calibration = settings.spaceCalibration,
            distanceMeters = instruction.distanceMeters
        )

        val cleanStreet = instruction.streetName
            .trim()
            .take(36)
            .ifBlank { "Ikuti rute" }

        return buildString {
            append(arrow)
            if (settings.showProgressBar && settings.arrowStyle != ArrowStyle.COMPACT_HUD) {
                append("\n")
                append(buildProximityBar(instruction.distanceMeters))
            }
            append("\n\n")
            append(cleanStreet)
            if (settings.showEta && !instruction.etaText.isNullOrBlank()) {
                append("\n⏱ ")
                append(instruction.etaText.trim())
            }
        }
    }
}
