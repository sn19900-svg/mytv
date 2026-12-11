package com.alfazi.iptv.core.util

data class ParsedChannel(
    val name: String,
    val streamUrl: String,
    val groupTitle: String = "",
    val logoUrl: String = ""
)

object M3uParser {

    private val logoRegex = Regex("""tvg-logo="([^"]*)"""", RegexOption.IGNORE_CASE)
    private val groupRegex = Regex("""group-title="([^"]*)"""", RegexOption.IGNORE_CASE)

    fun parse(content: String): List<ParsedChannel> {
        val channels = mutableListOf<ParsedChannel>()
        var pendingName: String? = null
        var pendingGroup = ""
        var pendingLogo = ""

        content.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { line ->
                if (line.startsWith("#EXTINF:", ignoreCase = true)) {
                    val infoPart = line.substringAfter(":", "")
                    val commaIndex = infoPart.lastIndexOf(',')
                    val metaPart = if (commaIndex >= 0) infoPart.substring(0, commaIndex) else infoPart
                    val rawTitle = if (commaIndex >= 0) infoPart.substring(commaIndex + 1).trim() else ""

                    pendingLogo = logoRegex.find(metaPart)?.groupValues?.getOrNull(1)?.trim().orEmpty()
                    pendingGroup = groupRegex.find(metaPart)?.groupValues?.getOrNull(1)?.trim().orEmpty()
                    pendingName = rawTitle.ifEmpty { "قناة بدون اسم" }
                } else if (!line.startsWith("#")) {
                    if (line.startsWith("http://", ignoreCase = true) ||
                        line.startsWith("https://", ignoreCase = true) ||
                        line.startsWith("rtmp://", ignoreCase = true) ||
                        line.startsWith("rtsp://", ignoreCase = true)
                    ) {
                        val name = pendingName ?: line.substringAfterLast('/').ifEmpty { "قناة بث مباشر" }
                        channels.add(
                            ParsedChannel(
                                name = name,
                                streamUrl = line,
                                groupTitle = pendingGroup,
                                logoUrl = pendingLogo
                            )
                        )
                        pendingName = null
                        pendingGroup = ""
                        pendingLogo = ""
                    }
                }
            }

        return channels
    }
}
