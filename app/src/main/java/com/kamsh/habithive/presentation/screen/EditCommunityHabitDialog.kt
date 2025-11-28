package com.kamsh.habithive.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.kamsh.habithive.domain.entity.Habit
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCommunityHabitDialog(
    habit: Habit,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val defaultTime = LocalTime.parse(habit.reminderTime, DateTimeFormatter.ofPattern("HH:mm"))
    var selectedTime by remember { mutableStateOf(defaultTime) }
    var showTimePicker by remember { mutableStateOf(false) }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Edit Habit Settings",
                    style = MaterialTheme.typography.titleLarge
                )
                
                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Text(
                    text = "Default reminder: ${habit.reminderTime}",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Text(
                    text = "Customize your reminder time:",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = com.kamsh.habithive.ui.theme.SecondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = selectedTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                            style = MaterialTheme.typography.displaySmall
                        )
                        
                        Button(
                            onClick = { showTimePicker = true },
                            modifier = Modifier.padding(top = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = com.kamsh.habithive.ui.theme.Primary
                            )
                        ) {
                            Text("Change Time")
                        }
                    }
                }
                
                if (showTimePicker) {
                    TimePickerDialog(
                        initialTime = selectedTime,
                        onTimeSelected = { time ->
                            selectedTime = time
                            showTimePicker = false
                        },
                        onDismiss = { showTimePicker = false }
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val timeString = selectedTime.format(DateTimeFormatter.ofPattern("HH:mm"))
                            onConfirm(timeString)
                        }
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}