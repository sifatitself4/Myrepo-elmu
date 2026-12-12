package com.example.ui.chapters

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.data.DatePlan
import com.example.data.ProposalChoice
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
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun DateProposalScreen(
    alreadyAccepted: Boolean,
    reducedMotion: Boolean,
    onAcceptDate: () -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    var accepted by remember(alreadyAccepted) { mutableStateOf(alreadyAccepted) }
    var dodgeCount by remember { mutableIntStateOf(0) }
    var noOffsetX by remember { mutableIntStateOf(0) }
    var noOffsetY by remember { mutableIntStateOf(0) }
    var accessibleMode by remember { mutableStateOf(false) }
    var declinedCalmly by remember { mutableStateOf(false) }

    val humorousMessages = remember {
        listOf(
            "Too slow!",
            "Hehehe, missed me!",
            "Are you sure, madam?",
            "Try again!",
            "You can't catch me!",
            "Maybe your answer is YES? 😂"
        )
    }

    val animatedNoOffset by animateIntOffsetAsState(
        targetValue = IntOffset(noOffsetX, noOffsetY),
        animationSpec = if (reducedMotion) tweenZero() else spring(dampingRatio = 0.65f),
        label = "no_button_dodge"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CenteredChapterContainer {
            if (!accepted) {
                GlassCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Nourin, will you go on a date with me? 🥺",
                            style = MaterialTheme.typography.displayMedium,
                            color = PearlWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (dodgeCount > 0) humorousMessages[(dodgeCount - 1) % humorousMessages.size]
                            else "Choose wisely, madam ❤️",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        GlowingRoseButton(
                            text = "YES ❤️",
                            onClick = {
                                accepted = true
                                declinedCalmly = false
                                onAcceptDate()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "date_proposal_yes_button"
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        if (!accessibleMode) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(VelvetPlumElevated.copy(alpha = 0.45f))
                                    .border(1.dp, LavenderMist.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                                    .padding(12.dp)
                            ) {
                                val density = LocalDensity.current
                                val btnWidthPx = with(density) { 130.dp.roundToPx() }
                                val btnHeightPx = with(density) { 52.dp.roundToPx() }
                                val maxOffsetX = (constraints.maxWidth - btnWidthPx).coerceAtLeast(1)
                                val maxOffsetY = (constraints.maxHeight - btnHeightPx).coerceAtLeast(1)

                                fun dodge() {
                                    dodgeCount++
                                    noOffsetX = Random.nextInt(-maxOffsetX / 2, maxOffsetX / 2 + 1)
                                    noOffsetY = Random.nextInt(-maxOffsetY / 2, maxOffsetY / 2 + 1)
                                }

                                OutlinedButton(
                                    onClick = { dodge() },
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .offset { animatedNoOffset }
                                        .width(130.dp)
                                        .height(50.dp)
                                        .pointerInput(Unit) {
                                            awaitPointerEventScope {
                                                while (true) {
                                                    val event = awaitPointerEvent()
                                                    if (event.type == PointerEventType.Enter ||
                                                        event.type == PointerEventType.Press
                                                    ) {
                                                        dodge()
                                                    }
                                                }
                                            }
                                        }
                                        .testTag("date_proposal_no_button"),
                                    border = BorderStroke(1.dp, BlushRoseSoft.copy(alpha = 0.5f))
                                ) {
                                    Text("NO 🙈", color = BlushRoseSoft)
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = { declinedCalmly = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("date_proposal_accessible_no_button")
                            ) {
                                Text("NO (Pause for now) 🙈", color = BlushRoseSoft)
                            }
                        }

                        if (declinedCalmly) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "That's completely okay, Nourin — this is just a playful question. Whenever you feel like planning a date, YES is right here! ❤️",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LavenderMist,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(
                            onClick = { accessibleMode = !accessibleMode },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("date_proposal_accessible_toggle")
                        ) {
                            Text(
                                text = if (accessibleMode) "Switch back to playful dodging button" else "Accessibility option: Keep button still",
                                style = MaterialTheme.typography.labelMedium,
                                color = LavenderMist
                            )
                        }
                    }
                }
            } else {
                var burstTick by remember { mutableIntStateOf(0) }
                LaunchedEffect(Unit) {
                    if (!reducedMotion) {
                        while (true) {
                            delay(60L)
                            burstTick = (burstTick + 1) % 360
                        }
                    }
                }

                GlassCard(borderColor = ChampagneGold.copy(alpha = 0.55f)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!reducedMotion) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    for (i in 0 until 14) {
                                        val angle = (i * 25.7 + burstTick * 2) * Math.PI / 180.0
                                        val dist = 35f + ((burstTick + i * 15) % 85)
                                        val x = cx + cos(angle).toFloat() * dist
                                        val y = cy + sin(angle).toFloat() * dist
                                        drawCircle(
                                            color = if (i % 2 == 0) BlushRose else ChampagneGold,
                                            radius = 7f,
                                            center = Offset(x, y)
                                        )
                                    }
                                }
                            }
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Celebration heart",
                                tint = BlushRose,
                                modifier = Modifier.size(64.dp)
                            )
                        }

                        Text(
                            text = "YAYYYYY! YOU SAID YES! ❤️🎉",
                            style = MaterialTheme.typography.displayMedium,
                            color = ChampagneGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Sifat is officially smiling from ear to ear. Now you get to design every detail of our dream date!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = PearlWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        GlowingRoseButton(
                            text = "Plan Our Dream Date ✨",
                            onClick = onNextChapter,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "date_proposal_next_button"
                        )
                    }
                }
            }
        }
    }
}

