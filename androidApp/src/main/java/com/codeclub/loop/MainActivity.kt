package com.codeclub.loop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.codeclub.loop.ui.feed.FeedScreen
import com.codeclub.loop.ui.feed.SearchScreen
import com.codeclub.loop.ui.feed.TopPostsScreen
import com.codeclub.loop.ui.navigation.FeedRoute
import com.codeclub.loop.ui.navigation.NewPostRoute
import com.codeclub.loop.ui.navigation.SearchRoute
import com.codeclub.loop.ui.navigation.TopPostsRoute
import com.codeclub.loop.ui.newpost.NewPostScreen
import com.codeclub.loop.ui.theme.LoopTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoopTheme {
                LoopApp()
            }
        }
    }
}

/** Položka spodní navigační lišty. */
private data class BottomNavItem<T : Any>(
    val route: T,
    val label: String,
    val icon: ImageVector,
)

private val bottomNavItems = listOf(
    BottomNavItem(FeedRoute, "Feed", Icons.Filled.Home),
    BottomNavItem(NewPostRoute, "Přidat", Icons.Filled.AddBox),
    BottomNavItem(SearchRoute, "Hledat", Icons.Filled.Search),
    BottomNavItem(TopPostsRoute, "Top", Icons.Filled.EmojiEvents),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoopApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Loop") })
        },
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                // Nevrší obrazovky na sebe při opakovaném klikání na záložky.
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = FeedRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<FeedRoute> {
                FeedScreen()
            }
            composable<NewPostRoute> {
                NewPostScreen(
                    onPostPublished = {
                        // Po publikování se vrátíme na feed.
                        navController.navigate(FeedRoute) {
                            popUpTo(FeedRoute) { inclusive = true }
                        }
                    },
                )
            }
            composable<SearchRoute> { SearchScreen() }
            composable<TopPostsRoute> { TopPostsScreen() }
        }
    }
}
