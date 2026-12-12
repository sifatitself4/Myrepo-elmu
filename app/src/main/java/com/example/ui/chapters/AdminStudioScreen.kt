package com.example.ui.chapters

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.AiMemoryItem
import com.example.data.MemoryItem
import com.example.data.MemorySection
import com.example.data.SurpriseItem
import com.example.data.SurpriseKind
import com.example.data.UniverseConfig
import com.example.data.VoiceCategory
import com.example.data.VoiceMessageItem
import com.example.data.VoiceSourceKind
import com.example.media.MediaCompression
import com.example.media.PrivateVoiceRecorder
import com.example.ui.components.CenteredChapterContainer
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingRoseButton
import com.example.ui.theme.BlushRose
import com.example.ui.theme.BlushRoseSoft
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.VelvetPlumDark
import com.example.ui.theme.VelvetPlumSurface
import kotlinx.coroutines.launch

@Composable
fun AdminStudioScreen(
    isVerifiedAdmin: Boolean,
    adminSessionVerified: Boolean,
    config: UniverseConfig,
    memories: List<MemoryItem>,
    surprises: List<SurpriseItem>,
    voices: List<VoiceMessageItem>,
    aiMemories: List<AiMemoryItem>,
    onVerifyAdminEmail: (String) -> Boolean,
    onSaveConfig: (UniverseConfig) -> Unit,
    onSaveMemory: (MemoryItem) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onSaveSurprise: (SurpriseItem) -> Unit,
    onDeleteSurprise: (String) -> Unit,
    onSaveVoice: (VoiceMessageItem) -> Unit,
    onDeleteVoice: (String) -> Unit,
    onSaveAiMemory: (AiMemoryItem) -> Unit,
    onDeleteAiMemory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isVerifiedAdmin) {
        CenteredChapterContainer(modifier = modifier) {
            GlassCard(borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Restricted access",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Authorized Admin Only",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PearlWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Administrative personalization controls are restricted to the verified Sifat Ahmed account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavenderMist,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        return
    }

    if (!adminSessionVerified) {
        var confirmEmail by remember { mutableStateOf("") }
        CenteredChapterContainer(modifier = modifier) {
            GlassCard(borderColor = ChampagneGold.copy(alpha = 0.55f)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Additional Verification Required",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Re-enter your verified admin email to unlock sensitive Memory Museum, Voice, and AI Memory controls.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavenderMist,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = confirmEmail,
                        onValueChange = { confirmEmail = it },
                        label = { Text("Admin Email") },
                        singleLine = true,
                        colors = adminFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_verify_email_input")
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    GlowingRoseButton(
                        text = "Unlock Admin Studio",
                        onClick = { onVerifyAdminEmail(confirmEmail) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "admin_unlock_button"
                    )
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Memories", "Voices", "Surprises", "Sifat AI", "Story & Dates")

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = VelvetPlumSurface,
            contentColor = ChampagneGold
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CenteredChapterContainer {
                when (selectedTab) {
                    0 -> AdminMemoriesTab(memories, onSaveMemory, onDeleteMemory)
                    1 -> AdminVoicesTab(voices, onSaveVoice, onDeleteVoice)
                    2 -> AdminSurprisesTab(surprises, onSaveSurprise, onDeleteSurprise)
                    3 -> AdminAiMemoriesTab(aiMemories, onSaveAiMemory, onDeleteAiMemory)
                    else -> AdminConfigTab(config, onSaveConfig)
                }
            }
        }
    }
}

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = BlushRose,
    unfocusedBorderColor = LavenderMist.copy(alpha = 0.4f),
    focusedTextColor = PearlWhite,
    unfocusedTextColor = PearlWhite,
    focusedLabelColor = BlushRoseSoft,
    unfocusedLabelColor = LavenderMist
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminMemoriesTab(
    memories: List<MemoryItem>,
    onSave: (MemoryItem) -> Unit,
    onDelete: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember(context) { PrivateVoiceRecorder(context) }
    DisposableEffect(Unit) { onDispose { recorder.stopAndDiscard() } }

    var editingId by remember { mutableStateOf("") }
    var section by remember { mutableStateOf(MemorySection.PHOTOGRAPHS) }
    var title by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var dateLabel by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var imageData by remember { mutableStateOf<String?>(null) }
    var audioData by remember { mutableStateOf<String?>(null) }
    var audioDurationSec by remember { mutableLongStateOf(0L) }
    var published by remember { mutableStateOf(true) }
    var isRecording by remember { mutableStateOf(false) }
    var mediaError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                MediaCompression.compressUriToBase64(context, uri)
                    .onSuccess {
                        imageData = it
                        mediaError = null
                    }
                    .onFailure { mediaError = it.localizedMessage }
            }
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            recorder.startRecording()
                .onSuccess { isRecording = true; mediaError = null }
                .onFailure { mediaError = it.localizedMessage }
        } else {
            mediaError = "Microphone permission is required to record a private voice note."
        }
    }

    GlassCard {
        Text(
            text = if (editingId.isBlank()) "Add Real Memory 📸" else "Edit Memory",
            style = MaterialTheme.typography.headlineMedium,
            color = ChampagneGold
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MemorySection.entries.forEach { sec ->
                FilterChip(
                    selected = section == sec,
                    onClick = { section = sec },
                    label = { Text(sec.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BlushRose,
                        selectedLabelColor = VelvetPlumDark
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it.take(120) },
            label = { Text("Title *") },
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_memory_title")
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it.take(300) },
            label = { Text("Caption") },
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = dateLabel,
            onValueChange = { dateLabel = it.take(60) },
            label = { Text("Date (Optional)") },
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = message,
            onValueChange = { message = it.take(3000) },
            label = { Text("Personal Message *") },
            minLines = 3,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_memory_message")
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.weight(1f).testTag("admin_pick_photo_button")
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = BlushRoseSoft)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (imageData == null) "Pick Photo" else "Photo Ready ✓", color = PearlWhite)
            }

            OutlinedButton(
                onClick = {
                    if (isRecording) {
                        recorder.stopAndEncode()
                            .onSuccess { (encoded, dur) ->
                                audioData = encoded
                                audioDurationSec = dur
                                isRecording = false
                                mediaError = null
                            }
                            .onFailure {
                                isRecording = false
                                mediaError = it.localizedMessage
                            }
                    } else {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            recorder.startRecording()
                                .onSuccess { isRecording = true; mediaError = null }
                                .onFailure { mediaError = it.localizedMessage }
                        } else {
                            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = null,
                    tint = if (isRecording) MaterialTheme.colorScheme.error else ChampagneGold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        isRecording -> "Stop Rec"
                        audioData != null -> "Audio ${audioDurationSec}s ✓"
                        else -> "Record Audio"
                    },
                    color = PearlWhite
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Published to Nourin", color = PearlWhite)
            Switch(checked = published, onCheckedChange = { published = it })
        }

        mediaError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(modifier = Modifier.height(10.dp))
        GlowingRoseButton(
            text = if (editingId.isBlank()) "Save Memory" else "Update Memory",
            onClick = {
                onSave(
                    MemoryItem(
                        id = editingId,
                        section = section.name,
                        title = title,
                        caption = caption,
                        dateLabel = dateLabel,
                        personalMessage = message,
                        imageData = imageData,
                        audioData = audioData,
                        audioDurationSec = audioDurationSec,
                        published = published
                    )
                )
                editingId = ""
                title = ""
                caption = ""
                dateLabel = ""
                message = ""
                imageData = null
                audioData = null
                audioDurationSec = 0L
            },
            modifier = Modifier.fillMaxWidth(),
            testTag = "admin_save_memory_button"
        )
    }

    Spacer(modifier = Modifier.height(14.dp))
    memories.forEach { item ->
        GlassCard(modifier = Modifier.padding(vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, style = MaterialTheme.typography.titleMedium, color = PearlWhite)
                    Text(
                        "${MemorySection.fromRaw(item.section).label} • ${if (item.published) "Published" else "Draft"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = LavenderMist
                    )
                }
                IconButton(onClick = {
                    editingId = item.id
                    section = MemorySection.fromRaw(item.section)
                    title = item.title
                    caption = item.caption
                    dateLabel = item.dateLabel
                    message = item.personalMessage
                    imageData = item.imageData
                    audioData = item.audioData
                    audioDurationSec = item.audioDurationSec
                    published = item.published
                }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit memory", tint = ChampagneGold)
                }
                IconButton(onClick = { onDelete(item.id) }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete memory", tint = BlushRoseSoft)
                }
            }
        }
    }
}

