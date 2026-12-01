package unimo.ui.onboarding

import androidx.compose.foundation.*;
import androidx.compose.foundation.layout.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.*;
import androidx.compose.ui.unit.dp
import unimo.ui.theme.UnimoTheme
import unimo.ui.theme.applySemantics
import unimo.core.*

// Onboarding screen - first-run explanation of what the app is and is not
// (PRD §12.2, §1.7)
// Purpose: First-run explanation of what the app is and is not
// Entry points: First launch only
// Components: 2-4 pages, skippable, "Connect your first account" CTA
// User actions: Swipe/next, skip, connect
// Loading: n/a
// Empty: n/a
// Error: n/a
// Offline: Shown normally; the connect action explains it needs network
// Destination: Add Google Account

@Composable
fun OnboardingScreen(
    onSkip: () -> Unit,
    onContinue: () -> Unit,
    currentPage: Int = 0,
    totalPages: Int = 4
) {
    val scaffoldState = rememberScaffoldState()

    Scaffold(
        scaffoldState = scaffoldState,
        bottomBar = {
            // Page navigation bar
            if (currentPage < totalPages - 1) {
                // Show next button on non-last page
                Button(onClick = { onContinue() }) {
                    androidx.compose.ui.text.text("Next")
                }
            } else {
                // Show continue/get started on last page
                Button(onClick = { onContinue() }) {
                    androidx.compose.ui.text.text("Get Started")
                }
            }
        }
    ) { padding ->
        BoxSheet(
            modifier = Modifier.fillMaxSize(),
            materialTheme = UnimoTheme.theme,
        ) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterStart
            ) {
                // Page content based on current page
                when (currentPage) {
                    0 -> page1()
                    1 -> page2()
                    2 -> page3()
                    3 -> page4()
                }
            }
        }
    }
}

// Page 1: What the app is
@Composable
fun page1() {
    UnimoTheme {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterStart
        ) {
            androidx.compose.ui.text.text(
                "Your files, in one place",
                style = UnimoTheme.typography.displayLarge,
                alignment = Alignment.CenterStart
            )

            androidx.compose.ui.text.text(
                "Unified Cloud File Manager presents authorized files from\nmultiple personally-owned Google Accounts through one\nfamiliar interface.",
                style = UnimoTheme.typography.bodyLarge,
                alignment = Alignment.CenterStart,
                color = UnimoTheme.colors.TextSecondary
            )

            // Key principle callout
            androidx.compose.ui.text.text(
                "Files remain in their originating Google Drive. The product\na is a management and access layer, not a storage provider.",
                style = UnimoTheme.typography.bodyMedium,
                alignment = Alignment.CenterStart,
                color = unimo.ui.theme.colors.DriveBlue
            )
        }
    }
}

// Page 2: Key benefits
@Composable
fun page2() {
    UnimoTheme {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterStart
            ) {
            androidx.compose.ui.text.text(
                "Key Benefits",
                style = UnimoTheme.typography.displayMedium,
                alignment = Alignment.CenterStart,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Benefits list
            items(3) { index ->
                val (icon, text) = when (index) {
                    0 -> (icon = "🔍", text = "Cross-account search")
                    1 -> (icon = "📁", text = "Unified file browser")
                    2 -> (icon = "📸", text = "Gallery across accounts")
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    androidx.compose.ui.text.text(icon)
                    androidx.compose.ui.text.text(
                        text,
                        style = UnimoTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

// Page 3: Privacy assurance
@Composable
fun page3() {
    UnimoTheme {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterStart
            ) {
            androidx.compose.ui.text.text(
                "Privacy & Security",
                style = UnimoTheme.typography.displayMedium,
                alignment = Alignment.CenterStart,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            androidx.compose.ui.text.text(
                "The app adds no storage, creates no capacity, and never\nuploads your files to its own servers. Your data stays in\nyour Google Accounts, under your control.",
                style = UnimoTheme.typography.bodyLarge,
                alignment = Alignment.CenterStart,
                color = UnimoTheme.colors.TextSecondary
            )

            // Privacy controls callout
            androidx.compose.ui.text.text(
                "Connect · Disconnect · Re-authorize · Delete Account",
                style = UnimoTheme.typography.bodyMedium,
                alignment = Alignment.CenterStart,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

// Page 4: Consent and scope justification
@Composable
fun page4() {
    UnimoTheme {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterStart
            ) {
            androidx.compose.ui.text.text(
                "Account Authorization",
                style = UnimoTheme.typography.displayMedium,
                alignment = Alignment.CenterStart,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            androidx.compose.ui.text.text(
                "The app requests only the minimum scopes needed for each\nfeature. No speculative scopes are stored for later use.",
                style = UnimoTheme.typography.bodyLarge,
                alignment = Alignment.CenterStart,
                color = UnimoTheme.colors.TextSecondary
            )

            // Scope justification
            androidx.compose.ui.text.text(
                "Required scopes are plainly justified before consent, aid\ninging both user understanding and OAuth verification.",
                style = UnimoTheme.typography.bodyMedium,
                alignment = Alignment.CenterStart
            )
        }
    }
}