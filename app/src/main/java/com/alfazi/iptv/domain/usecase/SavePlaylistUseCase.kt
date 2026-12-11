package com.alfazi.iptv.domain.usecase

import com.alfazi.iptv.domain.repository.PlaylistRepository
import javax.inject.Inject

class SavePlaylistUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    suspend operator fun invoke(name: String, url: String): Result<Long> {
        val trimmedName = name.trim()
        val trimmedUrl = url.trim()
        if (trimmedName.isEmpty()) {
            return Result.failure(IllegalArgumentException("يرجى إدخال اسم قائمة التشغيل"))
        }
        if (trimmedUrl.isEmpty() || (!trimmedUrl.startsWith("http://") && !trimmedUrl.startsWith("https://"))) {
            return Result.failure(IllegalArgumentException("يرجى إدخال رابط M3U صحيح يبدأ بـ http:// أو https://"))
        }
        return repository.savePlaylist(trimmedName, trimmedUrl)
    }
}