@Composable
private fun AdminVoicesTab(
    voices: List<VoiceMessageItem>,
    onSave: (VoiceMessageItem) -> Unit,
    onDelete: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember(context) { PrivateVoiceRecorder(context) }
    DisposableEffect(Unit) { onDispose { recorder.stopAndDiscard() } }

    var editingId by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(VoiceCategory.ROMANTIC) }
    var title by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var audioData by remember { mutableStateOf<String?>(null) }
    var durationSec by remember { mutableLongStateOf(0L) }
    var published by remember { mutableStateOf(true) }
    var isRecording by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                MediaCompression.encodeAudioUriToBase64(context, uri)
                    .onSuccess { (b64, dur) ->
                        audioData = b64
                        durationSec = dur
                        errorMsg = null
                    }
                    .onFailure { errorMsg = it.localizedMessage }
            }
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            recorder.startRecording()
                .onSuccess { isRecording = true; errorMsg = null }
                .onFailure { errorMsg = it.localizedMessage }
        } else {
            errorMsg = "Microphone permission is required to record your voice."
        }
    }

    GlassCard {
        Text("Upload or Record Voice of Sifat 🎙️", style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            VoiceCategory.entries.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BlushRose,
                        selectedLabelColor = VelvetPlumDark
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it.take(120) },
            label = { Text("Voice Title *") },
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it.take(400) },
            label = { Text("Caption / Transcript Note") },
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    if (isRecording) {
                        recorder.stopAndEncode()
                            .onSuccess { (b64, dur) ->
                                audioData = b64
                                durationSec = dur
                                isRecording = false
                                errorMsg = null
                            }
                            .onFailure { isRecording = false; errorMsg = it.localizedMessage }
                    } else {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            recorder.startRecording()
                                .onSuccess { isRecording = true; errorMsg = null }
                                .onFailure { errorMsg = it.localizedMessage }
                        } else {
                            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic, contentDescription = null, tint = ChampagneGold)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isRecording) "Stop Rec" else "Record", color = PearlWhite)
            }
            OutlinedButton(
                onClick = { audioPicker.launch(arrayOf("audio/*")) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.AudioFile, contentDescription = null, tint = BlushRoseSoft)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Upload Audio", color = PearlWhite)
            }
        }
        if (audioData != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Attached Actual Recording (${durationSec}s)", color = ChampagneGold, style = MaterialTheme.typography.labelMedium)
        }
        errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Published to Nourin", color = PearlWhite)
            Switch(checked = published, onCheckedChange = { published = it })
        }
        Spacer(modifier = Modifier.height(10.dp))
        GlowingRoseButton(
            text = if (editingId.isBlank()) "Save Voice Message" else "Update Voice Message",
            onClick = {
                val source = if (!audioData.isNullOrBlank()) VoiceSourceKind.ACTUAL_RECORDING else VoiceSourceKind.TEXT_NOTE
                onSave(
                    VoiceMessageItem(
                        id = editingId,
                        category = category.name,
                        title = title,
                        caption = caption,
                        durationSec = durationSec,
                        audioData = audioData,
                        sourceKind = source.name,
                        published = published
                    )
                )
                editingId = ""
                title = ""
                caption = ""
                audioData = null
                durationSec = 0L
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    Spacer(modifier = Modifier.height(12.dp))
    voices.forEach { v ->
        GlassCard(modifier = Modifier.padding(vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(v.title, style = MaterialTheme.typography.titleMedium, color = PearlWhite)
                    Text(
                        "${VoiceCategory.fromRaw(v.category).label} • ${VoiceSourceKind.fromRaw(v.sourceKind).badge}",
                        style = MaterialTheme.typography.labelMedium,
                        color = LavenderMist
                    )
                }
                IconButton(onClick = { onDelete(v.id) }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete voice", tint = BlushRoseSoft)
                }
            }
        }
    }
}

