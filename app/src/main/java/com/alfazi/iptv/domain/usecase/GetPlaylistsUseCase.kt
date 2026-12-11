package com.alfazi.iptv.domain.usecase

import com.alfazi.iptv.domain.model.Playlist
import com.alfazi.iptv.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPlaylistsUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    operator fun invoke(): Flow<List<Playlist>> = repository.getPlaylists()
}
