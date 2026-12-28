package com.bandnav.pro

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.bandnav.pro.data.BandNavStore
import com.bandnav.pro.model.ArrowStyle
import com.bandnav.pro.model.Maneuver
import com.bandnav.pro.model.NavigationInstruction
import com.bandnav.pro.model.SpaceCalibration
import com.bandnav.pro.service.BandNotificationDispatcher
import com.bandnav.pro.service.MapsNotificationListenerService
import com.bandnav.pro.ui.BandNavTheme
import com.bandnav.pro.ui.CardBorder
import com.bandnav.pro.ui.CardSurface
import com.bandnav.pro.ui.CardSurfaceHigh
import com.bandnav.pro.ui.ElectricLime
import com.bandnav.pro.ui.HuaweiBand8Preview
import com.bandnav.pro.ui.HudCyan
import com.bandnav.pro.ui.ObsidianBg
import com.bandnav.pro.ui.StatusAmber
import com.bandnav.pro.ui.StatusGreen
import com.bandnav.pro.ui.TextPrimary
import com.bandnav.pro.ui.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        BandNavStore.init(applicationContext)
        BandNotificationDispatcher.ensureChannel(applicationContext)

        setContent {
            BandNavTheme {
                BandNavDashboardScreen()
            }
        }
    }
}

private val demoScenarios = listOf(
    NavigationInstruction("200 m", 200, Maneuver.TURN_LEFT, "Jl. Jend. Sudirman", etaText = "12 mnt · 08.05"),
    NavigationInstruction("150 m", 150, Maneuver.TURN_RIGHT, "Jl. MH Thamrin", etaText = "10 mnt · 08.03"),
    NavigationInstruction("300 m", 300, Maneuver.ROUNDABOUT, "Jl. Merdeka", exitNumber = 2, etaText = "8 mnt · 08.01"),
    NavigationInstruction("50 m", 50, Maneuver.U_TURN_LEFT, "Jl. Sudirman", etaText = "6 mnt · 07.59"),
    NavigationInstruction("500 m", 500, Maneuver.STRAIGHT, "Jl. Gatot Subroto", etaText = "15 mnt · 08.08"),
    NavigationInstruction("120 m", 120, Maneuver.SLIGHT_LEFT, "Jl. Rasuna Said", etaText = "9 mnt · 08.02"),
    NavigationInstruction("120 m", 120, Maneuver.SLIGHT_RIGHT, "Jl. Asia Afrika", etaText = "7 mnt · 08.00"),
    NavigationInstruction("80 m", 80, Maneuver.SHARP_LEFT, "Jl. Raya Dungus", etaText = "5 mnt · 07.58"),
    NavigationInstruction("400 m", 400, Maneuver.KEEP_RIGHT, "Tol Dalam Kota", etaText = "22 mnt · 08.15", isTollOrHighway = true),
    NavigationInstruction("100 m", 100, Maneuver.MERGE, "Gerbang Tol Semanggi", etaText = "18 mnt · 08.11", isTollOrHighway = true),
    NavigationInstruction("20 m", 20, Maneuver.ARRIVE, "Tujuan di Kiri", etaText = "1 mnt · 07.54")
)

