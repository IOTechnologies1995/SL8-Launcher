package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.TelemetryMonitor
import com.example.data.WeatherRepository
import com.example.model.AppIconOverride
import com.example.model.BatteryWidgetStyle
import com.example.model.ChargingAnimationStyle
import com.example.model.ClockFontStyle
import com.example.model.ClockScaleMode
import com.example.model.ClockToneMode
import com.example.model.GlyphCategory
import com.example.model.IconRenderMode
import com.example.model.IconToneMode
import com.example.model.InstalledApp
import com.example.model.KeyboardAccentMode
import com.example.model.KeyboardEnterKeyMode
import com.example.model.KeyboardFontStyle
import com.example.model.KeyboardFrostMode
import com.example.model.KeyboardHapticLevel
import com.example.model.KeyboardHeightMode
import com.example.model.KeyboardKeyPressBehavior
import com.example.model.KeyboardKeyShape
import com.example.model.KeyboardLayoutMode
import com.example.model.KeyboardSoundProfile
import com.example.model.LauncherUiState
import com.example.model.ReassignRequest
import com.example.model.Sl8AppFolder
import com.example.model.Sl8WallpaperPreset
import com.example.model.Sl8WidgetEntry
import com.example.model.SlotLocation
import com.example.ui.components.Sl8WordSuggester
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class LauncherViewModel(
    private val appRepository: AppRepository,
    private val telemetryMonitor: TelemetryMonitor,
    private val prefsRepository: LauncherPreferencesRepository,
    private val weatherRepository: WeatherRepository? = null
) : ViewModel() {

    private data class InteractionState(
        val searchQuery: String = "",
        val searchCursorIndex: Int = 0,
        val glowingSlotKey: String? = null,
        val isDrawerOpen: Boolean = false,
        val isKeyboardOpen: Boolean = false,
        val isSettingsOpen: Boolean = false,
        val isKeyboardSettingsOpen: Boolean = false,
        val isMappingsOpen: Boolean = false,
        val dismissedDefaultPrompt: Boolean = false,
        val contextMenuApp: InstalledApp? = null,
        val contextMenuSlotTarget: SlotLocation? = null,
        val reassignTargetSlot: ReassignRequest? = null,
        val iconOverrideTargetApp: InstalledApp? = null,
        val isDefaultLauncher: Boolean = false,
        val isImeEnabled: Boolean = false,
        val isImeDefault: Boolean = false,
        val isVoiceListening: Boolean = false,
        val isWeatherLoading: Boolean = false,
        val openFolderId: String? = null,
        val folderAssignTargetApp: InstalledApp? = null,
        val folderAddAppTargetId: String? = null,
        val isWidgetPickerOpen: Boolean = false,
        val showChargingAnimation: Boolean = false
    )

    private val interactionState = MutableStateFlow(
        InteractionState(
            isDefaultLauncher = appRepository.isDefaultLauncher(),
            isImeEnabled = appRepository.isSl8KeyboardEnabled(),
            isImeDefault = appRepository.isSl8KeyboardDefault()
        )
    )

    private var launchJob: Job? = null
    private var chargingDismissJob: Job? = null
    private var previousPluggedIn: Boolean? = null

    init {
        viewModelScope.launch {
            telemetryMonitor.observeTelemetry().collect { telemetry ->
                val wasPlugged = previousPluggedIn
                previousPluggedIn = telemetry.isPluggedIn
                if (wasPlugged == false && telemetry.isPluggedIn) {
                    val prefs = prefsRepository.preferencesFlow.first()
                    if (prefs.chargingAnimationEnabled) {
                        triggerChargingAnimation(isPreview = false)
                    }
                } else if (wasPlugged == true && !telemetry.isPluggedIn) {
                    dismissChargingAnimation()
                }
            }
        }
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        appRepository.observeInstalledApps(),
        telemetryMonitor.observeTelemetry(),
        prefsRepository.preferencesFlow,
        interactionState
    ) { allApps, telemetry, prefs, ui ->
        val appByKey = allApps.associateBy { it.uniqueKey }

        val dockApps = if (prefs.dockKeys != null) {
            prefs.dockKeys.mapNotNull { appByKey[it] }.take(4)
        } else {
            curateDefaultDockApps(allApps)
        }

        val dockSet = dockApps.map { it.uniqueKey }.toSet()

        val homeApps = if (prefs.pinnedHomeKeys != null) {
            prefs.pinnedHomeKeys.mapNotNull { appByKey[it] }
        } else {
            curateDefaultHomeApps(allApps, dockSet)
        }

        val query = ui.searchQuery.trim().lowercase()
        val filteredDrawerApps = if (query.isEmpty()) {
            allApps
        } else {
            allApps.filter {
                it.label.lowercase().contains(query) ||
                    it.packageName.lowercase().contains(query)
            }
        }

        val shouldShowDefaultDialog = !ui.isDefaultLauncher &&
            !ui.dismissedDefaultPrompt &&
            !ui.isSettingsOpen &&
            !ui.isKeyboardSettingsOpen &&
            !ui.isMappingsOpen &&
            !ui.isWidgetPickerOpen &&
            ui.openFolderId == null &&
            ui.folderAssignTargetApp == null &&
            ui.folderAddAppTargetId == null &&
            ui.reassignTargetSlot == null &&
            ui.iconOverrideTargetApp == null

        LauncherUiState.Ready(
            allApps = allApps,
            homeApps = homeApps,
            dockApps = dockApps,
            filteredDrawerApps = filteredDrawerApps,
            searchQuery = ui.searchQuery,
            telemetry = telemetry,
            preferences = prefs,
            glowingSlotKey = ui.glowingSlotKey,
            isDrawerOpen = ui.isDrawerOpen,
            isKeyboardOpen = ui.isKeyboardOpen,
            isSettingsOpen = ui.isSettingsOpen,
            isKeyboardSettingsOpen = ui.isKeyboardSettingsOpen,
            isMappingsOpen = ui.isMappingsOpen,
            showDefaultLauncherDialog = shouldShowDefaultDialog,
            contextMenuApp = ui.contextMenuApp,
            contextMenuSlotTarget = ui.contextMenuSlotTarget,
            reassignTargetSlot = ui.reassignTargetSlot,
            iconOverrideTargetApp = ui.iconOverrideTargetApp,
            isDefaultLauncher = ui.isDefaultLauncher,
            isImeEnabled = ui.isImeEnabled,
            isImeDefault = ui.isImeDefault,
            searchCursorIndex = ui.searchCursorIndex.coerceIn(0, ui.searchQuery.length),
            isVoiceListening = ui.isVoiceListening,
            isWeatherLoading = ui.isWeatherLoading,
            openFolderId = ui.openFolderId,
            folderAssignTargetApp = ui.folderAssignTargetApp,
            folderAddAppTargetId = ui.folderAddAppTargetId,
            isWidgetPickerOpen = ui.isWidgetPickerOpen,
            showChargingAnimation = ui.showChargingAnimation
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState.Loading
    )

    fun refreshDefaultLauncherStatus() {
        interactionState.value = interactionState.value.copy(
            isDefaultLauncher = appRepository.isDefaultLauncher(),
            isImeEnabled = appRepository.isSl8KeyboardEnabled(),
            isImeDefault = appRepository.isSl8KeyboardDefault()
        )
    }

    fun dismissDefaultLauncherDialog() {
        interactionState.value = interactionState.value.copy(dismissedDefaultPrompt = true)
    }

    fun expandNotificationShade() {
        appRepository.expandNotificationShade()
    }

    fun dispatchMediaKey(keyCode: Int) {
        telemetryMonitor.dispatchMediaKey(keyCode)
    }

    fun onAppTapped(app: InstalledApp, slotKey: String) {
        if (launchJob?.isActive == true) return
        val currentState = uiState.value as? LauncherUiState.Ready ?: return
        val glowDuration = currentState.preferences.glowDurationMs

        launchJob = viewModelScope.launch {
            interactionState.value = interactionState.value.copy(
                glowingSlotKey = slotKey,
                contextMenuApp = null,
                contextMenuSlotTarget = null
            )
            delay(glowDuration)
            appRepository.launchApp(app)
            delay(140L)
            interactionState.value = interactionState.value.copy(
                glowingSlotKey = null,
                isDrawerOpen = false,
                isKeyboardOpen = false,
                openFolderId = null,
                searchQuery = "",
                searchCursorIndex = 0
            )
        }
    }

    fun launchImmediately(app: InstalledApp) {
        interactionState.value = interactionState.value.copy(
            contextMenuApp = null,
            contextMenuSlotTarget = null
        )
        appRepository.launchApp(app)
    }

    fun openDrawer(withKeyboard: Boolean = false) {
        interactionState.value = interactionState.value.copy(
            isDrawerOpen = true,
            isKeyboardOpen = withKeyboard,
            isSettingsOpen = false,
            isKeyboardSettingsOpen = false,
            isMappingsOpen = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null
        )
    }

    fun closeDrawer() {
        interactionState.value = interactionState.value.copy(
            isDrawerOpen = false,
            isKeyboardOpen = false,
            isVoiceListening = false,
            searchQuery = "",
            searchCursorIndex = 0
        )
    }

    fun showKeyboard() {
        interactionState.value = interactionState.value.copy(isKeyboardOpen = true)
    }

    fun hideKeyboard() {
        interactionState.value = interactionState.value.copy(
            isKeyboardOpen = false,
            isVoiceListening = false
        )
    }

    fun toggleKeyboard() {
        interactionState.value = interactionState.value.copy(
            isKeyboardOpen = !interactionState.value.isKeyboardOpen
        )
    }

    fun appendSearchText(text: String) {
        val current = interactionState.value.searchQuery
        val cursor = interactionState.value.searchCursorIndex.coerceIn(0, current.length)
        if (current.length < 48) {
            val updated = (current.substring(0, cursor) + text + current.substring(cursor)).take(48)
            val newCursor = (cursor + text.length).coerceAtMost(updated.length)
            interactionState.value = interactionState.value.copy(
                searchQuery = updated,
                searchCursorIndex = newCursor
            )
        }
    }

    fun backspaceSearch() {
        val current = interactionState.value.searchQuery
        val cursor = interactionState.value.searchCursorIndex.coerceIn(0, current.length)
        if (cursor > 0) {
            val updated = current.removeRange(cursor - 1, cursor)
            interactionState.value = interactionState.value.copy(
                searchQuery = updated,
                searchCursorIndex = cursor - 1
            )
        }
    }

    fun backspaceSearchWord() {
        val current = interactionState.value.searchQuery
        val cursor = interactionState.value.searchCursorIndex.coerceIn(0, current.length)
        if (cursor <= 0) return
        val before = current.substring(0, cursor)
        val deleteCount = Sl8WordSuggester.computeWordDeleteCount(before).coerceAtMost(cursor)
        val newCursor = cursor - deleteCount
        val updated = before.dropLast(deleteCount) + current.substring(cursor)
        interactionState.value = interactionState.value.copy(
            searchQuery = updated,
            searchCursorIndex = newCursor
        )
    }

    fun moveSearchCursor(delta: Int) {
        val current = interactionState.value.searchQuery
        val cursor = interactionState.value.searchCursorIndex.coerceIn(0, current.length)
        val next = (cursor + delta).coerceIn(0, current.length)
        interactionState.value = interactionState.value.copy(searchCursorIndex = next)
    }

    fun clearSearch() {
        interactionState.value = interactionState.value.copy(
            searchQuery = "",
            searchCursorIndex = 0
        )
    }

    fun replaceSearchWord(word: String) {
        val current = interactionState.value.searchQuery
        val cursor = interactionState.value.searchCursorIndex.coerceIn(0, current.length)
        val before = current.substring(0, cursor)
        val after = current.substring(cursor)
        val token = Sl8WordSuggester.extractCurrentWord(before)
        val prefix = if (token.isNotEmpty()) before.dropLast(token.length) else before
        val inserted = if (token.isEmpty() && prefix.isNotEmpty() && !prefix.last().isWhitespace()) " $word" else word
        val combined = (prefix + inserted + after).take(48)
        val newCursor = (prefix.length + inserted.length).coerceAtMost(combined.length)
        interactionState.value = interactionState.value.copy(
            searchQuery = combined,
            searchCursorIndex = newCursor
        )
    }

    fun setVoiceListening(listening: Boolean) {
        interactionState.value = interactionState.value.copy(isVoiceListening = listening)
    }

    fun appendVoiceSearchText(spoken: String) {
        val clean = spoken.trim()
        if (clean.isEmpty()) return
        val current = interactionState.value.searchQuery
        val cursor = interactionState.value.searchCursorIndex.coerceIn(0, current.length)
        val before = current.substring(0, cursor)
        val spacer = if (before.isNotEmpty() && !before.last().isWhitespace()) " " else ""
        appendSearchText(spacer + clean)
    }

    fun submitSearchLaunch() {
        val ready = uiState.value as? LauncherUiState.Ready ?: return
        val topMatch = ready.filteredDrawerApps.firstOrNull() ?: return
        onAppTapped(topMatch, "drawer:${topMatch.uniqueKey}")
    }

    fun onSearchQueryChanged(query: String) {
        interactionState.value = interactionState.value.copy(
            searchQuery = query,
            searchCursorIndex = query.length
        )
    }

    // --- Independent Homescreen & Keyboard Settings ---

    fun openSettings() {
        interactionState.value = interactionState.value.copy(
            isSettingsOpen = true,
            isKeyboardSettingsOpen = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null
        )
    }

    fun closeSettings() {
        interactionState.value = interactionState.value.copy(
            isSettingsOpen = false,
            isMappingsOpen = false
        )
    }

    fun openKeyboardSettings() {
        interactionState.value = interactionState.value.copy(
            isKeyboardSettingsOpen = true,
            isSettingsOpen = false,
            contextMenuApp = null,
            contextMenuSlotTarget = null
        )
    }

    fun closeKeyboardSettings() {
        interactionState.value = interactionState.value.copy(
            isKeyboardSettingsOpen = false
        )
    }

    fun openMappings() {
        interactionState.value = interactionState.value.copy(
            isMappingsOpen = true,
            isSettingsOpen = false
        )
    }

    fun closeMappings() {
        interactionState.value = interactionState.value.copy(isMappingsOpen = false)
    }

    fun openContextMenu(app: InstalledApp, location: SlotLocation) {
        interactionState.value = interactionState.value.copy(
            contextMenuApp = app,
            contextMenuSlotTarget = location
        )
    }

    fun closeContextMenu() {
        interactionState.value = interactionState.value.copy(
            contextMenuApp = null,
            contextMenuSlotTarget = null
        )
    }

    fun startReassignSlot(app: InstalledApp, location: SlotLocation) {
        interactionState.value = interactionState.value.copy(
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            reassignTargetSlot = ReassignRequest(currentApp = app, location = location)
        )
    }

    fun cancelReassignSlot() {
        interactionState.value = interactionState.value.copy(reassignTargetSlot = null)
    }

    fun confirmReassignSlot(newApp: InstalledApp) {
        val request = interactionState.value.reassignTargetSlot ?: return
        val ready = uiState.value as? LauncherUiState.Ready ?: return
        interactionState.value = interactionState.value.copy(reassignTargetSlot = null)

        viewModelScope.launch {
            when (request.location) {
                SlotLocation.HOME -> {
                    val keys = ready.homeApps.map { it.uniqueKey }.toMutableList()
                    val idx = keys.indexOf(request.currentApp.uniqueKey)
                    if (idx >= 0) {
                        if (keys.contains(newApp.uniqueKey) && newApp.uniqueKey != request.currentApp.uniqueKey) {
                            keys.remove(newApp.uniqueKey)
                        }
                        val safeIdx = idx.coerceAtMost(keys.size)
                        if (safeIdx < keys.size) {
                            keys[safeIdx] = newApp.uniqueKey
                        } else {
                            keys.add(newApp.uniqueKey)
                        }
                    } else if (!keys.contains(newApp.uniqueKey)) {
                        keys.add(newApp.uniqueKey)
                    }
                    prefsRepository.setPinnedHomeKeys(keys)
                }

                SlotLocation.DOCK -> {
                    val keys = ready.dockApps.map { it.uniqueKey }.toMutableList()
                    val idx = keys.indexOf(request.currentApp.uniqueKey)
                    if (idx >= 0) {
                        if (keys.contains(newApp.uniqueKey) && newApp.uniqueKey != request.currentApp.uniqueKey) {
                            keys.remove(newApp.uniqueKey)
                        }
                        val safeIdx = idx.coerceAtMost(keys.size)
                        if (safeIdx < keys.size) {
                            keys[safeIdx] = newApp.uniqueKey
                        } else {
                            keys.add(newApp.uniqueKey)
                        }
                    } else if (!keys.contains(newApp.uniqueKey)) {
                        if (keys.size >= 4) keys.removeAt(keys.lastIndex)
                        keys.add(newApp.uniqueKey)
                    }
                    prefsRepository.setDockKeys(keys)
                }

                SlotLocation.DRAWER -> Unit
            }
        }
    }

    fun openIconOverridePicker(app: InstalledApp) {
        interactionState.value = interactionState.value.copy(
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            iconOverrideTargetApp = app
        )
    }

    fun closeIconOverridePicker() {
        interactionState.value = interactionState.value.copy(iconOverrideTargetApp = null)
    }

    fun setAppIconOverride(app: InstalledApp, override: AppIconOverride) {
        interactionState.value = interactionState.value.copy(iconOverrideTargetApp = null)
        viewModelScope.launch {
            prefsRepository.setAppIconOverride(app.uniqueKey, override)
        }
    }

    fun togglePinHome(app: InstalledApp) {
        val ready = uiState.value as? LauncherUiState.Ready ?: return
        val currentKeys = ready.homeApps.map { it.uniqueKey }.toMutableList()
        if (currentKeys.contains(app.uniqueKey)) {
            currentKeys.remove(app.uniqueKey)
        } else {
            currentKeys.add(app.uniqueKey)
        }
        viewModelScope.launch {
            prefsRepository.setPinnedHomeKeys(currentKeys)
        }
        closeContextMenu()
    }

    fun togglePinDock(app: InstalledApp) {
        val ready = uiState.value as? LauncherUiState.Ready ?: return
        val currentKeys = ready.dockApps.map { it.uniqueKey }.toMutableList()
        if (currentKeys.contains(app.uniqueKey)) {
            currentKeys.remove(app.uniqueKey)
        } else {
            if (currentKeys.size >= 4) {
                currentKeys.removeAt(currentKeys.lastIndex)
            }
            currentKeys.add(app.uniqueKey)
        }
        viewModelScope.launch {
            prefsRepository.setDockKeys(currentKeys)
        }
        closeContextMenu()
    }

    fun setIconTone(tone: IconToneMode) {
        viewModelScope.launch { prefsRepository.setIconTone(tone) }
    }

    fun setIconRenderMode(mode: IconRenderMode) {
        viewModelScope.launch { prefsRepository.setIconRenderMode(mode) }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch { prefsRepository.setGridColumns(columns) }
    }

    fun setGlowDuration(durationMs: Long) {
        viewModelScope.launch { prefsRepository.setGlowDuration(durationMs) }
    }

    fun setKeyboardSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setKeyboardSoundEnabled(enabled) }
    }

    fun setKeyboardHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setKeyboardHapticEnabled(enabled) }
    }

    fun setKeyboardHeightMode(mode: KeyboardHeightMode) {
        viewModelScope.launch { prefsRepository.setKeyboardHeightMode(mode) }
    }

    fun setKeyboardAccentMode(mode: KeyboardAccentMode) {
        viewModelScope.launch { prefsRepository.setKeyboardAccentMode(mode) }
    }

    fun setKeyboardFrostMode(mode: KeyboardFrostMode) {
        viewModelScope.launch { prefsRepository.setKeyboardFrostMode(mode) }
    }

    fun setKeyboardFontStyle(style: KeyboardFontStyle) {
        viewModelScope.launch { prefsRepository.setKeyboardFontStyle(style) }
    }

    fun setKeyboardHapticLevel(level: KeyboardHapticLevel) {
        viewModelScope.launch { prefsRepository.setKeyboardHapticLevel(level) }
    }

    fun setKeyboardSoundProfile(profile: KeyboardSoundProfile) {
        viewModelScope.launch { prefsRepository.setKeyboardSoundProfile(profile) }
    }

    fun setKeyboardKeyShape(shape: KeyboardKeyShape) {
        viewModelScope.launch { prefsRepository.setKeyboardKeyShape(shape) }
    }

    fun setKeyboardLayoutMode(mode: KeyboardLayoutMode) {
        viewModelScope.launch { prefsRepository.setKeyboardLayoutMode(mode) }
    }

    fun cycleKeyboardLayoutMode() {
        val current = (uiState.value as? LauncherUiState.Ready)?.preferences?.keyboardLayoutMode
            ?: KeyboardLayoutMode.QWERTY
        val all = KeyboardLayoutMode.entries
        val next = all[(all.indexOf(current) + 1) % all.size]
        setKeyboardLayoutMode(next)
    }

    fun setKeyboardKeyPressBehavior(behavior: KeyboardKeyPressBehavior) {
        viewModelScope.launch { prefsRepository.setKeyboardKeyPressBehavior(behavior) }
    }

    fun setKeyboardEnterKeyMode(mode: KeyboardEnterKeyMode) {
        viewModelScope.launch { prefsRepository.setKeyboardEnterKeyMode(mode) }
    }

    fun setBatteryWidgetEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setBatteryWidgetEnabled(enabled) }
    }

    fun setBatteryWidgetStyle(style: BatteryWidgetStyle) {
        viewModelScope.launch { prefsRepository.setBatteryWidgetStyle(style) }
    }

    fun setBatteryWidgetShowStatus(show: Boolean) {
        viewModelScope.launch { prefsRepository.setBatteryWidgetShowStatus(show) }
    }

    fun canUninstallApp(app: InstalledApp): Boolean {
        return appRepository.canUninstallApp(app.packageName)
    }

    fun uninstallApp(app: InstalledApp) {
        closeContextMenu()
        appRepository.uninstallApp(app.packageName)
    }

    fun setKeyboardShowNumberRow(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setKeyboardShowNumberRow(enabled) }
    }

    fun setKeyboardSuggestionsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setKeyboardSuggestionsEnabled(enabled) }
    }

    fun setKeyboardSpellCheckEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setKeyboardSpellCheckEnabled(enabled) }
    }

    fun setKeyboardSwipeEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setKeyboardSwipeEnabled(enabled) }
    }

    fun setKeyboardPrecisionTyping(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setKeyboardPrecisionTyping(enabled) }
    }

    fun addCustomDictionaryWord(word: String) {
        viewModelScope.launch { prefsRepository.addCustomDictionaryWord(word) }
    }

    fun removeCustomDictionaryWord(word: String) {
        viewModelScope.launch { prefsRepository.removeCustomDictionaryWord(word) }
    }

    fun clearCustomDictionary() {
        viewModelScope.launch { prefsRepository.clearCustomDictionary() }
    }

    // --- Custom Charging Animation ---

    fun setChargingAnimationEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setChargingAnimationEnabled(enabled) }
        if (!enabled) {
            dismissChargingAnimation()
        }
    }

    fun setChargingAnimationStyle(style: ChargingAnimationStyle) {
        viewModelScope.launch { prefsRepository.setChargingAnimationStyle(style) }
    }

    fun setChargingAnimationDurationSec(durationSec: Int) {
        viewModelScope.launch { prefsRepository.setChargingAnimationDurationSec(durationSec) }
    }

    fun triggerChargingAnimation(isPreview: Boolean = false) {
        chargingDismissJob?.cancel()
        interactionState.value = interactionState.value.copy(
            showChargingAnimation = true,
            isSettingsOpen = if (isPreview) false else interactionState.value.isSettingsOpen,
            isKeyboardSettingsOpen = if (isPreview) false else interactionState.value.isKeyboardSettingsOpen
        )
        chargingDismissJob = viewModelScope.launch {
            val prefs = prefsRepository.preferencesFlow.first()
            val durationSec = prefs.chargingAnimationDurationSec
            if (durationSec > 0) {
                delay(durationSec * 1000L)
                interactionState.value = interactionState.value.copy(showChargingAnimation = false)
            }
        }
    }

    fun dismissChargingAnimation() {
        chargingDismissJob?.cancel()
        chargingDismissJob = null
        if (interactionState.value.showChargingAnimation) {
            interactionState.value = interactionState.value.copy(showChargingAnimation = false)
        }
    }

    // --- App Folders Management (including Drag-and-Drop Creation & Merging) ---

    fun openFolder(folderId: String) {
        interactionState.value = interactionState.value.copy(
            openFolderId = folderId,
            contextMenuApp = null,
            contextMenuSlotTarget = null
        )
    }

    fun closeFolder() {
        interactionState.value = interactionState.value.copy(
            openFolderId = null,
            folderAddAppTargetId = null
        )
    }

    fun openFolderAssignPicker(app: InstalledApp) {
        interactionState.value = interactionState.value.copy(
            contextMenuApp = null,
            contextMenuSlotTarget = null,
            folderAssignTargetApp = app
        )
    }

    fun closeFolderAssignPicker() {
        interactionState.value = interactionState.value.copy(folderAssignTargetApp = null)
    }

    fun openFolderAddAppPicker(folderId: String) {
        interactionState.value = interactionState.value.copy(folderAddAppTargetId = folderId)
    }

    fun closeFolderAddAppPicker() {
        interactionState.value = interactionState.value.copy(folderAddAppTargetId = null)
    }

    fun swapHomeApps(source: InstalledApp, target: InstalledApp) {
        val ready = uiState.value as? LauncherUiState.Ready ?: return
        val keys = ready.homeApps.map { it.uniqueKey }.toMutableList()
        val from = keys.indexOf(source.uniqueKey)
        val to = keys.indexOf(target.uniqueKey)
        if (from < 0 || to < 0 || from == to) return
        val temp = keys[from]
        keys[from] = keys[to]
        keys[to] = temp
        viewModelScope.launch { prefsRepository.setPinnedHomeKeys(keys) }
    }

    fun mergeAppsIntoFolder(draggedApp: InstalledApp, targetApp: InstalledApp) {
        if (draggedApp.uniqueKey == targetApp.uniqueKey) return
        val ready = uiState.value as? LauncherUiState.Ready
        viewModelScope.launch {
            val prefs = prefsRepository.preferencesFlow.first()
            val nextIndex = prefs.homeFolders.size + 1
            val folderId = "fld_${System.currentTimeMillis()}_$nextIndex"
            val folderName = targetApp.glyphCategory.name
                .takeIf { it != "CUSTOM_EXTRACTED" }
                ?: "FOLDER $nextIndex"
            val newFolder = Sl8AppFolder(
                id = folderId,
                name = folderName,
                appKeys = listOf(targetApp.uniqueKey, draggedApp.uniqueKey)
            )
            prefsRepository.setHomeFolders(prefs.homeFolders + newFolder)

            // Keep home grid tidy by removing the two grouped apps from loose home slots
            val currentHomeKeys = ready?.homeApps?.map { it.uniqueKey }
                ?: prefs.pinnedHomeKeys
            if (currentHomeKeys != null) {
                val pruned = currentHomeKeys.filterNot {
                    it == draggedApp.uniqueKey || it == targetApp.uniqueKey
                }
                prefsRepository.setPinnedHomeKeys(pruned)
            }

            interactionState.value = interactionState.value.copy(
                contextMenuApp = null,
                contextMenuSlotTarget = null,
                openFolderId = folderId
            )
        }
    }

    fun moveAppIntoFolder(draggedApp: InstalledApp, folderId: String) {
        val ready = uiState.value as? LauncherUiState.Ready
        viewModelScope.launch {
            val prefs = prefsRepository.preferencesFlow.first()
            val updated = prefs.homeFolders.map { folder ->
                if (folder.id == folderId && !folder.appKeys.contains(draggedApp.uniqueKey)) {
                    folder.copy(appKeys = folder.appKeys + draggedApp.uniqueKey)
                } else {
                    folder
                }
            }
            prefsRepository.setHomeFolders(updated)

            val currentHomeKeys = ready?.homeApps?.map { it.uniqueKey }
                ?: prefs.pinnedHomeKeys
            if (currentHomeKeys != null) {
                val pruned = currentHomeKeys.filterNot { it == draggedApp.uniqueKey }
                prefsRepository.setPinnedHomeKeys(pruned)
            }
        }
    }

    fun createFolder(initialApp: InstalledApp? = null, openAfter: Boolean = true) {
        viewModelScope.launch {
            val prefs = prefsRepository.preferencesFlow.first()
            val nextIndex = prefs.homeFolders.size + 1
            val folderId = "fld_${System.currentTimeMillis()}_$nextIndex"
            val folderName = initialApp?.glyphCategory?.name
                ?.takeIf { it != "CUSTOM_EXTRACTED" }
                ?: "FOLDER $nextIndex"
            val newFolder = Sl8AppFolder(
                id = folderId,
                name = folderName,
                appKeys = listOfNotNull(initialApp?.uniqueKey)
            )
            prefsRepository.setHomeFolders(prefs.homeFolders + newFolder)
            interactionState.value = interactionState.value.copy(
                isSettingsOpen = false,
                folderAssignTargetApp = null,
                openFolderId = if (openAfter) folderId else interactionState.value.openFolderId
            )
        }
    }

    fun assignAppToFolder(folderId: String, app: InstalledApp) {
        interactionState.value = interactionState.value.copy(folderAssignTargetApp = null)
        addAppToFolder(folderId, app)
    }

    fun addAppToFolder(folderId: String, app: InstalledApp) {
        viewModelScope.launch {
            val prefs = prefsRepository.preferencesFlow.first()
            val updated = prefs.homeFolders.map { folder ->
                if (folder.id == folderId && !folder.appKeys.contains(app.uniqueKey)) {
                    folder.copy(appKeys = folder.appKeys + app.uniqueKey)
                } else {
                    folder
                }
            }
            prefsRepository.setHomeFolders(updated)
        }
    }

    fun removeAppFromFolder(folderId: String, appKey: String) {
        viewModelScope.launch {
            val prefs = prefsRepository.preferencesFlow.first()
            val updated = prefs.homeFolders.map { folder ->
                if (folder.id == folderId) {
                    folder.copy(appKeys = folder.appKeys.filterNot { it == appKey })
                } else {
                    folder
                }
            }
            prefsRepository.setHomeFolders(updated)
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        val clean = newName.take(24)
        viewModelScope.launch {
            val prefs = prefsRepository.preferencesFlow.first()
            val updated = prefs.homeFolders.map { folder ->
                if (folder.id == folderId) folder.copy(name = clean) else folder
            }
            prefsRepository.setHomeFolders(updated)
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            val prefs = prefsRepository.preferencesFlow.first()
            prefsRepository.setHomeFolders(prefs.homeFolders.filterNot { it.id == folderId })
            if (interactionState.value.openFolderId == folderId) {
                interactionState.value = interactionState.value.copy(
                    openFolderId = null,
                    folderAddAppTargetId = null
                )
            }
        }
    }

    // --- Home Widgets Management ---

    fun openWidgetPicker() {
        interactionState.value = interactionState.value.copy(
            isSettingsOpen = false,
            isWidgetPickerOpen = true
        )
    }

    fun closeWidgetPicker() {
        interactionState.value = interactionState.value.copy(isWidgetPickerOpen = false)
    }

    fun addHomeWidget(entry: Sl8WidgetEntry) {
        viewModelScope.launch {
            val prefs = prefsRepository.preferencesFlow.first()
            val updated = prefs.homeWidgets.filterNot { it.appWidgetId == entry.appWidgetId } + entry
            prefsRepository.setHomeWidgets(updated)
            interactionState.value = interactionState.value.copy(isWidgetPickerOpen = false)
        }
    }

    fun cycleWidgetHeight(appWidgetId: Int) {
        viewModelScope.launch {
            val prefs = prefsRepository.preferencesFlow.first()
            val updated = prefs.homeWidgets.map { widget ->
                if (widget.appWidgetId == appWidgetId) {
                    val nextHeight = when {
                        widget.heightDp < 165 -> 196
                        widget.heightDp < 235 -> 264
                        else -> 136
                    }
                    widget.copy(heightDp = nextHeight)
                } else {
                    widget
                }
            }
            prefsRepository.setHomeWidgets(updated)
        }
    }

    fun removeHomeWidget(appWidgetId: Int) {
        viewModelScope.launch {
            val prefs = prefsRepository.preferencesFlow.first()
            prefsRepository.setHomeWidgets(prefs.homeWidgets.filterNot { it.appWidgetId == appWidgetId })
        }
    }

    fun setWallpaperPreset(preset: Sl8WallpaperPreset) {
        viewModelScope.launch { prefsRepository.setWallpaperPreset(preset) }
    }

    fun importCustomWallpaper(context: Context, uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val appCtx = context.applicationContext
                    val dir = File(appCtx.filesDir, "wallpapers").apply { mkdirs() }
                    dir.listFiles()?.forEach { old -> old.delete() }

                    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    appCtx.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, boundsOpts)
                    }
                    val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
                    var sample = 1
                    while (maxDim / sample > 2200) {
                        sample *= 2
                    }

                    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                    val bitmap = appCtx.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, decodeOpts)
                    } ?: return@runCatching null

                    val outFile = File(dir, "custom_${System.currentTimeMillis()}.jpg")
                    FileOutputStream(outFile).use { fos ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 92, fos)
                    }
                    bitmap.recycle()
                    outFile.absolutePath
                }.getOrNull()
            }
            if (!savedPath.isNullOrBlank()) {
                prefsRepository.setCustomWallpaper(savedPath)
            }
        }
    }

    fun setWeatherEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setWeatherEnabled(enabled)
            if (enabled) {
                val prefs = prefsRepository.preferencesFlow.first()
                if (prefs.weatherLatitude != null && prefs.weatherLongitude != null) {
                    refreshWeather(force = false)
                } else if (weatherRepository?.hasLocationPermission() == true) {
                    syncWeatherFromLocation()
                }
            }
        }
    }

    fun setWeatherUseFahrenheit(useFahrenheit: Boolean) {
        viewModelScope.launch { prefsRepository.setWeatherUseFahrenheit(useFahrenheit) }
    }

    fun syncWeatherFromLocation() {
        val repo = weatherRepository ?: return
        viewModelScope.launch {
            interactionState.value = interactionState.value.copy(isWeatherLoading = true)
            val forecast = repo.fetchWeatherFromDeviceLocation()
            if (forecast != null) {
                prefsRepository.updateWeatherData(
                    cityName = forecast.cityName,
                    lat = forecast.latitude,
                    lon = forecast.longitude,
                    tempC = forecast.temperatureC,
                    weatherCode = forecast.weatherCode,
                    isDay = forecast.isDay,
                    updatedAtMs = System.currentTimeMillis()
                )
            }
            interactionState.value = interactionState.value.copy(isWeatherLoading = false)
        }
    }

    fun syncWeatherForCity(cityName: String) {
        val repo = weatherRepository ?: return
        val trimmed = cityName.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            interactionState.value = interactionState.value.copy(isWeatherLoading = true)
            val forecast = repo.fetchWeatherForCity(trimmed)
            if (forecast != null) {
                prefsRepository.updateWeatherData(
                    cityName = forecast.cityName,
                    lat = forecast.latitude,
                    lon = forecast.longitude,
                    tempC = forecast.temperatureC,
                    weatherCode = forecast.weatherCode,
                    isDay = forecast.isDay,
                    updatedAtMs = System.currentTimeMillis()
                )
            }
            interactionState.value = interactionState.value.copy(isWeatherLoading = false)
        }
    }

    fun refreshWeather(force: Boolean = true) {
        val repo = weatherRepository ?: return
        viewModelScope.launch {
            val prefs = prefsRepository.preferencesFlow.first()
            if (!prefs.weatherEnabled || interactionState.value.isWeatherLoading) return@launch
            val stale = System.currentTimeMillis() - prefs.weatherLastUpdatedMs > 20 * 60_000L
            if (!force && !stale && prefs.weatherTempC != null) return@launch

            interactionState.value = interactionState.value.copy(isWeatherLoading = true)
            val forecast = when {
                repo.hasLocationPermission() -> repo.fetchWeatherFromDeviceLocation()
                    ?: if (prefs.weatherLatitude != null && prefs.weatherLongitude != null) {
                        repo.fetchForecast(
                            prefs.weatherLatitude,
                            prefs.weatherLongitude,
                            prefs.weatherCityName.ifBlank { "LOCAL" }
                        )
                    } else null

                prefs.weatherLatitude != null && prefs.weatherLongitude != null ->
                    repo.fetchForecast(
                        prefs.weatherLatitude,
                        prefs.weatherLongitude,
                        prefs.weatherCityName.ifBlank { "LOCAL" }
                    )

                prefs.weatherCityName.isNotBlank() -> repo.fetchWeatherForCity(prefs.weatherCityName)
                else -> null
            }

            if (forecast != null) {
                prefsRepository.updateWeatherData(
                    cityName = forecast.cityName,
                    lat = forecast.latitude,
                    lon = forecast.longitude,
                    tempC = forecast.temperatureC,
                    weatherCode = forecast.weatherCode,
                    isDay = forecast.isDay,
                    updatedAtMs = System.currentTimeMillis()
                )
            }
            interactionState.value = interactionState.value.copy(isWeatherLoading = false)
        }
    }

    fun setClockFontStyle(style: ClockFontStyle) {
        viewModelScope.launch { prefsRepository.setClockFontStyle(style) }
    }

    fun setClockToneMode(tone: ClockToneMode) {
        viewModelScope.launch { prefsRepository.setClockToneMode(tone) }
    }

    fun setClockScaleMode(scale: ClockScaleMode) {
        viewModelScope.launch { prefsRepository.setClockScaleMode(scale) }
    }

    fun setClockUse24Hour(use24Hour: Boolean) {
        viewModelScope.launch { prefsRepository.setClockUse24Hour(use24Hour) }
    }

    fun setClockShowDate(showDate: Boolean) {
        viewModelScope.launch { prefsRepository.setClockShowDate(showDate) }
    }

    fun setClockShowSecondsBar(showSecondsBar: Boolean) {
        viewModelScope.launch { prefsRepository.setClockShowSecondsBar(showSecondsBar) }
    }

    fun resetLayout() {
        viewModelScope.launch { prefsRepository.resetCuratedLayout() }
    }

    fun openAppInfo(app: InstalledApp) {
        closeContextMenu()
        appRepository.openAppInfo(app.packageName)
    }

    fun openDefaultLauncherSettings() {
        appRepository.openDefaultLauncherSettings()
    }

    fun openSystemKeyboardSetup() {
        if (!appRepository.isSl8KeyboardEnabled()) {
            appRepository.openInputMethodSettings()
        } else {
            appRepository.showInputMethodPicker()
        }
    }

    private fun curateDefaultDockApps(allApps: List<InstalledApp>): List<InstalledApp> {
        val preferredCategories = listOf(
            GlyphCategory.PHONE,
            GlyphCategory.MESSAGES,
            GlyphCategory.BROWSER,
            GlyphCategory.CAMERA
        )
        val picked = mutableListOf<InstalledApp>()
        for (cat in preferredCategories) {
            val match = allApps.firstOrNull { it.glyphCategory == cat && it !in picked }
            if (match != null) picked.add(match)
        }
        for (app in allApps) {
            if (picked.size >= 4) break
            if (app !in picked) picked.add(app)
        }
        return picked.take(4)
    }

    private fun curateDefaultHomeApps(
        allApps: List<InstalledApp>,
        dockSet: Set<String>
    ): List<InstalledApp> {
        val priorityCategories = listOf(
            GlyphCategory.SETTINGS,
            GlyphCategory.CLOCK,
            GlyphCategory.CALENDAR,
            GlyphCategory.GALLERY,
            GlyphCategory.MAPS,
            GlyphCategory.MEDIA,
            GlyphCategory.MAIL,
            GlyphCategory.FILES,
            GlyphCategory.CALCULATOR,
            GlyphCategory.CONTACTS,
            GlyphCategory.STORE,
            GlyphCategory.NOTES,
            GlyphCategory.WEATHER,
            GlyphCategory.TERMINAL
        )
        val remaining = allApps.filterNot { it.uniqueKey in dockSet }
        val picked = mutableListOf<InstalledApp>()
        for (cat in priorityCategories) {
            val match = remaining.firstOrNull { it.glyphCategory == cat && it !in picked }
            if (match != null) picked.add(match)
        }
        for (app in remaining) {
            if (picked.size >= 16) break
            if (app !in picked) picked.add(app)
        }
        return picked.take(16)
    }

    class Factory(
        private val appRepository: AppRepository,
        private val telemetryMonitor: TelemetryMonitor,
        private val prefsRepository: LauncherPreferencesRepository,
        private val weatherRepository: WeatherRepository? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LauncherViewModel(
                appRepository = appRepository,
                telemetryMonitor = telemetryMonitor,
                prefsRepository = prefsRepository,
                weatherRepository = weatherRepository
            ) as T
        }
    }
}
