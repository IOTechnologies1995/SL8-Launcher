package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext

enum class Sl8ThemePack(val label: String, val accent: Long, val surface: Long) {
    CYBER_CYAN("CyberCyan", 0xFF00F0FF, 0xFF090C10),
    AERO("Frutiger Aero", 0xFF8DE5FF, 0xFF123B50),
    ELEGANCE("Elegance", 0xFFE4CBA0, 0xFF282421),
    RETRO("Retro", 0xFFFFB5D4, 0xFF302039),
    MINIMAL("Minimal", 0xFFE0E0E0, 0xFF202020)
}

@Stable
class Sl8Personalization(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("sl8_personalization", Context.MODE_PRIVATE)
    var pack by mutableStateOf(runCatching { Sl8ThemePack.valueOf(prefs.getString("pack", null) ?: "CYBER_CYAN") }.getOrDefault(Sl8ThemePack.CYBER_CYAN))
        private set
    var accent by mutableStateOf(readAccent(pack))
        private set
    var inscription by mutableStateOf(prefs.getString("inscription", "").orEmpty())
        private set
    var glassIcons by mutableStateOf(prefs.getBoolean("glass_icons", false))
        private set
    fun setGlassIconsEnabled(value: Boolean) {
        glassIcons = value
        prefs.edit().putBoolean("glass_icons", value).apply()
    }
    private fun readAccent(pack: Sl8ThemePack) = Color(prefs.getInt("accent_" + pack.name, Color(pack.accent).toArgb()))
    fun select(value: Sl8ThemePack) {
        pack = value
        accent = readAccent(value)
        prefs.edit().putString("pack", value.name).apply()
    }
    fun applyCustomAccent(value: Color) {
        accent = value
        prefs.edit().putInt("accent_" + pack.name, value.toArgb()).apply()
    }
    fun resetAccent() {
        prefs.edit().remove("accent_" + pack.name).apply()
        accent = Color(pack.accent)
    }
    fun saveInscription(value: String) {
        inscription = value.take(60).replace('\n', ' ').replace('\r', ' ')
        prefs.edit().putString("inscription", inscription).apply()
    }
}

val LocalSl8Personalization = staticCompositionLocalOf<Sl8Personalization?> { null }

@Composable
fun rememberSl8Personalization(): Sl8Personalization {
    val context = LocalContext.current.applicationContext
    return remember(context) { Sl8Personalization(context) }
}
