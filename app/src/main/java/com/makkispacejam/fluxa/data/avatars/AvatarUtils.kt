@file:Suppress("SuppressedCancellationException")

package com.makkispacejam.fluxa.data.avatars

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.channel.ChannelInfo

object AvatarUtils {

    private val SIZE_PARAM_REGEX = Regex("=s\\d+")
    private val WIDTH_HEIGHT_REGEX = Regex("=w\\d+-h\\d+")

    fun optimizeAvatarUrl(url: String?, targetPx: Int = 192): String? {
        if (url.isNullOrBlank()) return null
        val normalized = if (url.startsWith("//")) "https:$url" else url
        val isYoutubeHost = normalized.contains("ytimg.com") ||
            normalized.contains("googleusercontent.com") ||
            normalized.contains("ggpht.com")
        if (!isYoutubeHost) return normalized
        val size = targetPx.coerceIn(48, 256)
        val resized = normalized
            .replace(SIZE_PARAM_REGEX, "=s$size")
            .replace(WIDTH_HEIGHT_REGEX, "=s$size")
        return if (resized == normalized && !normalized.contains("=s")) "$normalized=s$size" else resized
    }

    suspend fun fetchChannelAvatar(channelId: String?): String? = withContext(Dispatchers.IO) {
        if (channelId.isNullOrEmpty()) return@withContext null

        val channelUrl = when {
            channelId.startsWith("http") -> channelId
            channelId.startsWith("@") -> "https://www.youtube.com/$channelId"
            else -> "https://www.youtube.com/channel/$channelId"
        }

        try {
            val info = ChannelInfo.getInfo(ServiceList.YouTube, channelUrl)
            info.avatars.firstOrNull()?.url
        } catch (e: Exception) {
            Log.e("FluxaAvatars", "Error fetching avatar via ChannelInfo for $channelId: ${e.message}")
            null
        }
    }
}
