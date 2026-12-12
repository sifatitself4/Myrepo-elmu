package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BlushRose
import com.example.ui.theme.BlushRoseSoft
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RoseCrimson
import com.example.ui.theme.VelvetGlass
import com.example.ui.theme.VelvetPlumDark
import com.example.ui.theme.VelvetPlumElevated
import com.example.ui.theme.VelvetPlumSurface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class UniverseChapter(
    val number: Int,
    val title: String,
    val emoji: String,
    val subtitle: String
) {
    WELCOME(1, "Welcome to Nourinverse", "❤️", "A universe created just for you"),
    KISSES(2, "10,000 Kisses", "💋", "Catch 10,000 kisses from Sifat"),
    DATE_PROPOSAL(3, "The Date Proposal", "🥺", "A playful question for Nourin"),
    PLAN_DATE(4, "Plan Our Date", "✨", "Design your dream date"),
    MARRIAGE_PROPOSAL(5, "The Marriage Proposal", "💍", "A quiet, heartfelt question"),
    OUR_FUTURE(6, "Our Future Together", "🏡", "Six imagined dreams ahead"),
    QUIZ(7, "How Well Do You Know Sifat?", "😂", "Playful relationship trivia"),
    MEMORY_MUSEUM(8, "Our Memory Museum", "📸", "Scrapbook of real moments"),
    SEVEN_DOORS(9, "The Seven Doors of Love", "🚪", "Seven magical doors to open"),
    SIFAT_AI(10, "Sifat AI", "💬", "Chat with an AI version of Sifat"),
    VOICE_OF_SIFAT(11, "The Voice of Sifat", "🎙️", "Messages & actual recordings"),
    VIRTUAL_HUG(12, "Virtual Hug", "🫂", "A warm embrace anytime"),
    SURPRISE_ME(13, "Surprise Me", "🎁", "Uncover a random surprise"),
    MISS_YOU(14, "Miss You Mode", "🌙", "Peaceful comfort & warmth"),
    ANNIVERSARY(15, "Our Anniversary", "⏳", "Countdown to our special day"),
    FINAL_GALAXY(16, "The Final Galaxy", "🌌", "Stars, promises & final letter");

    fun next(): UniverseChapter? = entries.getOrNull(ordinal + 1)
    fun previous(): UniverseChapter? = entries.getOrNull(ordinal - 1)
}

private data class StarSeed(val xFrac: Float, val yFrac: Float, val radius: Float, val phase: Float)

