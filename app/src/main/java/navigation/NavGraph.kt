package navigation

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import kotlinx.coroutines.flow.first
import screens.*
import utils.PreferenceManager
import viewmodel.FinanceViewModel

@Composable
fun NavGraph(navController: NavHostController, viewModel: FinanceViewModel) {
    val context = LocalContext.current
    val prefManager = remember { PreferenceManager(context) }
    
    var showSplash by remember { mutableStateOf(true) }
    var isAuthenticated by remember { mutableStateOf<Boolean?>(null) }

    // Persistent authentication check
    LaunchedEffect(Unit) {
        val name = prefManager.userName.first()
        isAuthenticated = !name.isNullOrBlank()
    }

    if (showSplash || isAuthenticated == null) {
        SplashScreen(onTimeout = { showSplash = false })
    } else if (isAuthenticated == false) {
        AuthenticationScreen(onAuthenticated = { isAuthenticated = true })
    } else {
        NavHost(navController, startDestination = Screen.Home.route) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onAddExpenseClick = { navController.navigate("add_expense") },
                    onAddIncomeClick = { navController.navigate("add_income") },
                    onSettingsClick = { navController.navigate(Screen.Settings.route) },
                    onAnalyticsClick = { navController.navigate(Screen.Analytics.route) },
                    onBudgetClick = { navController.navigate(Screen.Budget.route) }
                )
            }
            composable(Screen.Budget.route) {
                BudgetScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(Screen.Analytics.route) {
                AnalyticsScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
            
            composable("add_expense") {
                AddExpenseScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable("add_income") {
                AddIncomeScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
