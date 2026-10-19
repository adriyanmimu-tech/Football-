package com.example.model

enum class SportType(val displayName: String, val count: Int) {
    ALL("All", 46),
    CRICKET("Cricket", 6),
    FOOTBALL("Football", 23),
    COMBAT("Combat", 5),
    BASKETBALL("Basketball", 1),
    MOTORSPORT("Motorsport", 2),
    HOCKEY("Hockey", 3),
    BASEBALL("Baseball", 3),
    TENNIS("Tennis", 3)
}

enum class MatchStatus {
    LIVE,
    UPCOMING,
    FINISHED
}

enum class StreamQuality(val label: String) {
    FHD("FHD"),
    HD("HD"),
    SD("SD"),
    AUTO("AUTO")
}

enum class StreamFormat {
    HLS,
    DASH,
    PROGRESSIVE
}

data class StreamSource(
    val id: String,
    val name: String,
    val url: String,
    val quality: StreamQuality = StreamQuality.HD,
    val format: StreamFormat = StreamFormat.HLS
)

data class Team(
    val name: String,
    val shortName: String = name,
    val logoUrl: String? = null,
    val flagEmoji: String? = null,
    val colorHex: Long = 0xFF1E3A8A
)

data class MatchEvent(
    val id: String,
    val sport: SportType,
    val league: String, // e.g. "HOCKEY | NHL", "FOOTBALL | INDIAN SUPER LEAGUE"
    val team1: Team,
    val team2: Team,
    val status: MatchStatus,
    val scheduledTimeDhaka: String, // formatted in Asia/Dhaka e.g. "08:00 PM"
    val scheduledDateDhaka: String, // e.g. "19/10/2026"
    val countdownText: String = "", // e.g. "Starts in 2 hours", "Starts in 1 days"
    val liveElapsed: String = "",   // e.g. "03:26:41" or "74'"
    val score: String? = null,      // e.g. "2 - 1" or "182/4 (34.2 ov)"
    val isFavorite: Boolean = false,
    val streams: List<StreamSource> = emptyList()
)

data class ChannelItem(
    val id: String,
    val name: String,
    val group: String,
    val logoUrl: String? = null,
    val streamUrl: String,
    val isFavorite: Boolean = false
)

data class Playlist(
    val id: String,
    val name: String,
    val sourceUrl: String,
    val channelCount: Int,
    val channels: List<ChannelItem> = emptyList()
)

data class HighlightItem(
    val id: String,
    val title: String,
    val league: String,
    val duration: String,
    val date: String,
    val videoUrl: String,
    val thumbnailUrl: String? = null
)
