package com.example.moneyguru.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.moneyguru.domain.model.TransactionList
import com.example.moneyguru.presentation.auth.AuthViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: AuthViewModel) {
    var amount by remember { mutableStateOf("") }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()


    var expanded by remember { mutableStateOf(false) }

    var selectedFilter by remember {
        mutableStateOf("All")
    }


    val transactions by viewModel.transactions.collectAsState()
    val filteredTransactions = when (selectedFilter) {
        "Profit" -> transactions.filter { it.state == "profit" }
        "Loss" -> transactions.filter { it.state == "loss" }
        else -> transactions
    }
    LaunchedEffect(Unit) {
        viewModel.loadTransactions()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                NavigationDrawerItem(
                    label = { Text("Profile") },
                    selected = false,
                    onClick = {
                        navController.navigate("ProfileScreen")
                    },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Plans") },
                    selected = false,
                    onClick = { navController.navigate("FCMessaging")},
                    icon = { Icon(Icons.Default.FilterList, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Chat") },
                    selected = false,
                    onClick = { navController.navigate("ChatListScreen") },
                    icon = { Icon(Icons.Default.Savings, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Logout") },
                    selected = false,
                    onClick = {
                        viewModel.logout()
                        navController.navigate("LoginScreen") {
                            popUpTo("HomeScreen") { inclusive = true }
                        }
                    },
                    icon = { Icon(Icons.Default.Logout, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    ) {
        Scaffold (
            topBar = {
                TopAppBar(
                    title = { Text("MoneyGuru") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.AttachMoney, contentDescription = "Money") },
                        label = { Text("Money") },
                        selected = true,
                        onClick = {


                        }

                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Schedule, contentDescription = "Scheduling") },
                        label = { Text("Scheduling") },
                        selected = false,
                        onClick = { navController.navigate("SchedulingScreen") }
                    )
                    NavigationBarItem(
                        icon = {
                            Icon(
                                Icons.Default.AccountCircle,
                                contentDescription = "Profile"
                            )
                        },
                        label = { Text("Profile") },
                        selected = false,
                        onClick = { navController.navigate("ProfileScreen") }
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Enter Amount") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {

                            val value = amount.toDoubleOrNull()

                            if (value != null) {
                                val transaction = TransactionList(
                                    money = value,
                                    state = "profit"
                                )

                                viewModel.addTransaction(transaction)

                                amount = ""
                            }
                        }

                    ) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Income")
                    }
                    IconButton(
                        onClick = {

                            val value = amount.toDoubleOrNull()

                            if (value != null) {

                                val transaction = TransactionList(
                                    money = value,
                                    state = "loss"
                                )

                                viewModel.addTransaction(transaction)
                                amount = ""
                            }
                        }
                    ) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Expense")
                    }


                }
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier.height(40.dp).fillMaxSize()
                ) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = {
                            expanded = !expanded
                        }
                    ) {

                        OutlinedTextField(
                            value = selectedFilter,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Filter") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                            },
                            modifier = Modifier
                                .width(140.dp)
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = {
                                expanded = false
                            }
                        ) {

                            DropdownMenuItem(
                                text = { Text("All") },
                                onClick = {
                                    selectedFilter = "All"
                                    expanded = false
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Profit") },
                                onClick = {
                                    selectedFilter = "Profit"
                                    expanded = false
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Loss") },
                                onClick = {
                                    selectedFilter = "Loss"
                                    expanded = false
                                }
                            )
                        }
                    }

                }



                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {

                    val reversedTransactions = filteredTransactions

                    items(reversedTransactions.size) { index ->

                        val item = reversedTransactions[index]

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .height(60.dp)
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {

                                Text(
                                    text = "₹${item.money}",
                                    fontSize = 20.sp,
                                    color = if (item.state == "profit")
                                        Color.Green
                                    else
                                        Color.Red
                                )




                                IconButton(onClick = { viewModel.deleteTransaction(item.id) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "delete",
                                        tint = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }


}
