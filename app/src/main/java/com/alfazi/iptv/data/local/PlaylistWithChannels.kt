package com.alfazi.iptv.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class PlaylistWithChannels(
    @Embedded val playlist: PlaylistEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "playlistId"
    )
    val channels: List<ChannelEntity>
)
