package com.endgy.berottendialogues.viewmodels

import DialogItemModel
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DialogListUiState(
    val dialogs: List<DialogItemModel> = emptyList()
)

class DialogListViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DialogListUiState())
    val uiState: StateFlow<DialogListUiState> = _uiState.asStateFlow()

    fun saveDialog(item: DialogItemModel) {
        _uiState.update { state ->
            val existingIndex = state.dialogs.indexOfFirst { it.id == item.id }
            val updatedList = if (existingIndex >= 0) {
                state.dialogs.toMutableList().apply { set(existingIndex, item) }
            } else {
                state.dialogs + item
            }
            state.copy(dialogs = updatedList)
        }
    }

    fun deleteDialog(itemId: String) {
        _uiState.update { state ->
            state.copy(dialogs = state.dialogs.filterNot { it.id == itemId })
        }
    }
}