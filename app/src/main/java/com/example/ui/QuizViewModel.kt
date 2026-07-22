package com.example.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AppDatabase
import com.example.data.QuizResult
import com.example.data.QuizRepository
import com.example.sound.SoundManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AnimalQuestion(
    val id: Int,
    val drawableResId: Int,
    val correctName: String,
    val options: List<String>,
    val emoji: String,
    val soundLabel: String,
    val funFact: String
)

enum class GameState {
    WELCOME,
    START,
    PLAYING,
    COMPLETED,
    HISTORY
}

data class RoundPerformance(
    val animalName: String,
    val emoji: String,
    val wasFirstTimeCorrect: Boolean,
    val incorrectAttempts: Int
)

class QuizViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: QuizRepository
    private val sharedPrefs = application.getSharedPreferences("animal_quiz_prefs", Context.MODE_PRIVATE)

    val uiState: StateFlow<List<QuizResult>>

    private val _pupilName = MutableStateFlow(sharedPrefs.getString("pupil_name", "") ?: "")
    val pupilName = _pupilName.asStateFlow()

    private val _gameState = MutableStateFlow(GameState.WELCOME)
    val gameState = _gameState.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = QuizRepository(database.quizDao())
        uiState = repository.allResults.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
        // If a pupil name is already set, skip the welcome screen and go directly to start menu.
        if (_pupilName.value.isNotEmpty()) {
            _gameState.value = GameState.START
        } else {
            _gameState.value = GameState.WELCOME
        }
    }

    // List of static animal questions corresponding to our high-quality generated images
    val questions = listOf(
        AnimalQuestion(
            id = 1,
            drawableResId = R.drawable.img_lion_1784566064503,
            correctName = "LION",
            options = listOf("LION", "CAT", "BEAR"),
            emoji = "🦁",
            soundLabel = "ROAR!",
            funFact = "Lions are the brave kings of the jungle and have big fluffy hair called a mane! Roar!"
        ),
        AnimalQuestion(
            id = 2,
            drawableResId = R.drawable.img_elephant_1784566075247,
            correctName = "ELEPHANT",
            options = listOf("ELEPHANT", "MOUSE", "DOG"),
            emoji = "🐘",
            soundLabel = "TOOT-TOOT!",
            funFact = "Elephants are the biggest land animals and use their long trunks to spray water!"
        ),
        AnimalQuestion(
            id = 3,
            drawableResId = R.drawable.img_monkey_1784566084654,
            correctName = "MONKEY",
            options = listOf("MONKEY", "BIRD", "FROG"),
            emoji = "🐒",
            soundLabel = "OO-OO AH-AH!",
            funFact = "Monkeys are super silly and love swinging from trees and eating tasty yellow bananas!"
        ),
        AnimalQuestion(
            id = 4,
            drawableResId = R.drawable.img_panda_1784566096893,
            correctName = "PANDA",
            options = listOf("PANDA", "RABBIT", "SHEEP"),
            emoji = "🐼",
            soundLabel = "CHUNCH-CHUNCH!",
            funFact = "Pandas are cute black-and-white bears who love snacking on sweet green bamboo!"
        )
    )

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex = _currentIndex.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score = _score.asStateFlow()

    private val _starsEarned = MutableStateFlow(0)
    val starsEarned = _starsEarned.asStateFlow()

    private val _roundPerformances = MutableStateFlow<List<RoundPerformance>>(emptyList())
    val roundPerformances = _roundPerformances.asStateFlow()

    // Shuffled options for the current question
    private val _shuffledOptions = MutableStateFlow<List<String>>(emptyList())
    val shuffledOptions = _shuffledOptions.asStateFlow()

    // Answer evaluation
    private val _selectedOption = MutableStateFlow<String?>(null)
    val selectedOption = _selectedOption.asStateFlow()

    private val _isCorrect = MutableStateFlow<Boolean?>(null)
    val isCorrect = _isCorrect.asStateFlow()

    // Wrong options guessed for current question
    private val _wrongGuesses = MutableStateFlow<Set<String>>(emptySet())
    val wrongGuesses = _wrongGuesses.asStateFlow()

    // Has the current question been answered correctly?
    private val _currentQuestionDone = MutableStateFlow(false)
    val currentQuestionDone = _currentQuestionDone.asStateFlow()

    // Did the pupil make a mistake on the current question? (For score calculation)
    private var madeMistakeOnCurrent = false

    fun startGame() {
        _currentIndex.value = 0
        _score.value = 0
        _starsEarned.value = 0
        _roundPerformances.value = emptyList()
        _gameState.value = GameState.PLAYING
        loadQuestion(0)
    }

    private fun loadQuestion(index: Int) {
        if (index < questions.size) {
            val question = questions[index]
            _shuffledOptions.value = question.options.shuffled()
            _selectedOption.value = null
            _isCorrect.value = null
            _wrongGuesses.value = emptySet()
            _currentQuestionDone.value = false
            madeMistakeOnCurrent = false
        }
    }

    fun selectOption(option: String) {
        if (_currentQuestionDone.value) return // Already answered correctly

        _selectedOption.value = option
        val currentQuestion = questions[_currentIndex.value]

        if (option == currentQuestion.correctName) {
            _isCorrect.value = true
            _currentQuestionDone.value = true
            
            // Calculate star award: if they answered without mistakes, they get full points
            val wasFirstTimeCorrect = !madeMistakeOnCurrent
            if (wasFirstTimeCorrect) {
                _score.value += 1
            }
            _starsEarned.value += 1

            // Record round performance
            val performance = RoundPerformance(
                animalName = currentQuestion.correctName,
                emoji = currentQuestion.emoji,
                wasFirstTimeCorrect = wasFirstTimeCorrect,
                incorrectAttempts = _wrongGuesses.value.size
            )
            _roundPerformances.value = _roundPerformances.value + performance

            // Play correct sound effect
            viewModelScope.launch {
                SoundManager.playSuccessSound()
            }
        } else {
            _isCorrect.value = false
            madeMistakeOnCurrent = true
            _wrongGuesses.value = _wrongGuesses.value + option

            // Play failure buzzer sound effect
            viewModelScope.launch {
                SoundManager.playFailureSound()
            }
        }
    }

    fun nextQuestion() {
        val nextIndex = _currentIndex.value + 1
        if (nextIndex < questions.size) {
            _currentIndex.value = nextIndex
            loadQuestion(nextIndex)
        } else {
            finishGame()
        }
    }

    private fun finishGame() {
        _gameState.value = GameState.COMPLETED
        val earnedStars = _starsEarned.value
        val totalQ = questions.size

        // Insert results to DB
        viewModelScope.launch {
            val result = QuizResult(
                score = _score.value,
                totalQuestions = totalQ,
                starsEarned = earnedStars
            )
            repository.insertResult(result)
        }
    }

    fun showHistory() {
        _gameState.value = GameState.HISTORY
    }

    fun showWelcomeScreen() {
        _gameState.value = GameState.WELCOME
    }

    fun showStartScreen() {
        _gameState.value = GameState.START
    }

    fun savePupilName(name: String) {
        _pupilName.value = name
        sharedPrefs.edit().putString("pupil_name", name).apply()
        _gameState.value = GameState.START
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}

class QuizViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuizViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return QuizViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
