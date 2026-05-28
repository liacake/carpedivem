package liacake.carpedivem.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import liacake.carpedivem.R
import liacake.carpedivem.ui.screens.card.CardDetailScreen
import liacake.carpedivem.ui.screens.card.CardSearchScreen
import liacake.carpedivem.ui.screens.deck.DeckEditorScreen
import liacake.carpedivem.ui.screens.deck.DeckListScreen
import liacake.carpedivem.ui.screens.tools.ToolsScreen

sealed class Screen(val route: String) {
    data object CardSearch : Screen("cards")
    data object CardDetail : Screen("cards/{cardId}") {
        fun createRoute(cardId: Long) = "cards/$cardId"
    }
    data object DeckList : Screen("decks")
    data object DeckEditor : Screen("decks/{deckId}") {
        fun createRoute(deckId: Long) = "decks/$deckId"
    }
    data object Tools : Screen("tools")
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
)

@Composable
fun YgoNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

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
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Screen.CardSearch.route) {
                CardSearchScreen(
                    onCardClick = { cardId ->
                        navController.navigate(Screen.CardDetail.createRoute(cardId))
                    }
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
                    onAddToDeck = { /* TODO: show deck picker dialog */ },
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
                )
            }
            composable(Screen.Tools.route) {
                ToolsScreen()
            }
        }
    }
}
