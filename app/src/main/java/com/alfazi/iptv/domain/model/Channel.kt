package com.alfazi.iptv.domain.model

data class Channel(
    val id: Long = 0,
    val playlistId: Long,
    val name: String,
    val streamUrl: String,
    val groupTitle: String = "",
    val logoUrl: String = "",
    val isFavorite: Boolean = false
)
