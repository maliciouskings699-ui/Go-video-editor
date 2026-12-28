package com.example.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

private const val TAG = "GeminiChatViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val SYSTEM_PROMPT = """You are Go AI, a crisp, helpful creative assistant inside the Go mobile video editor app.
Help users with video editing ideas, pacing, hooks, captions, scripts, transitions, color grading, audio mixing, aspect ratios (9:16 Reels/Shorts, 16:9 YouTube, 1:1, 4:5), and export settings (720p, 1080p, 4K HDR at 24/30/60 FPS).
Keep responses concise, practical, and easy to read on a phone screen."""

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val isError: Boolean = false
)

data class GeminiChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val errorMessage: String? = null
)

class GeminiChatViewModel : ViewModel() {

    private val sharedSystemInstruction: Content by lazy {
        content { text(SYSTEM_PROMPT) }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedSystemInstruction
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val conversationHistory = mutableListOf<Content>()
    private var activeJob: Job? = null
    private var lastUserPrompt: String? = null

    private val _uiState = MutableStateFlow(GeminiChatUiState())
    val uiState: StateFlow<GeminiChatUiState> = _uiState.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun sendMessage(rawText: String) {
        val prompt = rawText.trim()
        if (prompt.isEmpty() || _uiState.value.isGenerating) return

        lastUserPrompt = prompt
        val userMsg = ChatMessage(isUser = true, text = prompt)
        val assistantMsgId = UUID.randomUUID().toString()
        val placeholderMsg = ChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            isStreaming = true
        )

        _uiState.update {
            it.copy(
                messages = it.messages + userMsg + placeholderMsg,
                isGenerating = true,
                errorMessage = null
            )
        }

        val historySnapshot = conversationHistory.toList()
        activeJob = viewModelScope.launch {
            try {
                val replyText = runWithFallback { model ->
                    val chat = model.startChat(history = historySnapshot)
                    val accumulated = StringBuilder()
                    chat.sendMessageStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            val snapshot = accumulated.toString()
                            updateAssistantMessage(assistantMsgId, snapshot, isStreaming = true, isError = false)
                        }
                    }
                    accumulated.toString()
                }

                if (replyText.isNotBlank()) {
                    conversationHistory.add(content("user") { text(prompt) })
                    conversationHistory.add(content("model") { text(replyText) })
                    updateAssistantMessage(assistantMsgId, replyText, isStreaming = false, isError = false)
                    _uiState.update { it.copy(isGenerating = false, errorMessage = null) }
                } else {
                    val emptyMsg = "Gemini returned an empty response. Please try again."
                    updateAssistantMessage(assistantMsgId, emptyMsg, isStreaming = false, isError = true)
                    _uiState.update { it.copy(isGenerating = false, errorMessage = emptyMsg) }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat request timed out after fallback attempt", e)
                val msg = "Request timed out. Check your connection and try again."
                updateAssistantMessage(assistantMsgId, msg, isStreaming = false, isError = true)
                _uiState.update { it.copy(isGenerating = false, errorMessage = msg) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini chat request failed", e)
                val msg = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Could not reach Gemini right now. Please try again."
                updateAssistantMessage(assistantMsgId, msg, isStreaming = false, isError = true)
                _uiState.update { it.copy(isGenerating = false, errorMessage = msg) }
            }
        }
    }

    fun retryLastMessage() {
        val prompt = lastUserPrompt ?: return
        if (_uiState.value.isGenerating) return

        // Remove the trailing failed assistant bubble and its matching user bubble before resending.
        _uiState.update { state ->
            val trimmed = if (state.messages.size >= 2 && state.messages.last().isError && state.messages[state.messages.lastIndex - 1].isUser) {
                state.messages.dropLast(2)
            } else {
                state.messages
            }
            state.copy(messages = trimmed, errorMessage = null)
        }
        sendMessage(prompt)
    }

    fun clearChat() {
        activeJob?.cancel()
        activeJob = null
        conversationHistory.clear()
        lastUserPrompt = null
        _uiState.value = GeminiChatUiState()
    }

    private fun updateAssistantMessage(
        id: String,
        text: String,
        isStreaming: Boolean,
        isError: Boolean
    ) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.map { msg ->
                    if (msg.id == id) {
                        msg.copy(text = text, isStreaming = isStreaming, isError = isError)
                    } else {
                        msg
                    }
                }
            )
        }
    }
}
