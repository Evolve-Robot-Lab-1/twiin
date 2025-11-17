package com.evolve.twiin.keyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class TwiinKeyboardService : InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    @Inject
    lateinit var keyboardViewModel: KeyboardViewModel

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private var composeView: ComposeView? = null
    private var currentInputConnection: InputConnection? = null

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
    }

    override fun onCreateInputView(): View {
        lifecycleRegistry.currentState = Lifecycle.State.STARTED

        return ComposeView(this).apply {
            composeView = this
            setViewTreeLifecycleOwner(this@TwiinKeyboardService)
            setViewTreeViewModelStoreOwner(this@TwiinKeyboardService)
            setViewTreeSavedStateRegistryOwner(this@TwiinKeyboardService)

            setContent {
                KeyboardScreen(
                    viewModel = keyboardViewModel,
                    onKeyPress = { key -> handleKeyPress(key) },
                    onTextInput = { text -> handleTextInput(text) },
                    onSuggestionClick = { suggestion -> applySuggestion(suggestion) }
                )
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        currentInputConnection = currentInputConnection

        keyboardViewModel.onInputStarted(
            packageName = info?.packageName ?: "",
            inputType = info?.inputType ?: 0
        )

        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
    }

    private fun handleKeyPress(key: Key) {
        val ic = currentInputConnection ?: return

        when (key) {
            is Key.Character -> {
                ic.commitText(key.char.toString(), 1)
                keyboardViewModel.onTextChanged(getCurrentText() + key.char)
            }
            Key.Space -> {
                ic.commitText(" ", 1)
                keyboardViewModel.onTextChanged(getCurrentText() + " ")
            }
            Key.Backspace -> {
                ic.deleteSurroundingText(1, 0)
                keyboardViewModel.onTextChanged(getCurrentText())
            }
            Key.Enter -> {
                ic.commitText("\n", 1)
                keyboardViewModel.onMessageSent(getCurrentText())
            }
            Key.Done -> {
                ic.performEditorAction(EditorInfo.IME_ACTION_DONE)
            }
            Key.Next -> {
                ic.performEditorAction(EditorInfo.IME_ACTION_NEXT)
            }
        }
    }

    private fun handleTextInput(text: String) {
        val ic = currentInputConnection ?: return
        ic.commitText(text, 1)
        keyboardViewModel.onTextChanged(getCurrentText())
    }

    private fun applySuggestion(suggestion: String) {
        val ic = currentInputConnection ?: return

        // Clear current composing text
        ic.finishComposingText()

        // Get current text and clear it
        val currentText = getCurrentText()
        ic.deleteSurroundingText(currentText.length, 0)

        // Apply suggestion
        ic.commitText(suggestion, 1)

        keyboardViewModel.onSuggestionAccepted(suggestion)
    }

    private fun getCurrentText(): String {
        val ic = currentInputConnection ?: return ""
        val textBeforeCursor = ic.getTextBeforeCursor(1000, 0)
        return textBeforeCursor?.toString() ?: ""
    }

    override fun onDestroy() {
        super.onDestroy()
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        store.clear()
    }
}

sealed class Key {
    data class Character(val char: Char) : Key()
    object Space : Key()
    object Backspace : Key()
    object Enter : Key()
    object Done : Key()
    object Next : Key()
}
