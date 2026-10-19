package com.example.data

import com.example.model.ChannelItem
import java.io.BufferedReader
import java.io.StringReader

object M3uParser {
    fun parse(content: String, defaultGroup: String = "General"): List<ChannelItem> {
        val channels = mutableListOf<ChannelItem>()
        val reader = BufferedReader(StringReader(content))
        var line: String? = reader.readLine()

        var currentName = ""
        var currentGroup = defaultGroup
        var currentLogo: String? = null
        var currentId = ""

        var index = 1
        while (line != null) {
            val trimmed = line.trim()
            if (trimmed.startsWith("#EXTINF:", ignoreCase = true)) {
                // Parse attributes: tvg-id="...", tvg-name="...", tvg-logo="...", group-title="..."
                currentGroup = extractAttribute(trimmed, "group-title") ?: defaultGroup
                currentLogo = extractAttribute(trimmed, "tvg-logo")
                val tvgId = extractAttribute(trimmed, "tvg-id")
                
                // Channel name is after the last comma
                val commaIndex = trimmed.lastIndexOf(',')
                currentName = if (commaIndex != -1 && commaIndex + 1 < trimmed.length) {
                    trimmed.substring(commaIndex + 1).trim()
                } else {
                    extractAttribute(trimmed, "tvg-name") ?: "Channel $index"
                }

                currentId = tvgId?.takeIf { it.isNotBlank() } ?: "ch_${index}"
            } else if (trimmed.isNotBlank() && !trimmed.startsWith("#")) {
                // This is a stream URL line
                if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("rtmp://")) {
                    val channel = ChannelItem(
                        id = currentId.ifBlank { "ch_${index}" },
                        name = currentName.ifBlank { "Channel $index" },
                        group = currentGroup.ifBlank { defaultGroup },
                        logoUrl = currentLogo,
                        streamUrl = trimmed
                    )
                    channels.add(channel)
                    index++
                    // Reset transient fields
                    currentName = ""
                    currentGroup = defaultGroup
                    currentLogo = null
                    currentId = ""
                }
            }
            line = reader.readLine()
        }
        return channels
    }

    private fun extractAttribute(line: String, attrName: String): String? {
        val patterns = listOf(
            """$attrName="([^"]*)"""".toRegex(RegexOption.IGNORE_CASE),
            """$attrName='([^']*)'""".toRegex(RegexOption.IGNORE_CASE),
            """$attrName=([^\s,]+)""".toRegex(RegexOption.IGNORE_CASE)
        )
        for (pattern in patterns) {
            val match = pattern.find(line)
            if (match != null) {
                return match.groupValues[1]
            }
        }
        return null
    }
}
