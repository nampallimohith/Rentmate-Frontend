package com.saveetha.rentmate

import com.saveetha.rentmate.network.*

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    myId: Int,
    recipientId: Int,
    recipientName: String,
    viewModel: ChatViewModel,
    onBackClick: () -> Unit
) {
    val tealColor = Color(0xFF009688)
    var messageText by remember { mutableStateOf("") }
    
    LaunchedEffect(Unit) {
        viewModel.startPolling(myId, recipientId)
    }
    
    val messages = viewModel.messages

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Gray,
                            modifier = Modifier.size(40.dp)
                        ) {
                            // Placeholder image
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = recipientName, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Active now", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Video Call */ }) {
                        Icon(Icons.Default.Videocam, contentDescription = "Video Call", tint = Color.DarkGray)
                    }
                    IconButton(onClick = { /* Menu */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.DarkGray)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { /* Attach */ }) {
                        Icon(Icons.Default.AttachFile, contentDescription = "Attach", tint = Color.Gray)
                    }
                    TextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text("Type a message...") },
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF5F5F5),
                            unfocusedContainerColor = Color(0xFFF5F5F5),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                viewModel.sendMessage(myId, recipientId, messageText)
                                messageText = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(tealColor, RoundedCornerShape(12.dp))
                    ) {
                        if (viewModel.isSending) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
                .padding(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            reverseLayout = false // Latest messages at the bottom
        ) {
            items(messages) { message ->
                ChatBubble(message, myId)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}


@Composable
fun ChatBubble(message: ChatMessageModel, myId: Int) {
    val tealColor = Color(0xFF009688)
    val isMe = message.senderId == myId
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = if (isMe) 
                RoundedCornerShape(16.dp, 0.dp, 16.dp, 16.dp) 
            else 
                RoundedCornerShape(0.dp, 16.dp, 16.dp, 16.dp),
            color = if (isMe) tealColor else Color.White,
            border = if (!isMe) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)) else null,
            shadowElevation = if (!isMe) 2.dp else 0.dp
        ) {
            Text(
                text = message.message,
                modifier = Modifier.padding(16.dp),
                color = if (isMe) Color.White else Color.Black
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = message.createdAt.substring(11, 16), // Simplified time
            fontSize = 10.sp,
            color = Color.Gray,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}
