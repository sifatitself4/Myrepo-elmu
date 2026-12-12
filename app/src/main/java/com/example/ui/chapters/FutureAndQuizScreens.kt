package com.example.ui.chapters

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CenteredChapterContainer
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingRoseButton
import com.example.ui.theme.BlushRose
import com.example.ui.theme.BlushRoseSoft
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.VelvetPlumDark
import com.example.ui.theme.VelvetPlumElevated

private data class FutureScene(
    val number: Int,
    val title: String,
    val emoji: String,
    val description: String,
    val choices: List<Pair<String, String>>
)

@Composable
fun OurFutureScreen(
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scenes = remember {
        listOf(
            FutureScene(
                1,
                "OUR FIRST MORNING",
                "☀️",
                "Sunlight peeking through sheer curtains, sleepy smiles, making breakfast together, teasing each other over who burns the toast, and starting an ordinary day that feels extraordinary.",
                listOf(
                    "Make pancakes & chai together 🥞" to "Imagined note: Sifat tries flipping a pancake dramatically, catches it upside down, and still insists it looks gourmet.",
                    "Steal five extra minutes of cuddles 🫂" to "Imagined note: No alarms, no rush — just listening to your laugh before the day even begins."
                )
            ),
            FutureScene(
                2,
                "RAINY EVENING",
                "🌧️",
                "Sitting beside each other by a rain-streaked window, sharing silly stories and quiet thoughts while warm tea steams between us.",
                listOf(
                    "Share a playlist & watch the rain 🎵" to "Imagined note: Every raindrop outside becomes background music to hearing about your day.",
                    "Play a random board game or quiz 😂" to "Imagined note: Somehow you'll accuse Sifat of cheating even when you're winning by 10 points."
                )
            ),
            FutureScene(
                3,
                "OUR LITTLE HOME",
                "🏡",
                "A cozy home filled with framed photographs, warm fairy lights, handwritten notes on the fridge, laughter, warmth, and peaceful memories.",
                listOf(
                    "Hang fairy lights in the living room ✨" to "Imagined note: Warm golden lights every evening so our little corner always feels like home.",
                    "Build a tiny memory wall 📸" to "Imagined note: Leaving empty frames waiting for all the real adventures we haven't lived yet."
                )
            ),
            FutureScene(
                4,
                "OUR ADVENTURES",
                "✈️",
                "Travelling together, getting slightly lost in new streets, exploring mountain mist and ocean sunsets, and discovering the world side by side.",
                listOf(
                    "Chase a mountain sunrise 🌄" to "Imagined note: Freezing hands warmed up inside one shared jacket while watching the sky turn rose-gold.",
                    "Midnight street food exploration 🍜" to "Imagined note: Sharing every bite because you always say you're not hungry and then eat half of mine."
                )
            ),
            FutureScene(
                5,
                "OUR LITTLE CELEBRATIONS",
                "🎂",
                "Birthdays, anniversaries, unexpected midnight cakes, handwritten cards, and celebrating even tiny victories just to see you smile.",
                listOf(
                    "Plan a surprise rooftop cake 🍰" to "Imagined note: Even on normal Tuesdays, you deserve flowers and something sweet.",
                    "Write yearly birthday letters 💌" to "Imagined note: Keeping every letter in a box so we can read them ten years later."
                )
            ),
            FutureScene(
                6,
                "GROWING OLD TOGETHER",
                "🤍",
                "Silver hair, gentle walks, holding hands after many years, and still teasing each other while remembering how everything started.",
                listOf(
                    "Revisit this universe years later 🌌" to "Imagined note: Still looking at you the exact same way I do right now, Nourin.",
                    "Hold hands on a quiet porch 🌙" to "Imagined note: Through every season, my favourite place will always be right beside you."
                )
            )
        )
    }

    var selectedSceneIndex by remember { mutableIntStateOf(0) }
    var revealedMessages by remember { mutableStateOf(mapOf<Int, String>()) }

    val activeScene = scenes[selectedSceneIndex]

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CenteredChapterContainer {
            GlassCard(
                borderColor = LavenderMist.copy(alpha = 0.45f),
                containerColor = VelvetPlumElevated.copy(alpha = 0.78f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = LavenderMist)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Imagined Dreams & Future Wishes — these are hopeful daydreams Sifat wrote for tomorrow, not past memories.",
                        style = MaterialTheme.typography.labelMedium,
                        color = LavenderMist
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, BlushRoseSoft.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_future_home),
                    contentDescription = "Cozy rainy evening future home illustration",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scene selector pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                scenes.forEachIndexed { idx, sc ->
                    val selected = idx == selectedSceneIndex
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedSceneIndex = idx }
                            .testTag("future_scene_${sc.number}"),
                        color = if (selected) BlushRose else VelvetPlumElevated,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${sc.emoji} ${sc.number}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) VelvetPlumDark else PearlWhite
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            GlassCard {
                Text(
                    text = "SCENE ${activeScene.number}: ${activeScene.title} ${activeScene.emoji}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = activeScene.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = PearlWhite
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Explore a moment inside this dream:",
                    style = MaterialTheme.typography.labelLarge,
                    color = BlushRoseSoft
                )
                Spacer(modifier = Modifier.height(8.dp))

                activeScene.choices.forEach { (choiceLabel, revealText) ->
                    OutlinedButton(
                        onClick = {
                            revealedMessages = revealedMessages + (activeScene.number to revealText)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        border = BorderStroke(1.dp, LavenderMist.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PearlWhite)
                    ) {
                        Text(text = choiceLabel, textAlign = TextAlign.Center)
                    }
                }

                AnimatedVisibility(visible = revealedMessages[activeScene.number] != null) {
                    Column {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(BlushRose.copy(alpha = 0.16f))
                                .border(1.dp, BlushRoseSoft.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = revealedMessages[activeScene.number].orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = PearlWhite,
                                fontStyle = FontStyle.Italic
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (selectedSceneIndex < scenes.lastIndex) {
                        GlowingRoseButton(
                            text = "Next Scene ->",
                            onClick = { selectedSceneIndex++ },
                            modifier = Modifier.weight(1f),
                            testTag = "future_next_scene_button"
                        )
                    } else {
                        GlowingRoseButton(
                            text = "Play Relationship Quiz 😂",
                            onClick = onNextChapter,
                            modifier = Modifier.weight(1f),
                            testTag = "future_next_chapter_button"
                        )
                    }
                }
            }
        }
    }
}

private data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val playfulAnswerIndex: Int,
    val funnyReaction: String
)

