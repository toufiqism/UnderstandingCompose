package com.tofiq.understandingcompose

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * STATE: Represents the *permanent* state of the screen.
 * Always has a value.
 */
data class GreetingUiState(
    val name: String = "",
    val greetingMessage: String = ""
)

/**
 * EVENTS: Represents one-time commands *from* the ViewModel *to* the UI.
 * These are "fire and forget."
 */
sealed interface GreetingUiEvent {
    data class ShowSnackbar(val message: String) : GreetingUiEvent
    // You could add others here, like:
    // data object NavigateToDetails : GreetingUiEvent
}

/**
 * Handles the business logic for the GreetingScreen.
 */
class GreetingViewModel : ViewModel() {

    // --- STATE ---
    // Internal, mutable state for the UI
    private val _uiState = MutableStateFlow(GreetingUiState())
    // Public, immutable state exposed to the UI
    val uiState: StateFlow<GreetingUiState> = _uiState.asStateFlow()

    // --- EVENTS ---
    // Internal, mutable event channel
    private val _uiEvent = MutableSharedFlow<GreetingUiEvent>()
    // Public, immutable event flow exposed to the UI
    val uiEvent = _uiEvent.asSharedFlow()


    /**
     * State handler for name changes.
     */
    fun onNameChanged(newName: String) {
        _uiState.update { it.copy(name = newName) }
    }

    /**
     * Event handler for button click.
     */
    fun onGreetClicked() {
        if (uiState.value.name.isBlank()) {
            // Emit a one-time EVENT
            viewModelScope.launch {
                _uiEvent.emit(GreetingUiEvent.ShowSnackbar("Please enter a name!"))
            }
            return
        }

        // Update the STATE
        _uiState.update {
            it.copy(greetingMessage = "Hello, ${it.name}!")
        }

        // Emit a one-time EVENT
        viewModelScope.launch {
            _uiEvent.emit(GreetingUiEvent.ShowSnackbar("Greeted ${uiState.value.name}!"))
        }
    }
}