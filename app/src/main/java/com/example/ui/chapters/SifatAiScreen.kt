package com.example.ui.chapters

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.data.AiMemoryItem
import com.example.data.ChatMessageItem
import com.example.data.SifatPersonalityMode
import com.example.data.UserAiNote
import com.example.ui.components.GlassCard
import com.example.ui.state.AiStreamState
import com.example.ui.theme.BlushRose
import com.example.ui.theme.BlushRoseSoft
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.VelvetPlumDark
import com.example.ui.theme.VelvetPlumElevated
import com.example.ui.theme.VelvetPlumSurface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SifatAiScreen(
    messages: List<ChatMessageItem>,
    selectedMode: SifatPersonalityMode,
    streamState: AiStreamState,
    aiMemoryEnabled: Boolean,
    aiVoiceOutputEnabled: Boolean,
    approvedMemories: List<AiMemoryItem>,
    userNotes: List<UserAiNote>,
    onSelectMode: (SifatPersonalityMode) -> Unit,
    onSendMessage: (String) -> Unit,
    onRequestSurprise: () -> Unit,
    onRetryFailed: (String) -> Unit,
    onClearHistory: () -> Unit,
    onToggleMemoryEnabled: (Boolean) -> Unit,
    onToggleVoiceOutput: (Boolean) -> Unit,
    onDeleteUserNote: (String) -> Unit,
    onDismissError: () -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    var showMemoryDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var speechError by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty()) {
                inputText = (if (inputText.isBlank()) spoken else "$inputText $spoken").take(1000)
            }
        }
    }

    LaunchedEffect(messages.size, streamState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0))
        }
    }

    val starters = remember {
        listOf(
            "Hey Sifat AI, miss korcho?",
            "আমাকে একটা মিষ্টি কথা বলো ❤️",
            "Tell me a silly joke to make me smile 😂",
            "I had a tiring day, comfort me 🥺"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 660.dp)
        ) {
            // Header & Transparent AI Identity Banner
            GlassCard(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SIFAT AI ❤️",
                            style = MaterialTheme.typography.titleLarge,
                            color = PearlWhite
                        )
                        Text(
                            text = "AI companion inspired by Sifat • Bangla, Banglish & English",
                            style = MaterialTheme.typography.labelMedium,
                            color = LavenderMist
                        )
                    }
                    Row {
                        IconButton(
                            onClick = { onToggleVoiceOutput(!aiVoiceOutputEnabled) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ai_voice_output_toggle")
                        ) {
                            Icon(
                                imageVector = if (aiVoiceOutputEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = if (aiVoiceOutputEnabled) "Disable AI voice output" else "Enable AI voice output",
                                tint = if (aiVoiceOutputEnabled) ChampagneGold else LavenderMist
                            )
                        }
                        IconButton(
                            onClick = { showMemoryDialog = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ai_memory_privacy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Psychology,
                                contentDescription = "AI Memory & Privacy Controls",
                                tint = if (aiMemoryEnabled) BlushRose else LavenderMist
                            )
                        }
                        IconButton(
                            onClick = { showClearConfirm = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ai_clear_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = "Clear chat history",
                                tint = BlushRoseSoft
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 4 Personality Mode Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SifatPersonalityMode.entries.forEach { mode ->
                        val active = mode == selectedMode
                        FilterChip(
                            selected = active,
                            onClick = { onSelectMode(mode) },
                            label = { Text("${mode.emoji} ${mode.title}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BlushRose,
                                selectedLabelColor = VelvetPlumDark
                            ),
                            modifier = Modifier.testTag("ai_mode_${mode.name.lowercase()}")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Chat History List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ChatBubble(
                                text = "Heyyy Nourin! ❤️ Missing me today?\n\n(Quick note: I'm SIFAT AI — an AI companion inspired by Sifat Ahmed, here whenever you want to chat in English, বাংলা, or Banglish!)",
                                isUser = false,
                                timeText = "Now",
                                modeBadge = "${selectedMode.emoji} ${selectedMode.title}"
                            )

                            Text(
                                text = "Conversation Starters ✨",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneGold,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                            starters.forEachIndexed { idx, starter ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onSendMessage(starter) }
                                        .testTag("ai_starter_$idx"),
                                    color = VelvetPlumElevated.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, BlushRoseSoft.copy(alpha = 0.28f)),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        text = starter,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PearlWhite,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(messages, key = { it.id.ifBlank { "${it.clientTimestampMs}_${it.role}" } }) { msg ->
                        val isUser = msg.role == "user"
                        val timeText = remember(msg.clientTimestampMs) {
                            SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(msg.clientTimestampMs))
                        }
                        val mode = SifatPersonalityMode.fromRaw(msg.personalityMode)
                        ChatBubble(
                            text = msg.text,
                            isUser = isUser,
                            timeText = timeText,
                            modeBadge = if (isUser) null else "${mode.emoji} ${mode.title}"
                        )
                    }
                }

                when (streamState) {
                    is AiStreamState.Thinking -> {
                        item("ai_thinking") {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(VelvetPlumElevated)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = BlushRose,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Sifat AI is typing...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BlushRoseSoft,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }
                    }

                    is AiStreamState.Streaming -> {
                        item("ai_streaming") {
                            ChatBubble(
                                text = streamState.partialText,
                                isUser = false,
                                timeText = "Typing...",
                                modeBadge = "${selectedMode.emoji} ${selectedMode.title}"
                            )
                        }
                    }

                    is AiStreamState.Error -> {
                        item("ai_error") {
                            GlassCard(
                                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp)
                            ) {
                                Text(
                                    text = streamState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (streamState.lastFailedPrompt.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = { onRetryFailed(streamState.lastFailedPrompt) },
                                            modifier = Modifier.testTag("ai_retry_button")
                                        ) {
                                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = BlushRose)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Retry", color = BlushRose)
                                        }
                                    }
                                    TextButton(onClick = onDismissError) {
                                        Text("Dismiss", color = LavenderMist)
                                    }
                                }
                            }
                        }
                    }

                    AiStreamState.Idle -> Unit
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Action Bar: Surprise Note + Next Chapter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onRequestSurprise,
                    enabled = streamState is AiStreamState.Idle || streamState is AiStreamState.Error,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("ai_surprise_button"),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f))
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Surprise Note", color = ChampagneGold, style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onNextChapter,
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("ai_next_chapter_button"),
                    border = BorderStroke(1.dp, LavenderMist.copy(alpha = 0.45f))
                ) {
                    Text("Voice of Sifat ->", color = LavenderMist, style = MaterialTheme.typography.labelLarge)
                }
            }

            speechError?.let { err ->
                Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Input Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        try {
                            speechError = null
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                )
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Sifat AI in English or Bangla")
                            }
                            speechLauncher.launch(intent)
                        } catch (_: Exception) {
                            speechError = "Voice input recognizer is unavailable on this device."
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(VelvetPlumElevated)
                        .minimumInteractiveComponentSize()
                        .testTag("ai_voice_input_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Voice input for Sifat AI",
                        tint = BlushRoseSoft
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it.take(1000) },
                    placeholder = { Text("Message Sifat AI in English, বাংলা, or Banglish...") },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BlushRose,
                        unfocusedBorderColor = LavenderMist.copy(alpha = 0.4f),
                        focusedTextColor = PearlWhite,
                        unfocusedTextColor = PearlWhite
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )

                Spacer(modifier = Modifier.width(8.dp))

                val canSend = inputText.isNotBlank() &&
                    (streamState is AiStreamState.Idle || streamState is AiStreamState.Error)
                IconButton(
                    onClick = {
                        val toSend = inputText
                        inputText = ""
                        onSendMessage(toSend)
                    },
                    enabled = canSend,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (canSend) BlushRose else VelvetPlumElevated)
                        .minimumInteractiveComponentSize()
                        .testTag("ai_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send message to Sifat AI",
                        tint = if (canSend) VelvetPlumDark else LavenderMist
                    )
                }
            }
        }
    }

    if (showMemoryDialog) {
        AlertDialog(
            onDismissRequest = { showMemoryDialog = false },
            containerColor = VelvetPlumSurface,
            titleContentColor = ChampagneGold,
            textContentColor = PearlWhite,
            title = { Text("AI Memory & Transparency 🧠") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Sifat AI only knows relationship memories explicitly approved by Sifat, plus optional conversation notes you allow.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavenderMist
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Optional Conversation Memory", modifier = Modifier.weight(1f))
                        Switch(
                            checked = aiMemoryEnabled,
                            onCheckedChange = onToggleMemoryEnabled,
                            modifier = Modifier.testTag("ai_memory_switch")
                        )
                    }
                    Text(
                        text = "Approved Memories from Sifat (${approvedMemories.size}):",
                        style = MaterialTheme.typography.labelLarge,
                        color = BlushRoseSoft
                    )
                    if (approvedMemories.isEmpty()) {
                        Text("None added yet.", style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
                    } else {
                        approvedMemories.forEach { mem ->
                            Text("• ${mem.title}: ${mem.content}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Text(
                        text = "Your Conversation Notes (${userNotes.size}):",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold
                    )
                    if (userNotes.isEmpty()) {
                        Text("No conversation notes stored.", style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
                    } else {
                        userNotes.forEach { note ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "• ${note.summary}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onDeleteUserNote(note.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete note", tint = BlushRoseSoft)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMemoryDialog = false }) {
                    Text("Done", color = BlushRose)
                }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = VelvetPlumSurface,
            titleContentColor = PearlWhite,
            textContentColor = LavenderMist,
            title = { Text("Clear Chat History?") },
            text = { Text("This permanently deletes your Sifat AI conversation messages.") },
            confirmButton = {
                TextButton(onClick = {
                    showClearConfirm = false
                    onClearHistory()
                }) {
                    Text("Clear", color = BlushRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = LavenderMist)
                }
            }
        )
    }
}

@Composable
private fun ChatBubble(
    text: String,
    isUser: Boolean,
    timeText: String,
    modeBadge: String?
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 460.dp),
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 20.dp
            ),
            color = if (isUser) LavenderDeep.copy(alpha = 0.85f) else VelvetPlumElevated,
            border = BorderStroke(
                1.dp,
                if (isUser) LavenderMist.copy(alpha = 0.4f) else BlushRoseSoft.copy(alpha = 0.3f)
            )
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (modeBadge != null) {
                    Text(
                        text = modeBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = PearlWhite
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelMedium,
                    color = LavenderMist.copy(alpha = 0.8f)
                )
            }
        }
    }
}