@Composable
fun RelationshipQuizScreen(
    bestScore: Long,
    onQuizCompleted: (Int) -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val questions = remember {
        listOf(
            QuizQuestion(
                "Who gets angry first?",
                listOf("Nourin 🥺", "Sifat 😅", "Both at the exact same second", "Neither — only fake dramatic pouts"),
                0,
                "Hehe! Even when Nourin gets angry first, one cute smile melts Sifat immediately ❤️"
            ),
            QuizQuestion(
                "Who misses the other person more?",
                listOf("Sifat misses Nourin 24/7", "Nourin misses Sifat secretly", "Equal cosmic tie 🌙", "Whoever checks their phone first"),
                0,
                "Truth: Sifat built an entire universe just because missing Nourin wasn't enough!"
            ),
            QuizQuestion(
                "Who is more stubborn?",
                listOf("Madam Nourin 🙈", "Sifat (only about loving her)", "Both refuse to hang up first", "Definitely Nourin's cute mood"),
                0,
                "Adorable stubbornness detected! Verdict: 100% worth it."
            ),
            QuizQuestion(
                "Who apologizes first?",
                listOf("Sifat — within 30 seconds", "Nourin with a sneaky meme", "Food apologizes for both 🍕", "Whoever blinks first"),
                0,
                "Rule #1 of Nourinverse: Sifat always apologizes first, even when he was just teasing!"
            ),
            QuizQuestion(
                "Who is more romantic?",
                listOf("Sifat (he literally coded this!)", "Nourin effortlessly", "Both in different ways ❤️", "Midnight conversations"),
                2,
                "Every love note Sifat writes is inspired by how effortlessly Nourin shines!"
            ),
            QuizQuestion(
                "Who falls asleep first?",
                listOf("Nourin mid-sentence 😴", "Sifat after saying '5 more mins'", "Both while texting goodnight", "Whoever had a longer day"),
                0,
                "Classic plot twist: saying 'I'm not sleepy at all' and vanishing 2 minutes later!"
            ),
            QuizQuestion(
                "Who is more dramatic?",
                listOf("Nourin (Oscar-worthy! 😂)", "Sifat when Nourin replies late", "Both during silly banter", "Neither, total angels 😇"),
                0,
                "Standing ovation for the cutest drama queen in the galaxy!"
            ),
            QuizQuestion(
                "Who is more likely to start a silly argument?",
                listOf("Sifat teasing for fun 😂", "Nourin asking 'Would you still love me if...?'", "Both over food choices", "100% Sifat's dad jokes"),
                1,
                "'Would you still love me if I turned into a tiny grumpy cat?' — Instant YES every time!"
            )
        )
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var correctCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CenteredChapterContainer {
            if (!finished) {
                val q = questions[currentIndex]
                GlassCard {
                    Text(
                        text = "Question ${currentIndex + 1} of ${questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1) / questions.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = BlushRose,
                        trackColor = VelvetPlumElevated
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = q.question,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PearlWhite
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    q.options.forEachIndexed { idx, opt ->
                        val isSelected = selectedOption == idx
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = selectedOption == -1) {
                                    selectedOption = idx
                                    if (idx == q.playfulAnswerIndex) {
                                        correctCount++
                                    }
                                }
                                .testTag("quiz_option_$idx"),
                            color = when {
                                isSelected && idx == q.playfulAnswerIndex -> BlushRose.copy(alpha = 0.3f)
                                isSelected -> LavenderMist.copy(alpha = 0.25f)
                                else -> VelvetPlumElevated
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) ChampagneGold else LavenderMist.copy(alpha = 0.2f)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyLarge,
                                color = PearlWhite,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = selectedOption != -1) {
                        Column {
                            Spacer(modifier = Modifier.height(14.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ChampagneGold.copy(alpha = 0.14f))
                                    .border(1.dp, ChampagneGold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = q.funnyReaction,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ChampagneGold
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            GlowingRoseButton(
                                text = if (currentIndex < questions.lastIndex) "Next Question ->" else "See Our Playful Result ✨",
                                onClick = {
                                    if (currentIndex < questions.lastIndex) {
                                        currentIndex++
                                        selectedOption = -1
                                    } else {
                                        val funPercent = (72 + (correctCount * 28 / questions.size)).coerceIn(72, 100)
                                        onQuizCompleted(funPercent)
                                        finished = true
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "quiz_next_button"
                            )
                        }
                    }
                }
            } else {
                val playfulPercent = (72 + (correctCount * 28 / questions.size)).coerceIn(72, 100)
                GlassCard(borderColor = ChampagneGold.copy(alpha = 0.55f)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Playful Compatibility Score",
                            style = MaterialTheme.typography.titleMedium,
                            color = LavenderMist
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$playfulPercent% ❤️",
                            style = MaterialTheme.typography.displayLarge,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "(Purely for playful entertainment — not a scientific measurement!)",
                            style = MaterialTheme.typography.labelMedium,
                            color = LavenderMist,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = when {
                                playfulPercent >= 92 -> "Soulmate-level chaotic cuteness! You know Sifat's heart inside and out, Nourin."
                                playfulPercent >= 82 -> "Adorable match! A little teasing, endless laughter, and lots of love."
                                else -> "Cute mystery! Looks like we have many more late-night talks ahead to learn even more."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = PearlWhite,
                            textAlign = TextAlign.Center
                        )
                        if (bestScore > 0L) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Best Playful Score: $bestScore%",
                                style = MaterialTheme.typography.labelMedium,
                                color = BlushRoseSoft
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        GlowingRoseButton(
                            text = "Visit Our Memory Museum 📸",
                            onClick = onNextChapter,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "quiz_next_chapter_button"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                currentIndex = 0
                                selectedOption = -1
                                correctCount = 0
                                finished = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("quiz_replay_button")
                        ) {
                            Icon(Icons.Filled.Replay, contentDescription = null, tint = LavenderMist)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Replay Quiz", color = LavenderMist)
                        }
                    }
                }
            }
        }
    }
}
