package screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import viewmodel.FinanceViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(viewModel: FinanceViewModel, onBackClick: () -> Unit) {
    val currentBudget by viewModel.currentBudget.observeAsState()
    val expenses by viewModel.expenses.observeAsState(emptyList())
    
    var showDialog by remember { mutableStateOf(false) }
    var budgetInput by remember { mutableStateOf("") }

    val totalSpent = expenses.sumOf { it.amount }
    val budgetLimit = currentBudget?.limitAmount ?: 0.0
    val progress = if (budgetLimit > 0) (totalSpent / budgetLimit).toFloat() else 0f
    
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black,
        cursorColor = Color.Black,
        focusedBorderColor = Color(0xFF1E88E5),
        unfocusedBorderColor = Color(0xFFE0E0E0),
        focusedLabelColor = Color(0xFF1E88E5),
        unfocusedLabelColor = Color.Gray,
        focusedPrefixColor = Color.Black,
        unfocusedPrefixColor = Color.Black
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Monthly Budget", color = Color.White, fontWeight = FontWeight.Bold) },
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

            // Budget Status Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Budget Status", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                            Surface(
                                color = if (progress > 0.9f) Color(0xFFFFF1F0) else Color(0xFFF6FFED),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (progress > 1f) "Over Budget" else if (progress > 0.9f) "Near Limit" else "On Track",
                                    color = if (progress > 0.9f) Color(0xFFCF1322) else Color(0xFF389E0D),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "₹${String.format(Locale.getDefault(), "%,.0f", totalSpent)}",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.Black
                                )
                                Text("spent out of ₹${String.format(Locale.getDefault(), "%,.0f", budgetLimit)}", color = Color.Gray, fontSize = 14.sp)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape),
                            color = if (progress > 0.9f) Color(0xFFE53935) else Color(0xFFFFA000),
                            trackColor = Color(0xFFEEEEEE),
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${(progress * 100).toInt()}% used", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color.Black)
                            Text("₹${String.format(Locale.getDefault(), "%,.0f", (budgetLimit - totalSpent).coerceAtLeast(0.0))} remaining", color = Color.Gray, fontSize = 14.sp)
                        }
                    }
                }
            }

            // Quick Actions
            item {
                Button(
                    onClick = { 
                        budgetInput = budgetLimit.toInt().toString()
                        showDialog = true 
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Adjust Monthly Limit", fontWeight = FontWeight.Bold)
                }
            }

            // Info Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBE6)),
                    border = BorderStroke(1.dp, Color(0xFFFFE58F))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("💡", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Setting a realistic budget helps you save more and spend mindfully.",
                            fontSize = 13.sp,
                            color = Color(0xFF856404)
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = Color.White,
            title = { Text("Set Monthly Budget", fontWeight = FontWeight.Bold, color = Color.Black) },
            text = {
                OutlinedTextField(
                    value = budgetInput,
                    onValueChange = { budgetInput = it },
                    label = { Text("Monthly Limit") },
                    prefix = { Text("₹ ") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = textFieldColors
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val limit = budgetInput.toDoubleOrNull() ?: 0.0
                        viewModel.setBudget(limit)
                        showDialog = false
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
                ) {
                    Text("Save Budget")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel", color = Color(0xFF1E88E5))
                }
            }
        )
    }
}