@Composable
private fun BandNavDashboardScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val settings by BandNavStore.settings.collectAsState()
    val lastLiveInstruction by BandNavStore.lastInstruction.collectAsState()

    var selectedDemoIndex by remember { mutableIntStateOf(0) }
    var hasListenerAccess by remember { mutableStateOf(isNotificationListenerEnabled(context)) }
    var hasPostPermission by remember { mutableStateOf(BandNotificationDispatcher.hasPostPermission(context)) }

    val postPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPostPermission = granted
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasListenerAccess = isNotificationListenerEnabled(context)
                hasPostPermission = BandNotificationDispatcher.hasPostPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val activePreview = demoScenarios[selectedDemoIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0B1220), ObsidianBg, ObsidianBg)
                )
            )
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "BandNav",
                        color = TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ElectricLime)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "PRO",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                Text(
                    text = "Huawei Band 8 · Navigasi Tanpa GPS",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            // Master Power Switch
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardSurface)
                    .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (settings.serviceEnabled) "AKTIF" else "OFF",
                    color = if (settings.serviceEnabled) ElectricLime else TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Switch(
                    checked = settings.serviceEnabled,
                    onCheckedChange = { enabled ->
                        BandNavStore.updateSettings(context) { it.copy(serviceEnabled = enabled) }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = ElectricLime
                    )
                )
            }
        }

        // Hero Preview Card with Realistic Huawei Band 8 Mockup
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, CardBorder),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PREVIEW HUAWEI BAND 8",
                        color = HudCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = settings.arrowStyle.displayName,
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                HuaweiBand8Preview(
                    instruction = activePreview,
                    settings = settings
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Maneuver selector chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    demoScenarios.forEachIndexed { index, scenario ->
                        val selected = index == selectedDemoIndex
                        FilterChip(
                            selected = selected,
                            onClick = { selectedDemoIndex = index },
                            label = {
                                Text(
                                    text = "${scenario.maneuver.shortBadge} ${scenario.maneuver.labelId}",
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricLime,
                                selectedLabelColor = Color.Black,
                                containerColor = CardSurfaceHigh,
                                labelColor = TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = CardBorder,
                                selectedBorderColor = ElectricLime
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 1-Tap Send Test Notification to Band 8
                Button(
                    onClick = {
                        if (!hasPostPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            postPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            return@Button
                        }
                        val sent = BandNotificationDispatcher.dispatch(
                            context = context,
                            instruction = activePreview,
                            settings = settings,
                            forceDoubleVibrate = settings.doubleVibrateNearTurn
                        )
                        val msg = if (sent) {
                            "Notifikasi tes dikirim! Cek Huawei Band 8 kamu."
                        } else {
                            "Aktifkan izin notifikasi dulu ya."
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricLime,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Kirim Tes ke Huawei Band 8",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }

                if (lastLiveInstruction != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Terakhir dari Maps: ${lastLiveInstruction!!.headerLine()} — ${lastLiveInstruction!!.streetName}",
                        color = StatusGreen,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Permissions & Huawei Health Setup Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, CardBorder),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Watch, contentDescription = null, tint = HudCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Koneksi & Izin Huawei Band 8",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                PermissionRow(
                    title = "Akses Baca Google Maps",
                    subtitle = if (hasListenerAccess) "Terhubung & siap membaca rute" else "Wajib aktif agar arah belokan terbaca",
                    granted = hasListenerAccess,
                    actionLabel = "Buka Izin",
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    }
                )

                PermissionRow(
                    title = "Izin Kirim Notifikasi",
                    subtitle = if (hasPostPermission) "Siap diteruskan ke Huawei Health" else "Wajib aktif di Android 13+",
                    granted = hasPostPermission,
                    actionLabel = "Izinkan",
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            postPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardSurfaceHigh)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Tips Huawei Health: Buka Huawei Health → Perangkat → Huawei Band 8 → Notifikasi → AKTIFKAN 'BandNav Pro' dan MATIKAN 'Google Maps' agar notifikasi tidak dobel di jam.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // Arrow Style Selector
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, CardBorder),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = ElectricLime, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Gaya Panah & Kalibrasi Layar",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                ArrowStyle.entries.forEach { style ->
                    val selected = settings.arrowStyle == style
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) ElectricLime.copy(alpha = 0.12f) else CardSurfaceHigh)
                            .border(
                                1.dp,
                                if (selected) ElectricLime else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                BandNavStore.updateSettings(context) { it.copy(arrowStyle = style) }
                            }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = style.displayName,
                                color = if (selected) ElectricLime else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = style.subtitle,
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        if (selected) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ElectricLime,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Kalibrasi Spasi Font Band 8",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpaceCalibration.entries.forEach { cal ->
                        val selected = settings.spaceCalibration == cal
                        FilterChip(
                            selected = selected,
                            onClick = {
                                BandNavStore.updateSettings(context) { it.copy(spaceCalibration = cal) }
                            },
                            label = { Text(cal.displayName, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HudCyan,
                                selectedLabelColor = Color.Black,
                                containerColor = CardSurfaceHigh,
                                labelColor = TextPrimary
                            )
                        )
                    }
                }
            }
        }

        // Pro Features Toggles
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, CardBorder),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = HudCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Fitur Cerdas Berkendara",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                SettingToggleRow(
                    title = "Getar 2x Dekat Belokan",
                    subtitle = "Kirim getaran ganda otomatis saat jarak ≤ 100 m",
                    checked = settings.doubleVibrateNearTurn,
                    onCheckedChange = { v ->
                        BandNavStore.updateSettings(context) { it.copy(doubleVibrateNearTurn = v) }
                    }
                )
                SettingToggleRow(
                    title = "Deteksi Ikon Maps (AI Bitmap)",
                    subtitle = "Baca gambar panah Maps saat teks tidak menyebut arah",
                    checked = settings.bitmapIconDetection,
                    onCheckedChange = { v ->
                        BandNavStore.updateSettings(context) { it.copy(bitmapIconDetection = v) }
                    }
                )
                SettingToggleRow(
                    title = "Mode Hemat & Tol",
                    subtitle = "Kurangi spam getar di jalan lurus tol > 1,5 km",
                    checked = settings.ecoTollMode,
                    onCheckedChange = { v ->
                        BandNavStore.updateSettings(context) { it.copy(ecoTollMode = v) }
                    }
                )
                SettingToggleRow(
                    title = "Tampilkan ETA / Waktu Tiba",
                    subtitle = "Munculkan sisa waktu & jam tiba (⏱ 12 mnt · 08.05) di Band 8",
                    checked = settings.showEta,
                    onCheckedChange = { v ->
                        BandNavStore.updateSettings(context) { it.copy(showEta = v) }
                    }
                )
                SettingToggleRow(
                    title = "Bar Jarak Visual (HUD)",
                    subtitle = "Tampilkan indikator bar jarak ■■■■□□□ di bawah panah",
                    checked = settings.showProgressBar,
                    onCheckedChange = { v ->
                        BandNavStore.updateSettings(context) { it.copy(showProgressBar = v) }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PermissionRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (granted) StatusGreen.copy(alpha = 0.15f) else StatusAmber.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = if (granted) StatusGreen else StatusAmber,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = TextSecondary, fontSize = 11.sp)
            }
        }
        if (!granted) {
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = onClick,
                border = BorderStroke(1.dp, ElectricLime),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(actionLabel, color = ElectricLime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = TextSecondary, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = ElectricLime
            )
        )
    }
}

private fun isNotificationListenerEnabled(context: Context): Boolean {
    val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
        ?: return false
    val expected = ComponentName(context, MapsNotificationListenerService::class.java).flattenToString()
    return flat.split(":").any { it.equals(expected, ignoreCase = true) }
}
