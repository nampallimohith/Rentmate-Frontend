package com.saveetha.rentmate

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saveetha.rentmate.network.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.awaitResponse

class RoommateViewModel : ViewModel() {
    private val apiService = RetrofitClient.instance

    private val _matches = MutableStateFlow<List<RoommateMatchModel>>(emptyList())
    val matches: StateFlow<List<RoommateMatchModel>> = _matches

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Quiz State
    val quizAnswers = mutableStateMapOf<Int, String>()

    fun setAnswer(questionId: Int, answer: String) {
        quizAnswers[questionId] = answer
    }

    fun saveQuizAndFetchMatches(userId: Int, onComplete: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                // 1. Save Quiz
                val saveRequest = SaveQuizRequest(userId, quizAnswers.toMap())
                val saveResponse = apiService.saveQuizData(saveRequest).awaitResponse()
                
                if (!saveResponse.isSuccessful) {
                    _error.value = "Failed to save quiz: ${saveResponse.message()}"
                }
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
                // Always fetch matches and navigate to results screen so the user isn't stuck
                fetchMatches(userId)
                onComplete()
            }
        }
    }

    fun fetchMatches(userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = apiService.getRoommateMatches(userId).awaitResponse()
                if (response.isSuccessful && response.body()?.status == "success") {
                    _matches.value = response.body()?.data ?: emptyList()
                } else {
                    _error.value = "Failed to fetch matches"
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}
