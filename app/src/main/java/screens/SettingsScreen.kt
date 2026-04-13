package screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import utils.PreferenceManager
import viewmodel.FinanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: FinanceViewModel, onBackClick: () -> Unit) {
    val context = LocalContext.current
    val prefManager = remember { PreferenceManager(context) }
    val scope = rememberCoroutineScope()

    val userName by prefManager.userName.collectAsState(initial = "User")
    val currency by prefManager.currency.collectAsState(initial = "INR")
    val budget by viewModel.currentBudget.observeAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", color = Color.White, fontWeight = FontWeight.Bold) },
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
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Profile Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF0F2F5)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(32.dp), tint = Color.Gray)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(userName ?: "Priya Sharma", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("priya@email.com • ${currency ?: "INR"}", color = Color.Gray, fontSize = 14.sp)
                        }
                        IconButton(onClick = { /* Edit profile */ }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFFFFA000), modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // AI Insights Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F7FF)),
                    border = BorderStroke(1.dp, Color(0xFFD1E6FF)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🤖", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("AI Insights", color = Color(0xFF1E88E5), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = Color(0xFFE1EFFF),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text("Gemini", color = Color(0xFF1E88E5), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Your food spending is 38% of total expenses. Consider cooking at home 3x a week to save up to ₹2,000/month. Travel costs spiked this month — try carpooling!",
                            fontSize = 14.sp,
                            color = Color(0xFF455A64),
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = { /* Refresh */ },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF1E88E5)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1E88E5))
                        ) {
                            Text("✨ Refresh Insights", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Main Settings Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        SettingsOption("📂", "Export as CSV", "Download all transactions")
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = Color(0xFFF0F2F5))
                        SettingsOption("💰", "Budget Settings", "₹${budget?.limitAmount?.toInt() ?: 31000} / monthly")
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = Color(0xFFF0F2F5))
                        SettingsOption("🌙", "Dark Mode", "System default")
                    }
                }
            }

            // Danger Zone Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5F5)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column {
                        SettingsOption("🚪", "Logout", null, isDanger = true)
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = Color(0xFFFFEBEE))
                        SettingsOption("🗑️", "Delete Account", "Permanently remove all data", isDanger = true)
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun SettingsOption(emoji: String, title: String, subtitle: String?, isDanger: Boolean = false) {
    val contentColor = if (isDanger) Color(0xFFD32F2F) else Color.Black
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Handle click */ }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isDanger) Color(0xFFFFEBEE) else Color(0xFFF0F2F5)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 20.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = contentColor)
            if (subtitle != null) {
                Text(subtitle, fontSize = 12.sp, color = if (isDanger) Color(0xFFEF9A9A) else Color.Gray)
            }
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = if (isDanger) Color(0xFFEF9A9A) else Color.LightGray, modifier = Modifier.size(16.dp))
    }
}
