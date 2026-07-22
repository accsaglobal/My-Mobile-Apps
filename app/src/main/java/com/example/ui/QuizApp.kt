package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.QuizResult
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun QuizApp(viewModel: QuizViewModel) {
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val currentIndex by viewModel.currentIndex.collectAsStateWithLifecycle()
    val score by viewModel.score.collectAsStateWithLifecycle()
    val starsEarned by viewModel.starsEarned.collectAsStateWithLifecycle()
    val shuffledOptions by viewModel.shuffledOptions.collectAsStateWithLifecycle()
    val selectedOption by viewModel.selectedOption.collectAsStateWithLifecycle()
    val isCorrect by viewModel.isCorrect.collectAsStateWithLifecycle()
    val wrongGuesses by viewModel.wrongGuesses.collectAsStateWithLifecycle()
    val currentQuestionDone by viewModel.currentQuestionDone.collectAsStateWithLifecycle()
    val historyList by viewModel.uiState.collectAsStateWithLifecycle()
    val pupilName by viewModel.pupilName.collectAsStateWithLifecycle()
    val roundPerformances by viewModel.roundPerformances.collectAsStateWithLifecycle()

    val currentQuestion = if (currentIndex < viewModel.questions.size) viewModel.questions[currentIndex] else null

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            KidsBackground,
                            Color(0xFFFFF9C4) // Soft sunny pastel yellow at the bottom
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = gameState,
                transitionSpec = {
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                },
                label = "ScreenTransition"
            ) { targetState ->
                when (targetState) {
                    GameState.WELCOME -> WelcomeScreen(
                        onNameEntered = { viewModel.savePupilName(it) },
                        initialName = pupilName
                    )
                    GameState.START -> StartScreen(
                        onPlayClick = { viewModel.startGame() },
                        onHistoryClick = { viewModel.showHistory() },
                        historyList = historyList,
                        pupilName = pupilName,
                        onEditNameClick = { viewModel.showWelcomeScreen() }
                    )
                    GameState.PLAYING -> {
                        if (currentQuestion != null) {
                            PlayingScreen(
                                currentQuestion = currentQuestion,
                                roundNumber = currentIndex + 1,
                                totalRounds = viewModel.questions.size,
                                options = shuffledOptions,
                                selectedOption = selectedOption,
                                isCorrect = isCorrect,
                                wrongGuesses = wrongGuesses,
                                currentQuestionDone = currentQuestionDone,
                                starsEarned = starsEarned,
                                onOptionSelected = { viewModel.selectOption(it) },
                                onNextClick = { viewModel.nextQuestion() },
                                onBackToMenu = { viewModel.showStartScreen() }
                            )
                        }
                    }
                    GameState.COMPLETED -> CompletedScreen(
                        score = score,
                        starsEarned = starsEarned,
                        totalQuestions = viewModel.questions.size,
                        pupilName = pupilName,
                        roundPerformances = roundPerformances,
                        onPlayAgainClick = { viewModel.startGame() },
                        onHomeClick = { viewModel.showStartScreen() }
                    )
                    GameState.HISTORY -> HistoryScreen(
                        historyList = historyList,
                        onClearClick = { viewModel.clearHistory() },
                        onBackClick = { viewModel.showStartScreen() }
                    )
                }
            }
        }
    }
}

// Map animal option strings to corresponding emoji icons for kids
fun getEmojiForOption(option: String): String {
    return when (option.uppercase()) {
        "LION" -> "🦁"
        "CAT" -> "🐱"
        "BEAR" -> "🐻"
        "ELEPHANT" -> "🐘"
        "MOUSE" -> "🐭"
        "DOG" -> "🐶"
        "MONKEY" -> "🐒"
        "BIRD" -> "🐦"
        "FROG" -> "🐸"
        "PANDA" -> "🐼"
        "RABBIT" -> "🐰"
        "SHEEP" -> "🐑"
        else -> "🐾"
    }
}

// Map option indices to A, B, C letters
fun getLabelForIndex(index: Int): String {
    return ('A' + index).toString()
}

