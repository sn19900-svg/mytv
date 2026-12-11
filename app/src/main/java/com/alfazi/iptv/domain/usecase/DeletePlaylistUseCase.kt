package com.alfazi.iptv.domain.usecase

import com.alfazi.iptv.domain.repository.PlaylistRepository
import javax.inject.Inject

class DeletePlaylistUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    suspend operator fun invoke(playlistId: Long): Result<Unit> =
        repository.deletePlaylist(playlistId)
}
