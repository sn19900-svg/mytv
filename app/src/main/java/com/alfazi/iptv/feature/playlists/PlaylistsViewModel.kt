package com.alfazi.iptv.feature.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alfazi.iptv.domain.model.Playlist
import com.alfazi.iptv.domain.usecase.DeletePlaylistUseCase
import com.alfazi.iptv.domain.usecase.GetPlaylistsUseCase
import com.alfazi.iptv.domain.usecase.SavePlaylistUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlaylistsUiState(
    val playlists: List<Playlist> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val showAddDialog: Boolean = false,
    val draftName: String = "",
    val draftUrl: String = ""
)

@HiltViewModel
class PlaylistsViewModel @Inject constructor(
    private val getPlaylistsUseCase: GetPlaylistsUseCase,
    private val savePlaylistUseCase: SavePlaylistUseCase,
    private val deletePlaylistUseCase: DeletePlaylistUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlaylistsUiState())
    val uiState: StateFlow<PlaylistsUiState> = _uiState.asStateFlow()

    init {
        observePlaylists()
    }

    private fun observePlaylists() {
        viewModelScope.launch {
            getPlaylistsUseCase()
                .catch { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.message ?: "تعذر قراءة قوائم التشغيل")
                    }
                }
                .collect { items ->
                    _uiState.update { it.copy(playlists = items) }
                }
        }
    }

    fun openAddDialog() {
        _uiState.update {
            it.copy(
                showAddDialog = true,
                draftName = "",
                draftUrl = "",
                errorMessage = null
            )
        }
    }

    fun dismissAddDialog() {
        _uiState.update {
            it.copy(showAddDialog = false, errorMessage = null)
        }
    }

    fun onNameChange(name: String) {
        _uiState.update { it.copy(draftName = name, errorMessage = null) }
    }

    fun onUrlChange(url: String) {
        _uiState.update { it.copy(draftUrl = url, errorMessage = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun savePlaylist() {
        val currentName = _uiState.value.draftName
        val currentUrl = _uiState.value.draftUrl

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = savePlaylistUseCase(currentName, currentUrl)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            showAddDialog = false,
                            draftName = "",
                            draftUrl = "",
                            errorMessage = null
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "فشل حفظ قائمة التشغيل"
                        )
                    }
                }
            )
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            val result = deletePlaylistUseCase(playlistId)
            result.onFailure { throwable ->
                _uiState.update {
                    it.copy(errorMessage = throwable.message ?: "تعذر حذف القائمة")
                }
            }
        }
    }
}
