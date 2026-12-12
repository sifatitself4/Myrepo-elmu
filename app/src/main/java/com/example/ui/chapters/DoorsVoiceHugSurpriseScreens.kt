package com.example.ui.chapters

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SurpriseItem
import com.example.data.SurpriseKind
import com.example.data.VoiceCategory
import com.example.data.VoiceMessageItem
import com.example.data.VoiceSourceKind
import com.example.ui.components.CenteredChapterContainer
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingRoseButton
import com.example.ui.components.SoftLavenderButton
import com.example.ui.theme.BlushRose
import com.example.ui.theme.BlushRoseSoft
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RoseCrimson
import com.example.ui.theme.VelvetPlumDark
import com.example.ui.theme.VelvetPlumElevated
import com.example.ui.theme.VelvetPlumSurface

private data class DoorSpec(
    val number: Int,
    val title: String,
    val emoji: String,
    val defaultMessage: String
)

@Composable
fun SevenDoorsScreen(
    customSurprises: List<SurpriseItem>,
    musicTrackTitle: String,
    isMusicPlaying: Boolean,
    onToggleMusic: () -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val doors = remember {
        listOf(
            DoorSpec(
                1,
                "WHY I LOVE YOU",
                "❤️",
                "I love the way your eyes light up when you talk about tiny things you care about, your warmth, your laughter, and how effortlessly you make ordinary moments feel special."
            ),
            DoorSpec(
                2,
                "WHEN YOU MISS ME",
                "🥺",
                "Whenever you miss me, close your eyes for three seconds and imagine a warm hug from me. No matter the distance, you are always on my mind, Nourin."
            ),
            DoorSpec(
                3,
                "OUR LAUGHTER",
                "😂",
                "From silly teasing to random inside jokes that make zero sense to anyone else — laughing with you is my favourite sound in the entire world."
            ),
            DoorSpec(
                4,
                "MY SECRETS",
                "💌",
                "Secret confession: I smile like an idiot every single time your name pops up on my screen, and I replay our sweetest moments whenever I need strength."
            ),
            DoorSpec(
                5,
                "OUR DREAMS",
                "🌙",
                "Cozy rainy evenings, travelling to places we've only pinned on maps, celebrating tiny wins, and building a gentle, joyful life side by side."
            ),
            DoorSpec(
                6,
                "OUR MUSIC",
                "🎵",
                "Tap Play below to listen to the soft romantic melody of Nourinverse anytime you want calm company."
            ),
            DoorSpec(
                7,
                "FOREVER",
                "💍",
                "My promise to you: patience when days feel heavy, honesty always, laughter on normal evenings, and choosing you gently every single day."
            )
        )
    }

    var activeDoor by remember { mutableStateOf<DoorSpec?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CenteredChapterContainer {
            GlassCard {
                Text(
                    text = "The Seven Doors of Love 🚪✨",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PearlWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap any enchanted door to open a personal room created just for you.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavenderMist
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            doors.forEach { door ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { activeDoor = door }
                        .testTag("door_card_${door.number}"),
                    color = VelvetPlumElevated.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, BlushRoseSoft.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(BlushRose.copy(alpha = 0.35f), RoseCrimson.copy(alpha = 0.35f)))
                                )
                                .border(1.dp, ChampagneGold.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = door.emoji, fontSize = 22.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DOOR ${door.number} — ${door.title}",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold
                            )
                            Text(
                                text = "Tap to unlock",
                                style = MaterialTheme.typography.labelMedium,
                                color = LavenderMist
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            GlowingRoseButton(
                text = "Talk to Sifat AI 💬❤️",
                onClick = onNextChapter,
                modifier = Modifier.fillMaxWidth(),
                testTag = "doors_next_button"
            )
        }
    }

    activeDoor?.let { door ->
        val extraDoorNotes = customSurprises.filter { it.doorNumber.toInt() == door.number }
        AlertDialog(
            onDismissRequest = { activeDoor = null },
            containerColor = VelvetPlumSurface,
            titleContentColor = ChampagneGold,
            textContentColor = PearlWhite,
            title = {
                Text("Door ${door.number}: ${door.title} ${door.emoji}")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(door.defaultMessage, style = MaterialTheme.typography.bodyLarge)
                    if (door.number == 6) {
                        SoftLavenderButton(
                            text = if (isMusicPlaying) "Pause: $musicTrackTitle" else "Play: $musicTrackTitle",
                            onClick = onToggleMusic,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "door_music_toggle"
                        )
                    }
                    extraDoorNotes.forEach { note ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(VelvetPlumElevated)
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(note.title, style = MaterialTheme.typography.titleMedium, color = BlushRoseSoft)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(note.message, style = MaterialTheme.typography.bodyMedium, color = PearlWhite)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeDoor = null }) {
                    Text("Close Door", color = BlushRose)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceOfSifatScreen(
    voices: List<VoiceMessageItem>,
    playingVoiceId: String?,
    onTogglePlayVoice: (VoiceMessageItem) -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<VoiceCategory?>(null) }
    val filtered = if (selectedCategory == null) {
        voices
    } else {
        voices.filter { VoiceCategory.fromRaw(it.category) == selectedCategory }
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
                    text = "The Voice of Sifat 🎙️❤️",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PearlWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Actual voice recordings uploaded by Sifat are clearly badged separately from written notes. Sifat's voice is never simulated without authorization.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavenderMist
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BlushRose,
                            selectedLabelColor = VelvetPlumDark
                        )
                    )
                    VoiceCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BlushRose,
                                selectedLabelColor = VelvetPlumDark
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (filtered.isEmpty()) {
                GlassCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = null,
                            tint = LavenderMist,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No voice recordings added in this category yet.",
                            style = MaterialTheme.typography.titleMedium,
                            color = PearlWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Sifat can record or upload real voice messages privately in Admin Studio.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LavenderMist,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                filtered.forEach { item ->
                    val isPlaying = playingVoiceId == item.id
                    val source = VoiceSourceKind.fromRaw(item.sourceKind)
                    GlassCard(
                        modifier = Modifier.padding(vertical = 6.dp),
                        borderColor = if (source == VoiceSourceKind.ACTUAL_RECORDING) ChampagneGold.copy(alpha = 0.5f) else LavenderMist.copy(alpha = 0.3f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!item.audioData.isNullOrBlank()) {
                                IconButton(
                                    onClick = { onTogglePlayVoice(item) },
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(BlushRose)
                                        .minimumInteractiveComponentSize()
                                        .testTag("play_voice_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause recording" else "Play recording",
                                        tint = VelvetPlumDark
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${VoiceCategory.fromRaw(item.category).label} • ${source.badge}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (source == VoiceSourceKind.ACTUAL_RECORDING) ChampagneGold else BlushRoseSoft
                                )
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PearlWhite
                                )
                                if (item.caption.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.caption,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LavenderMist
                                    )
                                }
                                if (item.durationSec > 0) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Duration: ${item.durationSec}s",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BlushRoseSoft
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            GlowingRoseButton(
                text = "Get a Virtual Hug 🫂❤️",
                onClick = onNextChapter,
                modifier = Modifier.fillMaxWidth(),
                testTag = "voice_next_button"
            )
        }
    }
}

@Composable
fun VirtualHugScreen(
    reducedMotion: Boolean,
    onHugPressedSound: () -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    var hugged by remember { mutableStateOf(false) }
    var hugCount by remember { mutableIntStateOf(0) }

    val pulseScale = if (reducedMotion) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "hug_pulse")
        val s by transition.animateFloat(
            initialValue = 0.95f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "hug_button_scale"
        )
        s
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CenteredChapterContainer {
            GlassCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Virtual Hug Sanctuary 🫂❤️",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PearlWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Whenever life feels overwhelming or you simply want warmth, press the glowing hug button.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavenderMist,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(28.dp))

                    Box(
                        modifier = Modifier
                            .size(164.dp)
                            .scale(if (hugged) 1.08f else pulseScale)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(BlushRose, RoseCrimson)
                                )
                            )
                            .border(2.dp, ChampagneGold.copy(alpha = 0.7f), CircleShape)
                            .clickable {
                                hugged = true
                                hugCount++
                                onHugPressedSound()
                            }
                            .testTag("virtual_hug_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Send warm virtual hug",
                                tint = PearlWhite,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "HOLD ME ❤️",
                                style = MaterialTheme.typography.labelLarge,
                                color = PearlWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    AnimatedVisibility(visible = hugged) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(BlushRose.copy(alpha = 0.16f))
                                .border(1.dp, BlushRoseSoft.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                .padding(18.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "\"A big warm hug from Sifat. I wish I could hold you right now. ❤️\"",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = PearlWhite,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Warm hugs received today: $hugCount 🫂✨",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))
                    GlowingRoseButton(
                        text = "Open a Random Surprise 🎁",
                        onClick = onNextChapter,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "hug_next_button"
                    )
                }
            }
        }
    }
}

@Composable
fun SurpriseMeScreen(
    adminSurprises: List<SurpriseItem>,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val builtInSurprises = remember {
        listOf(
            SurpriseItem(kind = SurpriseKind.COMPLIMENT.name, title = "Tiny Truth", message = "Your smile is Sifat's favourite notification in the whole universe."),
            SurpriseItem(kind = SurpriseKind.KISS.name, title = "Sudden Forehead Kiss 💋", message = "Surprise! Consider this a gentle forehead kiss for getting through today like a star."),
            SurpriseItem(kind = SurpriseKind.FUNNY.name, title = "Emergency Snack Reminder 😂", message = "If Nourin hasn't eaten properly or drunk water today, Sifat officially sentences her to one glass of water and something yummy right now!"),
            SurpriseItem(kind = SurpriseKind.LETTER.name, title = "Pocket Note 💌", message = "Even on quiet days when words feel small, you are deeply cherished, Nourin Binte Elma."),
            SurpriseItem(kind = SurpriseKind.HIDDEN.name, title = "Hidden Constellation ✨", message = "Fun fact: out of billions of timelines, this one is the luckiest because it has you in it.")
        )
    }

    val pool = remember(adminSurprises) {
        val general = adminSurprises.filter { it.doorNumber == 0L }
        if (general.isNotEmpty()) general + builtInSurprises else builtInSurprises
    }

    var currentIndex by remember { mutableIntStateOf(-1) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CenteredChapterContainer {
            GlassCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Surprise Me! 🎁✨",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PearlWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap the button below to unwrap a random letter, compliment, funny note, or virtual kiss.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavenderMist,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    GlowingRoseButton(
                        text = if (currentIndex == -1) "Unwrap First Surprise 🎁" else "Another Surprise ✨",
                        onClick = {
                            val next = if (pool.size <= 1) 0 else {
                                val candidates = pool.indices.filter { it != currentIndex }
                                candidates.random()
                            }
                            currentIndex = next
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "surprise_unwrap_button"
                    )
                }
            }

            if (currentIndex in pool.indices) {
                val chosen = pool[currentIndex]
                Spacer(modifier = Modifier.height(16.dp))
                GlassCard(borderColor = ChampagneGold.copy(alpha = 0.55f)) {
                    Text(
                        text = SurpriseKind.fromRaw(chosen.kind).label,
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = chosen.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = BlushRoseSoft
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = chosen.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = PearlWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            SoftLavenderButton(
                text = "Enter Miss You Mode 🌙",
                onClick = onNextChapter,
                modifier = Modifier.fillMaxWidth(),
                testTag = "surprise_next_button"
            )
        }
    }
}
