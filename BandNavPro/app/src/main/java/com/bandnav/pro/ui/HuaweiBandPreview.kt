package com.bandnav.pro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bandnav.pro.engine.ArrowArtEngine
import com.bandnav.pro.model.ArrowStyle
import com.bandnav.pro.model.BandNavSettings
import com.bandnav.pro.model.NavigationInstruction

/**
 * Realistic interactive Huawei Band 8 (1.47" AMOLED) preview frame
 * showing the exact notification layout as it appears on the wrist.
 */
@Composable
fun HuaweiBand8Preview(
    instruction: NavigationInstruction,
    settings: BandNavSettings,
    modifier: Modifier = Modifier
) {
    val arrowText = ArrowArtEngine.renderArrow(
        maneuver = instruction.maneuver,
        style = settings.arrowStyle,
        calibration = settings.spaceCalibration,
        distanceMeters = instruction.distanceMeters
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top watch strap
        Box(
            modifier = Modifier
                .width(104.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF151920), Color(0xFF232933))
                    )
                )
        )

        // Watch body + side button
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(modifier = Modifier.width(6.dp))

            // Metallic Band 8 Chassis
            Box(
                modifier = Modifier
                    .width(188.dp)
                    .shadow(24.dp, RoundedCornerShape(34.dp), ambientColor = HudCyan.copy(alpha = 0.25f))
                    .clip(RoundedCornerShape(34.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF39424E), Color(0xFF181D24), Color(0xFF2B333E))
                        )
                    )
                    .padding(6.dp)
            ) {
                // Pure Black AMOLED Screen
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFF000000))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Huawei Health Notification Badge
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(Color(0xFFFFAA2B), NotifOrange))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubble,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Header: "200 m · KIRI"
                    Text(
                        text = instruction.headerLine(),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Giant Geometric Block Arrow
                    Text(
                        text = arrowText,
                        color = Color.White,
                        fontSize = if (settings.arrowStyle == ArrowStyle.COMPACT_HUD) 15.sp else 16.sp,
                        lineHeight = if (settings.arrowStyle == ArrowStyle.COMPACT_HUD) 19.sp else 17.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    if (settings.showProgressBar && settings.arrowStyle != ArrowStyle.COMPACT_HUD) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = ArrowArtEngine.buildProximityBar(instruction.distanceMeters),
                            color = ElectricLime,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Street Name
                    Text(
                        text = instruction.streetName,
                        color = Color(0xFFE6ECF5),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (settings.showEta && !instruction.etaText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = "⏱ ${instruction.etaText}",
                            color = HudCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Huawei Band timestamp
                    Text(
                        text = "Baru saja",
                        color = Color(0xFF7B8596),
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Bottom swipe indicator
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4A5362))
                    )
                }
            }

            // Physical side button on right edge of Huawei Band 8
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(38.dp)
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(Color(0xFF3A424E))
            )
        }

        // Bottom watch strap
        Box(
            modifier = Modifier
                .width(104.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF232933), Color(0xFF151920))
                    )
                )
        )
    }
}
