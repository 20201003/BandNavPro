package com.bandnav.pro.data

import android.content.Context
import com.bandnav.pro.model.ArrowStyle
import com.bandnav.pro.model.BandNavSettings
import com.bandnav.pro.model.NavigationInstruction
import com.bandnav.pro.model.SpaceCalibration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object BandNavStore {
    private const val PREFS_NAME = "bandnav_pro_prefs"

    private val _settings = MutableStateFlow(BandNavSettings())
    val settings: StateFlow<BandNavSettings> = _settings.asStateFlow()

    private val _lastInstruction = MutableStateFlow<NavigationInstruction?>(null)
    val lastInstruction: StateFlow<NavigationInstruction?> = _lastInstruction.asStateFlow()

    private val _isListenerConnected = MutableStateFlow(false)
    val isListenerConnected: StateFlow<Boolean> = _isListenerConnected.asStateFlow()

    @Volatile
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val style = runCatching {
            ArrowStyle.valueOf(prefs.getString("arrow_style", ArrowStyle.NEO_GEOMETRIC.name)!!)
        }.getOrDefault(ArrowStyle.NEO_GEOMETRIC)

        val calibration = runCatching {
            SpaceCalibration.valueOf(
                prefs.getString("space_calibration", SpaceCalibration.BRAILLE_BLANK.name)!!
            )
        }.getOrDefault(SpaceCalibration.BRAILLE_BLANK)

        _settings.value = BandNavSettings(
            serviceEnabled = prefs.getBoolean("service_enabled", true),
            arrowStyle = style,
            spaceCalibration = calibration,
            doubleVibrateNearTurn = prefs.getBoolean("double_vibrate", true),
            bitmapIconDetection = prefs.getBoolean("bitmap_icon_detection", true),
            ecoTollMode = prefs.getBoolean("eco_toll_mode", true),
            showProgressBar = prefs.getBoolean("show_progress_bar", false),
            showEta = prefs.getBoolean("show_eta", true)
        )
        initialized = true
    }

    fun updateSettings(context: Context, transform: (BandNavSettings) -> BandNavSettings) {
        init(context)
        val updated = transform(_settings.value)
        _settings.value = updated
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean("service_enabled", updated.serviceEnabled)
            .putString("arrow_style", updated.arrowStyle.name)
            .putString("space_calibration", updated.spaceCalibration.name)
            .putBoolean("double_vibrate", updated.doubleVibrateNearTurn)
            .putBoolean("bitmap_icon_detection", updated.bitmapIconDetection)
            .putBoolean("eco_toll_mode", updated.ecoTollMode)
            .putBoolean("show_progress_bar", updated.showProgressBar)
            .putBoolean("show_eta", updated.showEta)
            .apply()
    }

    fun updateLastInstruction(instruction: NavigationInstruction) {
        _lastInstruction.value = instruction
    }

    fun setListenerConnected(connected: Boolean) {
        _isListenerConnected.value = connected
    }
}
