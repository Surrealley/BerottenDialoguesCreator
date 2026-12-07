package com.endgy.berottendialogues.data

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull
import java.util.UUID

@Serializable
data class DialogFileWrapper(
    val dialogs: List<DialogItemModel>
)

/**
 * Сериализует List<AdditionalFieldItem> в JSON-объект {"k": v} и читает обратно.
 * При отсутствии поля в JSON (например, у "image") возвращает пустой список.
 */
object AdditionalFieldsAsJsonObjectSerializer : KSerializer<List<AdditionalFieldItem>> {
    override val descriptor: SerialDescriptor = JsonObject.serializer().descriptor
    override fun deserialize(decoder: Decoder): List<AdditionalFieldItem> {
        val jsonDecoder = decoder as? JsonDecoder
            ?: error("Поддерживается только JSON-декодировщик")

        val element = jsonDecoder.decodeJsonElement()
        val jsonObj = element as? JsonObject ?: return emptyList()

        return jsonObj.map { [key, jsonVal] ->
            AdditionalFieldItem(
                key = key,
                value = jsonElementToDisplayString(jsonVal)
            )
        }
    }
    private fun jsonElementToDisplayString(element: JsonElement): String = when (element) {
        is JsonNull -> ""
        is JsonPrimitive -> element.contentOrNull
            ?: element.booleanOrNull?.toString()
            ?: element.longOrNull?.toString()
            ?: element.doubleOrNull?.toString()
            ?: element.toString()
        is JsonObject, is JsonArray -> element.toString()
    }
    override fun serialize(encoder: Encoder, value: List<AdditionalFieldItem>) {
        val jsonEncoder = encoder as? JsonEncoder
            ?: error("Поддерживается только JSON-кодировщик")

        val obj = buildJsonObject {
            for (item in value) {
                if (item.key.isBlank()) continue
                put(item.key, stringToJsonPrimitive(item.value))
            }
        }
        jsonEncoder.encodeJsonElement(obj)
    }

    private fun stringToJsonPrimitive(raw: String): JsonPrimitive {
        val trimmed = raw.trim()
        trimmed.toBooleanStrictOrNull()?.let { return JsonPrimitive(it) }
        trimmed.toLongOrNull()?.let { return JsonPrimitive(it) }
        trimmed.toDoubleOrNull()?.let { return JsonPrimitive(it) }
        return JsonPrimitive(raw)
    }

}

@Serializable
sealed interface DialogItemModel {
    val id: String
    val text: String
    val speed: Float
    val character: String
    val additionalFields: List<AdditionalFieldItem>

    fun withAdditionalFields(fields: List<AdditionalFieldItem>): DialogItemModel

    @Serializable
    @SerialName("character")
    data class Character(
        @Transient override val id: String = UUID.randomUUID().toString(),
        val title: String = "",
        override val text: String = "",
        val icon: String = "",
        override val character: String = "",
        val playerEmotion: String = "",
        override val speed: Float = 0.05f,
        @Serializable(with = AdditionalFieldsAsJsonObjectSerializer::class)
        @SerialName("additional")
        override val additionalFields: List<AdditionalFieldItem> = emptyList()
    ) : DialogItemModel {
        override fun withAdditionalFields(fields: List<AdditionalFieldItem>) =
            copy(additionalFields = fields)
    }

    @Serializable
    @SerialName("image")
    data class Image(
        @Transient override val id: String = UUID.randomUUID().toString(),
        override val text: String = "",
        override val character: String = "",
        override val speed: Float = 0.05f,
        val image: String = "",
        @Serializable(with = AdditionalFieldsAsJsonObjectSerializer::class)
        @SerialName("additional")
        override val additionalFields: List<AdditionalFieldItem> = emptyList()
    ) : DialogItemModel {
        override fun withAdditionalFields(fields: List<AdditionalFieldItem>) =
            copy(additionalFields = fields)
    }

    @Serializable
    @SerialName("player")
    data class Player(
        @Transient override val id: String = UUID.randomUUID().toString(),
        override val text: String = "",
        override val character: String = "",
        val playerEmotion: String = "",
        override val speed: Float = 0.05f,
        @Serializable(with = AdditionalFieldsAsJsonObjectSerializer::class)
        @SerialName("additional")
        override val additionalFields: List<AdditionalFieldItem> = emptyList()
    ) : DialogItemModel {
        override fun withAdditionalFields(fields: List<AdditionalFieldItem>) =
            copy(additionalFields = fields)
    }
}