@file:OptIn(androidx.compose.animation.ExperimentalAnimationApi::class)

package com.example.loveandpositivity.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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

/**
 * Navigation principale — refonte visuelle uniquement :
 * barre inférieure aux couleurs du thème (indicateur violet clair,
 * icône pleine pour l'onglet actif, contour sinon), transitions
 * douces entre écrans, et barre masquée sur les écrans secondaires
 * plein écran (Studio de statuts, Livres).
 * Les routes, libellés (« Accueil », « Messages », « Programmer »,
 * « Historique », « Réglages ») et descriptions restent inchangés.
 */
private data class Tab(
    val base: String,
    val route: String,
    val label: String,
    val icon: ImageVector,
    val iconOutlined: ImageVector
)

private val tabs = listOf(
    Tab("home", "home", "Accueil", Icons.Default.Home, Icons.Outlined.Home),
    Tab("library", "library?fav=false", "Messages", Icons.Default.Email, Icons.Outlined.Email),
    Tab("schedule", "schedule", "Programmer", Icons.Default.Event, Icons.Outlined.Event),
    Tab("history", "history", "Historique", Icons.Default.History, Icons.Outlined.History),
    Tab("settings", "settings", "Réglages", Icons.Default.Settings, Icons.Outlined.Settings)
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
    val hideBottomBar = route == "status" || route == "books"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (!hideBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp
                ) {
                    tabs.forEach { t ->
                        val selected = route.startsWith(t.base)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { nav.go(t.route) },
                            icon = {
                                Icon(
                                    if (selected) t.icon else t.iconOutlined,
                                    contentDescription = t.label
                                )
                            },
                            label = {
                                Text(
                                    t.label,
                                    maxLines = 1,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { pad ->
        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier.padding(pad),
            enterTransition = {
                fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 12 }
            },
            exitTransition = {
                fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -it / 12 }
            },
            popEnterTransition = {
                fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 12 }
            },
            popExitTransition = {
                fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { it / 12 }
            }
        ) {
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