@Composable
private fun AdminSurprisesTab(
    surprises: List<SurpriseItem>,
    onSave: (SurpriseItem) -> Unit,
    onDelete: (String) -> Unit
) {
    var editingId by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(SurpriseKind.COMPLIMENT) }
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var doorNumber by remember { mutableLongStateOf(0L) }
    var published by remember { mutableStateOf(true) }

    GlassCard {
        Text("Manage Surprises & Seven Doors 🎁", style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SurpriseKind.entries.forEach { k ->
                FilterChip(
                    selected = kind == k,
                    onClick = { kind = k },
                    label = { Text(k.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BlushRose,
                        selectedLabelColor = VelvetPlumDark
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it.take(120) },
            label = { Text("Title *") },
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = message,
            onValueChange = { message = it.take(2500) },
            label = { Text("Message *") },
            minLines = 3,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Target: ${if (doorNumber == 0L) "Surprise Me Pool" else "Door #$doorNumber"}", color = LavenderMist)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (0L..7L).forEach { d ->
                FilterChip(
                    selected = doorNumber == d,
                    onClick = { doorNumber = d },
                    label = { Text(if (d == 0L) "Surprise" else "Door $d") }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Published to Nourin", color = PearlWhite)
            Switch(checked = published, onCheckedChange = { published = it })
        }
        Spacer(modifier = Modifier.height(10.dp))
        GlowingRoseButton(
            text = if (editingId.isBlank()) "Save Surprise" else "Update Surprise",
            onClick = {
                onSave(
                    SurpriseItem(
                        id = editingId,
                        kind = kind.name,
                        title = title,
                        message = message,
                        doorNumber = doorNumber,
                        published = published
                    )
                )
                editingId = ""
                title = ""
                message = ""
                doorNumber = 0L
            },
            modifier = Modifier.fillMaxWidth()
        )
    }

    Spacer(modifier = Modifier.height(12.dp))
    surprises.forEach { s ->
        GlassCard(modifier = Modifier.padding(vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.title, style = MaterialTheme.typography.titleMedium, color = PearlWhite)
                    Text(s.message.take(90), style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
                }
                IconButton(onClick = { onDelete(s.id) }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete surprise", tint = BlushRoseSoft)
                }
            }
        }
    }
}

@Composable
private fun AdminAiMemoriesTab(
    aiMemories: List<AiMemoryItem>,
    onSave: (AiMemoryItem) -> Unit,
    onDelete: (String) -> Unit
) {
    var editingId by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Relationship") }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var approved by remember { mutableStateOf(true) }

    GlassCard {
        Text("Approved Sifat AI Memories 🧠❤️", style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "Sifat AI only refers to relationship facts explicitly approved here.",
            style = MaterialTheme.typography.bodyMedium,
            color = LavenderMist
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = category,
            onValueChange = { category = it.take(60) },
            label = { Text("Category (e.g. Favorites, Inside Jokes)") },
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it.take(120) },
            label = { Text("Memory Title *") },
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = content,
            onValueChange = { content = it.take(1000) },
            label = { Text("Approved Fact / Memory *") },
            minLines = 3,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Approved for AI Use", color = PearlWhite)
            Switch(checked = approved, onCheckedChange = { approved = it })
        }
        Spacer(modifier = Modifier.height(10.dp))
        GlowingRoseButton(
            text = if (editingId.isBlank()) "Save AI Memory" else "Update AI Memory",
            onClick = {
                onSave(
                    AiMemoryItem(
                        id = editingId,
                        category = category,
                        title = title,
                        content = content,
                        approvedForAi = approved
                    )
                )
                editingId = ""
                title = ""
                content = ""
            },
            modifier = Modifier.fillMaxWidth(),
            testTag = "admin_save_ai_memory_button"
        )
    }

    Spacer(modifier = Modifier.height(12.dp))
    aiMemories.forEach { m ->
        GlassCard(modifier = Modifier.padding(vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${m.title} (${if (m.approvedForAi) "Approved" else "Hidden"})", color = PearlWhite)
                    Text(m.content, style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
                }
                IconButton(onClick = { onDelete(m.id) }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete AI memory", tint = BlushRoseSoft)
                }
            }
        }
    }
}

@Composable
private fun AdminConfigTab(
    config: UniverseConfig,
    onSave: (UniverseConfig) -> Unit
) {
    var welcomeSubtitle by remember(config) { mutableStateOf(config.welcomeSubtitle) }
    var anniversaryDateIso by remember(config) { mutableStateOf(config.anniversaryDateIso) }
    var anniversaryTitle by remember(config) { mutableStateOf(config.anniversaryTitle) }
    var musicTrackTitle by remember(config) { mutableStateOf(config.musicTrackTitle) }
    var aiPersonaNotes by remember(config) { mutableStateOf(config.aiPersonaNotes) }
    var proposalLetter by remember(config) { mutableStateOf(config.proposalLetter) }
    var finalLetter by remember(config) { mutableStateOf(config.finalLetter) }

    GlassCard {
        Text("Anniversary, Letters & Persona ✨", style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = welcomeSubtitle,
            onValueChange = { welcomeSubtitle = it.take(300) },
            label = { Text("Welcome Subtitle") },
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = anniversaryDateIso,
            onValueChange = { anniversaryDateIso = it.take(32) },
            label = { Text("Anniversary Date (YYYY-MM-DD)") },
            placeholder = { Text("e.g. 2027-02-14 (leave blank if unset)") },
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_anniversary_date_input")
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = anniversaryTitle,
            onValueChange = { anniversaryTitle = it.take(120) },
            label = { Text("Anniversary Title") },
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = musicTrackTitle,
            onValueChange = { musicTrackTitle = it.take(120) },
            label = { Text("Music Track Title") },
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = aiPersonaNotes,
            onValueChange = { aiPersonaNotes = it.take(1500) },
            label = { Text("Sifat AI Communication Style Notes") },
            minLines = 2,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = proposalLetter,
            onValueChange = { proposalLetter = it.take(4000) },
            label = { Text("Marriage Proposal Celebration Letter") },
            minLines = 4,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = finalLetter,
            onValueChange = { finalLetter = it.take(4000) },
            label = { Text("Final Galaxy Letter") },
            minLines = 4,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(14.dp))
        GlowingRoseButton(
            text = "Save Universe Settings ❤️",
            onClick = {
                onSave(
                    config.copy(
                        welcomeSubtitle = welcomeSubtitle,
                        anniversaryDateIso = anniversaryDateIso,
                        anniversaryTitle = anniversaryTitle,
                        musicTrackTitle = musicTrackTitle,
                        aiPersonaNotes = aiPersonaNotes,
                        proposalLetter = proposalLetter,
                        finalLetter = finalLetter
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
            testTag = "admin_save_config_button"
        )
    }
}
