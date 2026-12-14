package com.raihan.compass

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

data class SeedOption(val name: String, val color: Color)

/** All user settings. Backed by SharedPreferences, observable by Compose. */
class AppSettings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** 0 = follow system (Auto), 1 = Light, 2 = Dark */
    var themeMode by mutableIntStateOf(prefs.getInt("themeMode", 0))
        private set
    var seedIndex by mutableIntStateOf(prefs.getInt("seedIndex", 0).coerceIn(0, SEEDS.lastIndex))
        private set
    var dynamicColor by mutableStateOf(prefs.getBoolean("dynamicColor", true))
        private set
    var muted by mutableStateOf(prefs.getBoolean("muted", false))
        private set
    var haptics by mutableStateOf(prefs.getBoolean("haptics", true))
        private set

    val seedColor: Color get() = SEEDS[seedIndex].color

    fun updateThemeMode(v: Int) {
        themeMode = v
        prefs.edit().putInt("themeMode", v).apply()
    }

    /** Picking one of the 5 colors also turns off wallpaper (dynamic) colors. */
    fun updateSeedIndex(v: Int) {
        seedIndex = v
        dynamicColor = false
        prefs.edit().putInt("seedIndex", v).putBoolean("dynamicColor", false).apply()
    }

    fun updateDynamicColor(v: Boolean) {
        dynamicColor = v
        prefs.edit().putBoolean("dynamicColor", v).apply()
    }

    fun updateMuted(v: Boolean) {
        muted = v
        prefs.edit().putBoolean("muted", v).apply()
    }

    fun updateHaptics(v: Boolean) {
        haptics = v
        prefs.edit().putBoolean("haptics", v).apply()
    }

    companion object {
        /** The 5 theme colors shown in Settings. */
        val SEEDS = listOf(
            SeedOption("Lavender", Color(0xFF6750A4)),
            SeedOption("Ocean", Color(0xFF0B6FA4)),
            SeedOption("Rose", Color(0xFFB83B6E)),
            SeedOption("Sunset", Color(0xFFC25E00)),
            SeedOption("Mint", Color(0xFF1F8A5B)),
        )
    }
}
