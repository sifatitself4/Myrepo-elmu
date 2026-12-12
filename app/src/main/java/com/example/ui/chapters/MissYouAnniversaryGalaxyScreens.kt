package com.example.ui.chapters

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MemoryItem
import com.example.data.UniverseConfig
import com.example.data.VoiceMessageItem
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
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

@Composable
fun MissYouModeScreen(
    memories: List<MemoryItem>,
    voices: List<VoiceMessageItem>,
    onQuickHug: () -> Unit,
    onOpenSifatAi: () -> Unit,
    onOpenVoices: () -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val comfortingNotes = remember {
        listOf(
            "Take a deep slow breath, my Nourin. You don't have to carry everything alone today.",
            "Whenever distance feels annoying, remember how loved, valued, and admired you are.",
            "Even on tired or quiet nights, someone out here is cheering for you with his whole heart.",
            "Drink a glass of water, rest your eyes for a bit, and remember: Sifat is always in your corner. ❤️"
        )
    }

    var hugShown by remember { mutableStateOf(false) }
    val photoMemory = remember(memories) { memories.firstOrNull { !it.imageData.isNullOrBlank() } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CenteredChapterContainer {
            GlassCard(borderColor = LavenderMist.copy(alpha = 0.45f)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.NightlightRound,
                        contentDescription = null,
                        tint = LavenderMist,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Miss You Mode 🌙🥺",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PearlWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "A peaceful corner for comfort, warmth, and reminders that you're never alone.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavenderMist,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    GlowingRoseButton(
                        text = "Send Me a Warm Hug 🫂",
                        onClick = {
                            hugShown = true
                            onQuickHug()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "miss_you_hug_button"
                    )

                    AnimatedVisibility(visible = hugShown) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "\"A big warm hug from Sifat. I wish I could hold you right now. ❤️\"",
                                style = MaterialTheme.typography.bodyLarge,
                                color = BlushRoseSoft,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (photoMemory != null) {
                val bytes = remember(photoMemory.imageData) {
                    MediaCompression.decodeBase64ImageBytes(photoMemory.imageData)
                }
                val bmp = remember(bytes) {
                    bytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
                }
                if (bmp != null) {
                    GlassCard {
                        Text("A Favourite Memory 📸", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = photoMemory.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(photoMemory.title, style = MaterialTheme.typography.titleMedium, color = PearlWhite)
                        Text(photoMemory.personalMessage, style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            GlassCard {
                Text("Comforting Reminders 💌", style = MaterialTheme.typography.titleMedium, color = BlushRoseSoft)
                Spacer(modifier = Modifier.height(8.dp))
                comfortingNotes.forEach { note ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(VelvetPlumElevated)
                            .padding(12.dp)
                    ) {
                        Text(note, style = MaterialTheme.typography.bodyMedium, color = PearlWhite)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SoftLavenderButton(
                        text = "Voice Notes (${voices.size})",
                        onClick = onOpenVoices,
                        modifier = Modifier.weight(1f)
                    )
                    SoftLavenderButton(
                        text = "Talk to Sifat AI",
                        onClick = onOpenSifatAi,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            GlowingRoseButton(
                text = "See Our Anniversary Countdown ⏳",
                onClick = onNextChapter,
                modifier = Modifier.fillMaxWidth(),
                testTag = "miss_you_next_button"
            )
        }
    }
}

@Composable
fun AnniversaryCountdownScreen(
    anniversaryDateIso: String,
    anniversaryTitle: String,
    isAdmin: Boolean,
    onOpenAdmin: () -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(anniversaryDateIso) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val targetMs = remember(anniversaryDateIso) {
        if (anniversaryDateIso.isBlank()) null
        else parseIsoDateStartMs(anniversaryDateIso)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CenteredChapterContainer {
            GlassCard(borderColor = ChampagneGold.copy(alpha = 0.5f)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarToday,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = anniversaryTitle.ifBlank { "Our Anniversary ⏳❤️" },
                        style = MaterialTheme.typography.headlineLarge,
                        color = PearlWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (targetMs == null) {
                        Text(
                            text = "No anniversary date has been set yet.",
                            style = MaterialTheme.typography.titleMedium,
                            color = BlushRoseSoft,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Nourinverse never invents personal dates. Sifat can configure your exact anniversary date in Admin Studio anytime.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LavenderMist,
                            textAlign = TextAlign.Center
                        )
                        if (isAdmin) {
                            Spacer(modifier = Modifier.height(14.dp))
                            SoftLavenderButton(
                                text = "Configure Date in Admin Studio",
                                onClick = onOpenAdmin,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        val remainingMs = (targetMs - nowMs).coerceAtLeast(0L)
                        if (remainingMs == 0L) {
                            Text(
                                text = "HAPPY ANNIVERSARY, MY NOURIN! 🎉❤️✨",
                                style = MaterialTheme.typography.displayMedium,
                                color = ChampagneGold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Today is our special day ($anniversaryDateIso)! Thank you for every smile, every moment, and every tomorrow.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = PearlWhite,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            val totalSec = remainingMs / 1000L
                            val days = totalSec / 86400L
                            val hours = (totalSec % 86400L) / 3600L
                            val minutes = (totalSec % 3600L) / 60L
                            val seconds = totalSec % 60L

                            Text(
                                text = "Counting every heartbeat until $anniversaryDateIso",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LavenderMist,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CountdownBox(days.toString(), "Days", Modifier.weight(1f))
                                CountdownBox(hours.toString().padStart(2, '0'), "Hours", Modifier.weight(1f))
                                CountdownBox(minutes.toString().padStart(2, '0'), "Mins", Modifier.weight(1f))
                                CountdownBox(seconds.toString().padStart(2, '0'), "Secs", Modifier.weight(1f))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))
                    GlowingRoseButton(
                        text = "Enter The Final Galaxy 🌌✨",
                        onClick = onNextChapter,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "anniversary_next_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun CountdownBox(value: String, unit: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = VelvetPlumElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = ChampagneGold,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelMedium,
                color = LavenderMist
            )
        }
    }
}

private fun parseIsoDateStartMs(iso: String): Long? {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getDefault()
        }
        sdf.parse(iso.trim())?.time
    } catch (_: Exception) {
        null
    }
}

private data class GalaxyStar(
    val id: Int,
    val category: String,
    val title: String,
    val message: String,
    val xFrac: Float,
    val yFrac: Float
)

@Composable
fun FinalGalaxyScreen(
    finalLetter: String,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stars = remember {
        listOf(
            GalaxyStar(1, "A Memory", "First Spark", "The warmth of our very first conversations that made time disappear.", 0.22f, 0.24f),
            GalaxyStar(2, "A Promise", "Patience & Care", "I promise to always listen with an open heart and cherish your peace.", 0.72f, 0.20f),
            GalaxyStar(3, "A Dream", "Rainy Evenings", "Sitting side by side watching the rain with warm cups of tea.", 0.48f, 0.42f),
            GalaxyStar(4, "Reason to Love You", "Your Kind Heart", "The gentle way you care for people and brighten every room.", 0.20f, 0.66f),
            GalaxyStar(5, "A Dream", "Adventures Ahead", "Discovering new horizons, chasing sunsets, and laughing together.", 0.78f, 0.64f),
            GalaxyStar(6, "Forever Promise", "Always You", "Every version of tomorrow feels brighter because you are in it.", 0.50f, 0.80f)
        )
    }

    var selectedStar by remember { mutableStateOf(stars.first()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CenteredChapterContainer {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.5.dp, ChampagneGold.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
            ) {
                val density = LocalDensity.current
                val wPx = with(density) { maxWidth.toPx() }
                val hPx = with(density) { maxHeight.toPx() }

                Image(
                    painter = painterResource(id = R.drawable.img_galaxy_finale),
                    contentDescription = "Deep purple and pink starry heart constellation galaxy",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.85f)
                )

                // Constellation lines connecting the interactive stars
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (i in 0 until stars.lastIndex) {
                        val a = stars[i]
                        val b = stars[i + 1]
                        drawLine(
                            color = ChampagneGold.copy(alpha = 0.45f),
                            start = Offset(a.xFrac * size.width, a.yFrac * size.height),
                            end = Offset(b.xFrac * size.width, b.yFrac * size.height),
                            strokeWidth = 2.5f
                        )
                    }
                }

                stars.forEach { star ->
                    val active = star.id == selectedStar.id
                    val px = (star.xFrac * wPx).roundToInt() - 24
                    val py = (star.yFrac * hPx).roundToInt() - 24
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(px, py) }
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) ChampagneGold.copy(alpha = 0.35f)
                                else Color.Black.copy(alpha = 0.25f)
                            )
                            .clickable { selectedStar = star }
                            .testTag("galaxy_star_${star.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "${star.category}: ${star.title}",
                            tint = if (active) ChampagneGold else BlushRoseSoft,
                            modifier = Modifier.size(if (active) 30.dp else 22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Tap any glowing star in the constellation ✨",
                style = MaterialTheme.typography.labelLarge,
                color = ChampagneGold
            )
            Spacer(modifier = Modifier.height(10.dp))

            GlassCard(borderColor = ChampagneGold.copy(alpha = 0.45f)) {
                Text(
                    text = "${selectedStar.category} • ${selectedStar.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = selectedStar.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = PearlWhite
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            GlassCard(borderColor = BlushRoseSoft.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = BlushRose)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "FINAL LETTER",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BlushRoseSoft
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = finalLetter.ifBlank { UniverseConfig.DEFAULT_FINAL_LETTER },
                    style = MaterialTheme.typography.bodyLarge,
                    color = PearlWhite
                )
                Spacer(modifier = Modifier.height(20.dp))
                GlowingRoseButton(
                    text = "Return to Beginning ❤️",
                    onClick = onReturnHome,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "galaxy_return_home_button"
                )
            }
        }
    }
}
