package screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import model.Expense
import model.Income
import utils.PreferenceManager
import viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

data class TransactionUIModel(
    val id: Int,
    val amount: Double,
    val category: String,
    val date: String,
    val note: String?,
    val isExpense: Boolean,
    val originalObject: Any
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: FinanceViewModel, 
    onAddExpenseClick: () -> Unit,
    onAddIncomeClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    onBudgetClick: () -> Unit
) {
    val context = LocalContext.current
    val prefManager = remember { PreferenceManager(context) }
    val userName by prefManager.userName.collectAsState(initial = "User")
    val currencySymbol by prefManager.currency.collectAsState(initial = "₹")
    val isDarkMode by prefManager.isDarkMode.collectAsState(initial = false)

    val expenses by viewModel.expenses.observeAsState(emptyList())
    val incomes by viewModel.income.observeAsState(emptyList())
    val currentBudget by viewModel.currentBudget.observeAsState()
    
    val totalExpense = expenses.sumOf { it.amount }
    val totalIncome = incomes.sumOf { it.amount }
    val balance = totalIncome - totalExpense

    var selectedTransaction by remember { mutableStateOf<TransactionUIModel?>(null) }
    var showActionDialog by remember { mutableStateOf(false) }
    
    // Budget Alert Logic
    var showLowBudgetAlert by remember { mutableStateOf(false) }
    var hasAlertedForCurrentBudget by remember { mutableStateOf(false) }
    
    val budgetLimit = currentBudget?.limitAmount ?: 0.0
    val remainingAmount = budgetLimit - totalExpense
    val remainingPercentage = if (budgetLimit > 0) remainingAmount / budgetLimit else 1.0

    // Trigger alert if remaining budget is 20% or less
    LaunchedEffect(totalExpense, budgetLimit) {
        if (budgetLimit > 0 && remainingPercentage <= 0.2 && remainingPercentage > 0 && !hasAlertedForCurrentBudget) {
            showLowBudgetAlert = true
            hasAlertedForCurrentBudget = true
        } else if (remainingPercentage > 0.2) {
            hasAlertedForCurrentBudget = false
        }
    }

    val allTransactions = remember(expenses, incomes) {
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val combined = mutableListOf<TransactionUIModel>()
        
        combined.addAll(expenses.map { 
            TransactionUIModel(it.id, it.amount, it.category, it.date, it.note, true, it) 
        })
        combined.addAll(incomes.map { 
            TransactionUIModel(it.id, it.amount, it.source, it.date, it.note, false, it) 
        })
        
        combined.sortedByDescending { 
            try { dateFormat.parse(it.date) } catch (e: Exception) { Date(0) }
        }
    }

    val backgroundColor = if (isDarkMode) Color.Black else Color(0xFFF5F7FA)
    val cardColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
    val textColor = if (isDarkMode) Color.White else Color.Black

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // Top Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1E88E5))
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "SpendSense",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Hi, ${userName ?: "User"} 👋",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                }
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Balance Card
            item {
                BalanceCard(balance, totalIncome, totalExpense, currencySymbol ?: "₹", cardColor)
            }

            // Budget Progress Card
            item {
                BudgetProgressCard(totalExpense, budgetLimit, currencySymbol ?: "₹", cardColor, textColor)
            }

            // Recent Transactions Header
            item {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(top = 8.dp),
                    color = textColor
                )
            }

            if (allTransactions.isEmpty()) {
                item { EmptyState() }
            } else {
                items(allTransactions.take(15)) { transaction ->
                    TransactionItem(
                        transaction = transaction, 
                        currency = currencySymbol ?: "₹",
                        cardColor = cardColor,
                        textColor = textColor,
                        onClick = {
                            selectedTransaction = transaction
                            showActionDialog = true
                        }
                    )
                }
            }
            
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    // Low Budget Alert Dialog
    if (showLowBudgetAlert) {
        AlertDialog(
            onDismissRequest = { showLowBudgetAlert = false },
            containerColor = cardColor,
            title = { Text("Budget Warning ⚠️", fontWeight = FontWeight.Bold, color = textColor) },
            text = { Text("You have used over 80% of your monthly budget. Only ${currencySymbol}${String.format("%.0f", remainingAmount)} remaining.", color = textColor) },
            confirmButton = {
                Button(onClick = { showLowBudgetAlert = false }) {
                    Text("Got it")
                }
            }
        )
    }

    if (showActionDialog && selectedTransaction != null) {
        AlertDialog(
            onDismissRequest = { showActionDialog = false },
            containerColor = cardColor,
            title = { Text("Modify Transaction", fontWeight = FontWeight.Bold, color = textColor) },
            text = { 
                Column {
                    Text("${selectedTransaction!!.category}: ₹${selectedTransaction!!.amount}", color = textColor)
                    Text(selectedTransaction!!.date, fontSize = 12.sp, color = Color.Gray)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val original = selectedTransaction!!.originalObject
                        if (original is Expense) viewModel.deleteExpense(original)
                        else if (original is Income) viewModel.deleteIncome(original as Income)
                        showActionDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showActionDialog = false
                    }
                ) {
                    Text("Cancel", color = if (isDarkMode) Color(0xFF1E88E5) else Color.Unspecified)
                }
            }
        )
    }
}

