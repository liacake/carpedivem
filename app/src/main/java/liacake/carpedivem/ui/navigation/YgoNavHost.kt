package liacake.carpedivem.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import liacake.carpedivem.R
import androidx.hilt.navigation.compose.hiltViewModel
import liacake.carpedivem.ui.MainViewModel
import liacake.carpedivem.ui.screens.card.CardDetailScreen
import liacake.carpedivem.ui.screens.card.CardSearchScreen
import liacake.carpedivem.ui.screens.deck.DeckEditorScreen
import liacake.carpedivem.ui.screens.deck.DeckListScreen
import liacake.carpedivem.ui.screens.settings.SettingsScreen
import liacake.carpedivem.ui.screens.tools.ToolsScreen

sealed class Screen(val route: String) {
    data object CardSearch : Screen("cards?type={type}&race={race}&attribute={attribute}&archetype={archetype}") {
        fun createRoute(
            type: String? = null,
            race: String? = null,
            attribute: String? = null,
            archetype: String? = null
        ): String {
            val params = listOfNotNull(
                type?.let { "type=$it" },
                race?.let { "race=$it" },
                attribute?.let { "attribute=$it" },
                archetype?.let { "archetype=$it" }
            ).joinToString("&")
            return if (params.isEmpty()) "cards" else "cards?$params"
        }
    }
    data object CardDetail : Screen("cards/{cardId}") {
        fun createRoute(cardId: Long) = "cards/$cardId"
    }
    data object DeckList : Screen("decks")
    data object DeckEditor : Screen("decks/{deckId}") {
        fun createRoute(deckId: Long) = "decks/$deckId"
    }
    data object Tools : Screen("tools")
    data object Settings : Screen("settings")
}

private data class TopLevelRoute(
    val screen: Screen,
    val labelRes: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

private val topLevelRoutes = listOf(
    TopLevelRoute(Screen.CardSearch, R.string.nav_cards, Icons.Default.Search),
    TopLevelRoute(Screen.DeckList, R.string.nav_decks, Icons.Default.LibraryBooks),
    TopLevelRoute(Screen.Tools, R.string.nav_tools, Icons.Default.Build),
    TopLevelRoute(Screen.Settings, R.string.nav_settings, Icons.Default.Settings),
)

@Composable
fun YgoNavHost(
    viewModel: MainViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val syncState by viewModel.syncState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    topLevelRoutes.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = stringResource(item.labelRes)) },
                            label = { Text(stringResource(item.labelRes)) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.CardSearch.route,
                modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
            ) {
                composable(
                    route = Screen.CardSearch.route,
                    arguments = listOf(
                        navArgument("type") { type = NavType.StringType; nullable = true },
                        navArgument("race") { type = NavType.StringType; nullable = true },
                        navArgument("attribute") { type = NavType.StringType; nullable = true },
                        navArgument("archetype") { type = NavType.StringType; nullable = true }
                    )
                ) { backStackEntry ->
                    val type = backStackEntry.arguments?.getString("type")
                    val race = backStackEntry.arguments?.getString("race")
                    val attribute = backStackEntry.arguments?.getString("attribute")
                    val archetype = backStackEntry.arguments?.getString("archetype")

                    CardSearchScreen(
                        onCardClick = { cardId ->
                            navController.navigate(Screen.CardDetail.createRoute(cardId))
                        },
                        initialType = type,
                        initialRace = race,
                        initialAttribute = attribute,
                        initialArchetype = archetype
                    )
                }
                composable(
                    route = Screen.CardDetail.route,
                    arguments = listOf(navArgument("cardId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val cardId = backStackEntry.arguments?.getLong("cardId") ?: return@composable
                    CardDetailScreen(
                        cardId = cardId,
                        onBack = { navController.popBackStack() },
                        onSearchFilter = { type, race, attribute, archetype ->
                            navController.navigate(Screen.CardSearch.createRoute(type, race, attribute, archetype)) {
                                popUpTo(Screen.CardSearch.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.DeckList.route) {
                    DeckListScreen(
                        onDeckClick = { deckId ->
                            navController.navigate(Screen.DeckEditor.createRoute(deckId))
                        }
                    )
                }
                composable(
                    route = Screen.DeckEditor.route,
                    arguments = listOf(navArgument("deckId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val deckId = backStackEntry.arguments?.getLong("deckId") ?: return@composable
                    DeckEditorScreen(
                        deckId = deckId,
                        onBack = { navController.popBackStack() },
                        onSearchCard = { navController.navigate(Screen.CardSearch.route) },
                        onCardClick = { cardId ->
                            navController.navigate(Screen.CardDetail.createRoute(cardId))
                        }
                    )
                }
                composable(Screen.Tools.route) {
                    ToolsScreen()
                }
                composable(Screen.Settings.route) {
                    SettingsScreen()
                }
            }
        }

        if (syncState.isSyncing) {
            AutoSyncOverlay(syncState.progress, syncState.total)
        }
    }
}

@Composable
private fun AutoSyncOverlay(progress: Int, total: Int) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        modifier = Modifier.fillMaxSize(),
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.cache_syncing),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { if (total > 0) progress.toFloat() / total else 0f },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(8.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.settings_sync_progress, progress, total),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
