package com.endgy.berottendialogues

import DialogItemModel
import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class DialogFileStorage(private val context: Context) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun saveDialogsToUri(uri: Uri, dialogs: List<DialogItemModel>) =
        withContext(Dispatchers.IO) {
            val jsonString = json.encodeToString(dialogs)
            context.contentResolver.openOutputStream(uri, "wt")?.use { outputStream ->
                outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->
                    writer.write(jsonString)
                }
            } ?: error("Не удалось открыть поток для записи файла")
        }

    suspend fun loadDialogsFromUri(uri: Uri): List<DialogItemModel> =
        withContext(Dispatchers.IO) {
            val jsonString = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                    reader.readText()
                }
            } ?: error("Не удалось открыть файл для чтения")

            json.decodeFromString<List<DialogItemModel>>(jsonString)
        }
}