@Composable
fun RomanticUniverseBackdrop(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val stars = remember {
        List(44) { idx ->
            StarSeed(
                xFrac = ((idx * 73 + 19) % 100) / 100f,
                yFrac = ((idx * 41 + 11) % 100) / 100f,
                radius = if (idx % 5 == 0) 3.2f else if (idx % 2 == 0) 2.1f else 1.4f,
                phase = (idx * 0.45f)
            )
        }
    }

    val progress = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "cosmic_backdrop")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "star_phase"
        )
        value
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        VelvetPlumDark,
                        VelvetPlumSurface,
                        Color(0xFF281038),
                        Color(0xFF1A0821)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Soft ambient nebula glows
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(BlushRose.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.18f),
                    radius = size.maxDimension * 0.45f
                ),
                radius = size.maxDimension * 0.45f,
                center = Offset(size.width * 0.85f, size.height * 0.18f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LavenderDeep.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.78f),
                    radius = size.maxDimension * 0.5f
                ),
                radius = size.maxDimension * 0.5f,
                center = Offset(size.width * 0.15f, size.height * 0.78f)
            )

            // Twinkling stars
            stars.forEachIndexed { idx, star ->
                val alpha = if (reducedMotion) {
                    0.45f
                } else {
                    0.22f + 0.58f * ((sin(progress + star.phase) + 1f) * 0.5f)
                }
                val driftY = if (reducedMotion) 0f else cos(progress + star.phase) * 6f
                val starColor = when (idx % 4) {
                    0 -> ChampagneGold
                    1 -> BlushRoseSoft
                    2 -> LavenderMist
                    else -> PearlWhite
                }
                drawCircle(
                    color = starColor.copy(alpha = alpha),
                    radius = star.radius,
                    center = Offset(star.xFrac * size.width, star.yFrac * size.height + driftY)
                )
            }

            // Subtle floating heart silhouettes
            if (!reducedMotion) {
                for (i in 0..4) {
                    val x = ((i * 23 + 12) % 90 + 5) / 100f * size.width
                    val yBase = ((i * 19 + 15) % 80 + 10) / 100f * size.height
                    val y = yBase + sin(progress + i * 1.3f) * 14f
                    val heartPath = Path().apply {
                        val s = 8f + (i % 3) * 3f
                        moveTo(x, y + s * 0.35f)
                        cubicTo(x - s, y - s * 0.35f, x - s * 0.6f, y - s * 1.1f, x, y - s * 0.45f)
                        cubicTo(x + s * 0.6f, y - s * 1.1f, x + s, y - s * 0.35f, x, y + s * 0.35f)
                        close()
                    }
                    drawPath(
                        path = heartPath,
                        color = BlushRose.copy(alpha = 0.12f)
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BlushRoseSoft.copy(alpha = 0.28f),
    containerColor: Color = VelvetGlass,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun GlowingRoseButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val taggedModifier = if (testTag.isNotEmpty()) modifier.testTag(testTag) else modifier
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = taggedModifier
            .height(52.dp)
            .shadow(
                elevation = if (enabled) 12.dp else 0.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = BlushRose,
                spotColor = RoseCrimson
            ),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = BlushRose,
            contentColor = VelvetPlumDark
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SoftLavenderButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val taggedModifier = if (testTag.isNotEmpty()) modifier.testTag(testTag) else modifier
    OutlinedButton(
        onClick = onClick,
        modifier = taggedModifier.height(48.dp),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, LavenderMist.copy(alpha = 0.55f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = LavenderMist)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun UniverseTopBar(
    chapter: UniverseChapter,
    isAdminScreen: Boolean,
    isMusicPlaying: Boolean,
    onToggleMusic: () -> Unit,
    onBack: (() -> Unit)?,
    onOpenMap: () -> Unit,
    onOpenAdmin: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(VelvetPlumDark.copy(alpha = 0.72f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous step",
                        tint = PearlWhite
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isAdminScreen) "Sifat Admin Studio" else "Ch. ${chapter.number}/16 • ${chapter.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = PearlWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isAdminScreen) "Private Personalization & Security" else chapter.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = LavenderMist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onOpenAdmin != null && !isAdminScreen) {
                IconButton(
                    onClick = onOpenAdmin,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("open_admin_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = "Open Sifat Admin Studio",
                        tint = ChampagneGold
                    )
                }
            }

            IconButton(
                onClick = onToggleMusic,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("music_toggle_button")
            ) {
                Icon(
                    imageVector = if (isMusicPlaying) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                    contentDescription = if (isMusicPlaying) "Pause background music" else "Play background music",
                    tint = if (isMusicPlaying) BlushRose else MutedRose
                )
            }

            IconButton(
                onClick = onOpenMap,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("chapter_map_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Explore,
                    contentDescription = "Open universe chapter map",
                    tint = LavenderMist
                )
            }
        }

        if (!isAdminScreen) {
            LinearProgressIndicator(
                progress = { chapter.number / 16f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = BlushRose,
                trackColor = VelvetPlumElevated
            )
        }
    }
}

private val MutedRose = Color(0xFFA889AD)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterMapSheet(
    currentChapter: UniverseChapter,
    visitCount: Long,
    reducedMotion: Boolean,
    isVerifiedAdmin: Boolean,
    previewAsVisitor: Boolean,
    onToggleReducedMotion: (Boolean) -> Unit,
    onTogglePreviewAsVisitor: (Boolean) -> Unit,
    onSelectChapter: (UniverseChapter) -> Unit,
    onOpenAdmin: () -> Unit,
    onResetProgress: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = VelvetPlumSurface,
        contentColor = PearlWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Nourinverse Map ❤️",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PearlWhite
                    )
                    Text(
                        text = "Visit #$visitCount • Jump to any chapter",
                        style = MaterialTheme.typography.labelMedium,
                        color = LavenderMist
                    )
                }
                IconButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Reset universe progress",
                        tint = BlushRoseSoft
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(VelvetPlumElevated)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Reduced Motion", style = MaterialTheme.typography.titleMedium, color = PearlWhite)
                    Text(
                        "Calmer backgrounds & gentle transitions",
                        style = MaterialTheme.typography.labelMedium,
                        color = LavenderMist
                    )
                }
                Switch(
                    checked = reducedMotion,
                    onCheckedChange = onToggleReducedMotion,
                    modifier = Modifier.testTag("reduced_motion_switch")
                )
            }

            if (isVerifiedAdmin) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(VelvetPlumElevated)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Preview as Nourin", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                        Text(
                            "Hide admin shortcuts while previewing",
                            style = MaterialTheme.typography.labelMedium,
                            color = LavenderMist
                        )
                    }
                    Switch(
                        checked = previewAsVisitor,
                        onCheckedChange = onTogglePreviewAsVisitor,
                        modifier = Modifier.testTag("preview_visitor_switch")
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenAdmin()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("drawer_admin_button"),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = ChampagneGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Sifat Admin Studio", color = ChampagneGold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = LavenderMist.copy(alpha = 0.16f))
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(UniverseChapter.entries, key = { it.number }) { ch ->
                    val selected = ch == currentChapter
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectChapter(ch)
                                onDismiss()
                            }
                            .testTag("map_chapter_${ch.number}"),
                        color = if (selected) BlushRose.copy(alpha = 0.22f) else VelvetPlumElevated.copy(alpha = 0.7f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) BlushRose else LavenderMist.copy(alpha = 0.14f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) BlushRose else VelvetPlumDark),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = ch.emoji)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${ch.number}. ${ch.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) BlushRoseSoft else PearlWhite
                                )
                                Text(
                                    text = ch.subtitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LavenderMist
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "Current chapter",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            TextButton(
                onClick = {
                    onDismiss()
                    onSignOut()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = BlushRoseSoft
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out", color = BlushRoseSoft)
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = VelvetPlumSurface,
            titleContentColor = PearlWhite,
            textContentColor = LavenderMist,
            title = { Text("Reset Universe Progress?") },
            text = { Text("This restarts your chapter progress and kiss counter to Chapter 1. Your Memory Museum and saved letters stay untouched.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onResetProgress()
                    onDismiss()
                }) {
                    Text("Reset", color = BlushRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = LavenderMist)
                }
            }
        )
    }
}

@Composable
fun CenteredChapterContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}
