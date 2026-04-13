package navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Budget : Screen("budget", "Budget", Icons.Default.Wallet)
    object Analytics : Screen("analytics", "Analytics", Icons.Default.PieChart)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object AddExpense : Screen("add_expense", "Expense", Icons.Default.RemoveCircle)
    object AddIncome : Screen("add_income", "Income", Icons.Default.AddCircle)
}
