package com.kamsh.habithive.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.kamsh.habithive.domain.entity.Habit
import com.kamsh.habithive.domain.entity.HabitCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseHabitsScreen(
    onNavigateBack: () -> Unit,
    onJoinHabit: (Habit) -> Unit,
    communityViewModel: com.kamsh.habithive.presentation.viewmodel.CommunityViewModel? = null
) {
    val context = LocalContext.current
    val actualCommunityViewModel = communityViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel { com.kamsh.habithive.presentation.viewmodel.CommunityViewModel(context) }
    
    var selectedCategory by remember { mutableStateOf(BrowseCategory.ALL) }
    
    val popularHabits by actualCommunityViewModel.popularHabits.collectAsState()
    val isLoading by actualCommunityViewModel.isLoading.collectAsState()
    val joinedHabitIds by actualCommunityViewModel.joinedHabitIds.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Browse Habits") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Category filter
            LazyRow(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(BrowseCategory.values()) { category ->
                    FilterChip(
                        onClick = { selectedCategory = category },
                        label = { Text(category.displayName) },
                        selected = selectedCategory == category
                    )
                }
            }
            
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(popularHabits) { habit ->
                        CommunityHabitCard(
                            habit = habit,
                            isJoined = habit.id in joinedHabitIds,
                            onJoin = { onJoinHabit(habit) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CommunityHabitCard(
    habit: Habit,
    isJoined: Boolean,
    onJoin: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = habit.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = habit.category.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                Button(
                    onClick = {
                        if (!isJoined) {
                            onJoin()
                        }
                    },
                    modifier = Modifier.padding(start = 8.dp),
                    enabled = !isJoined
                ) {
                    Text(if (isJoined) "Joined" else "Join")
                }
            }
            
            HorizontalDivider()
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${habit.participantCount} participants",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "${habit.todayCompletions} completed today",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// Category filtering enum
enum class BrowseCategory(val displayName: String) {
    ALL("All"),
    HEALTH("Health"),
    LEARNING("Learning"),
    PRODUCTIVITY("Productivity"),
    FITNESS("Fitness"),
    MINDFULNESS("Mindfulness"),
    OTHER("Other")
}