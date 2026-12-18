/*
 * This file implements the Lumi Chat ViewModel, managing the communication with the Gemini AI model to provide wellness assistance.
 */

package com.example.movesmart.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movesmart.ui.screens.ChatMessage
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * This code defines the LumiChatViewModel class, which handles user messages and retrieves AI-generated responses for the wellness chat.
 */
class LumiChatViewModel : ViewModel() {

    // This code stores the API key required to authenticate with the Google AI services
    private val apiKey = "put your gemini api key here"

    /**
     * This code performs the initialisation of the Gemini AI model, providing it with its personality and instruction set.
     */
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = apiKey,
        systemInstruction = content {
            // This code instructs the AI to act as Lumi, a friendly wellness expert that provides accessible scientific advice
            text("You are Lumi, a friendly and expert wellness AI assistant for the MoveSmart app." +
                 "You provide general health and wellness advice." +
                 "You do not have access to the user's personal health data so you should speak in general terms." +
                 "Be concise, encouraging and scientific but accessible.")
        }
    )

    // This code initiates a chat session with the AI to maintain the context of the current conversation
    private val chat = generativeModel.startChat()

    // This code manages the list of messages in the current chat, starting with a friendly welcome from Lumi
    private val _messages = MutableStateFlow(listOf(
        ChatMessage(
            text = "Hi! I'm Lumi, your wellness AI assistant. How can I help you with your health goals today?",
            isFromUser = false,
            timestamp = getCurrentTime()
        )
    ))
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    // This code tracks whether the AI is currently thinking and generating a response
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /**
     * This code performs the sending of a user's message to the AI model and handles the integration of the response.
     */
    fun sendMessage(userText: String) {
        // This code adds the user's own message to the chat history immediately
        val userMessage = ChatMessage(userText, true, getCurrentTime())
        _messages.value += userMessage
        
        viewModelScope.launch {
            // This code sets the loading state to true while waiting for the AI response
            _isLoading.value = true
            try {
                // This code sends the text to the Gemini model and awaits the generated reply
                val response = chat.sendMessage(userText)
                
                // This code creates a new chat message object for Lumi's response
                val lumiMessage = ChatMessage(
                    text = response.text ?: "I'm sorry, I couldn't process that.",
                    isFromUser = false,
                    timestamp = getCurrentTime()
                )
                // This code appends the AI's message to the chat conversation
                _messages.value += lumiMessage
            } catch (e: Exception) {
                // This code reports a connection error if the AI service cannot be reached
                _messages.value += ChatMessage(
                    text = "Sorry, I'm having trouble connecting. Error: ${e.localizedMessage}",
                    isFromUser = false,
                    timestamp = getCurrentTime()
                )
            } finally {
                // This code ensures the loading state is reset regardless of whether the message succeeded or failed
                _isLoading.value = false
            }
        }
    }

    /**
     * This code performs the retrieval of the current time, formatted as a string for display in the chat.
     */
    private fun getCurrentTime(): String = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
}

/**
 * This code defines a factory class to correctly create instances of the LumiChatViewModel.
 */
class LumiChatViewModelFactory : androidx.lifecycle.ViewModelProvider.Factory {
    // This code performs the instantiation of the view model if the correct class type is requested
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LumiChatViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LumiChatViewModel() as T
        }
        // This code throws an exception if the factory is asked for a different view model class
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
