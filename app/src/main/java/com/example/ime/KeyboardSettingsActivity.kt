package com.example.ime

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.data.AppRepository
import com.example.data.LauncherPreferencesRepository
import com.example.model.LauncherPreferences
import com.example.ui.components.KeyboardSettingsContent
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.Sl8Theme
import kotlinx.coroutines.launch

/**
 * Standalone Activity for SL8 Keyboard Settings.
 * Launched directly from the keyboard's Tune button (in any app) and from
 * Android System Settings -> Languages & Input -> SL8 Keyboard Settings.
 */
class KeyboardSettingsActivity : ComponentActivity() {

    private val prefsRepository by lazy { LauncherPreferencesRepository(applicationContext) }
    private val appRepository by lazy { AppRepository(applicationContext) }
    private var isImeEnabled by mutableStateOf(false)
    private var isImeDefault by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        refreshImeStatus()

        setContent {
            Sl8Theme {
                val prefs by prefsRepository.preferencesFlow.collectAsState(initial = LauncherPreferences())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianSurface)
                        .statusBarsPadding()
                        .displayCutoutPadding()
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    KeyboardSettingsContent(
                        preferences = prefs,
                        isImeEnabled = isImeEnabled,
                        isImeDefault = isImeDefault,
                        onSetupSystemKeyboard = {
                            if (!appRepository.isSl8KeyboardEnabled()) {
                                appRepository.openInputMethodSettings()
                            } else {
                                appRepository.showInputMethodPicker()
                            }
                        },
                        onKeyboardLayoutModeChange = { mode ->
                            lifecycleScope.launch { prefsRepository.setKeyboardLayoutMode(mode) }
                        },
                        onKeyboardFrostModeChange = { mode ->
                            lifecycleScope.launch { prefsRepository.setKeyboardFrostMode(mode) }
                        },
                        onKeyboardAccentModeChange = { mode ->
                            lifecycleScope.launch { prefsRepository.setKeyboardAccentMode(mode) }
                        },
                        onKeyboardKeyShapeChange = { shape ->
                            lifecycleScope.launch { prefsRepository.setKeyboardKeyShape(shape) }
                        },
                        onKeyboardHeightModeChange = { mode ->
                            lifecycleScope.launch { prefsRepository.setKeyboardHeightMode(mode) }
                        },
                        onKeyboardFontStyleChange = { style ->
                            lifecycleScope.launch { prefsRepository.setKeyboardFontStyle(style) }
                        },
                        onKeyboardShowNumberRowChange = { enabled ->
                            lifecycleScope.launch { prefsRepository.setKeyboardShowNumberRow(enabled) }
                        },
                        onKeyboardSoundChange = { enabled ->
                            lifecycleScope.launch { prefsRepository.setKeyboardSoundEnabled(enabled) }
                        },
                        onKeyboardSoundProfileChange = { profile ->
                            lifecycleScope.launch { prefsRepository.setKeyboardSoundProfile(profile) }
                        },
                        onKeyboardHapticChange = { enabled ->
                            lifecycleScope.launch { prefsRepository.setKeyboardHapticEnabled(enabled) }
                        },
                        onKeyboardHapticLevelChange = { level ->
                            lifecycleScope.launch { prefsRepository.setKeyboardHapticLevel(level) }
                        },
                        onKeyboardSwipeEnabledChange = { enabled ->
                            lifecycleScope.launch { prefsRepository.setKeyboardSwipeEnabled(enabled) }
                        },
                        onKeyboardSuggestionsEnabledChange = { enabled ->
                            lifecycleScope.launch { prefsRepository.setKeyboardSuggestionsEnabled(enabled) }
                        },
                        onKeyboardSpellCheckEnabledChange = { enabled ->
                            lifecycleScope.launch { prefsRepository.setKeyboardSpellCheckEnabled(enabled) }
                        },
                        onKeyboardKeyPressBehaviorChange = { behavior ->
                            lifecycleScope.launch { prefsRepository.setKeyboardKeyPressBehavior(behavior) }
                        },
                        onKeyboardEnterKeyModeChange = { mode ->
                            lifecycleScope.launch { prefsRepository.setKeyboardEnterKeyMode(mode) }
                        },
                        onKeyboardPrecisionTypingChange = { enabled ->
                            lifecycleScope.launch { prefsRepository.setKeyboardPrecisionTyping(enabled) }
                        },
                        onAddCustomDictionaryWord = { word ->
                            lifecycleScope.launch { prefsRepository.addCustomDictionaryWord(word) }
                        },
                        onRemoveCustomDictionaryWord = { word ->
                            lifecycleScope.launch { prefsRepository.removeCustomDictionaryWord(word) }
                        },
                        onClearCustomDictionary = {
                            lifecycleScope.launch { prefsRepository.clearCustomDictionary() }
                        },
                        onClose = { finish() },
                        modifier = Modifier.widthIn(max = 680.dp)
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshImeStatus()
    }

    private fun refreshImeStatus() {
        isImeEnabled = appRepository.isSl8KeyboardEnabled()
        isImeDefault = appRepository.isSl8KeyboardDefault()
    }
}
