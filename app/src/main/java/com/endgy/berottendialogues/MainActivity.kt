package com.endgy.berottendialogues

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.endgy.berottendialogues.screens.DialogScreen
import com.endgy.berottendialogues.ui.theme.BeRottenDialoguesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BeRottenDialoguesTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    Box(Modifier.padding(innerPadding)) {
                    }
//                    val viewModel: DialogViewModel = viewModel()
//                    val context = LocalContext.current
//
//                    val saveLauncher = rememberLauncherForActivityResult(
//                        ActivityResultContracts.CreateDocument("application/json")
//                    ) { uri ->
//                        if (uri != null) {
//                            saveJsonToUri(context, uri, viewModel.toJson())
//                        }
//                    }
//
//                    val loadLauncher = rememberLauncherForActivityResult(
//                        ActivityResultContracts.OpenDocument()
//                    ) { uri ->
//                        if (uri != null) {
//                            val json = loadJsonFromUri(context, uri)
//                            viewModel.loadFromJson(json)
//                        }
//                    }
//
//                    DialogEditorScreen(
//                        modifier = Modifier.padding(innerPadding),
//                        viewModel = viewModel,
//                        onSaveJsonRequested = { saveLauncher.launch("dialogs.json") },
//                        onLoadJsonRequested = { loadLauncher.launch(arrayOf("application/json")) }
//                    )

                }
            }
        }
    }
    fun saveJsonToUri(context: Context, uri: Uri, json: String) {
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(json.toByteArray())
        }
    }

    fun loadJsonFromUri(context: Context, uri: Uri): String {
        context.contentResolver.openInputStream(uri)?.use { input ->
            return input.bufferedReader().readText()
        }
        return ""
    }

}
