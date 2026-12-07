package com.endgy.berottendialogues.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.endgy.berottendialogues.data.DialogItemModel
import com.endgy.berottendialogues.viewmodels.DialogEditorViewModel
import com.endgy.berottendialogues.viewmodels.DialogListViewModel

@Composable
fun DialogListScreen(
    viewModel: DialogListViewModel,
    onAddClick: () -> Unit,
    onEditClick: (DialogItemModel) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.exportToJson(uri)
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importFromJson(uri)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { createDocumentLauncher.launch("quest_dialog.json") },
                        enabled = !uiState.isBusy,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Сохранить JSON")
                    }
                    OutlinedButton(
                        onClick = { openDocumentLauncher.launch(arrayOf("application/json", "text/*")) },
                        enabled = !uiState.isBusy,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Загрузить JSON")
                    }
                }
                if (uiState.statusMessage != null) {
                    Text(
                        text = uiState.statusMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Text("+")
            }
        }
    ) { innerPadding ->
        if (uiState.dialogs.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Реплик пока нет", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Нажмите «+», чтобы создать первую реплику диалога")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(uiState.dialogs, key = { _, item -> item.id }) { index, item ->
                    val typeLabel = when (item) {
                        is DialogItemModel.Character -> "Character"
                        is DialogItemModel.Image -> "Image"
                        is DialogItemModel.Player -> "Player"
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEditClick(item) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${index + 1} • $typeLabel",
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                TextButton(onClick = { viewModel.deleteDialog(item.id) }) {
                                    Text("Удалить")
                                }
                            }
                            if (item.character.isNotBlank()) {
                                Text(
                                    text = "Персонаж: ${item.character}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Text(
                                text = item.text.ifBlank { "(пустой текст)" },
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            if (item.additionalFields.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Доп. поля: ${item.additionalFields.joinToString { "${it.key}=${it.value}" }}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun DialogFlowRoot(
    listViewModel: DialogListViewModel = viewModel(),
    editorViewModel: DialogEditorViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    var isEditingScreen by remember { mutableStateOf(false) }

    if (isEditingScreen) {
        DialogScreen(
            viewModel = editorViewModel,
            onSave = { savedItem ->
                listViewModel.saveDialog(savedItem)
                isEditingScreen = false
            },
            onCancel = { isEditingScreen = false },
            modifier = modifier
        )
    } else {
        DialogListScreen(
            viewModel = listViewModel,
            onAddClick = {
                editorViewModel.loadItemForEdit(null)
                isEditingScreen = true
            },
            onEditClick = { item ->
                editorViewModel.loadItemForEdit(item)
                isEditingScreen = true
            },
            modifier = modifier
        )
    }
}