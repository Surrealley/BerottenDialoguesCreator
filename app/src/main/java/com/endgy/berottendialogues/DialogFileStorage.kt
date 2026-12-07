import android.content.Context
import android.net.Uri
import com.endgy.berottendialogues.data.DialogFileWrapper
import com.endgy.berottendialogues.data.DialogItemModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class DialogFileStorage(private val context: Context) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        classDiscriminator = "type"
    }

    suspend fun saveDialogsToUri(uri: Uri, dialogs: List<DialogItemModel>) =
        withContext(Dispatchers.IO) {
            val payload = DialogFileWrapper(dialogs = dialogs)
            val jsonString = json.encodeToString(payload)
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

            json.decodeFromString<DialogFileWrapper>(jsonString).dialogs
        }
}