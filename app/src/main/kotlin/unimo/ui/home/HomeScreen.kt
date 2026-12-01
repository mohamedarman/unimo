package unimo.ui.home

import androidx.compose.foundation.*;
import androidx.compose.foundation.layout.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.*;
import androidx.compose.ui.unit.dp
import unimo.ui.theme.UnimoTheme
import unimo.ui.theme.applySemantics
import unimo.core.*
import unimo.domain.*
import unimo.data.repository.*

// Home screen - orientation and fast entry to common tasks
// (PRD §12.5, §11. Navigation rules)
// Purpose: Orientation and fast entry to common tasks
// Entry points: Default after login
// Components: Title, search entry, accounts summary strip, quick actions,
//   category tiles, recent files list
// User actions: Search, navigate, upload, refresh, add account, open account
// Loading: Skeletons for recent and category sections; never a full-screen blocking spinner
// Empty: "No accounts connected" → primary CTA Add Google Account;
//   secondary "Why connect more than one?"
// Error: Per-section errors; a failed account shows an inline status
// Offline: Offline banner; cached content labelled "Last updated <time>"
// Destination: Search, Files, Gallery, Accounts, Upload, Settings

@Composable
fun HomeScreen(
    accountCount: Int,
    onAddAccount: () -> Unit,
    onRefresh: () -> Unit,
    onSearch: (String) -> Unit
) {
    val scaffoldState = rememberScaffoldState()

    Scaffold(
        scaffoldState = scaffoldState,
        bottomBar = {
            // Bottom navigation: Home · Files · Search · Accounts
            BottomNavigation(
                selectedIndex = 0,
                onSelect = { }
            ) {
                BottomNavigationItem(
                    icon = { androidx.compose.ui.graphics(Icons.Home) }
                ) {
                    androidx.compose.ui.text.text("Home")
                }
                BottomNavigationItem(
                    icon = { androidx.compose.ui.graphics(Icons.Files) }
                ) {
                    androidx.compose.ui.text.text("Files")
                }
                BottomNavigationItem(
                    icon = { androidx.compose.ui.graphics(Icons.Search) }
                ) {
                    androidx.compose.ui.text.text("Search")
                }
                BottomNavigationItem(
                    icon = { androidx.compose.ui.graphics Icons.AccountBox }
                ) {
                    androidx.compose.ui.text.text("Accounts")
                }
            }
        }
    ) { padding ->
        // Check if accounts are connected
        // If no accounts: show "no accounts connected" state
        // If accounts: show unified home with categories and recent files

        if (accountCount == 0) {
            noAccountsState(onAddAccount)
        } else {
            homeWithAccountsState(
                onRefresh = onRefresh,
                onAddAccount = onAddAccount,
                onSearch = onSearch
            )
        }
    }
}

// State when no accounts are connected
@Composable
fun noAccountsState(
    onAddAccount: () -> Unit
) {
    UnimoTheme {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterStart
        ) {
            // Banner explaining the app
            androidx.compose.ui.text.text(
                "Unified Cloud File Manager",
                style = UnimoTheme.typography.displayLarge,
                alignment = Alignment.CenterStart
            )

            androidx.compose.ui.text.text(
                "A unified interface for managing authorized files across\nmultiple Google Accounts.",
                style = UnimoTheme.typography.bodyMedium,
                alignment = Alignment.CenterStart,
                color = UnimoTheme.colors.TextSecondary
            )

            // Privacy assurance
            androidx.compose.ui.text.text(
                "Files remain in your Google Accounts. The app adds no storage.",
                style = UnimoTheme.typography.bodySmall,
                alignment = Alignment.CenterStart
            )

            // Primary CTA - Add Google Account
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onAddAccount) {
                androidx.compose.ui.text.text("Connect Google Account")
            }

            // Secondary CTA - Why connect more than one?
            androidx.compose.ui.text.text(
                "Why connect more than one account?",
                style = UnimoTheme.typography.bodySmall,
                alignment = Alignment.CenterStart,
                color = UnimoTheme.colors.TextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))
            
            // Disclaimer
            androidx.compose.ui.text.text(
                "Storage remains owned, metered, and enforced by each respective Google Account.",
                style = UnimoTheme.typography.bodySmall,
                alignment = Alignment.CenterStart,
                color = UnimoTheme.colors.TextSecondary
            )
        }
    }
}

// Home state with accounts connected
@Composable
fun homeWithAccountsState(
    onRefresh: () -> Unit,
    onAddAccount: () -> Unit,
    onSearch: (String) -> Unit
) {
    UnimoTheme {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            // Header section
            HeaderSection(
                onRefresh = onRefresh,
                onAddAccount = onAddAccount,
                onSearch = onSearch
            )

            // Category tiles (Photos, Videos, Documents, etc.)
            CategoryTiles()

            // Recent files section
            RecentFilesSection()
        }
    }
}

// Header section with accounts summary, search, and quick actions
@Composable
fun HeaderSection(
    onRefresh: () -> Unit,
    onAddAccount: () -> Unit,
    onSearch: (String) -> Unit
) {
    UnimoTheme {
        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // Accounts summary strip
            AccountsSummaryStrip()

            // Search entry
            SearchEntry(onSearch = onSearch)

            // Quick actions
            QuickActions(
                onUpload = { /* TODO: open upload flow */ },
                onRefresh = onRefresh
            )
        }
    }
}

// Accounts summary strip - shows status per account
@Composable
fun AccountsSummaryStrip() {
    UnimoTheme {
        // Placeholder - in production, this would show per-account status chips
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            androidx.compose.ui.text.text(
                "Accounts Summary",
                style = UnimoTheme.typography.titleSmall
            )
            androidx.compose.ui.text.text(
                "No accounts connected",
                style = UnimoTheme.typography.bodySmall,
                color = UnimoTheme.colors.TextSecondary
            )
        }
    }
}

// Search entry field
@Composable
fun SearchEntry(
    onSearch: (String) -> Unit
) {
    UnimoTheme {
        TextField(
            value = "",
            onValueChange = { /* TODO: handle search */ },
            placeholder = "Search files...",
            modifier = Modifier.fillMaxWidth(),
            label = { androidx.compose.ui.text.text("Search") },
            trailingIcon = {
                androidx.compose.ui.text.text("clear")
            }
        )
    }
}

// Quick actions (Upload, Refresh, Add account)
@Composable
fun QuickActions(
    onUpload: () -> Unit,
    onRefresh: () -> Unit
) {
    UnimoTheme {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Upload FAB-like action
            if (onUpload != null) {
                androidx.compose.ui.text.text("Upload")
                    .onClick { onUpload() }
            }

            // Refresh action
            Button(onClick = onRefresh) {
                androidx.compose.ui.text.text("Refresh")
            }
        }
    }
}

// Recent files section
@Composable
fun RecentFilesSection() {
    UnimoTheme {
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                arrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                androidx.compose.ui.text.text(
                    "Recent Files",
                    style = UnimoTheme.typography.titleSmall
                )
                // Placeholder for recent files grid
                androidx.compose.ui.text.text(
                    "No recent files",
                    style = UnimoTheme.typography.bodySmall,
                    color = UnimoTheme.colors.TextSecondary
                )
            }
        }
    }
}