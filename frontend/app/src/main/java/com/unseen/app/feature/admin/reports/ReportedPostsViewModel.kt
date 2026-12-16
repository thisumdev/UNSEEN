package com.unseen.app.feature.admin.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.core.domain.repository.AdminRepository
import com.unseen.app.core.session.ConnectivityObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportedPostsViewModel @Inject constructor(
    private val adminRepository: AdminRepository,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportedPostsUiState())
    val uiState: StateFlow<ReportedPostsUiState> = _uiState.asStateFlow()

    // The screen calls this every time it is resumed, so a post resolved in Report Review has
    // already left the queue by the time the admin is back on it.
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            adminRepository.reportedPosts().fold(
                onSuccess = { posts ->
                    println("[admin] queue has ${posts.size} posts")
                    _uiState.update { it.copy(posts = posts, isLoading = false) }
                },
                onFailure = { error ->
                    println("[admin] queue failed: ${error.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message,
                            // There is no cache behind this screen, so with no internet the
                            // only honest thing to show is the No Network screen.
                            showNoNetwork = !connectivityObserver.isOnline()
                        )
                    }
                }
            )
        }
    }

    fun onNoNetworkShown() {
        _uiState.update { it.copy(showNoNetwork = false) }
    }
}
