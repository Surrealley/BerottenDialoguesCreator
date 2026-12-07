package com.endgy.berottendialogues.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DialogFileActionsBar(
    onExportUriSelected: (Uri) -> Unit,
    onImportUriSelected: (Uri) -> Unit,
    statusMessage: String?,
    modifier: Modifier = Modifier
) {
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportUriSelected(uri)
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportUriSelected(uri)
    }

    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { createDocumentLauncher.launch("quest_dialog.json") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Сохранить JSON")
            }
            OutlinedButton(
                onClick = { openDocumentLauncher.launch(arrayOf("application/json", "text/*")) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Загрузить JSON")
            }
        }
        if (statusMessage != null) {
            Text(
                text = statusMessage,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}