@Composable
fun BalanceCard(balance: Double, income: Double, expense: Double, currency: String, cardColor: Color) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF43A047), Color(0xFF1B5E20))
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "This Month's Balance",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
                Text(
                    text = "$currency${String.format(Locale.getDefault(), "%,.2f", balance)}",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MiniInfoRow(Icons.Default.ArrowUpward, "Income", "$currency${String.format(Locale.getDefault(), "%,.0f", income)}")
                    MiniInfoRow(Icons.Default.ArrowDownward, "Expense", "$currency${String.format(Locale.getDefault(), "%,.0f", expense)}")
                }
            }
        }
    }
}

@Composable
fun MiniInfoRow(icon: ImageVector, label: String, amount: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(Color.White.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            Text(amount, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BudgetProgressCard(spent: Double, limit: Double, currency: String, cardColor: Color, textColor: Color) {
    val progress = if (limit > 0) (spent / limit).toFloat().coerceIn(0f, 1f) else 0f
    val percentage = (progress * 100).toInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Monthly Budget", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                Text("$percentage% used", color = Color(0xFFFFA000), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = Color(0xFFFFA000),
                trackColor = Color(0xFFEEEEEE),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$currency${spent.toInt()} of $currency${limit.toInt()}",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun TransactionItem(transaction: TransactionUIModel, currency: String, cardColor: Color, textColor: Color, onClick: () -> Unit) {
    val (icon, color) = getCategoryMeta(transaction.category)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.category,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = textColor
                )
                Text(
                    text = "${transaction.note ?: ""} • ${transaction.date}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            
            Text(
                text = "${if (transaction.isExpense) "-" else "+"}$currency${transaction.amount.toInt()}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (transaction.isExpense) Color(0xFFD32F2F) else Color(0xFF43A047)
            )
        }
    }
}

@Composable
fun EmptyState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("No transactions yet", color = Color.Gray)
    }
}

fun getCategoryMeta(category: String): Pair<ImageVector, Color> {
    return when (category.lowercase()) {
        // Expense Categories
        "food" -> Icons.Default.Restaurant to Color(0xFFFF9800)
        "shopping" -> Icons.Default.ShoppingCart to Color(0xFFE91E63)
        "transport", "travel" -> Icons.Default.DirectionsCar to Color(0xFF2196F3)
        "health" -> Icons.Default.Favorite to Color(0xFFF44336)
        "bills", "rent" -> Icons.Default.Receipt to Color(0xFF9C27B0)
        "education" -> Icons.Default.School to Color(0xFF3F51B5)
        
        // Income Sources
        "salary" -> Icons.Default.BusinessCenter to Color(0xFF4CAF50)
        "freelance" -> Icons.Default.LaptopMac to Color(0xFF03A9F4)
        "business" -> Icons.Default.Business to Color(0xFF607D8B)
        "investment" -> Icons.Default.ShowChart to Color(0xFF3F51B5)
        "gift" -> Icons.Default.CardGiftcard to Color(0xFFFFC107)
        "other" -> Icons.Default.Category to Color(0xFF795548)

        else -> Icons.Default.Category to Color(0xFF607D8B)
    }
}
