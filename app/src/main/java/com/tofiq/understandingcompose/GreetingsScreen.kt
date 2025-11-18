package com.tofiq.understandingcompose
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.collectLatest

/**
 * This is the "smart" Composable.
 * It collects state AND listens for events.
 */
@Composable
fun GreetingScreen(
    viewModel: GreetingViewModel = viewModel()
) {
    // 1. Collect STATE
    val uiState by viewModel.uiState.collectAsState()

    // 2. Prepare for EVENT side-effects (like a Snackbar)
    val snackbarHostState = remember { SnackbarHostState() }

    // 3. Listen for EVENTS in a side-effect
    // This LaunchedEffect will run ONCE and re-run if viewModel changes.
    // It safely collects the *event flow*.
    LaunchedEffect(viewModel, snackbarHostState) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is GreetingUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = event.message
                    )
                }
            }
        }
    }

    // Pass state and events down to the "dumb" content
    GreetingContent(
        state = uiState,
        snackbarHostState = snackbarHostState, // Pass the host down
        onNameChanged = viewModel::onNameChanged,
        onGreetClicked = viewModel::onGreetClicked
    )
}

/**
 * This is the "dumb" Composable.
 * It just displays state and reports user actions.
 * It now also needs a place for the Snackbar to appear.
 */
@Composable
fun GreetingContent(
    state: GreetingUiState,
    snackbarHostState: SnackbarHostState,
    onNameChanged: (String) -> Unit,
    onGreetClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Scaffold provides a layout structure and a place for Snackbars
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Apply padding from Scaffold
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // STATE flows DOWN
            OutlinedTextField(
                value = state.name,
                onValueChange = onNameChanged, // EVENT flows UP
                label = { Text("Enter your name") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onGreetClicked // EVENT flows UP
            ) {
                Text("GREET ME")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // STATE flows DOWN
            Text(
                text = state.greetingMessage,
                fontSize = 24.sp
            )
        }
    }
}