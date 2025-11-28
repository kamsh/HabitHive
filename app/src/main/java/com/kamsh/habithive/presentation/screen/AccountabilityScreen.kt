package com.kamsh.habithive.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kamsh.habithive.domain.entity.AccountabilityPair
import com.kamsh.habithive.domain.entity.PairStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountabilityScreen(
    onNavigateBack: () -> Unit
) {
    var showFindPartnerDialog by remember { mutableStateOf(false) }
    
    // Mock data for now
    val pairs = remember {
        listOf(
            AccountabilityPair(
                id = "1",
                habitTitle = "Wake up at 6 AM",
                user1Id = "user1",
                user2Id = "user2",
                user1Name = "You",
                user2Name = "Sarah M.",
                penaltyAmount = 5.0,
                startDate = System.currentTimeMillis(),
                endDate = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000,
                status = PairStatus.ACTIVE
            )
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Accountability Partners") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showFindPartnerDialog = true }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Find Partner")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(pairs) { pair ->
                AccountabilityPairCard(
                    pair = pair,
                    onCheckIn = { /* TODO */ }
                )
            }
            
            if (pairs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("No accountability partners yet")
                            Text(
                                "Find a partner to stay committed!",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
    
    if (showFindPartnerDialog) {
        FindPartnerDialog(
            onDismiss = { showFindPartnerDialog = false },
            onConfirm = { habit, penalty ->
                showFindPartnerDialog = false
                // TODO: Find partner logic
            }
        )
    }
}

@Composable
fun AccountabilityPairCard(
    pair: AccountabilityPair,
    onCheckIn: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = pair.habitTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Partner: ${pair.user2Name}")
                Text("Penalty: $${pair.penaltyAmount}")
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Check-in",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Button(
                    onClick = onCheckIn,
                    modifier = Modifier.size(40.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Check In",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FindPartnerDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double) -> Unit
) {
    var habitTitle by remember { mutableStateOf("") }
    var penaltyAmount by remember { mutableStateOf("5.0") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Find Accountability Partner") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = habitTitle,
                    onValueChange = { habitTitle = it },
                    label = { Text("Habit (e.g., Wake up at 6 AM)") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = penaltyAmount,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                            penaltyAmount = newValue
                        }
                    },
                    label = { Text("Penalty Amount ($)") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = penaltyAmount.toDoubleOrNull()?.let { it <= 0 } ?: false
                )
                
                Text(
                    "You'll be matched with someone who has the same habit and penalty amount.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val penalty = penaltyAmount.toDoubleOrNull()
                    if (habitTitle.isNotBlank() && penalty != null && penalty > 0) {
                        onConfirm(habitTitle, penalty)
                    }
                }
            ) {
                Text("Find Partner")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}