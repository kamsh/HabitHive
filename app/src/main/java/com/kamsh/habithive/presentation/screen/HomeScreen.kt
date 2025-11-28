package com.kamsh.habithive.presentation.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import com.kamsh.habithive.domain.entity.Habit
import com.kamsh.habithive.presentation.viewmodel.AuthState
import com.kamsh.habithive.presentation.viewmodel.AuthViewModel
import com.kamsh.habithive.presentation.viewmodel.HabitViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToAccount: () -> Unit = {},
    onNavigateToPartners: () -> Unit = {},
    onNavigateToBrowse: () -> Unit = {},
    onNavigateToBadges: () -> Unit = {},
    onNavigateToLeaderboard: () -> Unit = {},
    habitViewModel: HabitViewModel? = null,
    authViewModel: AuthViewModel? = null
) {
    val context = LocalContext.current
    val actualHabitViewModel = habitViewModel ?: viewModel { HabitViewModel(context) }
    val actualAuthViewModel = authViewModel ?: viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(context) as T
            }
        }
    )
    val authState by actualAuthViewModel.authState.collectAsState()
    val habits by actualHabitViewModel.habits.collectAsState()
    val completedHabitIds by actualHabitViewModel.completedHabitIds.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showCommunityEditDialog by remember { mutableStateOf(false) }
    var habitToEdit by remember { mutableStateOf<Habit?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    
    // First time user tooltips
    val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
    var showBrowseTooltip by remember { mutableStateOf(false) }
    var showLeaderboardTooltip by remember { mutableStateOf(false) }
    var showAddHabitTooltip by remember { mutableStateOf(false) }
    
    // Animation states
    val hasActiveTooltip = showBrowseTooltip || showLeaderboardTooltip || showAddHabitTooltip
    val blurAlpha by animateFloatAsState(
        targetValue = if (hasActiveTooltip) 0.3f else 1f,
        animationSpec = tween(300)
    )
    val pulseAnimation = rememberInfiniteTransition()
    val pulseScale by pulseAnimation.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    LaunchedEffect(authState) {
        val currentState = authState
        if (currentState is AuthState.Authenticated) {
            val userId = currentState.user.id
            val tooltipsShown = prefs.getBoolean("tooltips_shown_$userId", false)
            com.kamsh.habithive.util.Logger.d("Tooltips already shown for user: $tooltipsShown")
            if (!tooltipsShown) {
                com.kamsh.habithive.util.Logger.d("Showing browse tooltip for new user")
                showBrowseTooltip = true
            }
        }
    }
    
    // Permission launcher for notifications
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val state = authState
            if (state is AuthState.Authenticated) {
                actualHabitViewModel.triggerAllReminders(state.user.id)
            }
        }
    }
    
    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Authenticated -> {
                actualHabitViewModel.loadUserHabits(state.user.id)
            }
            is AuthState.Unauthenticated -> {
                onNavigateToLogin()
            }
            else -> {}
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Habit Hive") },
                actions = {
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Badges") },
                                onClick = {
                                    showMenu = false
                                    onNavigateToBadges()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Account") },
                                onClick = {
                                    showMenu = false
                                    onNavigateToAccount()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Reset Tips") },
                                onClick = {
                                    showMenu = false
                                    val currentState = authState
                                    if (currentState is AuthState.Authenticated) {
                                        prefs.edit().putBoolean("tooltips_shown_${currentState.user.id}", false).apply()
                                        showBrowseTooltip = true
                                    }
                                }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            Column {
                AnimatedVisibility(
                    visible = showAddHabitTooltip,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = com.kamsh.habithive.ui.theme.InfoColor
                        ),
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .padding(horizontal = 16.dp)
                            .widthIn(max = 280.dp)
                            .graphicsLayer {
                                shadowElevation = 8.dp.toPx()
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "➕ Tip: Tap + to create your first habit!",
                                color = androidx.compose.ui.graphics.Color.White,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        showAddHabitTooltip = false
                                        val currentState = authState
                                        if (currentState is AuthState.Authenticated) {
                                            prefs.edit().putBoolean("tooltips_shown_${currentState.user.id}", true).apply()
                                        }
                                    }
                                ) {
                                    Text("Got it", color = androidx.compose.ui.graphics.Color.White)
                                }
                            }
                        }
                    }
                }
                FloatingActionButton(
                    onClick = {
                        showAddDialog = true
                        if (showAddHabitTooltip) {
                            showAddHabitTooltip = false
                            val currentState = authState
                            if (currentState is AuthState.Authenticated) {
                                prefs.edit().putBoolean("tooltips_shown_${currentState.user.id}", true).apply()
                            }
                        }
                    },
                    modifier = Modifier.scale(if (showAddHabitTooltip) pulseScale else 1f)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Habit")
                }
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
            // Browse Habits Section
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (showBrowseTooltip) 1f else blurAlpha)
                        .scale(if (showBrowseTooltip) pulseScale else 1f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🌟 Discover Popular Habits",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Join thousands building habits together",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = {
                                onNavigateToBrowse()
                                if (showBrowseTooltip) {
                                    showBrowseTooltip = false
                                    showLeaderboardTooltip = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Browse Community Habits")
                        }
                        
                        AnimatedVisibility(
                            visible = showBrowseTooltip,
                            enter = slideInVertically() + fadeIn(),
                            exit = slideOutVertically() + fadeOut()
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = com.kamsh.habithive.ui.theme.InfoColor
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        shadowElevation = 8.dp.toPx()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "💡 Tip: Browse popular habits to join communities and stay motivated!",
                                        color = androidx.compose.ui.graphics.Color.White,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = {
                                            showBrowseTooltip = false
                                            showLeaderboardTooltip = true
                                        }
                                    ) {
                                        Text("Got it", color = androidx.compose.ui.graphics.Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            // Top Performers Section
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (showLeaderboardTooltip) 1f else blurAlpha)
                        .scale(if (showLeaderboardTooltip) pulseScale else 1f),
                    colors = CardDefaults.cardColors(
                        containerColor = com.kamsh.habithive.ui.theme.TertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "🏆 Top Performers",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "See who's leading the way",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Button(
                            onClick = {
                                onNavigateToLeaderboard()
                                if (showLeaderboardTooltip) {
                                    showLeaderboardTooltip = false
                                    showAddHabitTooltip = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = com.kamsh.habithive.ui.theme.Tertiary
                            )
                        ) {
                            Text("View Rankings")
                        }
                    }
                    
                    AnimatedVisibility(
                        visible = showLeaderboardTooltip,
                        enter = slideInVertically() + fadeIn(),
                        exit = slideOutVertically() + fadeOut()
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = com.kamsh.habithive.ui.theme.InfoColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .graphicsLayer {
                                    shadowElevation = 8.dp.toPx()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🏆 Tip: Check leaderboards to see top performers and get inspired!",
                                    color = androidx.compose.ui.graphics.Color.White,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        showLeaderboardTooltip = false
                                        showAddHabitTooltip = true
                                    }
                                ) {
                                    Text("Got it", color = androidx.compose.ui.graphics.Color.White)
                                }
                            }
                        }
                    }
                }
            }
            
            // My Habits Header
            item {
                Text(
                    text = "My Habits",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .alpha(blurAlpha)
                )
            }
            
            // User's habits or empty state
            if (habits.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(blurAlpha)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No habits yet",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Create your first habit or browse popular ones",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else {
                items(habits) { habit ->
                    HabitCard(
                        habit = habit,
                        isCompleted = habit.id in completedHabitIds,
                        blurAlpha = blurAlpha,
                        onComplete = {
                            val state = authState
                            if (state is AuthState.Authenticated) {
                                actualHabitViewModel.toggleHabitCompletion(habit.id, state.user.id)
                            }
                        },
                        onLongPress = { selectedHabit, action ->
                            val state = authState
                            if (state is AuthState.Authenticated) {
                                when (action) {
                                    "delete" -> actualHabitViewModel.deleteHabit(selectedHabit.id)
                                    "edit" -> {
                                        habitToEdit = selectedHabit
                                        if (selectedHabit.isPublic) {
                                            showCommunityEditDialog = true
                                        } else {
                                            showEditDialog = true
                                        }
                                    }
                                    "leave" -> actualHabitViewModel.leaveHabit(selectedHabit.id, state.user.id)
                                }
                            }
                        }
                    )
                }
                
                // Trigger all reminders button
                item {
                    OutlinedButton(
                        onClick = {
                            val state = authState
                            if (state is AuthState.Authenticated) {
                                com.kamsh.habithive.util.Logger.d("Remind Me Now button clicked")
                                
                                // Check and request notification permission
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                    if (androidx.core.content.ContextCompat.checkSelfPermission(
                                        context, android.Manifest.permission.POST_NOTIFICATIONS
                                    ) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                        notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        actualHabitViewModel.triggerAllReminders(state.user.id)
                                    }
                                } else {
                                    actualHabitViewModel.triggerAllReminders(state.user.id)
                                }
                            } else {
                                com.kamsh.habithive.util.Logger.d("User not authenticated")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .alpha(blurAlpha),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = com.kamsh.habithive.ui.theme.Primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Remind Me Now")
                    }
                }
            }
        }
    }
    
    if (showAddDialog) {
        AddHabitDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, frequency, reminderTime ->
                val state = authState
                if (state is AuthState.Authenticated) {
                    actualHabitViewModel.createHabit(state.user.id, title, frequency, reminderTime)
                }
                showAddDialog = false
            }
        )
    }
    
    if (showEditDialog && habitToEdit != null) {
        EditHabitDialog(
            habit = habitToEdit!!,
            onDismiss = { 
                showEditDialog = false
                habitToEdit = null
            },
            onConfirm = { title, frequency, reminderTime ->
                actualHabitViewModel.updateHabit(habitToEdit!!.id, title, frequency, reminderTime)
                showEditDialog = false
                habitToEdit = null
            }
        )
    }
    
    if (showCommunityEditDialog && habitToEdit != null) {
        EditCommunityHabitDialog(
            habit = habitToEdit!!,
            onDismiss = {
                showCommunityEditDialog = false
                habitToEdit = null
            },
            onConfirm = { reminderTime ->
                val state = authState
                if (state is AuthState.Authenticated) {
                    actualHabitViewModel.updateCommunityHabitSettings(state.user.id, habitToEdit!!.id, reminderTime)
                }
                showCommunityEditDialog = false
                habitToEdit = null
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HabitCard(
    habit: Habit,
    isCompleted: Boolean = false,
    blurAlpha: Float = 1f,
    onComplete: () -> Unit,
    onLongPress: (Habit, String) -> Unit = { _, _ -> }
) {
    var showMenu by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(blurAlpha)
            .combinedClickable(
                onClick = { },
                onLongClick = { showMenu = true }
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = habit.frequency.name,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                Button(
                    onClick = onComplete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCompleted) com.kamsh.habithive.ui.theme.SuccessColor else MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(
                        text = if (isCompleted) "✓" else "✓",
                        color = androidx.compose.ui.graphics.Color.White
                    )
                }
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (habit.isPublic) "Community" else "Private",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (habit.isPublic) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
                if (habit.isPublic) {
                    Text(
                        text = "${habit.todayCompletions} completed today",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            if (habit.isPublic) {
                DropdownMenuItem(
                    text = { Text("Edit Settings") },
                    onClick = {
                        showMenu = false
                        onLongPress(habit, "edit")
                    }
                )
                DropdownMenuItem(
                    text = { Text("Leave Habit") },
                    onClick = {
                        showMenu = false
                        onLongPress(habit, "leave")
                    }
                )
            } else {
                DropdownMenuItem(
                    text = { Text("Edit") },
                    onClick = {
                        showMenu = false
                        onLongPress(habit, "edit")
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete") },
                    onClick = {
                        showMenu = false
                        onLongPress(habit, "delete")
                    }
                )
            }
        }
    }
}