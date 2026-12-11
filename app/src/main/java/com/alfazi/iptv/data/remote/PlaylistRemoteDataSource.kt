package com.alfazi.iptv.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import javax.inject.Inject

class PlaylistRemoteDataSource @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    suspend fun fetchPlaylistContent(url: String): String = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Telfazy-IPTV/1.0")
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("فشل تحميل القائمة (رمز الحالة: ${response.code})")
            }
            response.body?.string() ?: throw IOException("محتوى قائمة التشغيل فارغ")
        }
    }
}
