package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnvikshaRepository
import com.example.model.AnvikshaCatalog
import com.example.model.ConnectionStatus
import com.example.model.NoticeItem
import com.example.model.RolePortal
import com.example.model.StoreItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WebPortalTarget(
    val url: String,
    val title: String
)

data class AnvikshaUiState(
    val serverUrl: String = AnvikshaCatalog.DEFAULT_BASE_URL,
    val connectionStatus: ConnectionStatus = ConnectionStatus.Checking,
    val isRefreshing: Boolean = false,
    val notices: List<NoticeItem> = emptyList(),
    val noticeSearchQuery: String = "",
    val selectedNoticeCategory: String = "All",
    val storeName: String = "",
    val storeIntro: String = "",
    val storeItems: List<StoreItem> = emptyList(),
    val selectedStoreCategory: String = "All items",
    val selectedPortalForSheet: RolePortal? = null,
    val discoveredPortalPaths: Map<String, String> = emptyMap(),
    val activeWebTarget: WebPortalTarget? = null
)

class AnvikshaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AnvikshaRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(AnvikshaUiState())
    val uiState: StateFlow<AnvikshaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.serverUrlFlow.collect { savedUrl ->
                _uiState.update { it.copy(serverUrl = savedUrl) }
            }
        }
        refreshFromWebsite()
    }

    fun refreshFromWebsite() {
        viewModelScope.launch {
            val activeUrl = repository.getServerUrl()
            _uiState.update {
                it.copy(
                    isRefreshing = true,
                    connectionStatus = if (it.connectionStatus is ConnectionStatus.Unreachable) {
                        ConnectionStatus.Checking
                    } else {
                        it.connectionStatus
                    }
                )
            }
            val result = repository.syncFromWebsite(activeUrl)
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    connectionStatus = result.status,
                    notices = result.notices,
                    storeName = result.storeName,
                    storeIntro = result.storeIntro,
                    storeItems = result.storeItems,
                    discoveredPortalPaths = result.discoveredPortalPaths
                )
            }
        }
    }

    fun updateServerUrl(newUrl: String) {
        viewModelScope.launch {
            repository.saveServerUrl(newUrl)
            val normalized = AnvikshaRepository.normalizeBaseUrl(newUrl)
            _uiState.update { current ->
                current.copy(
                    serverUrl = normalized,
                    activeWebTarget = current.activeWebTarget?.let {
                        it.copy(url = normalized)
                    }
                )
            }
            refreshFromWebsite()
        }
    }

    fun resetServerUrl() {
        viewModelScope.launch {
            repository.resetServerUrl()
            refreshFromWebsite()
        }
    }

    fun portalUrl(portalQueryParam: String): String {
        val state = _uiState.value
        return repository.buildPortalUrl(state.serverUrl, portalQueryParam, state.discoveredPortalPaths)
    }

    fun pathUrl(path: String): String {
        return repository.buildPathUrl(_uiState.value.serverUrl, path)
    }

    fun setActiveWebTarget(url: String, title: String) {
        _uiState.update { it.copy(activeWebTarget = WebPortalTarget(url = url, title = title)) }
    }

    fun clearActiveWebTarget() {
        _uiState.update { it.copy(activeWebTarget = null) }
    }

    fun setNoticeSearchQuery(query: String) {
        _uiState.update { it.copy(noticeSearchQuery = query) }
    }

    fun setNoticeCategory(category: String) {
        _uiState.update { it.copy(selectedNoticeCategory = category) }
    }

    fun setStoreCategory(category: String) {
        _uiState.update { it.copy(selectedStoreCategory = category) }
    }

    fun selectPortalSheet(portal: RolePortal?) {
        _uiState.update { it.copy(selectedPortalForSheet = portal) }
    }
}
