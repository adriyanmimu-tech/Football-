package com.example.data

import com.example.model.HighlightItem
import com.example.model.MatchEvent
import com.example.model.MatchStatus
import com.example.model.Playlist
import com.example.model.SportType
import com.example.model.StreamFormat
import com.example.model.StreamQuality
import com.example.model.StreamSource
import com.example.model.Team
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DemoSportsRepository : SportsRepository {

    // Default authorized open test streams (HLS, DASH, Progressive MP4)
    private val defaultStreams = listOf(
        StreamSource(
            id = "str_1",
            name = "PREMIER SPORTS FHD",
            url = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            quality = StreamQuality.FHD,
            format = StreamFormat.HLS
        ),
        StreamSource(
            id = "str_2",
            name = "HD SERVER",
            url = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8",
            quality = StreamQuality.HD,
            format = StreamFormat.HLS
        ),
        StreamSource(
            id = "str_3",
            name = "MPEG-DASH SERVER",
            url = "https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd",
            quality = StreamQuality.HD,
            format = StreamFormat.DASH
        ),
        StreamSource(
            id = "str_4",
            name = "LOW DATA SD",
            url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            quality = StreamQuality.SD,
            format = StreamFormat.PROGRESSIVE
        )
    )

    private val initialMatches = listOf(
        // Match 1: Flames vs Hurricanes (Live - Hockey) from Screenshot 4, 6, 8, 9
        MatchEvent(
            id = "m_1",
            sport = SportType.HOCKEY,
            league = "HOCKEY | NHL",
            team1 = Team("Flames", "CGY", colorHex = 0xFFC8102E),
            team2 = Team("Hurricanes", "CAR", colorHex = 0xFFCC0000),
            status = MatchStatus.LIVE,
            scheduledTimeDhaka = "06:00 AM",
            scheduledDateDhaka = "19/10/2026",
            liveElapsed = "03:26:41",
            score = "3 - 2",
            isFavorite = true,
            streams = defaultStreams
        ),
        // Match 2: OMA vs NEP (Cricket) from screenshots
        MatchEvent(
            id = "m_2",
            sport = SportType.CRICKET,
            league = "CRICKET | ICC CWC LEAGUE 2",
            team1 = Team("OMA", "OMA", flagEmoji = "🇴🇲", colorHex = 0xFF007A3D),
            team2 = Team("NEP", "NEP", flagEmoji = "🇳🇵", colorHex = 0xFFDC143C),
            status = MatchStatus.UPCOMING,
            scheduledTimeDhaka = "11:30 AM",
            scheduledDateDhaka = "19/10/2026",
            countdownText = "Starts in 2 hours",
            streams = defaultStreams
        ),
        // Match 3: SA vs AUS (Cricket) from screenshots
        MatchEvent(
            id = "m_3",
            sport = SportType.CRICKET,
            league = "CRICKET | ICC WORLD TEST CHAMPIONSHIP",
            team1 = Team("SA", "SA", flagEmoji = "🇿🇦", colorHex = 0xFF007749),
            team2 = Team("AUS", "AUS", flagEmoji = "🇦🇺", colorHex = 0xFFFFCD00),
            status = MatchStatus.UPCOMING,
            scheduledTimeDhaka = "01:50 PM",
            scheduledDateDhaka = "19/10/2026",
            countdownText = "Starts in 4 hours",
            streams = defaultStreams
        ),
        // Match 4: AFG vs ZIM (Cricket) from screenshots
        MatchEvent(
            id = "m_4",
            sport = SportType.CRICKET,
            league = "CRICKET | ODI TRI-SERIES IN UNITED ARAB EMIRATES",
            team1 = Team("AFG", "AFG", flagEmoji = "🇦🇫", colorHex = 0xFF000000),
            team2 = Team("ZIM", "ZIM", flagEmoji = "🇿🇼", colorHex = 0xFF006400),
            status = MatchStatus.UPCOMING,
            scheduledTimeDhaka = "05:30 PM",
            scheduledDateDhaka = "19/10/2026",
            countdownText = "Starts in 8 hours",
            streams = defaultStreams
        ),
        // Match 5: ISL vs ISL (Football) from screenshots
        MatchEvent(
            id = "m_5",
            sport = SportType.FOOTBALL,
            league = "FOOTBALL | INDIAN SUPER LEAGUE",
            team1 = Team("ISL", "ISL", colorHex = 0xFFE11D48),
            team2 = Team("ISL", "ISL", colorHex = 0xFFE11D48),
            status = MatchStatus.UPCOMING,
            scheduledTimeDhaka = "08:00 PM",
            scheduledDateDhaka = "19/10/2026",
            countdownText = "Starts in 10 hours",
            streams = defaultStreams
        ),
        // Match 6: Punjab vs Mumbai City (Football) from screenshots
        MatchEvent(
            id = "m_6",
            sport = SportType.FOOTBALL,
            league = "FOOTBALL | INDIAN SUPER LEAGUE",
            team1 = Team("Punjab", "PFC", colorHex = 0xFFF97316),
            team2 = Team("Mumbai City", "MCFC", colorHex = 0xFF0284C7),
            status = MatchStatus.UPCOMING,
            scheduledTimeDhaka = "08:00 PM",
            scheduledDateDhaka = "19/10/2026",
            countdownText = "Starts in 10 hours",
            isFavorite = true,
            streams = defaultStreams
        ),
        // Match 7: Sabah U19 vs Dortmund U19 from screenshots
        MatchEvent(
            id = "m_7",
            sport = SportType.FOOTBALL,
            league = "FOOTBALL | UEFA YOUTH LEAGUE",
            team1 = Team("Sabah U19", "SAB", colorHex = 0xFFBE185D),
            team2 = Team("Dortmund U19", "BVB", colorHex = 0xFFFACC15),
            status = MatchStatus.UPCOMING,
            scheduledTimeDhaka = "05:00 PM",
            scheduledDateDhaka = "20/10/2026",
            countdownText = "Starts in 1 days",
            streams = defaultStreams
        ),
        // Match 8: Abha vs Al-Kholood from screenshots
        MatchEvent(
            id = "m_8",
            sport = SportType.FOOTBALL,
            league = "FOOTBALL | SAUDI PRO LEAGUE",
            team1 = Team("Abha", "ABH", colorHex = 0xFFDC2626),
            team2 = Team("Al-Kholood", "KHO", colorHex = 0xFF15803D),
            status = MatchStatus.UPCOMING,
            scheduledTimeDhaka = "09:20 PM",
            scheduledDateDhaka = "19/10/2026",
            countdownText = "Starts in 11 hours",
            streams = defaultStreams
        ),
        // Match 9: Rays vs Guardians (Baseball) from screenshots
        MatchEvent(
            id = "m_9",
            sport = SportType.BASEBALL,
            league = "BASEBALL | MLB",
            team1 = Team("Rays", "TB", colorHex = 0xFF092C5C),
            team2 = Team("Guardians", "CLE", colorHex = 0xFFE31937),
            status = MatchStatus.UPCOMING,
            scheduledTimeDhaka = "06:00 AM",
            scheduledDateDhaka = "20/10/2026",
            countdownText = "Starts in 20 hours",
            streams = defaultStreams
        ),
        // Match 10: MotoGP from screenshots
        MatchEvent(
            id = "m_10",
            sport = SportType.MOTORSPORT,
            league = "MOTORSPORT | MOTOGP",
            team1 = Team("MotoGP", "MGP", colorHex = 0xFF111827),
            team2 = Team("MotoGP", "MGP", colorHex = 0xFFDC2626),
            status = MatchStatus.UPCOMING,
            scheduledTimeDhaka = "05:30 AM",
            scheduledDateDhaka = "23/10/2026",
            countdownText = "Starts in 4 days",
            streams = defaultStreams
        ),
        // Match 11: Real Madrid vs Barcelona (Finished)
        MatchEvent(
            id = "m_11",
            sport = SportType.FOOTBALL,
            league = "FOOTBALL | LA LIGA",
            team1 = Team("Real Madrid", "RMA", colorHex = 0xFFFEBE10),
            team2 = Team("Barcelona", "FCB", colorHex = 0xFFA50044),
            status = MatchStatus.FINISHED,
            scheduledTimeDhaka = "01:00 AM",
            scheduledDateDhaka = "19/10/2026",
            score = "FT 2 - 1",
            streams = defaultStreams
        ),
        // Match 12: Lakers vs Warriors (Finished)
        MatchEvent(
            id = "m_12",
            sport = SportType.BASKETBALL,
            league = "BASKETBALL | NBA",
            team1 = Team("Lakers", "LAL", colorHex = 0xFF552583),
            team2 = Team("Warriors", "GSW", colorHex = 0xFF1D428A),
            status = MatchStatus.FINISHED,
            scheduledTimeDhaka = "08:30 AM",
            scheduledDateDhaka = "19/10/2026",
            score = "FT 112 - 108",
            streams = defaultStreams
        ),
        // Match 13: Canelo vs Crawford (Combat)
        MatchEvent(
            id = "m_13",
            sport = SportType.COMBAT,
            league = "COMBAT | BOXING CHAMPIONSHIP",
            team1 = Team("Canelo Alvarez", "CAN", colorHex = 0xFFB91C1C),
            team2 = Team("Terence Crawford", "TC", colorHex = 0xFF1D4ED8),
            status = MatchStatus.UPCOMING,
            scheduledTimeDhaka = "09:00 AM",
            scheduledDateDhaka = "20/10/2026",
            countdownText = "Starts in 23 hours",
            streams = defaultStreams
        ),
        // Match 14: Djokovic vs Alcaraz (Tennis)
        MatchEvent(
            id = "m_14",
            sport = SportType.TENNIS,
            league = "TENNIS | ATP MASTERS",
            team1 = Team("Novak Djokovic", "ND", colorHex = 0xFF15803D),
            team2 = Team("Carlos Alcaraz", "CA", colorHex = 0xFFF59E0B),
            status = MatchStatus.UPCOMING,
            scheduledTimeDhaka = "03:00 PM",
            scheduledDateDhaka = "21/10/2026",
            countdownText = "Starts in 2 days",
            streams = defaultStreams
        )
    )

    private val matchesFlow = MutableStateFlow(initialMatches)

    // Default sample M3U playlist with open test streams
    private val sampleM3u = """
        #EXTM3U
        #EXTINF:-1 tvg-id="premier1" tvg-name="Premier Sports 1" tvg-logo="" group-title="Sports",Premier Sports 1 FHD
        https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8
        #EXTINF:-1 tvg-id="football_hd" tvg-name="Football Live HD" tvg-logo="" group-title="Football",Football Live HD
        https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8
        #EXTINF:-1 tvg-id="cricket_hub" tvg-name="Cricket Action TV" tvg-logo="" group-title="Cricket",Cricket Action TV
        https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4
        #EXTINF:-1 tvg-id="dash_sport" tvg-name="MPEG-DASH Arena" tvg-logo="" group-title="Sports",MPEG-DASH Arena
        https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd
        #EXTINF:-1 tvg-id="motorsport" tvg-name="Speed Racing TV" tvg-logo="" group-title="Motorsport",Speed Racing TV
        https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8
    """.trimIndent()

    private val playlistsFlow = MutableStateFlow(
        listOf(
            Playlist(
                id = "pl_default",
                name = "Sports Live M3U (Demo)",
                sourceUrl = "local://demo-sports.m3u",
                channelCount = 5,
                channels = M3uParser.parse(sampleM3u, "Sports")
            )
        )
    )

    private val highlightsFlow = MutableStateFlow(
        listOf(
            HighlightItem(
                id = "hl_1",
                title = "Flames vs Hurricanes - Full Match Highlights & Goals",
                league = "HOCKEY | NHL",
                duration = "08:42",
                date = "18 Oct 2026",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
            ),
            HighlightItem(
                id = "hl_2",
                title = "Real Madrid 2-1 Barcelona - El Clasico Thriller Recap",
                league = "FOOTBALL | LA LIGA",
                duration = "10:15",
                date = "19 Oct 2026",
                videoUrl = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8"
            ),
            HighlightItem(
                id = "hl_3",
                title = "Lakers vs Warriors - 4th Quarter Comeback & Buzzer Beater",
                league = "BASKETBALL | NBA",
                duration = "06:30",
                date = "19 Oct 2026",
                videoUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
            ),
            HighlightItem(
                id = "hl_4",
                title = "ICC CWC League 2 - Match Highlights: OMA vs NEP",
                league = "CRICKET | ICC CWC LEAGUE 2",
                duration = "09:50",
                date = "18 Oct 2026",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
            )
        )
    )

    override fun getMatchEvents(): Flow<List<MatchEvent>> = matchesFlow.asStateFlow()

    override fun toggleFavorite(matchId: String) {
        matchesFlow.update { list ->
            list.map { if (it.id == matchId) it.copy(isFavorite = !it.isFavorite) else it }
        }
    }

    override fun getPlaylists(): Flow<List<Playlist>> = playlistsFlow.asStateFlow()

    override suspend fun addPlaylist(name: String, sourceUrl: String, rawContent: String): Playlist {
        val parsedChannels = M3uParser.parse(rawContent, "General")
        val newPlaylist = Playlist(
            id = "pl_${System.currentTimeMillis()}",
            name = name.ifBlank { "Custom Playlist" },
            sourceUrl = sourceUrl,
            channelCount = parsedChannels.size,
            channels = parsedChannels
        )
        playlistsFlow.update { it + newPlaylist }
        return newPlaylist
    }

    override fun deletePlaylist(id: String) {
        playlistsFlow.update { list -> list.filterNot { it.id == id } }
    }

    override fun getHighlights(): Flow<List<HighlightItem>> = highlightsFlow.asStateFlow()

    override suspend fun refreshData() {
        // Simulates fetching latest events from repository
    }
}
