package com.endgy.berottendialogues

import DialogFileStorage
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.endgy.berottendialogues.screens.DialogFlowRoot
import com.endgy.berottendialogues.ui.theme.BeRottenDialoguesTheme
import com.endgy.berottendialogues.viewmodels.DialogEditorViewModel
import com.endgy.berottendialogues.viewmodels.DialogListViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BeRottenDialoguesTheme {
                val context = LocalContext.current.applicationContext
                val fileStorage = remember(context) { DialogFileStorage(context) }

                val listViewModel: DialogListViewModel = viewModel(
                    factory = remember(fileStorage) {
                        object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return DialogListViewModel(fileStorage) as T
                            }
                        }
                    }
                )
                val editorViewModel: DialogEditorViewModel = viewModel()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DialogFlowRoot(
                        listViewModel = listViewModel,
                        editorViewModel = editorViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}