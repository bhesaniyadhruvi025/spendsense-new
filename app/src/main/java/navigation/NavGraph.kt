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
    
    // Reactively observe the username. If it's null/empty, the user is not authenticated.
    val userName by prefManager.userName.collectAsState(initial = null)
    val isAuthenticated = !userName.isNullOrBlank()

    if (showSplash) {
        SplashScreen(onTimeout = { showSplash = false })
    } else if (!isAuthenticated) {
        AuthenticationScreen(onAuthenticated = { 
            // Navigation handled by state change of isAuthenticated
        })
    } else {
        NavHost(navController, startDestination = Screen.Home.route) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onAddExpenseClick = { navController.navigate(Screen.AddExpense.route) },
                    onAddIncomeClick = { navController.navigate(Screen.AddIncome.route) },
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
            
            composable(Screen.AddExpense.route) {
                AddExpenseScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(Screen.AddIncome.route) {
                AddIncomeScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
