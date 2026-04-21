package screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import model.Expense
import viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*
import utils.PreferenceManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(viewModel: FinanceViewModel, onBackClick: () -> Unit) {
    val context = LocalContext.current
    val prefManager = remember { PreferenceManager(context) }
    val isDarkMode by prefManager.isDarkMode.collectAsState(initial = false)

    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Food") }
    var paymentMethod by remember { mutableStateOf("Cash") }
    var note by remember { mutableStateOf("") }

    val categories = listOf(
        CategoryItem("Food", Icons.Default.Restaurant, Color(0xFFFF7043)),
        CategoryItem("Travel", Icons.Default.DirectionsCar, Color(0xFF42A5F5)),
        CategoryItem("Shopping", Icons.Default.ShoppingCart, Color(0xFFEC407A)),
        CategoryItem("Rent", Icons.Default.Home, Color(0xFF8D6E63)),
        CategoryItem("Health", Icons.Default.Favorite, Color(0xFFEF5350)),
        CategoryItem("Others", Icons.Default.Category, Color(0xFF78909C))
    )

    val backgroundColor = if (isDarkMode) Color.Black else Color(0xFFF5F7FA)
    val cardColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
    val textColor = if (isDarkMode) Color.White else Color.Black
    val inputBgColor = if (isDarkMode) Color(0xFF2C2C2C) else Color(0xFFF5F5F5)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // Custom Top Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1E88E5))
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Add Expense",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Amount Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Amount *", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(inputBgColor, RoundedCornerShape(12.dp))
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("₹", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textColor)
                            Spacer(modifier = Modifier.width(16.dp))
                            BasicTextField(
                                value = amount,
                                onValueChange = { amount = it },
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Start,
                                    color = textColor
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { innerTextField ->
                                    if (amount.isEmpty()) {
                                        Text("450.00", color = Color.Gray, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                    }
                                    innerTextField()
                                }
                            )
                        }
                    }
                }
            }

            // Category Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Category", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Grid of categories
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (i in categories.indices step 3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (j in 0..2) {
                                    if (i + j < categories.size) {
                                        val cat = categories[i + j]
                                        CategoryChip(
                                            item = cat,
                                            isSelected = selectedCategory == cat.name,
                                            isDarkMode = isDarkMode,
                                            modifier = Modifier.weight(1f),
                                            onClick = { selectedCategory = cat.name }
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Details Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Details", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                    
                    // Payment Method
                    OutlinedTextField(
                        value = paymentMethod,
                        onValueChange = { paymentMethod = it },
                        label = { Text("Payment Method") },
                        leadingIcon = { Text("💵", modifier = Modifier.padding(start = 8.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = inputBgColor,
                            focusedContainerColor = inputBgColor,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedLabelColor = if (isDarkMode) Color(0xFF1E88E5) else Color.Gray,
                            unfocusedLabelColor = Color.Gray
                        )
                    )

                    // Note / Description
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Description") },
                        placeholder = { Text("Enter description (optional)", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = inputBgColor,
                            focusedContainerColor = inputBgColor,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedLabelColor = if (isDarkMode) Color(0xFF1E88E5) else Color.Gray,
                            unfocusedLabelColor = Color.Gray
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Save Button
            Button(
                onClick = {
                    val amountVal = amount.toDoubleOrNull() ?: 0.0
                    if (amountVal > 0) {
                        viewModel.addExpense(
                            Expense(
                                amount = amountVal,
                                category = selectedCategory,
                                date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()),
                                note = note,
                                paymentMethod = paymentMethod
                            )
                        )
                        onBackClick()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💾", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Expense", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun CategoryChip(item: CategoryItem, isSelected: Boolean, isDarkMode: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) item.color.copy(alpha = 0.8f) else (if (isDarkMode) Color(0xFF2C2C2C) else Color.White),
        border = if (!isSelected) BorderStroke(1.dp, if (isDarkMode) Color(0xFF444444) else Color(0xFFE0E0E0)) else null,
        modifier = modifier.height(40.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                item.icon, 
                contentDescription = null, 
                tint = if (isSelected) Color.White else item.color,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                item.name, 
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) Color.White else (if (isDarkMode) Color.White else Color.Black)
            )
        }
    }
}

data class CategoryItem(val name: String, val icon: ImageVector, val color: Color)
