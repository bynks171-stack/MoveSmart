/*
 * This file implements the Lumi Chat Screen, which allows users to interact with Lumi, the AI-powered wellness assistant.
 */

package com.example.movesmart.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.movesmart.ui.theme.*
import com.example.movesmart.viewmodel.LumiChatViewModel

/**
 * This code defines the structure of a chat message, including its text content and whether it originated from the user.
 */
data class ChatMessage(
    val text: String,
    val isFromUser: Boolean,
    val timestamp: String,
)

/**
 * This code performs the rendering of the Lumi AI chat interface, coordinating the message list and the input field.
 */
@Composable
fun LumiChatScreen(viewModel: LumiChatViewModel) {
    // This code manages the local state for the message currently being typed by the user
    var messageText by remember { mutableStateOf("") }
    
    // This code observes the continuous stream of chat messages from the view model
    val messages by viewModel.messages.collectAsState()
    
    // This code tracks whether the AI is currently processing a response
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        // This code displays the themed header at the top of the chat screen
        topBar = { LumiChatHeader() },
        // This code positions the message input bar at the bottom of the screen
        bottomBar = {
            ChatInputBar(
                message = messageText,
                onMessageChange = { messageText = it }
            ) {
                // This code sends the message through the view model if it is not blank
                if (messageText.isNotBlank()) {
                    viewModel.sendMessage(messageText)
                    // This code clears the input field after the message is sent
                    messageText = ""
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppBackground)
                .padding(paddingValues)
        ) {
            // This code performs the display of the message history in a scrollable list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                // This code renders a chat bubble for each message in the conversation
                items(messages) { message ->
                    ChatBubble(message)
                }

                // This code displays a loading indicator when Lumi is generating a reply
                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp,
                                color = PrimaryBlue
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * This code performs the rendering of the top bar for the chat screen, featuring a gradient background.
 */
@Composable
fun LumiChatHeader() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF2B7FFF),
                            Color(0xFF00C950)
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // This code displays the name of the AI and its role
                Column {
                    Text(
                        text = "Lumi AI",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                    Text(
                        text = "Your wellness assistant",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

/**
 * This code performs the rendering of an individual chat bubble, styling it based on the message sender.
 */
@Composable
fun ChatBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        // This code aligns user messages to the right and Lumi's messages to the left
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start
    ) {
        if (!message.isFromUser) {
            // This code defines the styling for messages sent by the Lumi AI
            Card(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .shadow(8.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // This code displays the name "Lumi" above the AI's messages
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = "Lumi",
                            fontSize = 12.sp,
                            color = PrimaryBlue
                        )
                    }

                    // This code renders the text of the AI's message
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        color = TextPrimary,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // This code displays the timestamp of the message
                    Text(
                        text = message.timestamp,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        } else {
            // This code defines the styling for messages sent by the application user
            Card(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .shadow(8.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryBlue)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // This code renders the text of the user's message in a clear white font
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        color = Color.White,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // This code displays the time the user's message was sent
                    Text(
                        text = message.timestamp,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

/**
 * This code defines the input bar at the bottom of the chat, allowing users to compose and send messages.
 */
@Composable
fun ChatInputBar(
    message: String,
    onMessageChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp,
        color = SurfaceWhite
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // This code provides a text field for the user to type their questions
            OutlinedTextField(
                value = message,
                onValueChange = onMessageChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = "Ask Lumi...",
                        fontSize = 16.sp,
                        color = TextTertiary
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFF9FAFB),
                    focusedContainerColor = Color(0xFFF9FAFB),
                    unfocusedBorderColor = BorderLight,
                    focusedBorderColor = PrimaryBlue
                )
            )

            // This code renders the circular send button with a gradient background
            Button(
                onClick = onSendClick,
                modifier = Modifier
                    .size(48.dp)
                    .shadow(10.dp, CircleShape),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF2B7FFF),
                                    Color(0xFF00C950)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // This code displays a send icon within the button
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
