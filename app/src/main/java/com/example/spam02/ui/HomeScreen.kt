package com.artex.droidaudit.ui

//package com.yourpackage.spamdetector.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun HomeScreen(viewModel: SpamViewModel) {
    // Collect database updates reactively!
    val scannedCount by viewModel.scannedCount.collectAsState()
    val blockedCount by viewModel.blockedCount.collectAsState()

    // The system is "Safe" if there are no blocked threats
    val isSystemSafe = blockedCount == 0

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Big Shield Icon
        Box(
            modifier = Modifier
                .size(150.dp)
                .background(
                    color = if (isSystemSafe) Color(0xFF4CAF50) else Color(0xFFF44336),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = "Security Shield",
                tint = Color.White,
                modifier = Modifier.size(80.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = if (isSystemSafe) "System Secure" else "Threats Detected",
            style = MaterialTheme.typography.headlineMedium,
            color = if (isSystemSafe) Color(0xFF4CAF50) else Color(0xFFF44336)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Stats Cards
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            StatCard(title = "Scanned", value = scannedCount.toString())
            StatCard(title = "Blocked", value = blockedCount.toString())
        }
    }
}

@Composable
fun StatCard(title: String, value: String) {
    Card(modifier = Modifier.size(120.dp, 80.dp)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = value, style = MaterialTheme.typography.headlineSmall)
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

