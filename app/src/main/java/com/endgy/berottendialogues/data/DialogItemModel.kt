import androidx.compose.runtime.Immutable
import com.endgy.berottendialogues.data.AdditionalFieldItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
sealed class DialogItemModel(
    open val id: String,
    open val text: String,
    open val speed: String,
    open val character: String,
    open val additionalFields: List<AdditionalFieldItem>
) {
    abstract fun withAdditionalFields(fields: List<AdditionalFieldItem>): DialogItemModel
    @Serializable
    @SerialName("character")
    data class Character(
        override val id: String = UUID.randomUUID().toString(),
        override val text: String = "",
        override val speed: String = "1.0",
        override val character: String = "",
        val title: String = "",
        val icon: String = "",
        val playerEmotion: String = "",
        override val additionalFields: List<AdditionalFieldItem> = emptyList()
    ) : DialogItemModel(id, text, speed, character, additionalFields) {
        override fun withAdditionalFields(fields: List<AdditionalFieldItem>) =
            copy(additionalFields = fields)
    }
    @Serializable
    @SerialName("image")
    data class Image(
        override val id: String = UUID.randomUUID().toString(),
        override val text: String = "",
        override val speed: String = "1.0",
        override val character: String = "",
        val imageId: String = "",
        override val additionalFields: List<AdditionalFieldItem> = emptyList()
    ) : DialogItemModel(id, text, speed, character, additionalFields) {
        override fun withAdditionalFields(fields: List<AdditionalFieldItem>) =
            copy(additionalFields = fields)
    }
    @Serializable
    @SerialName("player")
    data class Player(
        override val id: String = UUID.randomUUID().toString(),
        override val text: String = "",
        override val speed: String = "1.0",
        override val character: String = "",
        val playerEmotion: String = "",
        override val additionalFields: List<AdditionalFieldItem> = emptyList()
    ) : DialogItemModel(id, text, speed, character, additionalFields) {
        override fun withAdditionalFields(fields: List<AdditionalFieldItem>) =
            copy(additionalFields = fields)
    }
}