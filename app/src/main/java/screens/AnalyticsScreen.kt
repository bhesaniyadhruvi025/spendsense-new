package screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import viewmodel.FinanceViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(viewModel: FinanceViewModel, onBackClick: () -> Unit = {}) {
    val expenses by viewModel.expenses.observeAsState(emptyList())
    val incomes by viewModel.income.observeAsState(emptyList())
    
    val totalExpense = expenses.sumOf { it.amount }
    val totalIncome = incomes.sumOf { it.amount }
    val balance = totalIncome - totalExpense

    val categoryTotals = expenses.groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analytics", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E88E5))
            )
        },
        containerColor = Color(0xFFF5F7FA)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Summary Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryCard("Income", "₹${formatAmount(totalIncome)}", Color(0xFF43A047), Modifier.weight(1f))
                    SummaryCard("Expense", "₹${formatAmount(totalExpense)}", Color(0xFFE53935), Modifier.weight(1f))
                    SummaryCard("Balance", "₹${formatAmount(balance)}", Color(0xFF1E88E5), Modifier.weight(1f))
                }
            }

            // Category Breakdown Card (Donut Chart)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "Category Breakdown",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        if (categoryTotals.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                Text("No data available", color = Color.Gray)
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(150.dp), contentAlignment = Alignment.Center) {
                                    DonutChart(categoryTotals)
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("₹${formatAmount(totalExpense)}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text("Total", fontSize = 12.sp, color = Color.Gray)
                                    }
                                }
                                Spacer(modifier = Modifier.width(24.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    categoryTotals.take(5).forEach { (category, amount) ->
                                        LegendItem(category, (amount / totalExpense * 100).toInt())
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Monthly Trend Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "Monthly Trend",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth().height(150.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            val months = listOf("Nov", "Dec", "Jan", "Feb", "Mar", "Apr")
                            val heights = listOf(0.4f, 0.6f, 0.3f, 0.7f, 0.5f, 0.9f)
                            
                            months.forEachIndexed { index, month ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .width(40.dp)
                                            .fillMaxHeight(heights[index])
                                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                            .background(if (index == 5) Color(0xFF1E88E5) else Color(0xFF64B5F6))
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(month, fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }

            // Category Bars Card (NEW)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "Category Bars",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        categoryTotals.forEach { (category, amount) ->
                            val percentage = (amount / totalExpense).toFloat()
                            CategoryBarItem(category, amount, percentage)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }

            // Smart Insight Card (NEW)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("🤖", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                "Smart Insight",
                                color = Color(0xFF1976D2),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val savedAmount = totalIncome - totalExpense
                            val topCategory = categoryTotals.firstOrNull()?.first ?: "N/A"
                            val topPercentage = if (totalExpense > 0) (categoryTotals.firstOrNull()?.second ?: 0.0) / totalExpense * 100 else 0.0
                            
                            Text(
                                text = "Great job! You saved ₹${formatAmount(savedAmount)} this month. Your highest spend is $topCategory (${topPercentage.toInt()}%) — try meal prepping to cut this by 15%. You're on track to hit your savings goal!",
                                fontSize = 14.sp,
                                color = Color.DarkGray,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun CategoryBarItem(category: String, amount: Double, percentage: Float) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(getCategoryEmoji(category), fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(category, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            }
            Text(
                text = "₹${String.format(Locale.getDefault(), "%,.0f", amount)} (${(percentage * 100).toInt()}%)",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { percentage },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = getCategoryColor(category),
            trackColor = Color(0xFFEEEEEE),
        )
    }
}

@Composable
fun SummaryCard(label: String, amount: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(amount, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(label, color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Composable
fun LegendItem(category: String, percentage: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(getCategoryColor(category))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("$category $percentage%", fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun DonutChart(data: List<Pair<String, Double>>) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        var startAngle = -90f
        val total = data.sumOf { it.second }
        
        data.forEach { (category, amount) ->
            val sweepAngle = if (total > 0) (amount / total * 360f).toFloat() else 0f
            drawArc(
                color = getCategoryColor(category),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = 40f, cap = StrokeCap.Butt)
            )
            startAngle += sweepAngle
        }
    }
}

fun getCategoryColor(category: String): Color {
    return when (category.lowercase()) {
        "food" -> Color(0xFFFF7043)
        "travel", "transport" -> Color(0xFF42A5F5)
        "shopping" -> Color(0xFFAB47BC)
        "rent", "bills" -> Color(0xFF26A69A)
        "health" -> Color(0xFFEF5350)
        "education" -> Color(0xFF5C6BC0)
        else -> Color(0xFFFFCA28)
    }
}

fun getCategoryEmoji(category: String): String {
    return when (category.lowercase()) {
        "food" -> "🍕"
        "travel", "transport" -> "✈️"
        "shopping" -> "🛍️"
        "rent", "bills" -> "🏠"
        "health" -> "🏥"
        "education" -> "🎓"
        else -> "📦"
    }
}

fun formatAmount(amount: Double): String {
    return if (amount >= 1000) {
        String.format("%.1fK", amount / 1000)
    } else {
        String.format("%.0f", amount)
    }
}
