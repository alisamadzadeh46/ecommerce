package com.example.ecommerce.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.common.UiState
import com.example.ecommerce.ui.common.toUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

private const val TYPING_DELAY = 400L

class SearchViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: CatalogRepository,
) : ViewModel() {

    val text: StateFlow<String> = savedStateHandle.getStateFlow("text", "")
    private val attempt = MutableStateFlow(0)

    /** Null before the user has typed something. A new letter cancels the search of the old text. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val results: StateFlow<UiState<List<Product>>?> =
        combine(text, attempt) { text, attempt -> text.trim() to attempt }
            .distinctUntilChanged()
            .flatMapLatest { (query, _) ->
                flow {
                    if (query.isEmpty()) {
                        emit(null)
                    } else {
                        emit(UiState.Loading)
                        delay(TYPING_DELAY)
                        emit(repository.search(query).toUiState())
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, null)

    fun onTextChange(value: String) {
        savedStateHandle["text"] = value
    }

    fun retry() = attempt.update { it + 1 }
}
