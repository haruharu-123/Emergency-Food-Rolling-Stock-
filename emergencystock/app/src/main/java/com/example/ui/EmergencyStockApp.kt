package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.addedit.AddEditItemScreen
import com.example.ui.addedit.AddEditItemViewModel
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.dashboard.DashboardViewModel
import com.example.ui.inventory.InventoryListScreen
import com.example.ui.inventory.InventoryViewModel
import com.example.ui.navigation.NavigationItem
import com.example.ui.navigation.Screen

@Composable
fun EmergencyStockApp(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(Screen.Dashboard.route, Screen.Inventory.route)

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.testTag("app_bottom_bar")
                ) {
                    val items = listOf(NavigationItem.DASHBOARD, NavigationItem.INVENTORY)
                    items.forEach { item ->
                        val selected = currentRoute == item.screen.route
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = { Text(item.title) },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("nav_item_${item.screen.route}")
                        )
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                val dashboardViewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onNavigateToInventory = {
                        navController.navigate(Screen.Inventory.route)
                    },
                    onNavigateToAddItem = {
                        navController.navigate(Screen.AddItem.route)
                    },
                    onNavigateToEditItem = { itemId ->
                        navController.navigate(Screen.EditItem.createRoute(itemId))
                    }
                )
            }

            composable(Screen.Inventory.route) {
                val inventoryViewModel: InventoryViewModel = viewModel(factory = InventoryViewModel.Factory)
                InventoryListScreen(
                    viewModel = inventoryViewModel,
                    onNavigateToAddItem = {
                        navController.navigate(Screen.AddItem.route)
                    },
                    onNavigateToEditItem = { itemId ->
                        navController.navigate(Screen.EditItem.createRoute(itemId))
                    }
                )
            }

            composable(Screen.AddItem.route) {
                val addEditViewModel: AddEditItemViewModel = viewModel(factory = AddEditItemViewModel.Factory)
                AddEditItemScreen(
                    itemId = 0L,
                    viewModel = addEditViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Screen.EditItem.route,
                arguments = listOf(
                    navArgument("itemId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getLong("itemId") ?: 0L
                val addEditViewModel: AddEditItemViewModel = viewModel(factory = AddEditItemViewModel.Factory)
                AddEditItemScreen(
                    itemId = itemId,
                    viewModel = addEditViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
