package com.endgy.berottendialogues.viewmodels

import DialogFileStorage
import android.net.Uri
import com.endgy.berottendialogues.data.DialogItemModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class DialogListUiState(
    val dialogs: List<DialogItemModel> = emptyList(),
    val statusMessage: String? = null,
    val isBusy: Boolean = false
)

class DialogListViewModel(
    private val fileStorage: DialogFileStorage
) : ViewModel() {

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
            state.copy(dialogs = updatedList, statusMessage = null)
        }
    }

    fun deleteDialog(itemId: String) {
        _uiState.update { state ->
            state.copy(dialogs = state.dialogs.filterNot { it.id == itemId }, statusMessage = null)
        }
    }

    fun exportToJson(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, statusMessage = null) }
            runCatching {
                fileStorage.saveDialogsToUri(uri, _uiState.value.dialogs)
            }.onSuccess {
                _uiState.update { it.copy(isBusy = false, statusMessage = "JSON сохранён") }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isBusy = false, statusMessage = "Ошибка сохранения: ${error.localizedMessage}")
                }
            }
        }
    }

    fun importFromJson(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, statusMessage = null) }
            runCatching {
                fileStorage.loadDialogsFromUri(uri)
            }.onSuccess { loadedDialogs ->
                _uiState.update {
                    it.copy(
                        dialogs = loadedDialogs,
                        isBusy = false,
                        statusMessage = "Загружено реплик: ${loadedDialogs.size}"
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isBusy = false, statusMessage = "Ошибка загрузки: ${error.localizedMessage}")
                }
            }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}