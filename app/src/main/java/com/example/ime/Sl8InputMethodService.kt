package com.example.ime

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.speech.SpeechRecognizer
import android.text.InputType
import android.text.TextUtils
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.data.LauncherPreferencesRepository
import com.example.model.KeyboardEnterKeyMode
import com.example.model.KeyboardFrostMode
import com.example.model.KeyboardLayoutMode
import com.example.model.LauncherPreferences
import com.example.ui.components.Sl8BuiltInKeyboard
import com.example.ui.components.Sl8SuggestionItem
import com.example.ui.components.Sl8WordSuggester
import com.example.ui.theme.Sl8Theme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class Sl8EnterKeySpec(
    val performEditorAction: Boolean,
    val actionId: Int,
    val label: String
)

object Sl8EnterKeyResolver {
    fun resolve(
        editorInfo: EditorInfo?,
        mode: KeyboardEnterKeyMode = KeyboardEnterKeyMode.SMART_AUTO
    ): Sl8EnterKeySpec {
        if (mode == KeyboardEnterKeyMode.ALWAYS_NEWLINE || editorInfo == null) {
            return Sl8EnterKeySpec(
                performEditorAction = false,
                actionId = EditorInfo.IME_ACTION_NONE,
                label = "ENTER"
            )
        }
        val imeOptions = editorInfo.imeOptions
        val inputType = editorInfo.inputType
        val noEnterAction = (imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        val isMultiLine = (inputType and (InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_IME_MULTI_LINE)) != 0
        if (noEnterAction || isMultiLine) {
            return Sl8EnterKeySpec(
                performEditorAction = false,
                actionId = EditorInfo.IME_ACTION_NONE,
                label = "ENTER"
            )
        }
        val action = imeOptions and EditorInfo.IME_MASK_ACTION
        return when (action) {
            EditorInfo.IME_ACTION_SEARCH -> Sl8EnterKeySpec(true, action, "SEARCH")
            EditorInfo.IME_ACTION_GO -> Sl8EnterKeySpec(true, action, "GO")
            EditorInfo.IME_ACTION_SEND -> Sl8EnterKeySpec(true, action, "SEND")
            EditorInfo.IME_ACTION_NEXT -> Sl8EnterKeySpec(true, action, "NEXT")
            EditorInfo.IME_ACTION_DONE -> Sl8EnterKeySpec(true, action, "DONE")
            else -> Sl8EnterKeySpec(
                performEditorAction = false,
                actionId = EditorInfo.IME_ACTION_NONE,
                label = "ENTER"
            )
        }
    }
}

class Sl8InputMethodService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)
    private val prefsRepository by lazy { LauncherPreferencesRepository(applicationContext) }
    private var contextTextBeforeCursor by mutableStateOf("")
    private var swipeAlternatives by mutableStateOf<List<String>>(emptyList())
    private var lastSwipedWord by mutableStateOf<String?>(null)
    private var isLocalVoiceListening by mutableStateOf(false)
    private var activeEditorInfo by mutableStateOf<EditorInfo?>(null)
    private var latestSpellCheckEnabled: Boolean = true
    private var latestEnterKeyMode: KeyboardEnterKeyMode = KeyboardEnterKeyMode.SMART_AUTO
    private var suggestionJob: Job? = null
    private var suppressNextSelectionSyncUntilMs: Long = 0L

    private var speechController: Sl8SpeechController? = null
    private var inputComposeView: ComposeView? = null

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED

        speechController = Sl8SpeechController(
            context = this,
            onListeningChanged = { active -> isLocalVoiceListening = active },
            onFinalText = { spoken -> commitVoiceText(spoken) },
            onErrorOrUnavailable = { launchExternalVoiceActivity() }
        )

        lifecycleScope.launch {
            Sl8VoiceBus.results.collect { spoken ->
                commitVoiceText(spoken)
            }
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onCreateInputView(): View {
        configureFrostedWindow()
        ensureLifecycleResumed()
        inputComposeView?.disposeComposition()
        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@Sl8InputMethodService)
            setViewTreeViewModelStoreOwner(this@Sl8InputMethodService)
            setViewTreeSavedStateRegistryOwner(this@Sl8InputMethodService)
            setContent {
                val prefs by prefsRepository.preferencesFlow.collectAsState(initial = LauncherPreferences())
                val busListening by Sl8VoiceBus.listening.collectAsState()
                val voiceActive = isLocalVoiceListening || busListening

                latestSpellCheckEnabled = prefs.keyboardSpellCheckEnabled
                latestEnterKeyMode = prefs.keyboardEnterKeyMode

                val enterKeySpec = remember(activeEditorInfo, prefs.keyboardEnterKeyMode) {
                    Sl8EnterKeyResolver.resolve(activeEditorInfo ?: currentInputEditorInfo, prefs.keyboardEnterKeyMode)
                }

                val richSuggestions = remember(
                    contextTextBeforeCursor,
                    prefs.keyboardSuggestionsEnabled,
                    prefs.keyboardSpellCheckEnabled,
                    swipeAlternatives,
                    lastSwipedWord
                ) {
                    if (!prefs.keyboardSuggestionsEnabled) {
                        emptyList()
                    } else {
                        val swiped = lastSwipedWord
                        if (swiped != null && swipeAlternatives.isNotEmpty() &&
                            contextTextBeforeCursor.trimEnd().endsWith(swiped, ignoreCase = true)
                        ) {
                            swipeAlternatives.map { Sl8SuggestionItem(it, isSpellCorrection = false) }
                        } else {
                            Sl8WordSuggester.suggestRich(
                                textBeforeCursor = contextTextBeforeCursor,
                                spellCheckEnabled = prefs.keyboardSpellCheckEnabled
                            )
                        }
                    }
                }
                LaunchedEffect(prefs.keyboardFrostMode) {
                    val radius = when (prefs.keyboardFrostMode) {
                        KeyboardFrostMode.SHEER -> 28
                        KeyboardFrostMode.FROSTED -> 44
                        KeyboardFrostMode.SOLID -> 58
                    }
                    configureFrostedWindow(radius)
                }
                Sl8Theme {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Transparent)
                            .navigationBarsPadding()
                    ) {
                        Sl8BuiltInKeyboard(
                            onKeyPress = { text -> commitKeyText(text) },
                            onBackspace = { handleBackspace() },
                            onBackspaceWord = { handleBackspaceWord() },
                            onMoveCursor = { delta -> moveCursor(delta) },
                            swipeEnabled = prefs.keyboardSwipeEnabled,
                            onSwipeWord = { topWord, alternatives ->
                                commitSwipedWord(topWord, alternatives)
                            },
                            onVoiceClick = { triggerVoiceInput() },
                            onOpenKeyboardSettings = { launchIndependentKeyboardSettings() },
                            isVoiceListening = voiceActive,
                            onClear = { handleClearLine() },
                            onSubmit = { handleEnterAction() },
                            onHide = { requestHideSelf(0) },
                            showShiftKey = true,
                            showSystemSwitch = true,
                            onCycleLayout = { cycleSl8Layout(prefs.keyboardLayoutMode) },
                            onShowImePicker = { showSystemImePicker() },
                            onSwitchSystemKeyboard = { showSystemImePicker() },
                            submitLabel = enterKeySpec.label,
                            soundEnabled = prefs.keyboardSoundEnabled,
                            onToggleSound = {
                                lifecycleScope.launch {
                                    prefsRepository.setKeyboardSoundEnabled(!prefs.keyboardSoundEnabled)
                                }
                            },
                            hapticEnabled = prefs.keyboardHapticEnabled,
                            hapticLevel = prefs.keyboardHapticLevel,
                            heightMode = prefs.keyboardHeightMode,
                            accentMode = prefs.keyboardAccentMode,
                            frostMode = prefs.keyboardFrostMode,
                            fontStyle = prefs.keyboardFontStyle,
                            showNumberRow = prefs.keyboardShowNumberRow,
                            suggestionsEnabled = prefs.keyboardSuggestionsEnabled,
                            richSuggestions = richSuggestions,
                            onSuggestionSelected = { word -> applySuggestedWord(word) },
                            soundProfile = prefs.keyboardSoundProfile,
                            keyShape = prefs.keyboardKeyShape,
                            layoutMode = prefs.keyboardLayoutMode,
                            keyPressBehavior = prefs.keyboardKeyPressBehavior
                        )
                    }
                }
            }
        }
        inputComposeView = composeView
        return composeView
    }

    override fun onWindowShown() {
        super.onWindowShown()
        configureFrostedWindow()
        ensureLifecycleResumed()
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        suggestionJob?.cancel()
        speechController?.stop()
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.currentState = Lifecycle.State.CREATED
        }
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        if (isInputViewShown) {
            ensureLifecycleResumed()
        }
    }

    override fun onDestroy() {
        suggestionJob?.cancel()
        speechController?.destroy()
        speechController = null
        inputComposeView?.disposeComposition()
        inputComposeView = null
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        }
        store.clear()
        super.onDestroy()
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        activeEditorInfo = attribute
        swipeAlternatives = emptyList()
        lastSwipedWord = null
        refreshCursorContextImmediate()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        activeEditorInfo = info ?: currentInputEditorInfo
        configureFrostedWindow()
        ensureLifecycleResumed()
        refreshCursorContextImmediate()
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        if (System.currentTimeMillis() < suppressNextSelectionSyncUntilMs) {
            return
        }
        scheduleSuggestionSync()
    }

    private fun ensureLifecycleResumed() {
        attachTreeOwners()
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED &&
            lifecycleRegistry.currentState != Lifecycle.State.RESUMED
        ) {
            lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        }
    }

    private fun configureFrostedWindow(blurRadius: Int = 28) {
        val win = window?.window ?: return
        win.setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                val wm = getSystemService(WINDOW_SERVICE) as? WindowManager
                if (wm?.isCrossWindowBlurEnabled == true) {
                    win.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    win.setBackgroundBlurRadius(blurRadius)
                }
            }
        }
    }

    private fun refreshCursorContextImmediate() {
        suggestionJob?.cancel()
        val ic = currentInputConnection
        contextTextBeforeCursor = runCatching {
            ic?.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        }.getOrDefault("")
    }

    private fun scheduleSuggestionSync() {
        suggestionJob?.cancel()
        suggestionJob = lifecycleScope.launch {
            delay(25L)
            val ic = currentInputConnection
            contextTextBeforeCursor = runCatching {
                ic?.getTextBeforeCursor(64, 0)?.toString().orEmpty()
            }.getOrDefault(contextTextBeforeCursor)
        }
    }

    private fun attachTreeOwners() {
        window?.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(this)
            decor.setViewTreeViewModelStoreOwner(this)
            decor.setViewTreeSavedStateRegistryOwner(this)
        }
        inputComposeView?.let { cv ->
            cv.setViewTreeLifecycleOwner(this)
            cv.setViewTreeViewModelStoreOwner(this)
            cv.setViewTreeSavedStateRegistryOwner(this)
        }
    }

    private fun commitKeyText(text: String) {
        val ic = currentInputConnection ?: return
        suppressNextSelectionSyncUntilMs = System.currentTimeMillis() + 90L
        swipeAlternatives = emptyList()
        lastSwipedWord = null

        runCatching {
            // Auto-correct unambiguous spelling errors when space is pressed
            if (text == " " && latestSpellCheckEnabled) {
                val currentWord = Sl8WordSuggester.extractCurrentWord(contextTextBeforeCursor)
                val correction = if (currentWord.length >= 2) {
                    Sl8WordSuggester.autoCorrectWord(currentWord)
                } else {
                    null
                }
                if (correction != null && !correction.equals(currentWord, ignoreCase = true)) {
                    ic.deleteSurroundingText(currentWord.length, 0)
                    ic.commitText("$correction ", 1)
                    contextTextBeforeCursor = (contextTextBeforeCursor.dropLast(currentWord.length) + "$correction ").takeLast(64)
                    scheduleSuggestionSync()
                    return
                }
            }

            ic.commitText(text, 1)
            val optimistic = (contextTextBeforeCursor + text).takeLast(64)
            contextTextBeforeCursor = optimistic
            scheduleSuggestionSync()
        }
    }

    private fun commitSwipedWord(word: String, alternatives: List<String>) {
        val ic = currentInputConnection ?: return
        suppressNextSelectionSyncUntilMs = System.currentTimeMillis() + 90L
        runCatching {
            val before = ic.getTextBeforeCursor(64, 0)?.toString().orEmpty()
            val lastChar = before.lastOrNull()
            val needsSpace = lastChar != null && !lastChar.isWhitespace() && lastChar !in listOf('(', '[', '"', '/')
            val inserted = (if (needsSpace) " " else "") + word + " "
            ic.commitText(inserted, 1)
            lastSwipedWord = word
            swipeAlternatives = alternatives
            contextTextBeforeCursor = (before + inserted).takeLast(64)
            scheduleSuggestionSync()
        }
    }

    private fun commitVoiceText(spoken: String) {
        val clean = spoken.trim()
        if (clean.isEmpty()) return
        val ic = currentInputConnection ?: return
        suppressNextSelectionSyncUntilMs = System.currentTimeMillis() + 90L
        runCatching {
            val before = ic.getTextBeforeCursor(64, 0)?.toString().orEmpty()
            val lastChar = before.lastOrNull()
            val needsSpace = lastChar != null && !lastChar.isWhitespace()
            val inserted = (if (needsSpace) " " else "") + clean + " "
            ic.commitText(inserted, 1)
            swipeAlternatives = emptyList()
            lastSwipedWord = null
            contextTextBeforeCursor = (before + inserted).takeLast(64)
            scheduleSuggestionSync()
        }
    }

    private fun applySuggestedWord(word: String) {
        val ic = currentInputConnection ?: return
        suppressNextSelectionSyncUntilMs = System.currentTimeMillis() + 90L
        runCatching {
            val before = ic.getTextBeforeCursor(64, 0)?.toString().orEmpty()
            val currentToken = Sl8WordSuggester.extractCurrentWord(before)
            if (currentToken.isNotEmpty()) {
                ic.deleteSurroundingText(currentToken.length, 0)
            } else {
                val swiped = lastSwipedWord
                if (swiped != null && before.trimEnd().endsWith(swiped, ignoreCase = true)) {
                    val trailingSpaces = before.length - before.trimEnd().length
                    val deleteLen = swiped.length + trailingSpaces
                    ic.deleteSurroundingText(deleteLen, 0)
                }
            }
            ic.commitText("$word ", 1)
            swipeAlternatives = emptyList()
            lastSwipedWord = null
            refreshCursorContextImmediate()
        }
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        suppressNextSelectionSyncUntilMs = System.currentTimeMillis() + 90L
        swipeAlternatives = emptyList()
        lastSwipedWord = null
        runCatching {
            val selected = ic.getSelectedText(0)
            if (!TextUtils.isEmpty(selected)) {
                ic.commitText("", 1)
                refreshCursorContextImmediate()
            } else {
                ic.deleteSurroundingText(1, 0)
                if (contextTextBeforeCursor.isNotEmpty()) {
                    contextTextBeforeCursor = contextTextBeforeCursor.dropLast(1)
                }
                scheduleSuggestionSync()
            }
        }
    }

    private fun handleBackspaceWord() {
        val ic = currentInputConnection ?: return
        suppressNextSelectionSyncUntilMs = System.currentTimeMillis() + 90L
        swipeAlternatives = emptyList()
        lastSwipedWord = null
        runCatching {
            val selected = ic.getSelectedText(0)
            if (!TextUtils.isEmpty(selected)) {
                ic.commitText("", 1)
                refreshCursorContextImmediate()
                return
            }
            val before = ic.getTextBeforeCursor(80, 0)?.toString().orEmpty()
            if (before.isEmpty()) return
            val count = Sl8WordSuggester.computeWordDeleteCount(before).coerceAtLeast(1)
            ic.deleteSurroundingText(count, 0)
            contextTextBeforeCursor = contextTextBeforeCursor.dropLast(count.coerceAtMost(contextTextBeforeCursor.length))
            scheduleSuggestionSync()
        }
    }

    private fun moveCursor(delta: Int) {
        if (delta == 0) return
        val ic = currentInputConnection ?: return
        suppressNextSelectionSyncUntilMs = System.currentTimeMillis() + 90L
        swipeAlternatives = emptyList()
        lastSwipedWord = null
        runCatching {
            val extracted = ic.getExtractedText(ExtractedTextRequest(), 0)
            if (extracted != null) {
                val len = extracted.text?.length ?: 0
                val curPos = extracted.selectionEnd.coerceIn(0, len)
                val nextPos = (curPos + delta).coerceIn(0, len)
                ic.setSelection(nextPos, nextPos)
            } else {
                val keyCode = if (delta < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
                repeat(kotlin.math.abs(delta)) {
                    sendDownUpKeyEvents(keyCode)
                }
            }
            scheduleSuggestionSync()
        }
    }

    private fun triggerVoiceInput() {
        val controller = speechController
        if (isLocalVoiceListening) {
            controller?.stop()
            return
        }
        if (controller != null &&
            controller.hasRecordAudioPermission() &&
            SpeechRecognizer.isRecognitionAvailable(this)
        ) {
            if (!controller.start()) {
                launchExternalVoiceActivity()
            }
        } else {
            launchExternalVoiceActivity()
        }
    }

    private fun launchExternalVoiceActivity() {
        runCatching {
            val intent = Intent(this, Sl8VoiceInputActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        }
    }

    private fun launchIndependentKeyboardSettings() {
        runCatching {
            val intent = Intent(this, KeyboardSettingsActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        }
    }

    private fun handleClearLine() {
        val ic = currentInputConnection ?: return
        suppressNextSelectionSyncUntilMs = System.currentTimeMillis() + 90L
        swipeAlternatives = emptyList()
        lastSwipedWord = null
        runCatching {
            val before = ic.getTextBeforeCursor(200, 0)?.length ?: 0
            if (before > 0) {
                ic.deleteSurroundingText(before, 0)
            }
            contextTextBeforeCursor = ""
        }
    }

    private fun handleEnterAction() {
        val ic = currentInputConnection ?: return
        runCatching {
            val spec = Sl8EnterKeyResolver.resolve(
                editorInfo = activeEditorInfo ?: currentInputEditorInfo,
                mode = latestEnterKeyMode
            )
            if (spec.performEditorAction) {
                val handled = ic.performEditorAction(spec.actionId)
                if (handled) return
            }
            // Reliable newline insertion without randomly submitting posts/messages
            val committed = ic.commitText("\n", 1)
            if (!committed) {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
            contextTextBeforeCursor = (contextTextBeforeCursor + "\n").takeLast(64)
            scheduleSuggestionSync()
        }
    }

    private fun cycleSl8Layout(current: KeyboardLayoutMode) {
        val all = KeyboardLayoutMode.entries
        val next = all[(all.indexOf(current) + 1) % all.size]
        lifecycleScope.launch {
            prefsRepository.setKeyboardLayoutMode(next)
        }
    }

    private fun showSystemImePicker() {
        runCatching {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showInputMethodPicker()
        }
    }
}
