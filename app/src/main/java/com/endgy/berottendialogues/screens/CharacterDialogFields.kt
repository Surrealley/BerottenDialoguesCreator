package com.endgy.berottendialogues.screens

import androidx.compose.runtime.Composable
import com.endgy.berottendialogues.data.DialogItemModel

@Composable
fun CharacterDialogFields(
    state: DialogItemModel.Character,
    onChange: (DialogItemModel.Character) -> Unit
) {
    CommonDialogFields(
        character = state.character,
        onCharacterChange = { onChange(state.copy(character = it)) },
        text = state.text,
        onTextChange = { onChange(state.copy(text = it)) },
        speed = state.speed.toString(),
        onSpeedChange = { onChange(state.copy(speed = it.toFloat())) }
    ) {
        CustomTextField(
            value = state.title,
            onValueChange = { onChange(state.copy(title = it)) },
            placeHolder = "Title"
        )
        CustomTextField(
            value = state.icon,
            onValueChange = { onChange(state.copy(icon = it)) },
            placeHolder = "Icon"
        )
        CustomTextField(
            value = state.playerEmotion,
            onValueChange = { onChange(state.copy(playerEmotion = it)) },
            placeHolder = "Player Emotion"
        )
    }
}