package com.morhpanel.nekowall.data.models

data class UserCollection(
    val id: String,
    val name: String,
    val wallpaperIds: List<String> = emptyList(),
    val createdAtEpochMillis: Long = System.currentTimeMillis()
)
