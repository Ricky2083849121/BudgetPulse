package com.example.budgetpulse.ui.navigation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

/**
 * The frame of the app: navigation bar + the screen content.
 * Phone  -> bottom bar.  Tablet / wide screen -> side rail.
 */
@Composable
fun BudgetPulseRoot(windowSize: WindowSizeClass) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // Only show the bar on the 5 main tabs (not on Login or the form).
    val showNav = topLevelDestinations.any { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.screen.route } == true
    }
    val useRail = windowSize.widthSizeClass != WindowWidthSizeClass.Compact

    fun goTo(screen: Screen) {
        navController.navigate(screen.route) {
            popUpTo(Screen.Dashboard.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showNav && !useRail) {
                NavigationBar {
                    topLevelDestinations.forEach { dest ->
                        NavigationBarItem(
                            selected = currentDestination?.hierarchy
                                ?.any { it.route == dest.screen.route } == true,
                            onClick = { goTo(dest.screen) },
                            icon = { Icon(dest.icon, contentDescription = null) },
                            label = { Text(dest.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(modifier = Modifier.padding(innerPadding)) {
            if (showNav && useRail) {
                NavigationRail {
                    topLevelDestinations.forEach { dest ->
                        NavigationRailItem(
                            selected = currentDestination?.hierarchy
                                ?.any { it.route == dest.screen.route } == true,
                            onClick = { goTo(dest.screen) },
                            icon = { Icon(dest.icon, contentDescription = null) },
                            label = { Text(dest.label) }
                        )
                    }
                }
            }
            BudgetPulseNavHost(
                navController = navController,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
