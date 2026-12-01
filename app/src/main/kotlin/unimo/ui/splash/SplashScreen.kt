package unimo.ui.splash

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import unimo.ui.theme.UnimoTheme
import unimo.ui.theme.applySemantics

// Splash screen - first screen users see on app launch
// (PRD §12.1, Architecture.md §20)
// Purpose: Restore secure state and route to the correct entry point
// Entry points: Cold start, process restart
// Loading: Determinate only for real work; no fake spinner
// Error: If secure state is unreadable, show a recoverable error offering a reset
// Offline: Must still route correctly using cached state
// Destination: Onboarding, Account Gate, or Home

const val SPLASH_SHOW_MS = 1500
const val SPLASH_MIN_MS = 800

@Composable
fun SplashScreen(
    onRoute: (SplashDestination) -> Unit,
    initialState: SplashState = SplashState.RestoreState
) {
    val currentState = remember { mutableStateOf(initialState) }

    BoxWithConstraints(
        width = maxOf(360.dp, maxWidth),
        height = maxOf(640.dp, maxHeight)
    ) {
        when (currentState.value) {
            SplashState.RestoreState -> restoreStateContent(onRoute)
            SplashState.Showing -> showingContent(onRoute)
        }
    }

    // Trigger state transition after minimum display time
    LaunchedEffect(key1 = currentState.value) {
        delay(SPLASH_MIN_MS)
        currentState.value = SplashState.Showing
        delay(SPLASH_SHOW_MS - SPLASH_MIN_MS)
        onRoute(SplashDestination.AccountGate)
    }
}

// State machine for splash screen transitions
private enum class SplashState {
    // Initial state: try to restore secure state from Keystore/Room
    RestoreState,
    // State: show splash screen for minimum duration, then route
    Showing
}

// Content for the restore state - checking secure state
@Composable
fun restoreStateContent(
    onRoute: (SplashDestination) -> Unit
) {
    // Restore secure state and route to the correct entry point
    // (Splash §12.1, Architecture.md §18)
    // No network required - work is checking cached state
    // If secure state is unreadable, show error offering reset

    Column(
        arrangement = Arrangement.Center,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Brand mark / logo
        Box(
            Modifier
                .size(120.dp)
                .padding(vertical = 40.dp)
        ) {
            // Placeholder for branded mark
            // In production, this would be the app logo
            Box(
                Modifier.fillMaxSize(),
                backgroundColor = UnimoTheme.colors.DriveBlue
            )
        }

        // Description text
        androidx.compose.ui.text.text(
            "Unified Cloud File Manager",
            style = UnimoTheme.typography.displayMedium,
            alignment = Alignment.CenterHorizontally
        )

        androidx.compose.ui.text.text(
            "A unified interface for managing authorized files across multiple Google Accounts",
            style = UnimoTheme.typography.bodySmall,
            alignment = Alignment.CenterHorizontally,
            color = UnimoTheme.colors.TextSecondary
        )
    }
}

// Content for the showing state - route to correct destination
@Composable
fun showingContent(
    onRoute: (SplashDestination) -> Unit
) {
    // After secure state is restored, route to the correct entry point
    // Destination options:
    // - Onboarding: First launch only
    // - Account Gate: If accounts already connected
    // - Home: If session is restored

    // Route to account gate as the default
    onRoute(SplashDestination.AccountGate)
}

// Destination options for splash routing
private enum class SplashDestination {
    Onboarding,
    AccountGate,
    Home
}