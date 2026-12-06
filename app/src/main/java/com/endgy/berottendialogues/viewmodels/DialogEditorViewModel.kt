package com.endgy.berottendialogues.viewmodels

import DialogItemModel
import androidx.lifecycle.ViewModel
import com.endgy.berottendialogues.data.AdditionalFieldItem
import com.endgy.berottendialogues.data.DialogType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DialogEditorUiState(
    val editingItemId: String? = null,
    val dialogType: DialogType = DialogType.Character,
    val characterDialog: DialogItemModel.Character = DialogItemModel.Character(),
    val imageDialog: DialogItemModel.Image = DialogItemModel.Image(),
    val playerDialog: DialogItemModel.Player = DialogItemModel.Player(),
    val isTypeMenuExpanded: Boolean = false,
    val isAdditionalMenuExpanded: Boolean = false
) {
    val activeItem: DialogItemModel
        get() = when (dialogType) {
            DialogType.Character -> characterDialog
            DialogType.Image -> imageDialog
            DialogType.Player -> playerDialog
        }
}

class DialogEditorViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DialogEditorUiState())
    val uiState: StateFlow<DialogEditorUiState> = _uiState.asStateFlow()

    fun loadItemForEdit(item: DialogItemModel?) {
        if (item == null) {
            _uiState.value = DialogEditorUiState()
            return
        }
        _uiState.value = when (item) {
            is DialogItemModel.Character -> DialogEditorUiState(
                editingItemId = item.id,
                dialogType = DialogType.Character,
                characterDialog = item
            )
            is DialogItemModel.Image -> DialogEditorUiState(
                editingItemId = item.id,
                dialogType = DialogType.Image,
                imageDialog = item
            )
            is DialogItemModel.Player -> DialogEditorUiState(
                editingItemId = item.id,
                dialogType = DialogType.Player,
                playerDialog = item
            )
        }
    }

    fun setTypeMenuExpanded(expanded: Boolean) {
        _uiState.update { it.copy(isTypeMenuExpanded = expanded) }
    }

    fun setAdditionalMenuExpanded(expanded: Boolean) {
        _uiState.update { it.copy(isAdditionalMenuExpanded = expanded) }
    }

    fun changeDialogType(type: DialogType) {
        _uiState.update {
            it.copy(
                dialogType = type,
                isTypeMenuExpanded = false,
                isAdditionalMenuExpanded = false
            )
        }
    }

    fun updateCharacterDialog(updated: DialogItemModel.Character) {
        _uiState.update { it.copy(characterDialog = updated) }
    }

    fun updateImageDialog(updated: DialogItemModel.Image) {
        _uiState.update { it.copy(imageDialog = updated) }
    }

    fun updatePlayerDialog(updated: DialogItemModel.Player) {
        _uiState.update { it.copy(playerDialog = updated) }
    }

    fun addAdditionalField(key: String) {
        _uiState.update { state ->
            val updatedItem = when (state.dialogType) {
                DialogType.Character -> state.characterDialog.copy(
                    additionalFields = state.characterDialog.additionalFields + AdditionalFieldItem(
                        key = key
                    )
                )
                DialogType.Image -> state.imageDialog.copy(
                    additionalFields = state.imageDialog.additionalFields + AdditionalFieldItem(key = key)
                )
                DialogType.Player -> state.playerDialog.copy(
                    additionalFields = state.playerDialog.additionalFields + AdditionalFieldItem(key = key)
                )
            }
            state.copy(
                isAdditionalMenuExpanded = false,
                characterDialog = if (updatedItem is DialogItemModel.Character) updatedItem else state.characterDialog,
                imageDialog = if (updatedItem is DialogItemModel.Image) updatedItem else state.imageDialog,
                playerDialog = if (updatedItem is DialogItemModel.Player) updatedItem else state.playerDialog
            )
        }
    }

    fun updateAdditionalFieldValue(fieldId: String, value: String) {
        _uiState.update { state ->
            val current = state.activeItem
            val updatedFields = current.additionalFields.map { field ->
                if (field.id == fieldId) field.copy(value = value) else field
            }
            val updatedItem = current.withAdditionalFields(updatedFields)
            state.copy(
                characterDialog = if (updatedItem is DialogItemModel.Character) updatedItem else state.characterDialog,
                imageDialog = if (updatedItem is DialogItemModel.Image) updatedItem else state.imageDialog,
                playerDialog = if (updatedItem is DialogItemModel.Player) updatedItem else state.playerDialog
            )
        }
    }

    fun removeAdditionalField(fieldId: String) {
        _uiState.update { state ->
            val current = state.activeItem
            val updatedFields = current.additionalFields.filterNot { it.id == fieldId }
            val updatedItem = current.withAdditionalFields(updatedFields)
            state.copy(
                characterDialog = if (updatedItem is DialogItemModel.Character) updatedItem else state.characterDialog,
                imageDialog = if (updatedItem is DialogItemModel.Image) updatedItem else state.imageDialog,
                playerDialog = if (updatedItem is DialogItemModel.Player) updatedItem else state.playerDialog
            )
        }
    }
}