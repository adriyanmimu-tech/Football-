package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DemoSportsRepository
import com.example.data.SportsRepository
import com.example.model.ChannelItem
import com.example.model.HighlightItem
import com.example.model.MatchEvent
import com.example.model.MatchStatus
import com.example.model.Playlist
import com.example.model.SportType
import com.example.model.StreamSource
import com.example.player.Media3PlayerManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
    SPLASH,
    LIVE_EVENTS,
    VIDEO_PLAYER,
    FAVORITES,
    SPORTS,
    CATEGORIES,
    MENU,
    PLAYLISTS,
    HIGHLIGHTS,
    CRICKET_SCORE,
    FOOTBALL_SCORE
}

enum class StatusFilter {
    ALL,
    LIVE,
    UPCOMING,
    FINISHED
}

class SportsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SportsRepository = DemoSportsRepository()
    val playerManager = Media3PlayerManager(application.applicationContext)

    // Navigation
    private val _currentScreen = MutableStateFlow(AppScreen.SPLASH)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val screenBackStack = mutableListOf<AppScreen>()

    // Filters
    private val _selectedSport = MutableStateFlow(SportType.ALL)
    val selectedSport: StateFlow<SportType> = _selectedSport.asStateFlow()

    private val _selectedStatus = MutableStateFlow(StatusFilter.ALL)
    val selectedStatus: StateFlow<StatusFilter> = _selectedStatus.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Stream Selection Dialog
    private val _matchForStreamSelection = MutableStateFlow<MatchEvent?>(null)
    val matchForStreamSelection: StateFlow<MatchEvent?> = _matchForStreamSelection.asStateFlow()

    // Active playing match & stream
    private val _activePlayingMatch = MutableStateFlow<MatchEvent?>(null)
    val activePlayingMatch: StateFlow<MatchEvent?> = _activePlayingMatch.asStateFlow()

    private val _activePlayingStream = MutableStateFlow<StreamSource?>(null)
    val activePlayingStream: StateFlow<StreamSource?> = _activePlayingStream.asStateFlow()

    private val _activePlayingTitle = MutableStateFlow<String>("")
    val activePlayingTitle: StateFlow<String> = _activePlayingTitle.asStateFlow()

    // Data streams
    val allMatches: StateFlow<List<MatchEvent>> = repository.getMatchEvents()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val playlists: StateFlow<List<Playlist>> = repository.getPlaylists()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val highlights: StateFlow<List<HighlightItem>> = repository.getHighlights()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Filtered matches
    val filteredMatches: StateFlow<List<MatchEvent>> = combine(
        allMatches,
        _selectedSport,
        _selectedStatus,
        _searchQuery
    ) { matches, sport, status, query ->
        matches.filter { match ->
            val matchesSport = (sport == SportType.ALL || match.sport == sport)
            val matchesStatus = when (status) {
                StatusFilter.ALL -> true
                StatusFilter.LIVE -> match.status == MatchStatus.LIVE
                StatusFilter.UPCOMING -> match.status == MatchStatus.UPCOMING
                StatusFilter.FINISHED -> match.status == MatchStatus.FINISHED
            }
            val matchesQuery = query.isBlank() ||
                match.team1.name.contains(query, ignoreCase = true) ||
                match.team2.name.contains(query, ignoreCase = true) ||
                match.league.contains(query, ignoreCase = true) ||
                match.sport.displayName.contains(query, ignoreCase = true)

            matchesSport && matchesStatus && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Settings
    private val _forceLowQuality = MutableStateFlow(false)
    val forceLowQuality: StateFlow<Boolean> = _forceLowQuality.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // Dialogs
    private val _showNetworkStreamDialog = MutableStateFlow(false)
    val showNetworkStreamDialog: StateFlow<Boolean> = _showNetworkStreamDialog.asStateFlow()

    private val _showImportPlaylistDialog = MutableStateFlow(false)
    val showImportPlaylistDialog: StateFlow<Boolean> = _showImportPlaylistDialog.asStateFlow()

    fun navigateTo(screen: AppScreen) {
        if (_currentScreen.value != screen) {
            screenBackStack.add(_currentScreen.value)
            _currentScreen.value = screen
        }
    }

    fun navigateBack(): Boolean {
        if (screenBackStack.isNotEmpty()) {
            val prev = screenBackStack.removeAt(screenBackStack.lastIndex)
            _currentScreen.value = prev
            return true
        }
        return false
    }

    fun selectSport(sport: SportType) {
        _selectedSport.value = sport
    }

    fun selectStatus(status: StatusFilter) {
        _selectedStatus.value = status
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openStreamSelection(match: MatchEvent) {
        _matchForStreamSelection.value = match
    }

    fun closeStreamSelection() {
        _matchForStreamSelection.value = null
    }

    fun playMatchStream(match: MatchEvent, stream: StreamSource) {
        _activePlayingMatch.value = match
        _activePlayingStream.value = stream
        _activePlayingTitle.value = "${match.team1.name} vs ${match.team2.name}"
        _matchForStreamSelection.value = null
        playerManager.playStream(stream.url)
        navigateTo(AppScreen.VIDEO_PLAYER)
    }

    fun switchActiveStream(stream: StreamSource) {
        _activePlayingStream.value = stream
        playerManager.playStream(stream.url)
    }

    fun playCustomStream(title: String, url: String) {
        _activePlayingMatch.value = null
        _activePlayingStream.value = StreamSource(
            id = "custom_${System.currentTimeMillis()}",
            name = title.ifBlank { "Live Stream" },
            url = url
        )
        _activePlayingTitle.value = title.ifBlank { "Custom Stream" }
        playerManager.playStream(url)
        navigateTo(AppScreen.VIDEO_PLAYER)
    }

    fun playChannel(channel: ChannelItem) {
        _activePlayingMatch.value = null
        _activePlayingStream.value = StreamSource(
            id = channel.id,
            name = channel.name,
            url = channel.streamUrl
        )
        _activePlayingTitle.value = channel.name
        playerManager.playStream(channel.streamUrl)
        navigateTo(AppScreen.VIDEO_PLAYER)
    }

    fun toggleFavorite(matchId: String) {
        repository.toggleFavorite(matchId)
    }

    fun toggleForceLowQuality(enabled: Boolean) {
        _forceLowQuality.value = enabled
        playerManager.forceLowQuality = enabled
    }

    fun refreshMatches() {
        viewModelScope.launch {
            _isRefreshing.value = true
            repository.refreshData()
            kotlinx.coroutines.delay(800)
            _isRefreshing.value = false
        }
    }

    fun setShowNetworkStreamDialog(show: Boolean) {
        _showNetworkStreamDialog.value = show
    }

    fun setShowImportPlaylistDialog(show: Boolean) {
        _showImportPlaylistDialog.value = show
    }

    fun importPlaylist(name: String, sourceUrl: String, content: String) {
        viewModelScope.launch {
            repository.addPlaylist(name, sourceUrl, content)
            _showImportPlaylistDialog.value = false
        }
    }

    fun deletePlaylist(id: String) {
        repository.deletePlaylist(id)
    }

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
    }
}
