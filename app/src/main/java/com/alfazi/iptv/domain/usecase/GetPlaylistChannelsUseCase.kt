package com.alfazi.iptv.domain.usecase

import com.alfazi.iptv.domain.model.Channel
import com.alfazi.iptv.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPlaylistChannelsUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    operator fun invoke(playlistId: Long): Flow<List<Channel>> =
        repository.getChannelsByPlaylist(playlistId)
}
