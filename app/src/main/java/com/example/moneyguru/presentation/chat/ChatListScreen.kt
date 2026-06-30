@file:JvmName("ChatListScreenKt")

package com.example.moneyguru.presentation.chat

    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.Spacer
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.foundation.layout.fillMaxWidth
    import androidx.compose.foundation.layout.height
    import androidx.compose.foundation.layout.padding
    import androidx.compose.material3.Button
    import androidx.compose.material3.Card
    import androidx.compose.material3.ExperimentalMaterial3Api
    import androidx.compose.material3.OutlinedTextField
    import androidx.compose.material3.Scaffold
    import androidx.compose.material3.Text
    import androidx.compose.material3.TopAppBar
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.mutableStateOf
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.setValue
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.unit.dp
    import androidx.navigation.NavController
    import com.example.moneyguru.domain.model.ChatUser
    import com.example.moneyguru.presentation.auth.AuthViewModel
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun ChatListScreen(
        navController: NavController,
        viewModel: AuthViewModel
    ) {
        var email by remember { mutableStateOf("") }
        var user by remember { mutableStateOf<ChatUser?>(null) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Chats") }
                )
            }
        ) { padding ->

            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Enter Email") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {

                            viewModel.getUserByEmail(email) { foundUser ->
                                user = foundUser
                            }

                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Search")
                }

                Spacer(modifier = Modifier.height(20.dp))

                user?.let {

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {

                                navController.navigate("chat/${it.uid}")

                            }
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(text = it.name)
                            Text(text = it.email)

                        }
                    }

                }

            }

        }
    }
