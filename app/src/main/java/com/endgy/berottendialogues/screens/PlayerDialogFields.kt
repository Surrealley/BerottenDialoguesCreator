package com.endgy.berottendialogues.screens

import androidx.compose.runtime.Composable
import com.endgy.berottendialogues.data.DialogItemModel

@Composable
fun PlayerDialogFields(
    state: DialogItemModel.Player,
    onChange: (DialogItemModel.Player) -> Unit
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
            value = state.playerEmotion,
            onValueChange = { onChange(state.copy(playerEmotion = it)) },
            placeHolder = "Player Emotion"
        )
    }
}