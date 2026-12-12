package com.example.ui.chapters

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CenteredChapterContainer
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingRoseButton
import com.example.ui.theme.BlushRose
import com.example.ui.theme.BlushRoseSoft
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RoseCrimson
import com.example.ui.theme.VelvetPlumDark
import com.example.ui.theme.VelvetPlumElevated
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun WelcomeScreen(
    welcomeSubtitle: String,
    visitCount: Long,
    reducedMotion: Boolean,
    onEnterUniverse: () -> Unit,
    onJumpToSifatAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val heartScale = if (reducedMotion) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "welcome_heart")
        val s by transition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "heart_pulse"
        )
        s
    }

    val returnGreeting = remember(visitCount) {
        val messages = listOf(
            "You came back, Nourin? I was waiting for you. ❤️",
            "Someone missed you today!",
            "Ready for another little surprise?",
            "Your universe is still here, my love."
        )
        messages[((visitCount - 2).coerceAtLeast(0) % messages.size).toInt()]
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CenteredChapterContainer {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(700)) + scaleIn(initialScale = 0.96f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .border(1.dp, BlushRoseSoft.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_welcome_universe),
                            contentDescription = "Glowing heart nebula illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, VelvetPlumDark.copy(alpha = 0.8f))
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(76.dp)
                                .scale(heartScale)
                                .clip(CircleShape)
                                .background(RoseCrimson.copy(alpha = 0.28f))
                                .border(1.5.dp, BlushRoseSoft.copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Glowing romantic heart",
                                tint = BlushRose,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (visitCount > 1L) {
                        GlassCard(
                            borderColor = ChampagneGold.copy(alpha = 0.45f),
                            containerColor = VelvetPlumElevated.copy(alpha = 0.82f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = returnGreeting,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    GlassCard {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "WELCOME TO NOURINVERSE ❤️",
                                style = MaterialTheme.typography.displayMedium,
                                color = PearlWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = welcomeSubtitle.ifBlank { "A universe created just for you." },
                                style = MaterialTheme.typography.titleMedium,
                                color = BlushRoseSoft,
                                fontStyle = FontStyle.Italic,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "\"Hey, my Nourin! Someone has created a little universe just for you.\"",
                                style = MaterialTheme.typography.bodyLarge,
                                color = LavenderMist,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Created by Sifat Ahmed • Dedicated to Nourin Binte Elma",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(22.dp))

                            GlowingRoseButton(
                                text = "Enter My Universe ✨",
                                onClick = onEnterUniverse,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "enter_universe_button"
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            TextButton(
                                onClick = onJumpToSifatAi,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("welcome_sifat_ai_button")
                            ) {
                                Text(
                                    text = "Or talk to Sifat AI right now 💬",
                                    color = LavenderMist,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class KissParticle(
    val id: Long,
    val emoji: String,
    val xFrac: Float,
    val yFrac: Float,
    val vx: Float,
    val vy: Float
)

@Composable
fun TenThousandKissesScreen(
    initialKisses: Int,
    reducedMotion: Boolean,
    onProgressSaved: (Int) -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    var kissCount by remember { mutableIntStateOf(initialKisses.coerceIn(0, 10000)) }
    val animatedCounter by animateIntAsState(
        targetValue = kissCount,
        animationSpec = tween(durationMillis = if (reducedMotion) 100 else 380),
        label = "kiss_counter"
    )
    val particles = remember { mutableStateListOf<KissParticle>() }
    var nextId by remember { mutableIntStateOf(1) }
    val completed = kissCount >= 10000

    LaunchedEffect(completed) {
        if (completed) {
            onProgressSaved(10000)
        }
    }

    // Smooth bounded particle drift loop (caps at 18 active particles for 60fps performance)
    LaunchedEffect(reducedMotion, particles.size) {
        if (!reducedMotion && particles.isNotEmpty()) {
            while (particles.isNotEmpty()) {
                delay(32L)
                val updated = particles.mapNotNull { p ->
                    val nx = p.xFrac + p.vx
                    val ny = p.yFrac + p.vy
                    if (ny < -0.1f || ny > 1.05f || nx < -0.1f || nx > 1.1f) null
                    else p.copy(xFrac = nx, yFrac = ny, vy = p.vy - 0.0005f)
                }
                particles.clear()
                particles.addAll(updated)
            }
        }
    }

    fun emitKisses() {
        val next = (kissCount + 500).coerceAtMost(10000)
        kissCount = next
        onProgressSaved(next)
        if (!reducedMotion) {
            val emojis = listOf("💋", "❤️", "😘", "✨", "💖")
            repeat(4) {
                if (particles.size >= 18) particles.removeAt(0)
                particles.add(
                    KissParticle(
                        id = (nextId++).toLong(),
                        emoji = emojis.random(),
                        xFrac = 0.35f + Random.nextFloat() * 0.3f,
                        yFrac = 0.52f + (Random.nextFloat() - 0.5f) * 0.12f,
                        vx = (Random.nextFloat() - 0.5f) * 0.018f,
                        vy = -0.016f - Random.nextFloat() * 0.014f
                    )
                )
            }
        }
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
                        text = "I have 10,000 kisses waiting for you, my Nourin! 💋",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PearlWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "$animatedCounter / 10,000 kisses caught",
                        style = MaterialTheme.typography.titleLarge,
                        color = BlushRose,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (animatedCounter / 10000f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = BlushRose,
                        trackColor = VelvetPlumElevated
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!completed) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(VelvetPlumElevated.copy(alpha = 0.55f))
                        .border(1.dp, BlushRoseSoft.copy(alpha = 0.25f), RoundedCornerShape(28.dp))
                ) {
                    val widthPx = constraints.maxWidth.toFloat()
                    val heightPx = constraints.maxHeight.toFloat()

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(RoseCrimson.copy(alpha = 0.25f), Color.Transparent),
                                center = Offset(size.width / 2f, size.height / 2f),
                                radius = size.minDimension * 0.45f
                            ),
                            radius = size.minDimension * 0.45f,
                            center = Offset(size.width / 2f, size.height / 2f)
                        )
                    }

                    // Center tappable heart
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(132.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(BlushRose, RoseCrimson)
                                )
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { emitKisses() }
                            .semantics { contentDescription = "Send and catch kisses heart button" }
                            .testTag("kisses_heart_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = PearlWhite,
                                modifier = Modifier.size(54.dp)
                            )
                            Text(
                                text = "TAP ME 💋",
                                style = MaterialTheme.typography.labelLarge,
                                color = PearlWhite
                            )
                        }
                    }

                    // Catchable floating kiss particles
                    particles.forEach { p ->
                        val px = (p.xFrac * widthPx).roundToInt() - 24
                        val py = (p.yFrac * heightPx).roundToInt() - 24
                        Box(
                            modifier = Modifier
                                .offset { IntOffset(px, py) }
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    particles.remove(p)
                                    val boosted = (kissCount + 300).coerceAtMost(10000)
                                    kissCount = boosted
                                    onProgressSaved(boosted)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = p.emoji, fontSize = 26.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Tap the glowing heart and catch the flying kisses!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavenderMist,
                    textAlign = TextAlign.Center
                )
            } else {
                GlassCard(
                    borderColor = ChampagneGold.copy(alpha = 0.55f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "10,000 Kisses Delivered! 💋✨",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ChampagneGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "\"10,000 kisses for my favourite girl. If I could, I would send you a million more. Every kiss carries one little reminder: I love you, Nourin. ❤️\"",
                            style = MaterialTheme.typography.bodyLarge,
                            color = PearlWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Forever yours, Sifat.",
                            style = MaterialTheme.typography.titleMedium,
                            color = BlushRoseSoft,
                            fontStyle = FontStyle.Italic
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        GlowingRoseButton(
                            text = "Continue to Date Proposal ❤️",
                            onClick = onNextChapter,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "kisses_next_button"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                OutlinedButton(
                    onClick = {
                        kissCount = 0
                        particles.clear()
                        onProgressSaved(0)
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("kisses_replay_button")
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null, tint = LavenderMist)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Replay", color = LavenderMist)
                }

                OutlinedButton(
                    onClick = onNextChapter,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("kisses_skip_button")
                ) {
                    Icon(Icons.Filled.SkipNext, contentDescription = null, tint = BlushRoseSoft)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Skip", color = BlushRoseSoft)
                }
            }
        }
    }
}
