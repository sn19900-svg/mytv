package com.alfazi.iptv.feature.channels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alfazi.iptv.domain.model.Channel
import com.alfazi.iptv.domain.usecase.GetPlaylistChannelsUseCase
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
    val isLoading: Boolean = true
)

@HiltViewModel
class ChannelsViewModel @Inject constructor(
    private val getPlaylistChannelsUseCase: GetPlaylistChannelsUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _allChannels = MutableStateFlow<List<Channel>>(emptyList())
    private val _isLoading = MutableStateFlow(true)

    private val _uiState = MutableStateFlow(ChannelsUiState())
    val uiState: StateFlow<ChannelsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(_allChannels, _searchQuery, _isLoading) { channels, query, loading ->
                val filtered = if (query.isBlank()) {
                    channels
                } else {
                    val q = query.trim().lowercase()
                    channels.filter {
                        it.name.lowercase().contains(q) || it.groupTitle.lowercase().contains(q)
                    }
                }
                ChannelsUiState(
                    channels = filtered,
                    searchQuery = query,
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
}
