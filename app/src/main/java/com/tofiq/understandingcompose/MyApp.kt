package com.tofiq.understandingcompose

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Add a helper tag for our logs
const val TAG = "ComposeLifecycle"

@Composable
fun MyApp(modifier: Modifier = Modifier) {
    // 1. State is "remembered" (survives recomposition)
    var count by rememberSaveable { mutableStateOf(0) }
    var showDetails by rememberSaveable { mutableStateOf(true) }
    // 2. This composable READS both states
    Log.d(TAG, "➡️ MyApp RECOMPOSING (count=$count, showDetails=$showDetails)")

    Column(modifier = Modifier.padding(16.dp)) {

        LaunchedEffect(Unit) {
            Log.d(TAG, "       🚀 Column: LaunchedEffect RUNS")
        }
        DisposableEffect(Unit) {
            Log.d(TAG, "       🚀 Column: DisposableEffect RUNS")
            onDispose {
                Log.d(TAG, "       🚀 Column: DisposableEffect onDispose RUNS")
            }
        }
        SideEffect {
            Log.d(TAG, "       🚀 Column: SideEffect RUNS")
        }
        // 3. This Button WRITES to 'count'
        Button(onClick = { count++ }) {

            LaunchedEffect(Unit) {
                Log.d(TAG, "       🚀 Button: LaunchedEffect RUNS")
            }
            DisposableEffect(Unit) {
                Log.d(TAG, "       🚀 Button: DisposableEffect RUNS")
                onDispose {
                    Log.d(TAG, "       🚀 Button: DisposableEffect onDispose RUNS")
                }
            }
            SideEffect {
                Log.d(TAG, "       🚀 Button: SideEffect RUNS")
            }
            // 4. This Text READS 'count'
            Text("Increase Count: $count")
            Log.d(TAG, "   Button 1 (Count) RECOMPOSING")
        }

        // 5. This Button WRITES to 'showDetails'
        Button(onClick = { showDetails = !showDetails }) {
            LaunchedEffect(Unit) {
                Log.d(TAG, "       🚀 Button2: LaunchedEffect RUNS")
            }
            DisposableEffect(Unit) {
                Log.d(TAG, "       🚀 Button2: DisposableEffect RUNS")
                onDispose {
                    Log.d(TAG, "       🚀 Button2: DisposableEffect onDispose RUNS")
                }
            }
            SideEffect {
                Log.d(TAG, "       🚀 Button2: SideEffect RUNS")
            }
            Text("Toggle Details")
            Log.d(TAG, "   Button 2 (Toggle) RECOMPOSING")
        }

        // 6. This composable READS NO state from MyApp
        StaticDisplay(count)

        // 7. This 'if' block READS 'showDetails'
        if (showDetails) {
            // 8. This composable READS 'count'
            DetailsView(count = count)
        }
    }
}

@Composable
fun StaticDisplay(count: Int) {
    LaunchedEffect(count) {
        Log.d(TAG, "       🚀 StaticDisplay: LaunchedEffect RUNS")
    }
    DisposableEffect(Unit) {
        Log.d(TAG, "       🚀 StaticDisplay: DisposableEffect RUNS")
        onDispose {
            Log.d(TAG, "       🚀 StaticDisplay: DisposableEffect onDispose RUNS")
        }
    }
    SideEffect {
        Log.d(TAG, "       🚀 StaticDisplay: SideEffect RUNS")
    }
    // 9. This composable has no inputs and reads no state
    Log.d(TAG, "   StaticDisplay RECOMPOSING")
    Text("I'm just static text. I don't care about state.")
}

@Composable
fun DetailsView(count: Int) {
    // 10. This composable's identity is tied to its position
    Log.d(TAG, "   ✨ DetailsView COMPOSING (count=$count)")

    // 11. This effect's lifecycle is tied to DetailsView
    LaunchedEffect(key1 = Unit) {
        Log.d(TAG, "       🚀 DetailsView: LaunchedEffect RUNS")
    }
    DisposableEffect(Unit) {
        Log.d(TAG, "       🚀 DetailsView: DisposableEffect RUNS")
        onDispose {
            Log.d(TAG, "       🚀 DetailsView: DisposableEffect onDispose RUNS")
        }
    }
    SideEffect {
        Log.d(TAG, "       🚀 DetailsView: SideEffect RUNS")
    }

    Text("Details: The count is $count")
}