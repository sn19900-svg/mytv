package com.alfazi.iptv.domain.usecase

import com.alfazi.iptv.domain.repository.PlaylistRepository
import javax.inject.Inject

class ToggleFavoriteChannelUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    suspend operator fun invoke(channelId: Long, isFavorite: Boolean): Result<Unit> =
        repository.toggleFavorite(channelId, isFavorite)
}
