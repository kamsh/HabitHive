package com.kamsh.habithive.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kamsh.habithive.data.local.entity.LeaderboardEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    onNavigateBack: () -> Unit
) {
    val mockLeaderboard = remember {
        listOf(
            LeaderboardEntity("1", "Alex Johnson", 245, 15, 8),
            LeaderboardEntity("2", "Sarah Chen", 198, 22, 6),
            LeaderboardEntity("3", "Mike Wilson", 187, 8, 5),
            LeaderboardEntity("4", "Emma Davis", 156, 12, 4),
            LeaderboardEntity("5", "John Smith", 134, 6, 3)
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Leaderboard") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = "🏆 Top Performers",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            
            itemsIndexed(mockLeaderboard) { index, user ->
                LeaderboardCard(
                    rank = index + 1,
                    user = user
                )
            }
        }
    }
}

@Composable
fun LeaderboardCard(
    rank: Int,
    user: LeaderboardEntity
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "#$rank",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(40.dp)
                )
                
                Column {
                    Text(
                        text = user.displayName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${user.totalCompletions} completions",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "${user.currentStreak}🔥",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${user.totalBadges} badges",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}