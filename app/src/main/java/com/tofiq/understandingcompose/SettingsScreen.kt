package com.tofiq.understandingcompose
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale

// --- The "Smart" Composable ---
@Composable
fun SettingsScreen(
    // In a real Hilt app, you'd just call hiltViewModel()
    viewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.provideFactory(
            FakeSettingsRepository() // Manually providing the dependency
        )
    ),
    onSaveComplete: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Listener for one-time UI events
    LaunchedEffect(viewModel, snackbarHostState) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is SettingsUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                SettingsUiEvent.SaveSuccess -> {
                    snackbarHostState.showSnackbar("Settings saved successfully!")
                    // You could also navigate away here
                     onSaveComplete()
                }
            }
        }
    }

    // Pass all state and events down
    SettingsContent(
        state = uiState,
        snackbarHostState = snackbarHostState,
        onUsernameChanged = viewModel::onUsernameChanged,
        onNotificationsToggled = viewModel::onNotificationsToggled,
        onThemeChanged = viewModel::onThemeChanged,
        onTextSizeChanged = viewModel::onTextSizeChanged,
        onSaveClicked = viewModel::onSaveClicked
    )
}

// --- The "Dumb" Composable ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    state: SettingsUiState,
    snackbarHostState: SnackbarHostState,
    onUsernameChanged: (String) -> Unit,
    onNotificationsToggled: (Boolean) -> Unit,
    onThemeChanged: (AppTheme) -> Unit,
    onTextSizeChanged: (Float) -> Unit,
    onSaveClicked: () -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (state.isLoading) {
                // --- 1. Loading Indicator ---
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // --- 2. Username TextField ---
                    SectionTitle("Profile")
                    OutlinedTextField(
                        value = state.username,
                        onValueChange = onUsernameChanged, // Event UP
                        label = { Text("Username") },
                        isError = state.isUsernameError,
                        supportingText = {
                            if (state.isUsernameError) Text("Must be at least 5 characters")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // --- 3. Notifications Switch ---
                    SectionTitle("General")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Enable Notifications", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = state.notificationsEnabled, // State DOWN
                            onCheckedChange = onNotificationsToggled // Event UP
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // --- 4. Theme Dropdown ---
                    SectionTitle("Appearance")
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = state.theme.name.toTitleCase(), // State DOWN
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Theme") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            state.availableThemes.forEach { theme ->
                                DropdownMenuItem(
                                    text = { Text(theme.name.toTitleCase()) },
                                    onClick = {
                                        onThemeChanged(theme) // Event UP
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // --- 5. Text Size Slider ---
                    Text(
                        "Text Size: ${state.textSize.toInt()}sp",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Slider(
                        value = state.textSize, // State DOWN
                        onValueChange = onTextSizeChanged, // Event UP
                        valueRange = 12f..24f,
                        steps = 5 // 6 steps (12, 14, 16, 18, 20, 22, 24)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // --- 6. Save Button ---
                    Button(
                        onClick = onSaveClicked, // Event UP
                        enabled = !state.isSaving, // State DOWN
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("SAVE CHANGES")
                        }
                    }
                }
            }

            // --- 7. Saving Overlay ---
            if (state.isSaving) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                ) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }
        }
    }
}

// --- Helper Composables ---
@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

private fun String.toTitleCase(): String {
    return this.lowercase(Locale.getDefault())
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
}