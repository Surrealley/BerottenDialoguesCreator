package com.endgy.berottendialogues.screens

import androidx.compose.runtime.Composable
import com.endgy.berottendialogues.data.DialogItemModel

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
        speed = state.speed.toString(),
        onSpeedChange = { onChange(state.copy(speed = it.toFloat())) }
    ) {
        CustomTextField(
            value = state.image,
            onValueChange = { onChange(state.copy(image = it)) },
            placeHolder = "Image ID"
        )
    }
}