private fun tweenZero() = androidx.compose.animation.core.tween<IntOffset>(durationMillis = 0)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanOurDateScreen(
    existingPlan: DatePlan?,
    onSaveDatePlan: (date: String, time: String, location: String, activity: String, notes: String, confirmed: Boolean) -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dateLabel by remember(existingPlan) { mutableStateOf(existingPlan?.dateLabel ?: "This Saturday") }
    var timeLabel by remember(existingPlan) { mutableStateOf(existingPlan?.timeLabel ?: "6:30 PM") }
    var location by remember(existingPlan) { mutableStateOf(existingPlan?.location ?: "") }
    var activity by remember(existingPlan) { mutableStateOf(existingPlan?.activity ?: "Dinner") }
    var customActivity by remember { mutableStateOf("") }
    var notes by remember(existingPlan) { mutableStateOf(existingPlan?.notes ?: "") }
    var confirmed by remember(existingPlan) { mutableStateOf(existingPlan?.confirmed ?: false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val dateOptions = listOf("This Friday", "This Saturday", "Next Sunday", "A Rainy Evening")
    val timeOptions = listOf("4:30 PM", "6:30 PM", "8:00 PM", "9:30 PM")
    val activityOptions = listOf("Dinner", "Coffee", "Movie", "Evening walk", "Surprise date", "Other")

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BlushRose,
        unfocusedBorderColor = LavenderMist.copy(alpha = 0.4f),
        focusedTextColor = PearlWhite,
        unfocusedTextColor = PearlWhite,
        focusedLabelColor = BlushRoseSoft,
        unfocusedLabelColor = LavenderMist
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CenteredChapterContainer {
            if (!confirmed) {
                GlassCard {
                    Text(
                        text = "Plan Our Dream Date ✨",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PearlWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = LavenderMist,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Private: saved only to your personal account (no external booking is made).",
                            style = MaterialTheme.typography.labelMedium,
                            color = LavenderMist
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Text("Pick a Day", style = MaterialTheme.typography.titleMedium, color = BlushRoseSoft)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        dateOptions.forEach { opt ->
                            FilterChip(
                                selected = dateLabel == opt,
                                onClick = { dateLabel = opt },
                                label = { Text(opt) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BlushRose,
                                    selectedLabelColor = VelvetPlumDark
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = dateLabel,
                        onValueChange = { dateLabel = it.take(60) },
                        label = { Text("Date / Day") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("date_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Pick a Time", style = MaterialTheme.typography.titleMedium, color = BlushRoseSoft)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        timeOptions.forEach { opt ->
                            FilterChip(
                                selected = timeLabel == opt,
                                onClick = { timeLabel = opt },
                                label = { Text(opt) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BlushRose,
                                    selectedLabelColor = VelvetPlumDark
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = timeLabel,
                        onValueChange = { timeLabel = it.take(40) },
                        label = { Text("Time") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("time_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it.take(160) },
                        label = { Text("Private Location Idea") },
                        placeholder = { Text("e.g., Cozy rooftop cafe or lakeside walk") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("location_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Date Activity", style = MaterialTheme.typography.titleMedium, color = BlushRoseSoft)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        activityOptions.forEach { opt ->
                            FilterChip(
                                selected = activity == opt,
                                onClick = { activity = opt },
                                label = { Text(opt) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LavenderMist,
                                    selectedLabelColor = VelvetPlumDark
                                )
                            )
                        }
                    }
                    if (activity == "Other") {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customActivity,
                            onValueChange = { customActivity = it.take(80) },
                            label = { Text("Custom Activity") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it.take(500) },
                        label = { Text("Little Wish or Outfit / Food Note (Optional)") },
                        colors = fieldColors,
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("date_notes_input")
                    )

                    validationError?.let { err ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    GlowingRoseButton(
                        text = "Preview & Confirm Invitation 💌",
                        onClick = {
                            val chosenActivity = if (activity == "Other") customActivity.trim() else activity
                            if (dateLabel.isBlank() || timeLabel.isBlank() || location.isBlank() || chosenActivity.isBlank()) {
                                validationError = "Please enter a date, time, location, and activity for your invitation."
                            } else {
                                validationError = null
                                confirmed = true
                                onSaveDatePlan(dateLabel, timeLabel, location, chosenActivity, notes, true)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "confirm_date_button"
                    )
                }
            } else {
                val displayActivity = if (activity == "Other" && customActivity.isNotBlank()) customActivity else activity
                GlassCard(borderColor = ChampagneGold.copy(alpha = 0.6f)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Private Date Invitation 💌",
                            style = MaterialTheme.typography.headlineLarge,
                            color = ChampagneGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        InvitationRow("For", "Nourin Binte Elma & Sifat Ahmed")
                        InvitationRow("When", "$dateLabel at $timeLabel")
                        InvitationRow("Where", location.ifBlank { "Our special spot" })
                        InvitationRow("Activity", displayActivity)
                        if (notes.isNotBlank()) {
                            InvitationRow("Note", notes)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "\"I can't wait to spend this beautiful day with you. Let's make another beautiful memory together. ❤️\"",
                            style = MaterialTheme.typography.bodyLarge,
                            color = PearlWhite,
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Saved privately in Nourinverse (no external reservation made).",
                            style = MaterialTheme.typography.labelMedium,
                            color = LavenderMist,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        GlowingRoseButton(
                            text = "Continue to Chapter 5 💍",
                            onClick = onNextChapter,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "date_confirmed_next_button"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SoftLavenderButton(
                            text = "Edit Choices",
                            onClick = { confirmed = false },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "edit_date_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InvitationRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = BlushRoseSoft)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = PearlWhite,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun MarriageProposalScreen(
    savedChoice: ProposalChoice,
    proposalLetter: String,
    reducedMotion: Boolean,
    isMusicPlaying: Boolean,
    onToggleMusic: () -> Unit,
    onSelectChoice: (ProposalChoice) -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    var choice by remember(savedChoice) { mutableStateOf(savedChoice) }
    var fireworkTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(choice, reducedMotion) {
        if (choice == ProposalChoice.YES_FOREVER && !reducedMotion) {
            while (true) {
                delay(55L)
                fireworkTick = (fireworkTick + 1) % 360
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.5.dp, ChampagneGold.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_proposal_ring),
                    contentDescription = "Glowing rose-gold ring surrounded by blush roses",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (choice == ProposalChoice.YES_FOREVER && !reducedMotion) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val bursts = listOf(
                            Offset(size.width * 0.25f, size.height * 0.3f),
                            Offset(size.width * 0.78f, size.height * 0.28f),
                            Offset(size.width * 0.52f, size.height * 0.18f)
                        )
                        bursts.forEachIndexed { bIdx, center ->
                            val r = 20f + ((fireworkTick * 2 + bIdx * 30) % 75)
                            for (p in 0 until 12) {
                                val rad = (p * 30.0) * Math.PI / 180.0
                                drawCircle(
                                    color = if ((p + bIdx) % 2 == 0) ChampagneGold else BlushRoseSoft,
                                    radius = 5f,
                                    center = Offset(
                                        center.x + cos(rad).toFloat() * r,
                                        center.y + sin(rad).toFloat() * r
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = onToggleMusic,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Filled.MusicNote, contentDescription = null, tint = ChampagneGold)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isMusicPlaying) "Pause Romantic Music" else "Play Romantic Music 🎵",
                    color = ChampagneGold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            GlassCard(borderColor = ChampagneGold.copy(alpha = 0.4f)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Nourin Binte Elma...",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BlushRoseSoft,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Will you marry me? 💍",
                        style = MaterialTheme.typography.displayMedium,
                        color = PearlWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GlowingRoseButton(
                            text = "YES, FOREVER! ❤️",
                            onClick = {
                                choice = ProposalChoice.YES_FOREVER
                                onSelectChoice(ProposalChoice.YES_FOREVER)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "proposal_yes_forever_button"
                        )
                        SoftLavenderButton(
                            text = "I NEED TIME 🥺",
                            onClick = {
                                choice = ProposalChoice.NEED_TIME
                                onSelectChoice(ProposalChoice.NEED_TIME)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "proposal_need_time_button"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedVisibility(visible = choice == ProposalChoice.YES_FOREVER) {
                GlassCard(borderColor = ChampagneGold.copy(alpha = 0.65f)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ChampagneGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "A Letter From Sifat 💍❤️",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ChampagneGold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = proposalLetter.ifBlank {
                                com.example.data.UniverseConfig.DEFAULT_PROPOSAL_LETTER
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = PearlWhite
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        GlowingRoseButton(
                            text = "Explore Our Future Together 🌙",
                            onClick = onNextChapter,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "proposal_next_button"
                        )
                    }
                }
            }

            AnimatedVisibility(visible = choice == ProposalChoice.NEED_TIME) {
                GlassCard(borderColor = LavenderMist.copy(alpha = 0.5f)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "\"Take all the time you need, my love. Your happiness and choice matter to me.\"",
                            style = MaterialTheme.typography.bodyLarge,
                            color = PearlWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        SoftLavenderButton(
                            text = "Continue Exploring Nourinverse ✨",
                            onClick = onNextChapter,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "proposal_need_time_next_button"
                        )
                    }
                }
            }
        }
    }
}
