package com.endgy.berottendialogues.screens

import androidx.compose.runtime.Composable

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
        speed = state.speed,
        onSpeedChange = { onChange(state.copy(speed = it)) }
    ) {
        CustomTextField(
            value = state.playerEmotion,
            onValueChange = { onChange(state.copy(playerEmotion = it)) },
            placeHolder = "Player Emotion"
        )
    }
}