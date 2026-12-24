package com.example.loveandpositivity.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.loveandpositivity.ui.MainViewModel
import com.example.loveandpositivity.ui.screens.BooksScreen
import com.example.loveandpositivity.ui.screens.HistoryScreen
import com.example.loveandpositivity.ui.screens.HomeScreen
import com.example.loveandpositivity.ui.screens.LibraryScreen
import com.example.loveandpositivity.ui.screens.ScheduleScreen
import com.example.loveandpositivity.ui.screens.SettingsScreen
import com.example.loveandpositivity.ui.screens.StatusStudioScreen

private data class Tab(val base: String, val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", "home", "Accueil", Icons.Default.Home),
    Tab("library", "library?fav=false", "Messages", Icons.Default.Email),
    Tab("schedule", "schedule", "Programmer", Icons.Default.Event),
    Tab("history", "history", "Historique", Icons.Default.History),
    Tab("settings", "settings", "Réglages", Icons.Default.Settings)
)

fun NavController.go(route: String) {
    navigate(route) {
        popUpTo("home")
        launchSingleTop = true
    }
}

@Composable
fun AppRoot() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: "home"

    Scaffold(
        bottomBar = {
            if (route != "status") {
                NavigationBar {
                    tabs.forEach { t ->
                        NavigationBarItem(
                            selected = route.startsWith(t.base),
                            onClick = { nav.go(t.route) },
                            icon = { Icon(t.icon, contentDescription = t.label) },
                            label = { Text(t.label, maxLines = 1, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }
    ) { pad ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(pad)) {
            composable("home") { HomeScreen(vm, nav) }
            composable("books") { BooksScreen { nav.popBackStack() } }
            composable(
                "library?fav={fav}",
                arguments = listOf(navArgument("fav") { type = NavType.BoolType; defaultValue = false })
            ) { e -> LibraryScreen(vm, e.arguments?.getBoolean("fav") ?: false) { nav.go("status") } }
            composable(
                "schedule?edit={edit}",
                arguments = listOf(navArgument("edit") { type = NavType.LongType; defaultValue = -1L })
            ) { e ->
                val id = e.arguments?.getLong("edit") ?: -1L
                ScheduleScreen(vm, nav, if (id >= 0) id else null)
            }
            composable("history") { HistoryScreen(vm, nav) }
            composable("settings") { SettingsScreen(vm) }
            composable("status") { StatusStudioScreen(vm) { nav.popBackStack() } }
        }
    }
}
