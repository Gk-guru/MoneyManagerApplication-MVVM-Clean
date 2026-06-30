    package com.example.moneyguru.presentation.scheduling

    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.*
    import androidx.compose.material3.*
    import androidx.compose.runtime.*
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp
    import androidx.navigation.NavController
    import com.example.moneyguru.presentation.auth.AuthViewModel
    import kotlinx.coroutines.launch
    import androidx.compose.foundation.lazy.items

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SchedulingScreen(navController: NavController, viewModel: AuthViewModel) {

        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()


        val transactions by viewModel.transactions.collectAsState()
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
                        onClick = { },
                        icon = { Icon(Icons.Default.FilterList, contentDescription = null) }
                    )
                    NavigationDrawerItem(
                        label = { Text("Savings") },
                        selected = false,
                        onClick = { },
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
            Scaffold(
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
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = {
                            navController.navigate("AddSchedulingTask")
                        }
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add Schedule"
                        )
                    }
                },

                floatingActionButtonPosition = FabPosition.End,

                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    Icons.Default.AttachMoney,
                                    contentDescription = "Money"
                                )
                            },
                            label = { Text("Money") },
                            selected = false,
                            onClick = {
                                navController.navigate("HomeScreen")
                            }
                        )

                        NavigationBarItem(
                            icon = {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = "Scheduling"
                                )
                            },
                            label = { Text("Scheduling") },
                            selected = true,
                            onClick = {}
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
                            onClick = {
                                navController.navigate("ProfileScreen")
                            }
                        )
                    }
                })
            { innerPadding ->
                val scheduledTasks by viewModel.scheduledTasks.collectAsState()

                LaunchedEffect(Unit) {
                    viewModel.loadScheduledTasks()
                }

                LazyColumn(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    items(scheduledTasks) { task ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Checkbox(
                                    checked = false,
                                    onCheckedChange = { isChecked ->

                                        if (isChecked) {
                                            viewModel.deleteScheduledTask(task.id)
                                        }

                                    }
                                )

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text = task.message,
                                        fontSize = 18.sp
                                    )

                                    Text(task.Dat)

                                    Text("₹${task.amount}")

                                    Text(task.process)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

