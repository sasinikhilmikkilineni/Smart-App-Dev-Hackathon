package com.example.hackathon.ui.assistant

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hackathon.data.repository.RagRepository
import com.example.hackathon.domain.model.RagResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class RagViewModel @Inject constructor(
    private val repository: RagRepository,
    @ApplicationContext private val context: Context
) : ViewModel(), TextToSpeech.OnInitListener {

    private val _uiState = MutableStateFlow<RagUiState>(RagUiState.Idle)
    val uiState: StateFlow<RagUiState> = _uiState

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    init {
        tts = TextToSpeech(context, this)
    }

    fun askQuestion(query: String) {
        _uiState.value = RagUiState.Loading
        viewModelScope.launch {
            try {
                val response = repository.performMarketRagQuery(query)
                _uiState.value = RagUiState.Success(response)
                
                // Optional: Speak a summary of the answer
                if (response.generatedAnswer.isNotEmpty() && isTtsReady) {
                    val summary = response.generatedAnswer.take(200) // Read first 200 chars
                    speakAloud(summary)
                }
            } catch (e: Exception) {
                _uiState.value = RagUiState.Error("Failed to fetch information: ${e.message}")
            }
        }
    }

    fun speakAloud(text: String) {
        if (isTtsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            isTtsReady = true
        }
    }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
    }
}

sealed class RagUiState {
    object Idle : RagUiState()
    object Loading : RagUiState()
    data class Success(val response: RagResponse) : RagUiState()
    data class Error(val message: String) : RagUiState()
}
