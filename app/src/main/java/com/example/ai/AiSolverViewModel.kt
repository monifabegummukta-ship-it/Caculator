package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calc.AngleUnit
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "AiSolverViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_IMAGE_DIM = 1280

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

data class AiChatMessage(
  val id: Long,
  val isUser: Boolean,
  val text: String,
  val hasImage: Boolean = false,
)

sealed interface AiResponseState {
  data object Idle : AiResponseState
  data object Loading : AiResponseState
  data class Streaming(val text: String) : AiResponseState
  data class Success(val text: String) : AiResponseState
  data class Error(val message: String) : AiResponseState
}

data class AiSolverUiState(
  val messages: List<AiChatMessage> = emptyList(),
  val responseState: AiResponseState = AiResponseState.Idle,
  val pendingImage: Bitmap? = null,
)

class AiSolverViewModel : ViewModel() {

  private val tutorInstruction: Content = content {
    text(
      "You are the built-in Gemini AI Math Solver for CW Scientific Calculator (@tomff-9x). " +
        "Solve equations and explain mathematical concepts step by step in clear, concise formatting. " +
        "Respect the user's angle unit (DEG, RAD, or GRAD) whenever trigonometry appears.",
    )
  }

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel {
    return Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig = generationConfig {
        thinkingConfig = thinkingConfig {
          thinkingLevel = level
        }
      },
      systemInstruction = tutorInstruction,
    )
  }

  // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency low safely.
  private val primaryModel by lazy {
    createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
  }

  private val fallbackModel by lazy {
    createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
  }

  private val conversationHistory = mutableListOf<Content>()
  private val _uiState = MutableStateFlow(AiSolverUiState())
  val uiState: StateFlow<AiSolverUiState> = _uiState.asStateFlow()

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
    block: suspend (GenerativeModel) -> T,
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

  fun attachPhotoFromUri(context: Context, uri: Uri) {
    viewModelScope.launch {
      val bitmap = withContext(Dispatchers.IO) {
        decodeAndScaleBitmap(context, uri)
      }
      if (bitmap != null) {
        _uiState.update { it.copy(pendingImage = bitmap) }
      } else {
        _uiState.update {
          it.copy(responseState = AiResponseState.Error("Could not read the selected image."))
        }
      }
    }
  }

  fun clearPendingPhoto() {
    _uiState.update { it.copy(pendingImage = null) }
  }

  fun clearConversation() {
    conversationHistory.clear()
    _uiState.value = AiSolverUiState()
  }

  fun askExpressionFromCalculator(expression: String, angleUnit: AngleUnit) {
    val clean = expression.trim()
    val prompt = if (clean.isEmpty()) {
      "Give me 3 cool scientific calculator tips for trigonometry and logarithms."
    } else {
      "Solve and explain step-by-step (Angle unit: ${angleUnit.label}): $clean"
    }
    sendMessage(prompt)
  }

  fun sendMessage(rawPrompt: String) {
    val attachedBitmap = _uiState.value.pendingImage
    val promptText = rawPrompt.trim().ifEmpty {
      if (attachedBitmap != null) "Solve and explain the math problem shown in this image step by step."
      else return
    }

    val userMessage = AiChatMessage(
      id = System.currentTimeMillis(),
      isUser = true,
      text = promptText,
      hasImage = attachedBitmap != null,
    )

    val outgoingContent = content("user") {
      if (attachedBitmap != null) {
        image(attachedBitmap)
      }
      text(promptText)
    }

    _uiState.update { state ->
      state.copy(
        messages = state.messages + userMessage,
        pendingImage = null,
        responseState = AiResponseState.Loading,
      )
    }

    viewModelScope.launch {
      try {
        val fullReply = runWithFallback { model ->
          val chat = model.startChat(history = conversationHistory.toList())
          val accumulated = StringBuilder()
          chat.sendMessageStream(outgoingContent).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
              accumulated.append(delta)
              _uiState.update {
                it.copy(responseState = AiResponseState.Streaming(accumulated.toString()))
              }
            }
          }
          accumulated.toString()
        }

        if (fullReply.isNotBlank()) {
          conversationHistory.add(outgoingContent)
          conversationHistory.add(content("model") { text(fullReply) })
          val botMessage = AiChatMessage(
            id = System.currentTimeMillis() + 1,
            isUser = false,
            text = fullReply,
          )
          _uiState.update { state ->
            state.copy(
              messages = state.messages + botMessage,
              responseState = AiResponseState.Success(fullReply),
            )
          }
        } else {
          _uiState.update {
            it.copy(responseState = AiResponseState.Error("Gemini returned an empty response."))
          }
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Gemini streaming timed out after fallback attempt", e)
        _uiState.update {
          it.copy(responseState = AiResponseState.Error("Request timed out. Please try again."))
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Gemini AI generation failed", e)
        _uiState.update {
          it.copy(
            responseState = AiResponseState.Error(
              e.localizedMessage ?: "AI request failed. Please try again.",
            ),
          )
        }
      }
    }
  }

  private fun decodeAndScaleBitmap(context: Context, uri: Uri): Bitmap? {
    return runCatching {
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
      }
      var sampleSize = 1
      while (
        bounds.outWidth / sampleSize > MAX_IMAGE_DIM ||
        bounds.outHeight / sampleSize > MAX_IMAGE_DIM
      ) {
        sampleSize *= 2
      }
      val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
      context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, opts)
      }
    }.getOrNull()
  }
}
