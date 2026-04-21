package screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import viewmodel.FinanceViewModel
import java.util.Locale
import utils.PreferenceManager
import kotlin.math.atan2
import kotlin.math.sqrt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(viewModel: FinanceViewModel, onBackClick: () -> Unit = {}) {
    val context = LocalContext.current
    val prefManager = remember { PreferenceManager(context) }
    val isDarkMode by prefManager.isDarkMode.collectAsState(initial = false)
    
    val expenses by viewModel.expenses.observeAsState(emptyList())
    val incomes by viewModel.income.observeAsState(emptyList())
    
    val totalExpense = expenses.sumOf { it.amount }
    val totalIncome = incomes.sumOf { it.amount }
    val balance = totalIncome - totalExpense

    val categoryTotals = expenses.groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }

    var showAprilTooltip by remember { mutableStateOf(false) }
    var selectedCategoryIndex by remember { mutableIntStateOf(-1) }

    val backgroundColor = if (isDarkMode) Color.Black else Color(0xFFF5F7FA)
    val cardColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
    val textColor = if (isDarkMode) Color.White else Color.Black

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
        containerColor = backgroundColor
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
                    SummaryCard("Income", "₹${formatAmount(totalIncome)}", Color(0xFF43A047), Modifier.weight(1f), cardColor)
                    SummaryCard("Expense", "₹${formatAmount(totalExpense)}", Color(0xFFE53935), Modifier.weight(1f), cardColor)
                    SummaryCard("Balance", "₹${formatAmount(balance)}", Color(0xFF1E88E5), Modifier.weight(1f), cardColor)
                }
            }

            // Category Breakdown Card (Interactive Donut Chart)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "Category Breakdown",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = textColor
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
                                Box(modifier = Modifier.size(160.dp), contentAlignment = Alignment.Center) {
                                    DonutChart(
                                        data = categoryTotals,
                                        selectedIndex = selectedCategoryIndex,
                                        onPartClick = { index ->
                                            selectedCategoryIndex = if (selectedCategoryIndex == index) -1 else index
                                        }
                                    )
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        if (selectedCategoryIndex != -1) {
                                            val (category, amount) = categoryTotals[selectedCategoryIndex]
                                            Text("₹${formatAmount(amount)}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                                            Text(category, fontSize = 12.sp, color = Color.Gray)
                                        } else {
                                            Text("₹${formatAmount(totalExpense)}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                                            Text("Total", fontSize = 12.sp, color = Color.Gray)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    categoryTotals.take(5).forEachIndexed { index, (category, amount) ->
                                        LegendItem(
                                            category = category, 
                                            percentage = if (totalExpense > 0) (amount / totalExpense * 100).toInt() else 0,
                                            isSelected = selectedCategoryIndex == index,
                                            onClick = { selectedCategoryIndex = if (selectedCategoryIndex == index) -1 else index }
                                        )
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
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "Monthly Trend",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = textColor
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth().height(180.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            val months = listOf("November", "December", "January", "February", "March", "April")
                            
                            months.forEach { month ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally, 
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    if (month == "April") {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            if (showAprilTooltip) {
                                                Surface(
                                                    color = if (isDarkMode) Color.White else Color.Black,
                                                    shape = RoundedCornerShape(4.dp),
                                                    modifier = Modifier.padding(bottom = 4.dp)
                                                ) {
                                                    Text(
                                                        "₹${formatAmount(totalExpense)}",
                                                        color = if (isDarkMode) Color.Black else Color.White,
                                                        fontSize = 10.sp,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .width(30.dp)
                                                    .fillMaxHeight(0.85f)
                                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                    .background(Color(0xFF1E88E5))
                                                    .clickable { showAprilTooltip = !showAprilTooltip }
                                            )
                                        }
                                    } else {
                                        // Just placeholder space for other months
                                        Box(modifier = Modifier.width(30.dp).fillMaxHeight(0.1f))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (month == "April") month else month.take(3), 
                                        fontSize = 10.sp, 
                                        color = textColor.copy(alpha = 0.7f),
                                        fontWeight = if (month == "April") FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Category Bars Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "Category Bars",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = textColor
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        categoryTotals.forEach { (category, amount) ->
                            val percentage = if (totalExpense > 0) (amount / totalExpense).toFloat() else 0f
                            CategoryBarItem(category, amount, percentage, textColor)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun CategoryBarItem(category: String, amount: Double, percentage: Float, textColor: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(getCategoryEmoji(category), fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(category, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = textColor)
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
            trackColor = Color(0xFFEEEEEE).copy(alpha = 0.3f),
        )
    }
}

@Composable
fun SummaryCard(label: String, amount: String, color: Color, modifier: Modifier = Modifier, cardColor: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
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
fun LegendItem(category: String, percentage: Int, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(if (isSelected) 12.dp else 8.dp)
                .clip(CircleShape)
                .background(getCategoryColor(category))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$category $percentage%", 
            fontSize = 12.sp, 
            color = if (isSelected) Color.Black else Color.Gray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun DonutChart(
    data: List<Pair<String, Double>>,
    selectedIndex: Int,
    onPartClick: (Int) -> Unit
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(data) {
                detectTapGestures { offset ->
                    val canvasWidth = size.width.toFloat()
                    val canvasHeight = size.height.toFloat()
                    val centerX = canvasWidth / 2f
                    val centerY = canvasHeight / 2f
                    
                    val x = offset.x - centerX
                    val y = offset.y - centerY
                    
                    // Check if click is inside the donut ring (roughly)
                    val distance = sqrt(x * x + y * y)
                    if (distance >= (canvasWidth / 4f) && distance <= (canvasWidth / 2f)) {
                        var angle = Math.toDegrees(atan2(y.toDouble(), x.toDouble())).toFloat()
                        if (angle < 0) angle += 360f
                        
                        // Shift angle to match chart start (-90 degrees)
                        angle = (angle + 90) % 360
                        
                        val total = data.sumOf { it.second }
                        var currentAngle = 0f
                        data.forEachIndexed { index, (_, amount) ->
                            val sweepAngle = (amount / total * 360f).toFloat()
                            if (angle >= currentAngle && angle <= (currentAngle + sweepAngle)) {
                                onPartClick(index)
                                return@detectTapGestures
                            }
                            currentAngle += sweepAngle
                        }
                    }
                }
            }
    ) {
        var startAngle = -90f
        val total = data.sumOf { it.second }
        
        data.forEachIndexed { index, (category, amount) ->
            val sweepAngle = if (total > 0) (amount / total * 360f).toFloat() else 0f
            val isSelected = index == selectedIndex
            
            drawArc(
                color = getCategoryColor(category),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = if (isSelected) 55f else 40f, cap = StrokeCap.Butt)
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
        String.format(Locale.getDefault(), "%.1fK", amount / 1000)
    } else {
        String.format(Locale.getDefault(), "%.0f", amount)
    }
}