@Composable
fun StartScreen(
    onPlayClick: () -> Unit,
    onHistoryClick: () -> Unit,
    historyList: List<QuizResult>,
    pupilName: String = "",
    onEditNameClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // App Launcher Icon representation - customized with Natural Tones
        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            border = BorderStroke(4.dp, GoldenSun),
            modifier = Modifier
                .size(180.dp)
                .scale(1f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_app_icon_1784566049768),
                contentDescription = "Cute puppies and kitties icon",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "ANIMAL QUIZ",
            fontSize = 38.sp,
            fontWeight = FontWeight.Black,
            color = LeafGreen,
            textAlign = TextAlign.Center,
            letterSpacing = 2.sp,
            modifier = Modifier.testTag("app_title")
        )

        if (pupilName.isNotEmpty()) {
            Text(
                text = "Welcome, Explorer $pupilName! 🤠🐾",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = ForestGreenText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Not you? Tap here to change explorer name",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NaturalText.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clickable { onEditNameClick() }
                    .padding(8.dp)
                    .testTag("edit_name_button")
            )
        } else {
            Text(
                text = "Tap & Learn Animal Friends! 🐾",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = NaturalText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Large bouncy play button in leafy green
        Button(
            onClick = onPlayClick,
            colors = ButtonDefaults.buttonColors(containerColor = LeafGreen),
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(horizontal = 48.dp, vertical = 20.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 6.dp,
                pressedElevation = 2.dp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .testTag("play_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = "Play icon",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "PLAY GAME! 🎮",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // History button using warm leafy outline
        OutlinedButton(
            onClick = onHistoryClick,
            border = BorderStroke(3.dp, LeafGreen),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = LeafGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("history_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.Star,
                    contentDescription = "Star icon",
                    tint = GoldenSun,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "My Stars & Progress 🏆",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = LeafGreen
                )
            }
        }

        if (historyList.isNotEmpty()) {
            val highestScore = historyList.maxOfOrNull { it.starsEarned } ?: 0
            Text(
                text = "My Best: ⭐ $highestScore / 4 Stars!",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = NaturalText,
                modifier = Modifier.padding(top = 20.dp)
            )
        }
    }
}

@Composable
fun PlayingScreen(
    currentQuestion: AnimalQuestion,
    roundNumber: Int,
    totalRounds: Int,
    options: List<String>,
    selectedOption: String?,
    isCorrect: Boolean?,
    wrongGuesses: Set<String>,
    currentQuestionDone: Boolean,
    starsEarned: Int,
    onOptionSelected: (String) -> Unit,
    onNextClick: () -> Unit,
    onBackToMenu: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackToMenu,
                modifier = Modifier
                    .background(SandyStone, RoundedCornerShape(16.dp))
                    .size(48.dp)
                    .testTag("back_to_menu")
            ) {
                Icon(
                    Icons.Filled.ArrowBack,
                    contentDescription = "Back to home screen",
                    tint = NaturalText
                )
            }

            // Star Counter Badge
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftGreenBg),
                border = BorderStroke(2.dp, ForestGreenBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "Gold Star",
                        tint = GoldenSun,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$starsEarned / $totalRounds",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreenText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Progress indicators (Stars bar)
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            for (i in 1..totalRounds) {
                val starTint = if (i <= starsEarned) GoldenSun else Color.LightGray.copy(alpha = 0.4f)
                Icon(
                    Icons.Filled.Star,
                    contentDescription = "Star Indicator $i",
                    tint = starTint,
                    modifier = Modifier
                        .size(36.dp)
                        .padding(horizontal = 2.dp)
                )
            }
        }

        Text(
            text = "Round $roundNumber of $totalRounds",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = NaturalText
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Giant Animal Picture Card styled with a beautiful pale border and gradient feel
        Card(
            shape = RoundedCornerShape(40.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(8.dp, SoftGreenBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.1f)
                .testTag("animal_photo_card")
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = currentQuestion.drawableResId),
                    contentDescription = "Cute unknown animal",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Sound name badge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .background(GoldenSun, RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "I say: " + currentQuestion.soundLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Who am I? 🤔 Tap my name!",
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = NaturalTextDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Options or Celebration details
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.3f),
            contentAlignment = Alignment.TopCenter
        ) {
            if (!currentQuestionDone) {
                // Display the three name options
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    options.forEachIndexed { index, option ->
                        val isWrongGuessed = wrongGuesses.contains(option)

                        KidOptionButton(
                            optionText = option,
                            optionIndex = index,
                            isGuessedWrong = isWrongGuessed,
                            onClick = { onOptionSelected(option) },
                            modifier = Modifier.testTag("option_${option.lowercase()}")
                        )
                    }
                }
            } else {
                // Success congratulations fact card and Next button
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftGreenBg),
                        border = BorderStroke(3.dp, ForestGreenBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("celebration_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "SUPER JOB! 🎉 HOORAY!",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = ForestGreenText,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Yes, I am a ${currentQuestion.correctName}! ${currentQuestion.emoji}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreenText,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = currentQuestion.funFact,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = NaturalText,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )
                        }
                    }

                    // Next animal button
                    Button(
                        onClick = onNextClick,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenSun),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .testTag("next_button"),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (roundNumber < totalRounds) "NEXT ANIMAL! ➔" else "VIEW MY TROPHY! 🏆",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KidOptionButton(
    optionText: String,
    optionIndex: Int,
    isGuessedWrong: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(1f) }
    val letter = getLabelForIndex(optionIndex)

    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            width = 3.dp,
            color = when {
                isGuessedWrong -> SandyStone.copy(alpha = 0.5f)
                else -> SandyStone
            }
        ),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isGuessedWrong -> SandyStone.copy(alpha = 0.15f)
                else -> Color.White
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isGuessedWrong) 0.dp else 2.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .scale(scale.value)
            .clickable(enabled = !isGuessedWrong) {
                onClick()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Circular letter badge (A, B, C)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = when {
                                isGuessedWrong -> SandyStone.copy(alpha = 0.3f)
                                else -> SandCircleBg
                            },
                            shape = CircleShape
                        )
                ) {
                    Text(
                        text = letter,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isGuessedWrong -> NaturalText.copy(alpha = 0.4f)
                            else -> SandCircleText
                        }
                    )
                }

                // Word option label
                Text(
                    text = optionText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        isGuessedWrong -> NaturalText.copy(alpha = 0.4f)
                        else -> NaturalText
                    }
                )
            }

            if (isGuessedWrong) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Wrong",
                    tint = Color.Red.copy(alpha = 0.6f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun CompletedScreen(
    score: Int,
    starsEarned: Int,
    totalQuestions: Int,
    pupilName: String = "",
    roundPerformances: List<RoundPerformance> = emptyList(),
    onPlayAgainClick: () -> Unit,
    onHomeClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Giant Trophy
        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(4.dp, GoldenSun),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .size(140.dp)
                .testTag("trophy_card")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "🏆",
                    fontSize = 72.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "HOORAY! YOU DID IT!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = LeafGreen,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        val subtitleText = if (pupilName.isNotEmpty()) {
            "Master Animal Finder $pupilName! 🐾"
        } else {
            "You are a Master Animal Finder!"
        }

        Text(
            text = subtitleText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = NaturalText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Large Score Board Card with sandy borders and natural styling
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(3.dp, SandyStone),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "YOUR PRIZE:",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = NaturalText.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..starsEarned) {
                        Text(text = "⭐", fontSize = 32.sp, modifier = Modifier.padding(horizontal = 2.dp))
                    }
                    if (starsEarned == 0) {
                        Text(text = "🐾", fontSize = 32.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Score: $score / $totalQuestions Correct!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = ForestGreenText
                )

                Text(
                    text = "Stars Earned: $starsEarned / $totalQuestions",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = LeafGreen
                )

                Spacer(modifier = Modifier.height(12.dp))

                val compliment = when {
                    score == totalQuestions -> "🥇 PERFECT score! You are a superstar! 🌟"
                    score >= totalQuestions - 1 -> "🥈 SENSATIONAL! Almost perfect! 🎈"
                    else -> "AMAZING EFFORT! Let's play again! 🐾"
                }

                Text(
                    text = compliment,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = NaturalText,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Safari Performance Report Section Card
        Text(
            text = "📊 SAFARI REPORT CARD",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = ForestGreenText,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(3.dp, SandyStone),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (roundPerformances.isEmpty()) {
                    Text(
                        text = "No safari rounds recorded.",
                        fontSize = 14.sp,
                        color = NaturalText.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                } else {
                    roundPerformances.forEach { performance ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SoftGreenBorder, RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = performance.emoji,
                                    fontSize = 28.sp
                                )
                                Column {
                                    Text(
                                        text = performance.animalName,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NaturalTextDark
                                    )
                                    val attemptText = if (performance.incorrectAttempts == 0) {
                                        "No mistakes!"
                                    } else {
                                        "Found on try #${performance.incorrectAttempts + 1}"
                                    }
                                    Text(
                                        text = attemptText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = NaturalText.copy(alpha = 0.7f)
                                    )
                                }
                            }

                            // Kid-friendly status badge
                            val (badgeBg, badgeText, badgeLabel) = if (performance.wasFirstTimeCorrect) {
                                Triple(SoftGreenBg, ForestGreenText, "First Try! ⭐")
                            } else {
                                Triple(SandyStone, NaturalText, "Solved! 🐾")
                            }

                            Box(
                                modifier = Modifier
                                    .background(badgeBg, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = badgeLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = badgeText
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Play Again Button in Natural Leaf Green
        Button(
            onClick = onPlayAgainClick,
            colors = ButtonDefaults.buttonColors(containerColor = LeafGreen),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .testTag("play_again_button"),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh icon", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "PLAY AGAIN! 🔄",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Back to Menu Button
        OutlinedButton(
            onClick = onHomeClick,
            border = BorderStroke(3.dp, LeafGreen),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = LeafGreen),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("back_to_home_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.Home, contentDescription = "Home icon", tint = LeafGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Back to Main Menu 🏠",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = LeafGreen
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun HistoryScreen(
    historyList: List<QuizResult>,
    onClearClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header styled in Natural Tones
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .background(SandyStone, RoundedCornerShape(16.dp))
                    .size(48.dp)
                    .testTag("history_back")
            ) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back icon", tint = NaturalText)
            }

            Text(
                text = "Star Adventures 🏆",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = LeafGreen
            )

            if (historyList.isNotEmpty()) {
                IconButton(
                    onClick = onClearClick,
                    modifier = Modifier
                        .background(Color.Red.copy(alpha = 0.1f), CircleShape)
                        .size(44.dp)
                        .testTag("clear_history_button")
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete history", tint = Color.Red.copy(alpha = 0.7f))
                }
            } else {
                Spacer(modifier = Modifier.size(44.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (historyList.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "⭐",
                    fontSize = 72.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No star records yet!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = NaturalText,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Play a game to earn your very first stars! 🐾",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = NaturalText.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp).padding(top = 8.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("history_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(historyList) { result ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, SandyStone),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = dateFormat.format(Date(result.date)),
                                    fontSize = 12.sp,
                                    color = NaturalText.copy(alpha = 0.6f),
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Quiz Game Score: ${result.score} / ${result.totalQuestions}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NaturalTextDark
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                for (i in 1..result.starsEarned) {
                                    Text(text = "⭐", fontSize = 20.sp)
                                }
                                if (result.starsEarned == 0) {
                                    Text(text = "🐾", fontSize = 20.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onBackClick,
            colors = ButtonDefaults.buttonColors(containerColor = LeafGreen),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("history_menu_back")
        ) {
            Text(
                text = "Back to Menu 🏠",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    onNameEntered: (String) -> Unit,
    initialName: String = ""
) {
    var name by remember { mutableStateOf(initialName) }
    var showError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Decorative animal friends
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🦁", fontSize = 48.sp)
            Text("🐘", fontSize = 48.sp)
            Text("🐒", fontSize = 48.sp)
            Text("🐼", fontSize = 48.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Large card styled in natural tones
        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(6.dp, SoftGreenBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "HELLO EXPLORER!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = LeafGreen,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Welcome to the wild animal safari! Enter your name below to start your learning adventure:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = NaturalText,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.trim().isNotEmpty()) {
                            showError = false
                        }
                    },
                    label = { Text("Explorer Name") },
                    placeholder = { Text("Type your name here...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LeafGreen,
                        unfocusedBorderColor = SandyStone,
                        focusedLabelColor = LeafGreen,
                        unfocusedLabelColor = NaturalText.copy(alpha = 0.6f),
                        focusedTextColor = NaturalText,
                        unfocusedTextColor = NaturalText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pupil_name_input")
                )

                if (showError) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Please enter your name to start! 🐾",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red.copy(alpha = 0.8f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // High-contrast bouncy button to start safari adventure
        Button(
            onClick = {
                if (name.trim().isNotEmpty()) {
                    onNameEntered(name.trim())
                } else {
                    showError = true
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = LeafGreen),
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(horizontal = 48.dp, vertical = 20.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 6.dp,
                pressedElevation = 2.dp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .testTag("start_adventure_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "START ADVENTURE 🚀",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
    }
}

