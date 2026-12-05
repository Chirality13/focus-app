package com.example.focusapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.focusapp.ui.home.HomeScreen
import com.example.focusapp.ui.permissions.PermissionsScreen
import com.example.focusapp.ui.standby.StandByScreen
import com.example.focusapp.ui.whitelist.WhitelistScreen
import com.example.focusapp.viewmodel.FocusViewModel
import kotlinx.serialization.Serializable

// Navigation destinations
@Serializable object PermissionsRoute : NavKey
@Serializable object HomeRoute : NavKey
@Serializable object StandByRoute : NavKey
@Serializable object WhitelistRoute : NavKey

@Composable
fun FocusNavigation(viewModel: FocusViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    // Determine initial destination
    val startDest: NavKey = when {
        uiState.isInStandByMode -> StandByRoute
        !uiState.permissionsState.canStartSession -> PermissionsRoute
        else -> HomeRoute
    }

    val backStack = rememberNavBackStack(startDest)

    // Auto-navigate to StandBy when session becomes active
    if (uiState.isInStandByMode && backStack.lastOrNull() !is StandByRoute) {
        backStack.add(StandByRoute)
    }

    // Auto-navigate back to Home when session ends
    if (!uiState.isInStandByMode && backStack.lastOrNull() is StandByRoute) {
        backStack.removeLastOrNull()
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<PermissionsRoute> {
                PermissionsScreen(
                    permissionsState = uiState.permissionsState,
                    onPermissionsComplete = {
                        backStack.removeLastOrNull()
                        backStack.add(HomeRoute)
                    }
                )
            }
            entry<HomeRoute> {
                HomeScreen(
                    uiState = uiState,
                    onSetDuration = viewModel::setSelectedDuration,
                    onOpenWhitelist = { backStack.add(WhitelistRoute) },
                    onStartSession = {
                        viewModel.startFocusSession()
                    },
                    onOpenPermissions = { backStack.add(PermissionsRoute) }
                )
            }
            entry<StandByRoute> {
                StandByScreen(
                    uiState = uiState,
                    onGiveUp = { viewModel.endFocusSession() },
                    onDismissRoast = viewModel::dismissRoast
                )
            }
            entry<WhitelistRoute> {
                WhitelistScreen(
                    installedApps = uiState.installedApps,
                    whitelistedApps = uiState.whitelistedApps,
                    onToggleApp = viewModel::toggleAppWhitelist,
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}
