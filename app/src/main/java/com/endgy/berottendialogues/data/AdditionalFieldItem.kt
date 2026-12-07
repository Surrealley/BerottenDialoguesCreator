package com.endgy.berottendialogues.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import java.util.UUID
@Serializable
data class AdditionalFieldItem(
    @Transient val id: String = UUID.randomUUID().toString(),
    val key: String,
    val value: String = ""
)