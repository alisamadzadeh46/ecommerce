package com.example.ecommerce.ui.common

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

abstract class BaseViewModel : ViewModel() {

    private val _messages = Channel<UiText>(Channel.BUFFERED)

    /** One-time messages, shown in a snackbar. */
    val messages: Flow<UiText> = _messages.receiveAsFlow()

    private val _busy = MutableStateFlow(false)

    /** True while an action of the user is sent to the server. */
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    protected fun show(@StringRes message: Int) {
        _messages.trySend(UiText.Resource(message))
    }

    protected fun show(error: Throwable) {
        _messages.trySend(error.toUiText())
    }

    /** Runs one action at a time, so a double tap does not send the request twice. */
    protected fun action(block: suspend CoroutineScope.() -> Unit) {
        if (!_busy.compareAndSet(expect = false, update = true)) return
        viewModelScope.launch {
            try {
                block()
            } finally {
                _busy.value = false
            }
        }
    }
}

/** A page that shows one thing from the server and can load it again. */
abstract class LoadViewModel<T> : BaseViewModel() {

    protected val mutableState = MutableStateFlow<UiState<T>>(UiState.Loading)
    val state: StateFlow<UiState<T>> = mutableState.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    protected abstract suspend fun fetch(): Result<T>

    /** Keeps the current content on the page while loading. */
    fun load(byUser: Boolean = false) {
        viewModelScope.launch {
            if (byUser) _refreshing.value = true
            if (mutableState.value !is UiState.Success) mutableState.value = UiState.Loading
            val result = fetch()
            val hasContent = mutableState.value is UiState.Success
            result.onFailure { if (hasContent && byUser) show(it) }
            if (result.isSuccess || !hasContent) mutableState.value = result.toUiState()
            _refreshing.value = false
        }
    }
}

/** A page with a form. The form is loaded first when it edits something that exists. */
abstract class FormViewModel<T> : LoadViewModel<T>() {

    private val _error = MutableStateFlow<UiText?>(null)

    /** Why the form could not be sent. */
    val error: StateFlow<UiText?> = _error.asStateFlow()

    private val _done = MutableStateFlow(false)

    /** True when the form is saved and the page can be closed. */
    val done: StateFlow<Boolean> = _done.asStateFlow()

    fun edit(change: T.() -> T) {
        val form = mutableState.value.dataOrNull ?: return
        mutableState.value = UiState.Success(form.change())
        _error.value = null
    }

    protected fun fail(@StringRes message: Int) {
        _error.value = UiText.Resource(message)
    }

    protected fun <R> submit(request: suspend (T) -> Result<R>) = action {
        val form = mutableState.value.dataOrNull ?: return@action
        _error.value = null
        request(form)
            .onSuccess { _done.value = true }
            .onFailure { _error.value = it.toUiText() }
    }
}
