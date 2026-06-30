package com.example.moneyguru.presentation.scheduling



import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.moneyguru.data.notifications.NotificationScheduler
import com.example.moneyguru.domain.model.SchedulingTask
import com.example.moneyguru.presentation.auth.AuthViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchedulingTask(
    navController: NavController,
    viewModel: AuthViewModel
) {

    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var process by remember { mutableStateOf("Receiving") }

    var expanded by remember { mutableStateOf(false) }
    var selectedTimestamp by remember {
        mutableStateOf(0L)
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Task ") },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            var dateTime by remember { mutableStateOf("") }

            Button(
                onClick = {
                    val calendar = java.util.Calendar.getInstance()

                    android.app.DatePickerDialog(
                        navController.context,
                        { _, year, month, day ->

                            android.app.TimePickerDialog(
                                navController.context,
                                { _, hour, minute ->

                                    dateTime =
                                        "$day/${month + 1}/$year ${
                                            String.format("%02d:%02d", hour, minute)
                                        }"

                                    val selectedCalendar =
                                        java.util.Calendar.getInstance()

                                    selectedCalendar.set(
                                        year,
                                        month,
                                        day,
                                        hour,
                                        minute,
                                        0
                                    )

                                    selectedTimestamp =
                                        selectedCalendar.timeInMillis
                                },
                                calendar.get(java.util.Calendar.HOUR_OF_DAY),
                                calendar.get(java.util.Calendar.MINUTE),
                                true
                            ).show()

                        },
                        calendar.get(java.util.Calendar.YEAR),
                        calendar.get(java.util.Calendar.MONTH),
                        calendar.get(java.util.Calendar.DAY_OF_MONTH)
                    ).show()
                }
            ) {
                Text(
                    if (dateTime.isEmpty())
                        "time"
                    else
                        dateTime
                )
            }
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Message") },
                modifier = Modifier.fillMaxWidth()
            )
            Box {
                OutlinedTextField(
                    value = process,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Process") },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { expanded = true },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Text("Select")
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Receiving") },
                        onClick = {
                            process = "Receiving"
                            expanded = false
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Giving") },
                        onClick = {
                            process = "Giving"
                            expanded = false
                        }
                    )
                }
            }

            Button(
                onClick = {

                    val task = SchedulingTask(
                        Dat = dateTime,
                        timestamp = selectedTimestamp,
                        amount = amount.toDoubleOrNull() ?: 0.0,
                        message = message,
                        process = process
                    )

                    viewModel.addSchedulingTask(task)

                    NotificationScheduler.scheduleReminder(
                        context = navController.context,
                        triggerTime = selectedTimestamp,
                        message = message
                    )

                    navController.popBackStack()
                },
                enabled =
                    dateTime.isNotEmpty() &&
                            amount.isNotEmpty() &&
                            message.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("SAVE")
            }
        }
    }
}

