package com.saveetha.rentmate

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saveetha.rentmate.network.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChatViewModel : ViewModel() {
    var chats = mutableStateListOf<ChatSessionModel>()
    var messages = mutableStateListOf<ChatMessageModel>()
    var isLoading by mutableStateOf(false)
    var isSending by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    private var pollingJob: Job? = null

    fun getChatList(userId: Int) {
        isLoading = true
        RetrofitClient.instance.getChatList(userId).enqueue(object : Callback<ApiResponse<List<ChatSessionModel>>> {
            override fun onResponse(
                call: Call<ApiResponse<List<ChatSessionModel>>>,
                response: Response<ApiResponse<List<ChatSessionModel>>>
            ) {
                isLoading = false
                if (response.isSuccessful && response.body()?.status == "success") {
                    chats.clear()
                    response.body()?.data?.let { chats.addAll(it) }
                } else {
                    errorMessage = "Failed to load chats"
                }
            }

            override fun onFailure(call: Call<ApiResponse<List<ChatSessionModel>>>, t: Throwable) {
                isLoading = false
                errorMessage = "Network error: ${t.message}"
            }
        })
    }

    fun getMessages(userId: Int, otherId: Int) {
        RetrofitClient.instance.getMessages(userId, otherId).enqueue(object : Callback<ApiResponse<List<ChatMessageModel>>> {
            override fun onResponse(
                call: Call<ApiResponse<List<ChatMessageModel>>>,
                response: Response<ApiResponse<List<ChatMessageModel>>>
            ) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    val newMessages = response.body()?.data ?: emptyList()
                    if (newMessages.size != messages.size) {
                        messages.clear()
                        messages.addAll(newMessages)
                    }
                }
            }

            override fun onFailure(call: Call<ApiResponse<List<ChatMessageModel>>>, t: Throwable) {
                // Silently fail for polling
            }
        })
    }

    fun sendMessage(senderId: Int, receiverId: Int, messageText: String) {
        if (messageText.isBlank()) return
        
        isSending = true
        val request = SendMessageRequest(senderId, receiverId, messageText)
        
        RetrofitClient.instance.sendMessage(request).enqueue(object : Callback<ApiResponse<Unit>> {
            override fun onResponse(call: Call<ApiResponse<Unit>>, response: Response<ApiResponse<Unit>>) {
                isSending = false
                if (response.isSuccessful && response.body()?.status == "success") {
                    getMessages(senderId, receiverId)
                } else {
                    errorMessage = "Failed to send message"
                }
            }

            override fun onFailure(call: Call<ApiResponse<Unit>>, t: Throwable) {
                isSending = false
                errorMessage = "Network error: ${t.message}"
            }
        })
    }

    fun startPolling(userId: Int, otherId: Int? = null) {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                if (otherId != null) {
                    getMessages(userId, otherId)
                } else {
                    getChatList(userId)
                }
                delay(3000) // Poll every 3 seconds
            }
        }
    }

    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopPolling()
    }
}
