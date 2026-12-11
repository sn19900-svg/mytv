package com.alfazi.iptv.data.repository

import com.alfazi.iptv.core.util.M3uParser
import com.alfazi.iptv.data.local.ChannelEntity
import com.alfazi.iptv.data.local.PlaylistDao
import com.alfazi.iptv.data.local.PlaylistEntity
import com.alfazi.iptv.data.remote.PlaylistRemoteDataSource
import com.alfazi.iptv.domain.model.Channel
import com.alfazi.iptv.domain.model.Playlist
import com.alfazi.iptv.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PlaylistRepositoryImpl @Inject constructor(
    private val playlistDao: PlaylistDao,
    private val remoteDataSource: PlaylistRemoteDataSource
) : PlaylistRepository {

    override fun getPlaylists(): Flow<List<Playlist>> {
        return playlistDao.observePlaylistsWithChannels().map { items ->
            items.map { item ->
                Playlist(
                    id = item.playlist.id,
                    name = item.playlist.name,
                    url = item.playlist.url,
                    channelCount = item.channels.size
                )
            }
        }
    }

    override fun getChannelsByPlaylist(playlistId: Long): Flow<List<Channel>> {
        return playlistDao.observeChannelsByPlaylist(playlistId).map { entities ->
            entities.map { entity -> entity.toDomain() }
        }
    }

    override suspend fun savePlaylist(name: String, url: String): Result<Long> {
        return runCatching {
            val content = remoteDataSource.fetchPlaylistContent(url)
            val parsedChannels = M3uParser.parse(content)
            require(parsedChannels.isNotEmpty()) {
                "لم يتم العثور على أي قنوات صالحة داخل ملف M3U"
            }

            val channelEntities = parsedChannels.map { parsed ->
                ChannelEntity(
                    playlistId = 0,
                    name = parsed.name,
                    streamUrl = parsed.streamUrl,
                    groupTitle = parsed.groupTitle,
                    logoUrl = parsed.logoUrl,
                    isFavorite = false
                )
            }

            playlistDao.insertPlaylistWithChannels(
                playlist = PlaylistEntity(name = name, url = url),
                channels = channelEntities
            )
        }
    }

    override suspend fun deletePlaylist(playlistId: Long): Result<Unit> {
        return runCatching {
            playlistDao.deletePlaylistById(playlistId)
        }
    }

    override suspend fun toggleFavorite(channelId: Long, isFavorite: Boolean): Result<Unit> {
        return runCatching {
            playlistDao.updateFavorite(channelId = channelId, isFavorite = isFavorite)
        }
    }

    private fun ChannelEntity.toDomain(): Channel = Channel(
        id = id,
        playlistId = playlistId,
        name = name,
        streamUrl = streamUrl,
        groupTitle = groupTitle,
        logoUrl = logoUrl,
        isFavorite = isFavorite
    )
}
