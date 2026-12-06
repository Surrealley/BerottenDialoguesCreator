package com.endgy.berottendialogues.screens

import androidx.compose.runtime.Composable

@Composable
fun ImageDialogFields(
    state: DialogItemModel.Image,
    onChange: (DialogItemModel.Image) -> Unit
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
            value = state.imageId,
            onValueChange = { onChange(state.copy(imageId = it)) },
            placeHolder = "Image ID"
        )
    }
}