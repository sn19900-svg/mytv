package com.alfazi.iptv.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

    @Transaction
    @Query("SELECT * FROM playlists ORDER BY id DESC")
    fun observePlaylistsWithChannels(): Flow<List<PlaylistWithChannels>>

    @Query("SELECT * FROM channels WHERE playlistId = :playlistId ORDER BY id ASC")
    fun observeChannelsByPlaylist(playlistId: Long): Flow<List<ChannelEntity>>

    @Query("UPDATE channels SET isFavorite = :isFavorite WHERE id = :channelId")
    suspend fun updateFavorite(channelId: Long, isFavorite: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<ChannelEntity>)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylistById(playlistId: Long)

    @Transaction
    suspend fun insertPlaylistWithChannels(
        playlist: PlaylistEntity,
        channels: List<ChannelEntity>
    ): Long {
        val playlistId = insertPlaylist(playlist)
        val entities = channels.map { it.copy(playlistId = playlistId) }
        insertChannels(entities)
        return playlistId
    }
}
