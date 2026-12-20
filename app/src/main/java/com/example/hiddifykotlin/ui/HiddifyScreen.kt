package com.example.hiddifykotlin.ui

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hiddifykotlin.model.ConnectionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiddifyScreen(
    viewModel: AppViewModel,
    onStartVpn: () -> Unit,
    onStopVpn: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hiddify Kotlin", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { viewModel.pingAllProfiles() }) {
                        Icon(Icons.Default.Speed, contentDescription = "Ping All")
                    }
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Public, contentDescription = null) },
                    label = { Text("Proxies") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Terminal, contentDescription = null) },
                    label = { Text("Logs") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> HomeTab(viewModel, onStartVpn, onStopVpn)
                1 -> ProxiesTab(viewModel)
                2 -> LogsTab(viewModel)
            }
        }
    }

    if (showAddDialog) {
        var inputLink by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Subscription / Key") },
            text = {
                OutlinedTextField(
                    value = inputLink,
                    onValueChange = { inputLink = it },
                    label = { Text("vless://, vmess://, trojan://, URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addSubscriptionFromText(inputLink)
                    showAddDialog = false
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun HomeTab(
    viewModel: AppViewModel,
    onStartVpn: () -> Unit,
    onStopVpn: () -> Unit
) {
    val state by viewModel.connectionState.collectAsState()
    val selectedProfile by viewModel.selectedProfile.collectAsState()

    val buttonColor by animateColorAsState(
        targetValue = when (state) {
            ConnectionState.CONNECTED -> Color(0xFF2E7D32)
            ConnectionState.CONNECTING, ConnectionState.DISCONNECTING -> Color(0xFFEF6C00)
            ConnectionState.DISCONNECTED -> Color(0xFF37474F)
        },
        label = "btnColor"
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(selectedProfile?.name ?: "No profile", fontWeight = FontWeight.Bold)
                    Text(
                        "${selectedProfile?.protocol ?: "-"} • ${selectedProfile?.latencyMs ?: "--"} ms",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
            }
        }

        Box(
            modifier = Modifier
                .size(180.dp)
                .clip(CircleShape)
                .background(buttonColor)
                .clickable { viewModel.toggleConnection(onStartVpn, onStopVpn) },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.PowerSettingsNew,
                    contentDescription = "Connect",
                    tint = Color.White,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ProxiesTab(viewModel: AppViewModel) {
    val profiles by viewModel.profiles.collectAsState()
    val selected by viewModel.selectedProfile.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(profiles) { profile ->
            val isSelected = profile.id == selected?.id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectProfile(profile) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(profile.name, fontWeight = FontWeight.Bold)
                        Text("${profile.protocol} • ${profile.server}:${profile.port}", fontSize = 12.sp)
                    }
                    Text(
                        text = profile.latencyMs?.let { "$it ms" } ?: "-- ms",
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun LogsTab(viewModel: AppViewModel) {
    val logs by viewModel.logs.collectAsState()
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(logs) { line ->
            Text(text = line, fontSize = 12.sp)
        }
    }
}
