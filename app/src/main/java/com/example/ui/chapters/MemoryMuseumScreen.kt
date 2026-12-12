package com.example.ui.chapters

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.MemoryItem
import com.example.data.MemorySection
import com.example.media.MediaCompression
import com.example.ui.components.CenteredChapterContainer
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingRoseButton
import com.example.ui.components.SoftLavenderButton
import com.example.ui.theme.BlushRose
import com.example.ui.theme.BlushRoseSoft
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.VelvetPlumDark
import com.example.ui.theme.VelvetPlumElevated
import com.example.ui.theme.VelvetPlumSurface

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemoryMuseumScreen(
    memories: List<MemoryItem>,
    isAdmin: Boolean,
    playingAudioId: String?,
    onToggleMemoryAudio: (MemoryItem) -> Unit,
    onOpenAdmin: () -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableStateOf<MemorySection?>(null) }
    var activeMemory by remember { mutableStateOf<MemoryItem?>(null) }

    val visibleMemories = if (selectedSection == null) {
        memories
    } else {
        memories.filter { MemorySection.fromRaw(it.section) == selectedSection }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CenteredChapterContainer {
            GlassCard {
                Text(
                    text = "Our Memory Museum 📸💌",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PearlWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "A private digital scrapbook curated by Sifat. Only real, authentic photographs and memories appear here — nothing fabricated.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavenderMist
                )
                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedSection == null,
                        onClick = { selectedSection = null },
                        label = { Text("All (${memories.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BlushRose,
                            selectedLabelColor = VelvetPlumDark
                        )
                    )
                    MemorySection.entries.forEach { sec ->
                        FilterChip(
                            selected = selectedSection == sec,
                            onClick = { selectedSection = sec },
                            label = { Text(sec.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BlushRose,
                                selectedLabelColor = VelvetPlumDark
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (visibleMemories.isEmpty()) {
                GlassCard(borderColor = LavenderMist.copy(alpha = 0.35f)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = "Memory placeholder icon",
                            tint = BlushRoseSoft,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (selectedSection == null) {
                                "Your Memory Museum Gallery Awaits ✨"
                            } else {
                                "${selectedSection?.label} Frame Ready ✨"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = PearlWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "This frame is intentionally kept ready for real photographs, captions, dates, letters, and optional voice recordings added by Sifat.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LavenderMist,
                            textAlign = TextAlign.Center
                        )
                        if (isAdmin) {
                            Spacer(modifier = Modifier.height(14.dp))
                            SoftLavenderButton(
                                text = "Add Real Memories in Admin Studio",
                                onClick = onOpenAdmin,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                visibleMemories.forEach { item ->
                    val imgBytes = remember(item.imageData) {
                        MediaCompression.decodeBase64ImageBytes(item.imageData)
                    }
                    val bmp = remember(imgBytes) {
                        imgBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { activeMemory = item }
                            .testTag("memory_card_${item.id}"),
                        color = VelvetPlumElevated.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, BlushRoseSoft.copy(alpha = 0.28f)),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = MemorySection.fromRaw(item.section).label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGold
                                )
                                if (item.dateLabel.isNotBlank()) {
                                    Text(
                                        text = item.dateLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BlushRoseSoft
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = PearlWhite
                            )
                            if (item.caption.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.caption,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LavenderMist,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            GlowingRoseButton(
                text = "Open The Seven Doors of Love 🚪",
                onClick = onNextChapter,
                modifier = Modifier.fillMaxWidth(),
                testTag = "museum_next_button"
            )
        }
    }

    activeMemory?.let { item ->
        val imgBytes = remember(item.imageData) {
            MediaCompression.decodeBase64ImageBytes(item.imageData)
        }
        val bmp = remember(imgBytes) {
            imgBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
        }
        AlertDialog(
            onDismissRequest = { activeMemory = null },
            containerColor = VelvetPlumSurface,
            titleContentColor = ChampagneGold,
            textContentColor = PearlWhite,
            title = { Text(item.title) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(VelvetPlumElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No photograph attached yet 📸", color = LavenderMist)
                        }
                    }
                    if (item.caption.isNotBlank()) {
                        Text(item.caption, fontStyle = FontStyle.Italic, color = BlushRoseSoft)
                    }
                    if (item.dateLabel.isNotBlank()) {
                        Text("Date: ${item.dateLabel}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                    }
                    Text(item.personalMessage, style = MaterialTheme.typography.bodyLarge, color = PearlWhite)
                    if (!item.audioData.isNullOrBlank()) {
                        val isPlaying = playingAudioId == "mem_${item.id}"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(VelvetPlumElevated)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onToggleMemoryAudio(item) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(BlushRose)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause memory audio" else "Play memory audio",
                                    tint = VelvetPlumDark
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Attached Voice Note (${item.audioDurationSec}s)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ChampagneGold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeMemory = null }) {
                    Text("Close", color = BlushRose)
                }
            }
        )
    }
}
