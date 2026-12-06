package com.endgy.berottendialogues.screens

import DialogItemModel
import android.app.Dialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.endgy.berottendialogues.data.AdditionalCharacterData
import com.endgy.berottendialogues.data.AdditionalImageData
import com.endgy.berottendialogues.data.AdditionalPlayerData
import com.endgy.berottendialogues.data.DialogType
import com.endgy.berottendialogues.viewmodels.DialogEditorViewModel

@Composable
fun DialogScreen(
    viewModel: DialogEditorViewModel,
    onSave: (DialogItemModel) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (uiState.editingItemId == null) "Новая реплика" else "Редактирование",
                style = MaterialTheme.typography.titleLarge
            )
            Row {
                OutlinedButton(onClick = onCancel) {
                    Text("Отмена")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { onSave(uiState.activeItem) }) {
                    Text("Сохранить")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box {
            Button(onClick = { viewModel.setTypeMenuExpanded(!uiState.isTypeMenuExpanded) }) {
                Text("Тип диалога: ${uiState.dialogType.name}")
            }
            DropdownMenu(
                expanded = uiState.isTypeMenuExpanded,
                onDismissRequest = { viewModel.setTypeMenuExpanded(false) }
            ) {
                DialogType.entries.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item.name) },
                        onClick = { viewModel.changeDialogType(item) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (uiState.dialogType) {
            DialogType.Character -> {
                CharacterDialogFields(
                    state = uiState.characterDialog,
                    onChange = viewModel::updateCharacterDialog
                )
            }
            DialogType.Image -> {
                ImageDialogFields(
                    state = uiState.imageDialog,
                    onChange = viewModel::updateImageDialog
                )
            }
            DialogType.Player -> {
                PlayerDialogFields(
                    state = uiState.playerDialog,
                    onChange = viewModel::updatePlayerDialog
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box {
            Button(
                onClick = {
                    viewModel.setAdditionalMenuExpanded(!uiState.isAdditionalMenuExpanded)
                }
            ) {
                Text("Additional Information")
            }
            DropdownMenu(
                expanded = uiState.isAdditionalMenuExpanded,
                onDismissRequest = { viewModel.setAdditionalMenuExpanded(false) }
            ) {
                val keys: List<String> = when (uiState.dialogType) {
                    DialogType.Character -> AdditionalCharacterData.entries.map { it.name }
                    DialogType.Image -> AdditionalImageData.entries.map { it.name }
                    DialogType.Player -> AdditionalPlayerData.entries.map { it.name }
                }

                keys.forEach { keyName ->
                    DropdownMenuItem(
                        text = { Text(keyName) },
                        onClick = { viewModel.addAdditionalField(keyName) }
                    )
                }
            }
        }

        val additionalFields = uiState.activeItem.additionalFields
        if (additionalFields.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 25.dp, top = 12.dp, bottom = 24.dp)
                    .drawBehind {
                        drawLine(
                            color = Color.Black,
                            start = Offset(-10f, 0f),
                            end = Offset(-10f, size.height),
                            strokeWidth = 5f
                        )
                    }
            ) {
                additionalFields.forEach { field ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${field.key}:",
                            modifier = Modifier.width(130.dp)
                        )
                        OutlinedTextField(
                            value = field.value,
                            onValueChange = { newVal ->
                                viewModel.updateAdditionalFieldValue(field.id, newVal)
                            },
                            placeholder = { Text("Value") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { viewModel.removeAdditionalField(field.id) }) {
                            Text("✕")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeHolder: String
) {
    OutlinedTextField(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeHolder) }
    )
}