package com.example.spendsense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.spendsense.ui.theme.SpendsenseTheme
import navigation.NavGraph
import navigation.Screen
import utils.PreferenceManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val prefManager = remember { PreferenceManager(context) }
            val isDarkModePref by prefManager.isDarkMode.collectAsState(initial = isSystemInDarkTheme())

            SpendsenseTheme(darkTheme = isDarkModePref) {
                val navController = rememberNavController()
                val bottomBarScreens = listOf(
                    Screen.Home,
                    Screen.AddExpense,
                    Screen.AddIncome,
                    Screen.Analytics,
                    Screen.Budget
                )
                
                var showBottomBar by remember { mutableStateOf(false) }
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                
                LaunchedEffect(navBackStackEntry) {
                    val currentDestination = navBackStackEntry?.destination
                    showBottomBar = bottomBarScreens.any { it.route == currentDestination?.route }
                }

                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar {
                                val currentDestination = navBackStackEntry?.destination
                                bottomBarScreens.forEach { screen ->
                                    NavigationBarItem(
                                        icon = { Icon(screen.icon, contentDescription = null) },
                                        label = { Text(screen.title) },
                                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                        onClick = {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Surface(modifier = Modifier.padding(innerPadding)) {
                        NavGraph(
                            navController = navController, 
                            viewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                        )
                    }
                }
            }
        }
    }
}
