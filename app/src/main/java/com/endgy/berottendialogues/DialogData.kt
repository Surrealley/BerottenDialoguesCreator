package com.endgy.berottendialogues

data class DialogData(
    val characterData: CharacterData?,
    val text: String = "",
    val speed: Float = 1f,
    val playerEmotion: String = "",
    val icon: String
)


data class CharacterData(
    val emotions: Array<String>,
    val title: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as CharacterData

        if (!emotions.contentEquals(other.emotions)) return false
        if (title != other.title) return false

        return true
    }

    override fun hashCode(): Int {
        var result = emotions.contentHashCode()
        result = 31 * result + title.hashCode()
        return result
    }
}
