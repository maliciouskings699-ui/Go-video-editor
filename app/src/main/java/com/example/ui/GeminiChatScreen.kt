package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.ChatMessage
import com.example.ai.GeminiChatUiState
import com.example.ui.theme.CloudyDarkBg
import com.example.ui.theme.CloudyDarkSurface
import com.example.ui.theme.CloudySurfaceBorder
import com.example.ui.theme.CloudySurfaceVariant
import com.example.ui.theme.CloudyTextPrimary
import com.example.ui.theme.CloudyTextSecondary
import com.example.ui.theme.CloudyTextTertiary
import com.example.ui.theme.GeminiBlueContainer
import com.example.ui.theme.GeminiBlueDark
import com.example.ui.theme.GeminiBluePrimary
import com.example.ui.theme.MatteErrorSoft

private val STARTER_PROMPTS = listOf(
    "Cute 15s Reel hook",
    "Best 1080p export settings",
    "Soft dreamy transition ideas",
    "Pastel color grading tips"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeminiChatScreen(
    uiState: GeminiChatUiState,
    onSendMessage: (String) -> Unit,
    onRetry: () -> Unit,
    onClearChat: () -> Unit,
    onBack: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(uiState.messages.size, uiState.messages.lastOrNull()?.text?.length) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudyDarkBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("gemini_chat_screen_root")
    ) {
        // Cute matte header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("chat_back_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CloudyDarkSurface)
                        .border(1.dp, CloudySurfaceBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = CloudyTextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GeminiBlueContainer)
                    .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = GeminiBlueDark,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Gemini Helper",
                    style = MaterialTheme.typography.titleMedium,
                    color = CloudyTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (uiState.isGenerating) "writing back..." else "sweet ideas, captions & edits",
                    style = MaterialTheme.typography.bodySmall,
                    color = CloudyTextSecondary
                )
            }

            if (uiState.messages.isNotEmpty()) {
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier.testTag("chat_clear_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Clear conversation",
                        tint = CloudyTextSecondary
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = CloudySurfaceBorder)

        // Messages area
        if (uiState.messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 460.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(GeminiBlueContainer)
                            .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GeminiBlueDark,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Hi cutie! Need edit ideas?",
                        style = MaterialTheme.typography.titleLarge,
                        color = CloudyTextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Ask for video hooks, captions, soft transitions, or the best export settings.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CloudyTextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        STARTER_PROMPTS.forEach { prompt ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CloudyDarkSurface,
                                border = BorderStroke(1.dp, CloudySurfaceBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onSendMessage(prompt) }
                                    .testTag("starter_prompt_chip")
                            ) {
                                Text(
                                    text = prompt,
                                    color = CloudyTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.messages, key = { it.id }) { message ->
                    ChatBubble(
                        message = message,
                        onCopy = { clipboard.setText(AnnotatedString(message.text)) }
                    )
                }
            }
        }

        // Error banner with Retry
        if (uiState.errorMessage != null && !uiState.isGenerating) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CloudyDarkSurface)
                    .border(width = 1.dp, color = CloudySurfaceBorder)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MatteErrorSoft,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiState.errorMessage,
                        color = CloudyTextSecondary,
                        fontSize = 12.sp,
                        maxLines = 2
                    )
                }
                TextButton(
                    onClick = onRetry,
                    modifier = Modifier.testTag("chat_retry_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = GeminiBlueDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Retry", color = GeminiBlueDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = CloudySurfaceBorder)

        // Cozy matte input pill composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CloudyDarkBg)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = {
                    Text(
                        text = "say something sweet...",
                        color = CloudyTextTertiary,
                        fontSize = 14.sp
                    )
                },
                maxLines = 4,
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CloudyDarkSurface,
                    unfocusedContainerColor = CloudyDarkSurface,
                    focusedBorderColor = GeminiBluePrimary,
                    unfocusedBorderColor = CloudySurfaceBorder,
                    focusedTextColor = CloudyTextPrimary,
                    unfocusedTextColor = CloudyTextPrimary,
                    cursorColor = GeminiBlueDark
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (draft.isNotBlank() && !uiState.isGenerating) {
                            onSendMessage(draft)
                            draft = ""
                        }
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field")
            )

            Spacer(modifier = Modifier.width(8.dp))

            val canSend = draft.isNotBlank() && !uiState.isGenerating
            IconButton(
                onClick = {
                    if (canSend) {
                        onSendMessage(draft)
                        draft = ""
                    }
                },
                enabled = canSend,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (canSend) GeminiBluePrimary else CloudySurfaceVariant)
                    .border(1.dp, if (canSend) GeminiBluePrimary else CloudySurfaceBorder, CircleShape)
                    .testTag("chat_send_btn")
            ) {
                if (uiState.isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = CloudyTextSecondary
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send message",
                        tint = if (canSend) CloudyTextPrimary else CloudyTextTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (message.isUser) {
            Box(
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .clip(RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp))
                    .background(GeminiBlueContainer)
                    .border(1.dp, GeminiBluePrimary.copy(alpha = 0.45f), RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp))
                    .padding(horizontal = 15.dp, vertical = 11.dp)
            ) {
                Text(
                    text = message.text,
                    color = CloudyTextPrimary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .clip(RoundedCornerShape(22.dp, 22.dp, 22.dp, 6.dp))
                    .background(CloudyDarkSurface)
                    .border(
                        width = 1.dp,
                        color = if (message.isError) MatteErrorSoft.copy(alpha = 0.5f) else CloudySurfaceBorder,
                        shape = RoundedCornerShape(22.dp, 22.dp, 22.dp, 6.dp)
                    )
                    .padding(horizontal = 15.dp, vertical = 11.dp)
            ) {
                if (message.isStreaming && message.text.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = GeminiBlueDark
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "thinking...",
                            color = CloudyTextSecondary,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    Text(
                        text = message.text,
                        color = if (message.isError) MatteErrorSoft else CloudyTextPrimary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }

                if (!message.isStreaming && !message.isError && message.text.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(CloudySurfaceVariant)
                                .clickable { onCopy() }
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy response",
                                tint = CloudyTextSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Copy",
                                color = CloudyTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
