package com.example

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppRepository
import com.example.data.AvailableWidgetProvider
import com.example.data.LauncherPreferencesRepository
import com.example.data.Sl8WidgetHelper
import com.example.data.TelemetryMonitor
import com.example.data.WeatherRepository
import com.example.ime.Sl8SpeechController
import com.example.model.LauncherUiState
import com.example.model.Sl8WidgetEntry
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.theme.Sl8Theme
import com.example.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels {
        LauncherViewModel.Factory(
            appRepository = AppRepository(applicationContext),
            telemetryMonitor = TelemetryMonitor(applicationContext),
            prefsRepository = LauncherPreferencesRepository(applicationContext),
            weatherRepository = WeatherRepository(applicationContext)
        )
    }

    private var speechController: Sl8SpeechController? = null
    private lateinit var widgetHelper: Sl8WidgetHelper
    private val availableWidgetsState = mutableStateOf<List<AvailableWidgetProvider>>(emptyList())
    private var pendingWidgetProvider: AvailableWidgetProvider? = null
    private var pendingWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    private val pickWallpaperLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.importCustomWallpaper(this, uri)
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.syncWeatherFromLocation()
        }
    }

    private val audioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startInAppVoiceCapture()
        }
    }

    private val voiceFallbackLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.setVoiceListening(false)
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val spoken = matches?.firstOrNull().orEmpty()
        if (spoken.isNotBlank()) {
            viewModel.appendVoiceSearchText(spoken)
        }
    }

    private val bindWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val provider = pendingWidgetProvider
        val appWidgetId = pendingWidgetId
        if (result.resultCode == RESULT_OK &&
            provider != null &&
            appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID
        ) {
            configureOrCommitWidget(appWidgetId, provider)
        } else {
            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                widgetHelper.deleteAppWidgetId(appWidgetId)
            }
            pendingWidgetProvider = null
            pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        hideSystemStatusBar()
        widgetHelper = Sl8WidgetHelper(this)
        widgetHelper.safeStartListening()

        speechController = Sl8SpeechController(
            context = this,
            onListeningChanged = { listening -> viewModel.setVoiceListening(listening) },
            onFinalText = { spoken -> viewModel.appendVoiceSearchText(spoken) },
            onErrorOrUnavailable = { launchVoiceRecognizerFallback() }
        )

        setContent {
            val personalization = com.example.ui.theme.rememberSl8Personalization()
            Sl8Theme(personalization = personalization) {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LauncherHomeScreen(
                    uiState = uiState,
                    onAppTap = viewModel::onAppTapped,
                    onAppLongPress = viewModel::openContextMenu,
                    onOpenDrawer = viewModel::openDrawer,
                    onCloseDrawer = viewModel::closeDrawer,
                    onShowKeyboard = viewModel::showKeyboard,
                    onHideKeyboard = viewModel::hideKeyboard,
                    onToggleKeyboard = viewModel::toggleKeyboard,
                    onAppendSearchText = viewModel::appendSearchText,
                    onBackspaceSearch = viewModel::backspaceSearch,
                    onBackspaceSearchWord = viewModel::backspaceSearchWord,
                    onMoveSearchCursor = viewModel::moveSearchCursor,
                    onVoiceInputClick = { triggerInAppVoiceInput() },
                    onClearSearch = viewModel::clearSearch,
                    onSubmitSearchLaunch = viewModel::submitSearchLaunch,
                    onOpenSettings = viewModel::openSettings,
                    onCloseSettings = viewModel::closeSettings,
                    onOpenKeyboardSettings = viewModel::openKeyboardSettings,
                    onCloseKeyboardSettings = viewModel::closeKeyboardSettings,
                    onExpandNotificationShade = viewModel::expandNotificationShade,
                    onMediaKey = viewModel::dispatchMediaKey,
                    onOpenMappings = viewModel::openMappings,
                    onCloseMappings = viewModel::closeMappings,
                    onDismissDefaultDialog = viewModel::dismissDefaultLauncherDialog,
                    onDismissContextMenu = viewModel::closeContextMenu,
                    onLaunchImmediate = viewModel::launchImmediately,
                    onStartReassignSlot = viewModel::startReassignSlot,
                    onConfirmReassignSlot = viewModel::confirmReassignSlot,
                    onCancelReassignSlot = viewModel::cancelReassignSlot,
                    onOpenIconOverridePicker = viewModel::openIconOverridePicker,
                    onSetAppIconOverride = viewModel::setAppIconOverride,
                    onCloseIconOverridePicker = viewModel::closeIconOverridePicker,
                    onTogglePinHome = viewModel::togglePinHome,
                    onTogglePinDock = viewModel::togglePinDock,
                    onOpenAppInfo = viewModel::openAppInfo,
                    onSetIconTone = viewModel::setIconTone,
                    onSetIconRenderMode = viewModel::setIconRenderMode,
                    onSetGridColumns = viewModel::setGridColumns,
                    onSetGlowDuration = viewModel::setGlowDuration,
                    onSetDefaultLauncher = viewModel::openDefaultLauncherSettings,
                    onSetupSystemKeyboard = viewModel::openSystemKeyboardSetup,
                    onSetKeyboardSoundEnabled = viewModel::setKeyboardSoundEnabled,
                    onSetKeyboardHapticEnabled = viewModel::setKeyboardHapticEnabled,
                    onSetKeyboardHeightMode = viewModel::setKeyboardHeightMode,
                    onSetKeyboardAccentMode = viewModel::setKeyboardAccentMode,
                    onSetKeyboardFrostMode = viewModel::setKeyboardFrostMode,
                    onSetKeyboardFontStyle = viewModel::setKeyboardFontStyle,
                    onSetKeyboardHapticLevel = viewModel::setKeyboardHapticLevel,
                    onSetKeyboardShowNumberRow = viewModel::setKeyboardShowNumberRow,
                    onSetKeyboardSuggestionsEnabled = viewModel::setKeyboardSuggestionsEnabled,
                    onSetKeyboardSpellCheckEnabled = viewModel::setKeyboardSpellCheckEnabled,
                    onSetKeyboardSwipeEnabled = viewModel::setKeyboardSwipeEnabled,
                    onSetWallpaperPreset = viewModel::setWallpaperPreset,
                    onPickCustomWallpaper = {
                        pickWallpaperLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onSetWeatherEnabled = { enabled ->
                        viewModel.setWeatherEnabled(enabled)
                        if (enabled) {
                            requestWeatherLocationOrSync()
                        }
                    },
                    onSetWeatherUseFahrenheit = viewModel::setWeatherUseFahrenheit,
                    onSyncWeatherGps = { requestWeatherLocationOrSync() },
                    onSyncWeatherCity = viewModel::syncWeatherForCity,
                    onWeatherClick = {
                        val ready = uiState as? LauncherUiState.Ready
                        if (ready?.preferences?.weatherLatitude != null) {
                            viewModel.refreshWeather(force = true)
                        } else {
                            requestWeatherLocationOrSync()
                        }
                    },
                    onSetClockFontStyle = viewModel::setClockFontStyle,
                    onSetClockToneMode = viewModel::setClockToneMode,
                    onSetClockScaleMode = viewModel::setClockScaleMode,
                    onSetClockUse24Hour = viewModel::setClockUse24Hour,
                    onSetClockShowDate = viewModel::setClockShowDate,
                    onSetClockShowSecondsBar = viewModel::setClockShowSecondsBar,
                    onReplaceSearchWord = viewModel::replaceSearchWord,
                    onResetLayout = viewModel::resetLayout,
                    onSetKeyboardSoundProfile = viewModel::setKeyboardSoundProfile,
                    onSetKeyboardKeyShape = viewModel::setKeyboardKeyShape,
                    onSetKeyboardLayoutMode = viewModel::setKeyboardLayoutMode,
                    onCycleKeyboardLayoutMode = viewModel::cycleKeyboardLayoutMode,
                    onSetKeyboardKeyPressBehavior = viewModel::setKeyboardKeyPressBehavior,
                    onSetKeyboardEnterKeyMode = viewModel::setKeyboardEnterKeyMode,
                    onSetBatteryWidgetEnabled = viewModel::setBatteryWidgetEnabled,
                    onSetBatteryWidgetStyle = viewModel::setBatteryWidgetStyle,
                    onSetBatteryWidgetShowStatus = viewModel::setBatteryWidgetShowStatus,
                    canUninstallApp = viewModel::canUninstallApp,
                    onUninstallApp = viewModel::uninstallApp,
                    onOpenFolder = viewModel::openFolder,
                    onCloseFolder = viewModel::closeFolder,
                    onCreateFolder = { viewModel.createFolder(initialApp = null, openAfter = true) },
                    onRenameFolder = viewModel::renameFolder,
                    onDeleteFolder = viewModel::deleteFolder,
                    onOpenFolderAssignPicker = viewModel::openFolderAssignPicker,
                    onCloseFolderAssignPicker = viewModel::closeFolderAssignPicker,
                    onAssignAppToFolder = viewModel::assignAppToFolder,
                    onCreateNewFolderWithApp = { app ->
                        viewModel.createFolder(initialApp = app, openAfter = true)
                    },
                    onOpenFolderAddAppPicker = viewModel::openFolderAddAppPicker,
                    onCloseFolderAddAppPicker = viewModel::closeFolderAddAppPicker,
                    onAddAppToFolder = viewModel::addAppToFolder,
                    onRemoveAppFromFolder = viewModel::removeAppFromFolder,
                    onMergeAppsIntoFolder = viewModel::mergeAppsIntoFolder,
                    onSwapHomeApps = viewModel::swapHomeApps,
                    onMoveAppIntoFolder = viewModel::moveAppIntoFolder,
                    availableWidgets = availableWidgetsState.value,
                    onOpenWidgetPicker = {
                        availableWidgetsState.value = widgetHelper.loadInstalledProviders()
                        viewModel.openWidgetPicker()
                    },
                    onCloseWidgetPicker = viewModel::closeWidgetPicker,
                    onSelectWidgetProvider = { provider -> beginAddWidgetFlow(provider) },
                    onResizeWidget = viewModel::cycleWidgetHeight,
                    onRemoveWidget = { appWidgetId ->
                        widgetHelper.deleteAppWidgetId(appWidgetId)
                        viewModel.removeHomeWidget(appWidgetId)
                    },
                    widgetHostViewFactory = { entry -> widgetHelper.createHostView(entry) },
                    onSetKeyboardPrecisionTyping = viewModel::setKeyboardPrecisionTyping,
                    onAddCustomDictionaryWord = viewModel::addCustomDictionaryWord,
                    onRemoveCustomDictionaryWord = viewModel::removeCustomDictionaryWord,
                    onClearCustomDictionary = viewModel::clearCustomDictionary,
                    onSetChargingAnimationEnabled = viewModel::setChargingAnimationEnabled,
                    onSetChargingAnimationStyle = viewModel::setChargingAnimationStyle,
                    onSetChargingAnimationDurationSec = viewModel::setChargingAnimationDurationSec,
                    onPreviewChargingAnimation = { viewModel.triggerChargingAnimation(isPreview = true) },
                    onDismissChargingAnimation = viewModel::dismissChargingAnimation
                )
            }
        }
    }

    private fun requestWeatherLocationOrSync() {
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.syncWeatherFromLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    private fun triggerInAppVoiceInput() {
        val ready = viewModel.uiState.value as? LauncherUiState.Ready
        if (ready?.isVoiceListening == true) {
            speechController?.stop()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startInAppVoiceCapture()
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun startInAppVoiceCapture() {
        val controller = speechController
        if (controller != null && SpeechRecognizer.isRecognitionAvailable(this)) {
            if (!controller.start()) {
                launchVoiceRecognizerFallback()
            }
        } else {
            launchVoiceRecognizerFallback()
        }
    }

    private fun launchVoiceRecognizerFallback() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.keyboard_voice_title))
        }
        val launched = runCatching {
            voiceFallbackLauncher.launch(intent)
            true
        }.getOrDefault(false)
        if (!launched) {
            viewModel.setVoiceListening(false)
        }
    }

    private fun beginAddWidgetFlow(provider: AvailableWidgetProvider) {
        val allocatedId = widgetHelper.allocateAppWidgetId()
        if (allocatedId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        pendingWidgetProvider = provider
        pendingWidgetId = allocatedId
        if (widgetHelper.tryBindWidgetIfAllowed(allocatedId, provider.componentName)) {
            configureOrCommitWidget(allocatedId, provider)
        } else {
            val consentIntent = widgetHelper.buildBindConsentIntent(allocatedId, provider.componentName)
            val launched = runCatching {
                bindWidgetLauncher.launch(consentIntent)
                true
            }.getOrDefault(false)
            if (!launched) {
                widgetHelper.deleteAppWidgetId(allocatedId)
                pendingWidgetProvider = null
                pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            }
        }
    }

    private fun configureOrCommitWidget(appWidgetId: Int, provider: AvailableWidgetProvider) {
        val configComponent = provider.providerInfo.configure
        if (configComponent != null) {
            val launched = runCatching {
                widgetHelper.appWidgetHost?.startAppWidgetConfigureActivityForResult(
                    this,
                    appWidgetId,
                    0,
                    Sl8WidgetHelper.REQUEST_CONFIGURE_APPWIDGET,
                    null
                )
                true
            }.getOrDefault(false)
            if (launched) return
        }
        commitBoundWidget(appWidgetId, provider)
    }

    private fun commitBoundWidget(appWidgetId: Int, provider: AvailableWidgetProvider) {
        viewModel.addHomeWidget(
            Sl8WidgetEntry(
                appWidgetId = appWidgetId,
                providerComponent = provider.componentName.flattenToShortString(),
                label = provider.label,
                heightDp = provider.minHeightDp.coerceIn(136, 260)
            )
        )
        pendingWidgetProvider = null
        pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    }

    @Deprecated("Required for AppWidgetHost configure activity flow")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Sl8WidgetHelper.REQUEST_CONFIGURE_APPWIDGET) {
            val provider = pendingWidgetProvider
            val appWidgetId = pendingWidgetId
            if (resultCode == RESULT_OK &&
                provider != null &&
                appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID
            ) {
                commitBoundWidget(appWidgetId, provider)
            } else {
                if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    widgetHelper.deleteAppWidgetId(appWidgetId)
                }
                pendingWidgetProvider = null
                pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            }
        }
    }

    override fun onStart() {
        super.onStart()
        widgetHelper.safeStartListening()
    }

    override fun onStop() {
        widgetHelper.safeStopListening()
        super.onStop()
    }

    override fun onDestroy() {
        speechController?.destroy()
        speechController = null
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        hideSystemStatusBar()
        viewModel.refreshDefaultLauncherStatus()
        viewModel.refreshWeather(force = false)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemStatusBar()
        }
    }

    private fun hideSystemStatusBar() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.closeDrawer()
            viewModel.closeSettings()
            viewModel.closeKeyboardSettings()
            viewModel.closeMappings()
            viewModel.closeContextMenu()
            viewModel.cancelReassignSlot()
            viewModel.closeIconOverridePicker()
            viewModel.closeFolder()
            viewModel.closeFolderAssignPicker()
            viewModel.closeWidgetPicker()
            viewModel.dismissChargingAnimation()
        }
    }
}
