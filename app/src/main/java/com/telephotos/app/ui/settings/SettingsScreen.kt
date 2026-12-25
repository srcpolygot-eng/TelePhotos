package com.telephotos.app.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    var customServerUrl by remember { mutableStateOf("") }
    var wifiOnlyUploads by remember { mutableStateOf(true) }
    var chargingOnly by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Background Auto-Upload", style = MaterialTheme.typography.titleMedium)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Wi-Fi Only")
                Switch(checked = wifiOnlyUploads, onCheckedChange = { wifiOnlyUploads = it })
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Charging Only")
                Switch(checked = chargingOnly, onCheckedChange = { chargingOnly = it })
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            Text("Custom Bot API Server", style = MaterialTheme.typography.titleMedium)
            Text("Use a local server to bypass 50MB upload limits (up to 2GB).", 
                 style = MaterialTheme.typography.bodySmall)
            
            OutlinedTextField(
                value = customServerUrl,
                onValueChange = { customServerUrl = it },
                label = { Text("Server URL (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Button(
                onClick = { /* Trigger DB Sync / Backup to Telegram */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sync / Backup Index to Telegram")
            }
        }
    }
}
