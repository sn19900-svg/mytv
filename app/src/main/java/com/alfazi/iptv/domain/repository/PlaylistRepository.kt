package com.alfazi.iptv.domain.repository

import com.alfazi.iptv.domain.model.Channel
import com.alfazi.iptv.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    fun getPlaylists(): Flow<List<Playlist>>
    fun getChannelsByPlaylist(playlistId: Long): Flow<List<Channel>>
    suspend fun savePlaylist(name: String, url: String): Result<Long>
    suspend fun deletePlaylist(playlistId: Long): Result<Unit>
    suspend fun toggleFavorite(channelId: Long, isFavorite: Boolean): Result<Unit>
}
