package com.endgy.berottendialogues.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable

@Composable
public fun CommonDialogFields(
    character: String,
    onCharacterChange: (String) -> Unit,
    text: String,
    onTextChange: (String) -> Unit,
    speed: String,
    onSpeedChange: (String) -> Unit,
    additionalContent: @Composable ColumnScope.() -> Unit = {}
) {
    Column {
        CustomTextField(value = character, onValueChange = onCharacterChange, placeHolder = "Character")
        CustomTextField(value = text, onValueChange = onTextChange, placeHolder = "Text")
        CustomTextField(value = speed, onValueChange = onSpeedChange, placeHolder = "Speed")
        additionalContent()
    }
}