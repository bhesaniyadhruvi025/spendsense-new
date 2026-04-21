package screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.launch
import utils.PreferenceManager
import viewmodel.FinanceViewModel
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: FinanceViewModel, onBackClick: () -> Unit) {
    val context = LocalContext.current
    val prefManager = remember { PreferenceManager(context) }
    val scope = rememberCoroutineScope()

    val userName by prefManager.userName.collectAsState(initial = "User")
    val currency by prefManager.currency.collectAsState(initial = "INR")
    val isDarkMode by prefManager.isDarkMode.collectAsState(initial = false)
    val profileImageUri by prefManager.profileImageUri.collectAsState(initial = null)
    val expenses by viewModel.expenses.observeAsState(emptyList())

    var showNameDialog by remember { mutableStateOf(false) }

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                scope.launch {
                    prefManager.saveData(PreferenceManager.PROFILE_IMAGE_URI, it.toString())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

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
        containerColor = if (isDarkMode) Color.Black else Color(0xFFF5F7FA)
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
                    colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Profile Image Section
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(if (isDarkMode) Color(0xFF333333) else Color(0xFFF0F2F5))
                                .clickable { photoLauncher.launch(arrayOf("image/*")) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (profileImageUri != null) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(profileImageUri)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Profile Picture",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    Icons.Default.Person, 
                                    contentDescription = "Upload Photo", 
                                    modifier = Modifier.size(32.dp), 
                                    tint = Color.Gray
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.BottomEnd
                                ) {
                                    Icon(
                                        Icons.Default.AddAPhoto, 
                                        contentDescription = null, 
                                        modifier = Modifier.size(16.dp).padding(4.dp),
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(userName ?: "User", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = if (isDarkMode) Color.White else Color.Black)
                            Text(currency ?: "INR", color = Color.Gray, fontSize = 14.sp)
                        }
                        IconButton(onClick = { showNameDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Name", tint = Color(0xFFFFA000), modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Main Settings Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        SettingsOption("📂", "Export as CSV", "Download all transactions", isDarkMode = isDarkMode) {
                            exportExpensesToCSV(context, expenses)
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = if (isDarkMode) Color(0xFF333333) else Color(0xFFF0F2F5))
                        SettingsOption(
                            emoji = "🌙", 
                            title = "Dark Mode", 
                            subtitle = if (isDarkMode) "Enabled" else "Disabled",
                            isDarkMode = isDarkMode
                        ) {
                            scope.launch {
                                prefManager.setDarkMode(!isDarkMode)
                            }
                        }
                    }
                }
            }

            // Danger Zone Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF2C1616) else Color(0xFFFFF5F5)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column {
                        SettingsOption("🚪", "Logout", null, isDanger = true, isDarkMode = isDarkMode) {
                            scope.launch {
                                // Logout only ends the session, keeping settings like photo and theme
                                prefManager.signOut()
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = if (isDarkMode) Color(0xFF3D1E1E) else Color(0xFFFFEBEE))
                        SettingsOption("🗑️", "Delete Account", "Permanently remove all data", isDanger = true, isDarkMode = isDarkMode) {
                            scope.launch {
                                // Delete Account wipes everything
                                viewModel.clearAllData() 
                                prefManager.clearAllData()
                            }
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showNameDialog) {
        var tempName by remember { mutableStateOf(userName ?: "") }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = if (isDarkMode) Color(0xFF1E1E1E) else Color.White,
            title = { Text("Update Name", fontWeight = FontWeight.Bold, color = if (isDarkMode) Color.White else Color.Black) },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    label = { Text("Display Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = if (isDarkMode) Color.White else Color.Black,
                        unfocusedTextColor = if (isDarkMode) Color.White else Color.Black,
                        focusedBorderColor = Color(0xFF1E88E5),
                        unfocusedBorderColor = if (isDarkMode) Color(0xFF333333) else Color(0xFFE0E0E0)
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        prefManager.saveData(PreferenceManager.USER_NAME, tempName)
                        showNameDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun SettingsOption(emoji: String, title: String, subtitle: String?, isDanger: Boolean = false, isDarkMode: Boolean = false, onClick: () -> Unit) {
    val contentColor = if (isDanger) Color(0xFFD32F2F) else (if (isDarkMode) Color.White else Color.Black)
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isDanger) (if (isDarkMode) Color(0xFF3D1E1E) else Color(0xFFFFEBEE)) else (if (isDarkMode) Color(0xFF333333) else Color(0xFFF0F2F5))),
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

fun exportExpensesToCSV(context: android.content.Context, expenses: List<model.Expense>) {
    val csvHeader = "ID,Category,Amount,Date,Note,Payment Method\n"
    val csvData = expenses.joinToString("\n") { 
        "${it.id},${it.category},${it.amount},${it.date},${it.note ?: ""},${it.paymentMethod ?: ""}" 
    }
    
    val fileName = "expenses_export.csv"
    try {
        val file = File(context.cacheDir, fileName)
        FileOutputStream(file).use { 
            it.write((csvHeader + csvData).toByteArray()) 
        }
        
        val uri = FileProvider.getUriForFile(context, "com.example.spendsense.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "SpendSense Expenses Export")
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export CSV"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
