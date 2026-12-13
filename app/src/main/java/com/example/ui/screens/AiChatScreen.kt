package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumCatalog
import com.example.model.AiChatMessage
import com.example.model.UserProfile
import com.example.ui.components.CyberBeveledCard
import com.example.ui.theme.CyberBorderBlue
import com.example.ui.theme.CyberCoral
import com.example.ui.theme.CyberDeepNavy
import com.example.ui.theme.CyberElectricBlue
import com.example.ui.theme.CyberGlowCyan
import com.example.ui.theme.CyberPanelDark
import com.example.ui.theme.CyberPanelElevated
import com.example.ui.theme.CyberSilver
import com.example.ui.theme.CyberVoid

@Composable
fun AiChatScreen(
    profile: UserProfile,
    activeTutorId: String,
    messages: List<AiChatMessage>,
    streamingReply: String?,
    isGenerating: Boolean,
    errorMessage: String?,
    onSelectTutor: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var inputText by rememberSaveable { mutableStateOf("") }
    var lastSentPrompt by rememberSaveable { mutableStateOf("") }
    val activePersona = CurriculumCatalog.tutors.firstOrNull { it.id == activeTutorId }
        ?: CurriculumCatalog.tutors.first()
    val filteredMessages = remember(messages, activeTutorId) {
        messages.filter { it.tutorId == activeTutorId }
    }
    val listState = rememberLazyListState()

    LaunchedEffect(filteredMessages.size, streamingReply) {
        val count = filteredMessages.size + if (streamingReply != null) 1 else 0
        if (count > 0) {
            listState.animateScrollToItem(count - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            // Top AI Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_ai_mentor_avatar),
                    contentDescription = activePersona.name,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, CyberGlowCyan, CircleShape),
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activePersona.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = CyberGlowCyan,
                    )
                    Text(
                        text = "${activePersona.roleTitle} • ${profile.currentLanguage().nativeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onClearHistory,
                    enabled = filteredMessages.isNotEmpty() && !isGenerating,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteSweep,
                        contentDescription = "Clear conversation",
                        tint = CyberSilver,
                    )
                }
            }

            // Tutor Persona Selector Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CurriculumCatalog.tutors.forEach { tutor ->
                    val selected = tutor.id == activeTutorId
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTutor(tutor.id) },
                        label = { Text(tutor.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberElectricBlue,
                            selectedLabelColor = Color.White,
                            containerColor = CyberPanelDark,
                            labelColor = CyberSilver,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (filteredMessages.isEmpty() && streamingReply == null) {
                    item {
                        CyberBeveledCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(16.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = CyberGlowCyan,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Namaste ${profile.tutorGreetingName()}!",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = CyberSilver,
                                    )
                                }
                                Text(
                                    text = activePersona.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Try asking:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyberGlowCyan,
                                )
                                activePersona.starterPrompts.forEach { prompt ->
                                    Surface(
                                        onClick = {
                                            lastSentPrompt = prompt
                                            onSendMessage(prompt)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = CyberVoid.copy(alpha = 0.7f),
                                        border = BorderStroke(1.dp, CyberBorderBlue),
                                    ) {
                                        Text(
                                            text = prompt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CyberSilver,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(filteredMessages, key = { it.id.ifBlank { it.hashCode().toString() } }) { msg ->
                    ChatBubble(
                        isUser = msg.role == "user",
                        authorLabel = if (msg.role == "user") profile.tutorGreetingName() else activePersona.name,
                        text = msg.content,
                    )
                }

                if (streamingReply != null) {
                    item(key = "streaming_bubble") {
                        ChatBubble(
                            isUser = false,
                            authorLabel = activePersona.name,
                            text = streamingReply.ifBlank { "Analyzing cybersecurity question..." },
                            isStreaming = true,
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = CyberCoral.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, CyberCoral.copy(alpha = 0.6f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCoral,
                            modifier = Modifier.weight(1f),
                        )
                        if (lastSentPrompt.isNotBlank()) {
                            TextButton(onClick = { onSendMessage(lastSentPrompt) }) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Retry",
                                    tint = CyberGlowCyan,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Retry", color = CyberGlowCyan)
                            }
                        }
                    }
                }
            }

            // Input Composer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input"),
                    placeholder = { Text("Ask ${activePersona.name} anything...") },
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberGlowCyan,
                        unfocusedBorderColor = CyberBorderBlue,
                        focusedContainerColor = CyberDeepNavy,
                        unfocusedContainerColor = CyberDeepNavy,
                        focusedTextColor = CyberSilver,
                        unfocusedTextColor = CyberSilver,
                    ),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = {
                        val trimmed = inputText.trim()
                        if (trimmed.isNotEmpty() && !isGenerating) {
                            lastSentPrompt = trimmed
                            inputText = ""
                            onSendMessage(trimmed)
                        }
                    },
                    enabled = inputText.isNotBlank() && !isGenerating,
                    shape = CircleShape,
                    color = if (inputText.isNotBlank() && !isGenerating) CyberGlowCyan else CyberPanelElevated,
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("send_ai_message_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = CyberGlowCyan,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send message",
                                tint = if (inputText.isNotBlank()) CyberVoid else CyberSilver.copy(alpha = 0.5f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    isUser: Boolean,
    authorLabel: String,
    text: String,
    isStreaming: Boolean = false,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
    ) {
        Text(
            text = authorLabel,
            style = MaterialTheme.typography.labelSmall,
            color = if (isUser) CyberGlowCyan else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
        Surface(
            modifier = Modifier.widthIn(max = 320.dp),
            shape = RoundedCornerShape(
                topStart = 14.dp,
                topEnd = 14.dp,
                bottomStart = if (isUser) 14.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 14.dp,
            ),
            color = if (isUser) CyberElectricBlue.copy(alpha = 0.35f) else CyberPanelDark,
            border = BorderStroke(
                1.dp,
                if (isUser) CyberGlowCyan.copy(alpha = 0.7f) else CyberBorderBlue,
            ),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberSilver,
                )
                if (isStreaming) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Streaming live...",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberGlowCyan,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}
