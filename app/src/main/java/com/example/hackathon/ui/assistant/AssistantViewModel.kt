package com.example.hackathon.ui.assistant

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hackathon.data.repository.DmvRepository
import com.example.hackathon.domain.model.AssistantResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AssistantViewModel @Inject constructor(
    private val repository: DmvRepository,
    @ApplicationContext private val context: Context
) : ViewModel(), TextToSpeech.OnInitListener {

    private val _uiState = MutableStateFlow<AssistantUiState>(AssistantUiState.Idle)
    val uiState: StateFlow<AssistantUiState> = _uiState

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    init {
        tts = TextToSpeech(context, this)
    }

    fun processQuery(query: String) {
        _uiState.value = AssistantUiState.Loading
        viewModelScope.launch {
            val result = repository.searchHandbook(query)
            if (result != null) {
                _uiState.value = AssistantUiState.Success(query, result)
            } else {
                _uiState.value = AssistantUiState.Error(query, "I couldn't find specific information about that in the California Driver Handbook. Please try asking about speed limits, BAC, or parking rules.")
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

sealed class AssistantUiState {
    object Idle : AssistantUiState()
    object Loading : AssistantUiState()
    data class Success(val query: String, val result: AssistantResult) : AssistantUiState()
    data class Error(val query: String, val message: String) : AssistantUiState()
}
