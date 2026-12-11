package com.alfazi.iptv.feature.channels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alfazi.iptv.domain.model.Channel
import com.alfazi.iptv.domain.usecase.GetPlaylistChannelsUseCase
import com.alfazi.iptv.domain.usecase.ToggleFavoriteChannelUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChannelsUiState(
    val channels: List<Channel> = emptyList(),
    val searchQuery: String = "",
    val showFavoritesOnly: Boolean = false,
    val favoritesCount: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class ChannelsViewModel @Inject constructor(
    private val getPlaylistChannelsUseCase: GetPlaylistChannelsUseCase,
    private val toggleFavoriteChannelUseCase: ToggleFavoriteChannelUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _showFavoritesOnly = MutableStateFlow(false)
    private val _allChannels = MutableStateFlow<List<Channel>>(emptyList())
    private val _isLoading = MutableStateFlow(true)

    private val _uiState = MutableStateFlow(ChannelsUiState())
    val uiState: StateFlow<ChannelsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                _allChannels,
                _searchQuery,
                _showFavoritesOnly,
                _isLoading
            ) { channels, query, favoritesOnly, loading ->
                val favCount = channels.count { it.isFavorite }
                val byTab = if (favoritesOnly) {
                    channels.filter { it.isFavorite }
                } else {
                    channels
                }
                val filtered = if (query.isBlank()) {
                    byTab
                } else {
                    val q = query.trim().lowercase()
                    byTab.filter {
                        it.name.lowercase().contains(q) || it.groupTitle.lowercase().contains(q)
                    }
                }
                ChannelsUiState(
                    channels = filtered,
                    searchQuery = query,
                    showFavoritesOnly = favoritesOnly,
                    favoritesCount = favCount,
                    isLoading = loading
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun loadChannels(playlistId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            getPlaylistChannelsUseCase(playlistId).collect { list ->
                _allChannels.value = list
                _isLoading.value = false
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun setShowFavoritesOnly(favoritesOnly: Boolean) {
        _showFavoritesOnly.value = favoritesOnly
    }

    fun toggleFavorite(channel: Channel) {
        viewModelScope.launch {
            toggleFavoriteChannelUseCase(
                channelId = channel.id,
                isFavorite = !channel.isFavorite
            )
        }
    }
}
