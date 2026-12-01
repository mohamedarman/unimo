package unimo.ui.account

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
import unimo.data.cache.*

// Account Gate screen - manage connected Google Accounts
// (PRD §12.19, §6.2, §10.2)
// Purpose: Full transparency and control for one account
// Entry points: Accounts list, Home error CTAs, Splash routing
// Components: Identity block, status, granted scopes with plain-language effects,
//   last successful operation, actions (Re-authorize, Refresh, Disconnect),
//   "What this app can access"
// User actions: Re-authorize, refresh, disconnect, copy identifier
// Loading: While refreshing
// Empty: n/a
// Error: Specific states for revoked, blocked, network-failed
// Permission: Central
// Offline: Last-known, qualified
// Destination: Re-authorization, Drive in browser, confirmation dialogs

@Composable
fun AccountGateScreen(
    account: LocalAccountId,
    onReauthorize: () -> Unit,
    onRefresh: () -> Unit,
    onDisconnect: () -> Unit,
    onDetails: () -> Unit
) {
    val scaffoldState = rememberScaffoldState()

    Scaffold(
        scaffoldState = scaffoldState,
        bottomBar = {
            BottomNavigation(
                selectedIndex = 0,
                onSelect = { }
            ) {
                BottomNavigationItem(
                    icon = { androidx.compose.ui.graphics Icons.Files }
                ) {
                    androidx.compose.ui.text.text("Files")
                }
                BottomNavigationItem(
                    icon = { androidx.compose.ui.graphics Icons.Search }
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
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterStart
        ) {
            // Account identity section
            AccountIdentityBlock(account = account)

            // Status and actions
            AccountStatusSection(
                account = account,
                onReauthorize = onReauthorize,
                onRefresh = onRefresh,
                onDisconnect = onDisconnect
            )

            // What this app can access
            AccountCapabilitiesSection(account = account)
        }
    }
}

// Account identity block - shows which account is displaying
@Composable
fun AccountIdentityBlock(
    account: LocalAccountId
) {
    UnimoTheme {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(
                arrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterStart
            ) {
                // Account badge with email
                androidx.compose.ui.text.text(
                    "Account: ${account.value.substring(0, 20)}...",
                    style = UnimoTheme.typography.titleMedium,
                    alignment = Alignment.CenterStart
                )

                // Status chip
                when (account.connectionStatus) {
                    unimo.domain.ConnectionStatus.CONNECTED -> {
                        androidx.compose.ui.text.text(
                            "Status: Connected",
                            style = UnimoTheme.typography.bodySmall,
                            color = unimo.ui.theme.colors.Seagreen
                        )
                    }
                    unimo.domain.ConnectionStatus.NEEDS_REAUTHORIZATION -> {
                        androidx.compose.ui.text.text(
                            "Status: Needs re-authorization",
                            style = UnimoTheme.typography.bodySmall,
                            color = unimo.ui.theme.colors.DriveBlue
                        )
                    }
                    unimo.domain.ConnectionStatus.REVOKED -> {
                        androidx.compose.ui.text.text(
                            "Status: Revoked",
                            style = UnimoTheme.typography.bodySmall,
                            color = unimo.ui.theme.colors.ErrorRed
                        )
                    }
                    else -> {
                        androidx.compose.ui.text.text(
                            "Status: Error",
                            style = UnimoTheme.typography.bodySmall,
                            color = unimo.ui.theme.colors.ErrorRed
                        )
                    }
                }
            }
        }
    }
}

// Account status section - shows status and actions
@Composable
fun AccountStatusSection(
    account: LocalAccountId,
    onReauthorize: () -> Unit,
    onRefresh: () -> Unit,
    onDisconnect: () -> Unit
) {
    UnimoTheme {
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                arrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterStart
            ) {
                androidx.compose.ui.text.text(
                    "Account Status",
                    style = UnimoTheme.typography.titleSmall
                )

                // Status display
                when (account.connectionStatus) {
                    unimo.domain.ConnectionStatus.CONNECTED -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.ui.text.text("Last sync: ")
                            // Would show actual last sync time
                            androidx.compose.ui.text.text("Just now", color = UnimoTheme.colors.TextSecondary)
                        }
                    }
                    unimo.domain.ConnectionStatus.NEEDS_REAUTHORIZATION -> {
                        androidx.compose.ui.text.text(
                            "This account needs to be reconnected. "
                                + "Please re-authorize to restore access.",
                            style = UnimoTheme.typography.bodySmall,
                            color = unimo.ui.theme.colors.DriveBlue
                        )

                        Button(onClick = onReauthorize) {
                            androidx.compose.ui.text.text("Re-authorize")
                        }
                    }
                    unimo.domain.ConnectionStatus.REVOKED -> {
                        androidx.compose.ui.text.text(
                            "Access has been revoked from this Google Account.",
                            style = UnimoTheme.typography.bodySmall,
                            color = unimo.ui.theme.colors.ErrorRed
                        )

                        Button(onClick = onDisconnect) {
                            androidx.compose.ui.text.text("Remove Account")
                        }
                    }
                    else -> {
                        androidx.compose.ui.text.text(
                            "An error occurred while loading account status.",
                            style = UnimoTheme.typography.bodySmall,
                            color = unimo.ui.theme.colors.ErrorRed
                        )
                    }
                }

                // Action buttons
                if (account.connectionStatus == unimo.domain.ConnectionStatus.CONNECTED) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Button(onClick = onRefresh) {
                            androidx.compose.ui.text.text("Refresh")
                        }

                        Button(
                            onClick = onDisconnect,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = unimo.ui.theme.colors.ErrorRed
                            )
                        ) {
                            androidx.compose.ui.text.text(
                                "Disconnect",
                                style = androidx.compose.ui.text.copyStyle.copy(
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// Account capabilities section - shows what this app can access
@Composable
fun AccountCapabilitiesSection(
    account: LocalAccountId
) {
    UnimoTheme {
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                arrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterStart
            ) {
                androidx.compose.ui.text.text(
                    "What This App Can Access",
                    style = UnimoTheme.typography.titleSmall
                )

                // Capabilities based on granted scopes
                // In production, these would come from the actual granted scopes
                val capabilities = listOf(
                    " Browse files",
                    " Download files",
                    " View details",
                    " Share files",
                    " Open with"
                )

                items(capabilities.size) { index ->
                    val capability = capabilities[index]
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        androidx.compose.ui.text.text(
                            "• $capability",
                            style = UnimoTheme.typography.bodySmall,
                            color = UnimoTheme.colors.TextSecondary
                        )
                    }
                }
            }
        }
    }
}