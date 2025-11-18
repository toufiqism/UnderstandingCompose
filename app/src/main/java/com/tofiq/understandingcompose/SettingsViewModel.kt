package com.tofiq.understandingcompose
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The SINGLE state object that represents the entire screen.
 */
data class SettingsUiState(
    val isLoading: Boolean = true, // Start in loading state
    val isSaving: Boolean = false,
    val username: String = "",
    val isUsernameError: Boolean = false,
    val notificationsEnabled: Boolean = false,
    val theme: AppTheme = AppTheme.SYSTEM,
    val textSize: Float = 16f,
    val availableThemes: List<AppTheme> = AppTheme.values().toList()
)

/**
 * The one-time EVENTS for Snackbars, navigation, etc.
 */
sealed interface SettingsUiEvent {
    data class ShowSnackbar(val message: String) : SettingsUiEvent
    data object SaveSuccess : SettingsUiEvent
}

/**
 * The ViewModel with a repository dependency.
 */
class SettingsViewModel(
    private val repository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<SettingsUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val settings = repository.loadSettings()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    username = settings.username,
                    notificationsEnabled = settings.notificationsEnabled,
                    theme = settings.theme,
                    textSize = settings.textSize
                )
            }
        }
    }

    // --- EVENT HANDLERS ---
    // Each of these is an "event flowing up"

    fun onUsernameChanged(newUsername: String) {
        _uiState.update {
            it.copy(
                username = newUsername,
                isUsernameError = newUsername.length < 5 // Simple validation
            )
        }
    }

    fun onNotificationsToggled(isEnabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = isEnabled) }
    }

    fun onThemeChanged(newTheme: AppTheme) {
        _uiState.update { it.copy(theme = newTheme) }
    }

    fun onTextSizeChanged(newSize: Float) {
        _uiState.update { it.copy(textSize = newSize) }
    }

    fun onSaveClicked() {
        if (_uiState.value.isUsernameError) {
            viewModelScope.launch {
                _uiEvent.emit(SettingsUiEvent.ShowSnackbar("Username must be at least 5 characters"))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            repository.saveSettings(
                UserSettings(
                    username = _uiState.value.username,
                    notificationsEnabled = _uiState.value.notificationsEnabled,
                    theme = _uiState.value.theme,
                    textSize = _uiState.value.textSize
                )
            )

            _uiState.update { it.copy(isSaving = false) }
            _uiEvent.emit(SettingsUiEvent.SaveSuccess)
        }
    }

    // --- FACTORY ---
    // We need a factory to provide the repository
    companion object {
        fun provideFactory(repository: SettingsRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(repository) as T
                }
            }
        }
    }
}