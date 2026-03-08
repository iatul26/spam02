package com.artex.droidaudit.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.artex.droidaudit.data.SmsLog
import com.artex.droidaudit.data.ThreatLevel
import com.artex.droidaudit.data.dummySmsList
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import java.util.*

@Composable
fun HistoryScreen(viewModel: SpamViewModel) {
    // Collect the real list of SMS logs from the database
    val logs by viewModel.logs.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(logs) { log ->
            SmsLogItem(log)
        }
    }
}

@Composable
fun SmsLogItem(log: SmsLog) {

    // 🔥 Threat label styling
    val (tagColor, tagText) = when (log.threatLevel) {
        ThreatLevel.SAFE -> Color(0xFF4CAF50) to "SAFE"
        ThreatLevel.SPAM -> Color(0xFFFFC107) to "SPAM"
        ThreatLevel.PHISHING -> Color(0xFFF44336) to "PHISHING"
    }

    // ✅ Efficient timestamp formatting
    val formattedTime = remember(log.timestamp) {
        SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
            .format(Date(log.timestamp))
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = log.sender,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = tagText,
                    color = tagColor,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = log.message,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = formattedTime,
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }
    }
}