package com.example.hackathon.ui.voice

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceCommandManager @Inject constructor() {
    private val _command = MutableStateFlow<String?>(null)
    val command: StateFlow<String?> = _command

    private val _partialCommand = MutableStateFlow<String?>(null)
    val partialCommand: StateFlow<String?> = _partialCommand

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _requestVoiceSearch = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val requestVoiceSearch = _requestVoiceSearch.asSharedFlow()

    fun startListening() {
        _requestVoiceSearch.tryEmit(Unit)
    }

    fun stopListening() {
        _isListening.value = false
    }

    fun setCommand(text: String) {
        _command.value = text
    }

    fun setPartialCommand(text: String?) {
        _partialCommand.value = text
    }

    fun setIsListening(listening: Boolean) {
        _isListening.value = listening
    }

    fun clearCommand() {
        _command.value = null
        _partialCommand.value = null
    }

    fun clearError() {
        _error.value = null
    }
}
