package com.example.moneyguru.presentation.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.moneyguru.domain.model.Message
import com.example.moneyguru.presentation.chat.ChatViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    navController: NavController,
    receiverUid: String,
    viewModel: ChatViewModel = viewModel()
) {

    val senderUid = FirebaseAuth.getInstance().currentUser!!.uid

    val chatId =
        if (senderUid < receiverUid)
            "${senderUid}_${receiverUid}"
        else
            "${receiverUid}_${senderUid}"

    var text by remember {
        mutableStateOf("")
    }

    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        viewModel.load(chatId)
    }

    LaunchedEffect(viewModel.messages.size) {
        if (viewModel.messages.isNotEmpty()) {
            listState.animateScrollToItem(viewModel.messages.lastIndex)
        }
    }

    Scaffold(

        topBar = {

            CenterAlignedTopAppBar(

                title = {
                    Text(
                        text = "Chat",
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }

                    ) {

                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = null
                        )

                    }

                },

                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Blue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )

            )

        }

    ) { padding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White)

        ) {

            LazyColumn(

                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),

                state = listState,

                verticalArrangement = Arrangement.Bottom

            ) {

                items(viewModel.messages) { message ->

                    val isMe = message.senderUid == senderUid

                    Box(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),

                        contentAlignment =
                            if (isMe)
                                Alignment.CenterEnd
                            else
                                Alignment.CenterStart

                    ) {

                        Card(

                            shape = RoundedCornerShape(18.dp),

                            colors = CardDefaults.cardColors(

                                containerColor =
                                    if (isMe)
                                        Color.Blue
                                    else
                                        Color.White

                            ),

                            elevation = CardDefaults.cardElevation(4.dp)

                        ) {

                            Text(

                                text = message.text,

                                modifier = Modifier
                                    .padding(12.dp),

                                color =
                                    if (isMe)
                                        Color.White
                                    else
                                        Color.Black,

                                textAlign = TextAlign.Start

                            )
                        }

                    }

                }

            }

            Surface(
                tonalElevation = 6.dp
            ) {

                Row(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),

                    verticalAlignment = Alignment.CenterVertically

                )
                {
                    OutlinedTextField(

                        value = text,

                        onValueChange = {
                            text = it
                        },

                        modifier = Modifier.weight(1f),

                        placeholder = {
                            Text("Type a message...")
                        },

                        shape = RoundedCornerShape(30.dp)

                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    FloatingActionButton(

                        onClick = {

                            if (text.isNotBlank()) {

                                viewModel.send(

                                    chatId,

                                    Message(
                                        senderUid = senderUid,
                                        text = text
                                    )

                                )

                                text = ""

                            }

                        },


                        containerColor = Color(0xFF4CAF50)

                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }

                }

            }

        }

    }

}