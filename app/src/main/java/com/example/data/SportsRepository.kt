package com.example.data

import com.example.model.HighlightItem
import com.example.model.MatchEvent
import com.example.model.Playlist
import kotlinx.coroutines.flow.Flow

interface SportsRepository {
    fun getMatchEvents(): Flow<List<MatchEvent>>
    fun toggleFavorite(matchId: String)
    fun getPlaylists(): Flow<List<Playlist>>
    suspend fun addPlaylist(name: String, sourceUrl: String, rawContent: String): Playlist
    fun deletePlaylist(id: String)
    fun getHighlights(): Flow<List<HighlightItem>>
    suspend fun refreshData()
}
