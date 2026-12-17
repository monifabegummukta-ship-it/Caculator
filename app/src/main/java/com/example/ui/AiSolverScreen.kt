package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.AiChatMessage
import com.example.ai.AiResponseState
import com.example.ai.AiSolverViewModel
import com.example.calc.AngleUnit
import com.example.ui.theme.CrimsonFlame
import com.example.ui.theme.CrownGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNeonExtras

@Composable
fun AiSolverScreen(
  aiViewModel: AiSolverViewModel,
  currentExpression: String,
  angleUnit: AngleUnit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val uiState by aiViewModel.uiState.collectAsStateWithLifecycle()
  val extras = LocalNeonExtras.current
  var inputText by remember { mutableStateOf("") }
  val listState = rememberLazyListState()

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    uri?.let { aiViewModel.attachPhotoFromUri(context, it) }
  }

  val isGenerating = uiState.responseState is AiResponseState.Loading ||
    uiState.responseState is AiResponseState.Streaming

  LaunchedEffect(uiState.messages.size, uiState.responseState) {
    val targetIndex = uiState.messages.size
    if (targetIndex > 0) {
      listState.animateScrollToItem(targetIndex - 1)
    }
  }

  val quickPrompts = listOf(
    "Solve 2x² + 5x − 3 = 0",
    "Explain sin²θ + cos²θ = 1",
    "Derivative of ln(x² + 1)",
    "Difference between nCr and nPr",
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 640.dp)
        .fillMaxSize()
        .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, Brush.linearGradient(extras.displayBorderColors)),
            modifier = Modifier.size(40.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = extras.atomGlowPrimary,
                modifier = Modifier.size(22.dp),
              )
            }
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = stringResource(R.string.ai_title),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "@tomff-9x • Mode: ${angleUnit.label}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }

        if (uiState.messages.isNotEmpty()) {
          IconButton(
            onClick = { aiViewModel.clearConversation() },
            modifier = Modifier.testTag("ai_clear_chat_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteSweep,
              contentDescription = stringResource(R.string.ai_clear_chat),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      if (currentExpression.isNotBlank()) {
        Surface(
          onClick = {
            if (!isGenerating) {
              aiViewModel.askExpressionFromCalculator(currentExpression, angleUnit)
            }
          },
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
          border = BorderStroke(1.dp, extras.atomGlowPrimary.copy(alpha = 0.6f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_explain_current_expr"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Functions,
              contentDescription = null,
              tint = CrownGold,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Explain current: $currentExpression",
              style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Ask AI",
              style = MaterialTheme.typography.labelLarge,
              color = extras.atomGlowPrimary,
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
      }

      // Chat / Solution List
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
      ) {
        if (uiState.messages.isEmpty() && uiState.responseState is AiResponseState.Idle) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            NeonAtomGraphic(modifier = Modifier.size(100.dp))
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = stringResource(R.string.ai_title),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.ai_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              quickPrompts.forEach { sample ->
                FilterChip(
                  selected = false,
                  onClick = { aiViewModel.sendMessage(sample) },
                  label = { Text(sample) },
                  colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                  ),
                )
              }
            }
          }
        } else {
          LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(uiState.messages, key = { it.id }) { msg ->
              AiMessageBubble(message = msg)
            }

            when (val respState = uiState.responseState) {
              is AiResponseState.Loading -> {
                item(key = "loading") {
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, extras.atomGlowPrimary.copy(alpha = 0.45f)),
                  ) {
                    Row(
                      modifier = Modifier.padding(14.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      CircularProgressIndicator(
                        color = extras.atomGlowPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp),
                      )
                      Spacer(modifier = Modifier.width(10.dp))
                      Text(
                        text = "Solving with Gemini AI…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
              is AiResponseState.Streaming -> {
                item(key = "streaming") {
                  AiMessageBubble(
                    message = AiChatMessage(
                      id = -1L,
                      isUser = false,
                      text = respState.text,
                    ),
                  )
                }
              }
              is AiResponseState.Error -> {
                item(key = "error") {
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CrimsonFlame.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, CrimsonFlame.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.padding(14.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = CrimsonFlame,
                        modifier = Modifier.size(20.dp),
                      )
                      Spacer(modifier = Modifier.width(10.dp))
                      Text(
                        text = respState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }
                }
              }
              else -> Unit
            }
          }
        }
      }

      // Attached Photo Preview
      uiState.pendingImage?.let { bmp ->
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, extras.atomGlowPrimary.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Image(
              bitmap = bmp.asImageBitmap(),
              contentDescription = "Selected math photo",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp)),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "Math photo attached",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { aiViewModel.clearPendingPhoto() }) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Remove photo",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Prompt Composer Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Surface(
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
          },
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier
            .size(52.dp)
            .testTag("ai_pick_photo_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.AddPhotoAlternate,
              contentDescription = stringResource(R.string.ai_pick_photo),
              tint = extras.atomGlowPrimary,
            )
          }
        }

        OutlinedTextField(
          value = inputText,
          onValueChange = { inputText = it },
          placeholder = { Text(stringResource(R.string.ai_input_hint)) },
          maxLines = 3,
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("ai_prompt_input"),
        )

        Surface(
          onClick = {
            if (!isGenerating && (inputText.isNotBlank() || uiState.pendingImage != null)) {
              val outgoing = inputText
              inputText = ""
              aiViewModel.sendMessage(outgoing)
            }
          },
          shape = RoundedCornerShape(14.dp),
          color = if (!isGenerating) extras.accentKeyTop else MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier
            .size(52.dp)
            .testTag("ai_send_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Send,
              contentDescription = "Send to Gemini AI",
              tint = Color.White,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AiMessageBubble(message: AiChatMessage) {
  val extras = LocalNeonExtras.current
  val alignEnd = message.isUser

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start,
  ) {
    Surface(
      shape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = if (alignEnd) 18.dp else 4.dp,
        bottomEnd = if (alignEnd) 4.dp else 18.dp,
      ),
      color = if (alignEnd) {
        MaterialTheme.colorScheme.primaryContainer
      } else {
        MaterialTheme.colorScheme.surfaceContainer
      },
      border = BorderStroke(
        width = 1.dp,
        brush = if (alignEnd) {
          Brush.horizontalGradient(listOf(extras.atomGlowPrimary, extras.atomGlowSecondary))
        } else {
          Brush.horizontalGradient(
            listOf(
              MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
              MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
            ),
          )
        },
      ),
      modifier = Modifier.widthIn(max = 520.dp),
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        if (message.hasImage) {
          Text(
            text = "Attached math photo",
            style = MaterialTheme.typography.labelSmall,
            color = CrownGold,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.height(4.dp))
        }
        Text(
          text = message.text,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}
