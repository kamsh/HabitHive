package com.kamsh.habithive.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kamsh.habithive.domain.entity.Badge
import com.kamsh.habithive.domain.entity.BadgeType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgesScreen(
    onNavigateBack: () -> Unit
) {
    val badges = remember {
        listOf(
            Badge("1", BadgeType.STREAK_7, "7-Day Streak", "Complete habits for 7 days", "🔥", isEarned = true),
            Badge("2", BadgeType.STREAK_30, "30-Day Streak", "Complete habits for 30 days", "💪", isEarned = false),
            Badge("3", BadgeType.STREAK_100, "100-Day Streak", "Complete habits for 100 days", "🏆", isEarned = false),
            Badge("4", BadgeType.FIRST_HABIT, "First Steps", "Complete your first habit", "🌱", isEarned = true),
            Badge("5", BadgeType.HABIT_MASTER, "Habit Master", "Complete 100 total habits", "👑", isEarned = false),
            Badge("6", BadgeType.EARLY_BIRD, "Early Bird", "Complete morning habits", "🌅", isEarned = false)
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Badges") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(badges) { badge ->
                BadgeCard(badge = badge)
            }
        }
    }
}

@Composable
fun BadgeCard(
    badge: Badge
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        colors = CardDefaults.cardColors(
            containerColor = if (badge.isEarned) 
                com.kamsh.habithive.ui.theme.SuccessColor 
            else 
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = badge.icon,
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Text(
                text = badge.title,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            
            Text(
                text = badge.description,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = if (badge.isEarned) 
                    androidx.compose.ui.graphics.Color.White 
                else 
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}