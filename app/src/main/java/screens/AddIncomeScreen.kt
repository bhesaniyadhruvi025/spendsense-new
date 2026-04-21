package screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import model.Income
import utils.PreferenceManager
import viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

data class IncomeSource(val label: String, val icon: ImageVector, val color: Color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddIncomeScreen(viewModel: FinanceViewModel, onBackClick: () -> Unit) {
    val context = LocalContext.current
    val prefManager = remember { PreferenceManager(context) }
    val isDarkMode by prefManager.isDarkMode.collectAsState(initial = false)

    var amount by remember { mutableStateOf("") }
    var selectedSource by remember { mutableStateOf("Salary") }
    var note by remember { mutableStateOf("") }
    
    val sources = listOf(
        IncomeSource("Salary", Icons.Default.BusinessCenter, Color(0xFFE91E63)),
        IncomeSource("Freelance", Icons.Default.LaptopMac, Color(0xFF2196F3)),
        IncomeSource("Business", Icons.Default.Business, Color(0xFF607D8B)),
        IncomeSource("Investment", Icons.AutoMirrored.Filled.ShowChart, Color(0xFF3F51B5)),
        IncomeSource("Gift", Icons.Default.CardGiftcard, Color(0xFFFFC107)),
        IncomeSource("Other", Icons.Default.Inventory, Color(0xFF795548))
    )

    val currentDate = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()) }

    val backgroundColor = if (isDarkMode) Color.Black else Color(0xFFF5F7FA)
    val cardColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
    val textColor = if (isDarkMode) Color.White else Color.Black
    val inputBgColor = if (isDarkMode) Color(0xFF2C2C2C) else Color(0xFFF0F2F5)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Income", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF43A047))
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(backgroundColor)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Amount Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Amount *", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        modifier = Modifier.fillMaxWidth(),
                        prefix = { Text("₹ ", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color.Gray) },
                        placeholder = { Text("0.00", color = Color.Gray, fontSize = 24.sp) },
                        textStyle = LocalTextStyle.current.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = if (isDarkMode) Color.White else Color.DarkGray),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = inputBgColor,
                            unfocusedContainerColor = inputBgColor,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        )
                    )
                }
            }

            // Income Source Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Income Source", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    val rows = sources.chunked(3)
                    rows.forEach { rowSources ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowSources.forEach { source ->
                                SourceItem(
                                    source = source,
                                    isSelected = selectedSource == source.label,
                                    isDarkMode = isDarkMode,
                                    modifier = Modifier.weight(1f),
                                    onSelect = { selectedSource = source.label }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            // Note Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Note (Optional)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Add a note...", color = Color.Gray) },
                        leadingIcon = { Text("📝", modifier = Modifier.padding(start = 8.dp), fontSize = 18.sp) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = inputBgColor,
                            unfocusedContainerColor = inputBgColor,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        )
                    )
                }
            }

            // Preview Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF142E15) else Color(0xFFE8F5E9)),
                border = BorderStroke(1.dp, if (isDarkMode) Color(0xFF2E7D32) else Color(0xFFC8E6C9))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = true, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF4CAF50)))
                        Text("Income Preview", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Source", color = Color.Gray, fontSize = 14.sp)
                        Text(selectedSource, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Amount", color = Color.Gray, fontSize = 14.sp)
                        Text("+₹${if (amount.isEmpty()) "0.00" else amount}", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Date", color = Color.Gray, fontSize = 14.sp)
                        Text(currentDate, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                    }
                }
            }

            // Save Button
            Button(
                onClick = {
                    if (amount.isNotEmpty()) {
                        viewModel.addIncome(
                            Income(
                                amount = amount.toDoubleOrNull() ?: 0.0,
                                source = selectedSource,
                                note = note,
                                date = currentDate
                            )
                        )
                        onBackClick()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047))
            ) {
                Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Income", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun SourceItem(
    source: IncomeSource,
    isSelected: Boolean,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) Color(0xFF43A047) else (if (isDarkMode) Color(0xFF2C2C2C) else Color.White))
            .border(
                width = 1.dp,
                color = if (isSelected) Color.Transparent else (if (isDarkMode) Color(0xFF444444) else Color(0xFFE0E0E0)),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onSelect() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = source.icon,
            contentDescription = null,
            tint = if (isSelected) Color.White else source.color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = source.label,
            color = if (isSelected) Color.White else (if (isDarkMode) Color.White else Color.Black),
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
