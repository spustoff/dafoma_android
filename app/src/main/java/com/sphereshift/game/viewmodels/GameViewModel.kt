package com.sphereshift.game.viewmodels

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sphereshift.game.models.Gem
import com.sphereshift.game.models.GemType
import com.sphereshift.game.models.Obstacle
import com.sphereshift.game.models.Sphere
import com.sphereshift.game.services.GameService
import com.sphereshift.game.services.LevelData
import com.sphereshift.game.services.ScoreService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val gameService: GameService,
    private val scoreService: ScoreService
) : ViewModel() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _sphere = MutableStateFlow(Sphere())
    val sphere: StateFlow<Sphere> = _sphere.asStateFlow()

    private val _gems = MutableStateFlow<List<Gem>>(emptyList())
    val gems: StateFlow<List<Gem>> = _gems.asStateFlow()

    private val _obstacles = MutableStateFlow<List<Obstacle>>(emptyList())
    val obstacles: StateFlow<List<Obstacle>> = _obstacles.asStateFlow()

    private var gameLoopJob: Job? = null
    private var screenWidth = 0f
    private var screenHeight = 0f

    fun initializeGame(width: Float, height: Float) {
        screenWidth = width
        screenHeight = height
        
        viewModelScope.launch {
            val currentLevel = gameService.currentLevel.first()
            loadLevel(currentLevel)
        }
    }

    fun startGame() {
        _gameState.value = _gameState.value.copy(
            isPlaying = true,
            isPaused = false
        )
        startGameLoop()
    }

    fun pauseGame() {
        _gameState.value = _gameState.value.copy(isPaused = true)
        gameLoopJob?.cancel()
    }

    fun resumeGame() {
        _gameState.value = _gameState.value.copy(isPaused = false)
        startGameLoop()
    }

    fun endGame() {
        gameLoopJob?.cancel()
        _gameState.value = _gameState.value.copy(
            isPlaying = false,
            isGameOver = true
        )
        
        viewModelScope.launch {
            val playerName = gameService.playerName.first()
            scoreService.submitScore(
                playerName = playerName,
                score = _gameState.value.score,
                level = _gameState.value.level,
                gemsCollected = _gameState.value.gemsCollected
            )
            gameService.saveHighScore(_gameState.value.score)
            gameService.saveGemsCollected(_gameState.value.gemsCollected)
        }
    }

    fun resetGame() {
        gameLoopJob?.cancel()
        _gameState.value = GameState()
        _sphere.value = Sphere(position = Offset(screenWidth / 2f, screenHeight / 2f))
        loadLevel(1)
    }

    fun nextLevel() {
        val nextLevel = _gameState.value.level + 1
        _gameState.value = _gameState.value.copy(
            level = nextLevel,
            timeRemaining = 60f + (nextLevel * 5f)
        )
        
        viewModelScope.launch {
            gameService.saveCurrentLevel(nextLevel)
        }
        
        loadLevel(nextLevel)
    }

    fun handleSwipeGesture(swipeVelocity: Offset) {
        if (!_gameState.value.isPlaying || _gameState.value.isPaused) return
        
        val force = Offset(
            x = swipeVelocity.x * Sphere.ACCELERATION / 1000f,
            y = swipeVelocity.y * Sphere.ACCELERATION / 1000f
        )
        
        _sphere.value = _sphere.value.applyForce(force)
    }

    fun activatePowerUp(gemType: GemType) {
        when (gemType) {
            GemType.POWER_UP -> {
                _sphere.value = _sphere.value.activateInvulnerability()
                _gameState.value = _gameState.value.copy(
                    score = _gameState.value.score + 25
                )
            }
            GemType.SCORE_MULTIPLIER -> {
                _gameState.value = _gameState.value.copy(
                    scoreMultiplier = 2f,
                    multiplierTimeLeft = 5f,
                    score = _gameState.value.score + 50
                )
            }
            else -> {
                _gameState.value = _gameState.value.copy(
                    score = _gameState.value.score + 10
                )
            }
        }
    }

    private fun loadLevel(level: Int) {
        val levelData = gameService.generateLevel(level, screenWidth, screenHeight)
        
        _gameState.value = _gameState.value.copy(
            level = level,
            timeRemaining = levelData.timeLimit,
            targetScore = levelData.targetScore
        )
        
        _gems.value = levelData.gems
        _obstacles.value = levelData.obstacles
        
        _sphere.value = Sphere(
            position = Offset(screenWidth / 2f, screenHeight - 100f)
        )
    }

    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            var lastTime = System.currentTimeMillis()
            
            while (_gameState.value.isPlaying && !_gameState.value.isPaused) {
                val currentTime = System.currentTimeMillis()
                val deltaTime = (currentTime - lastTime) / 1000f
                lastTime = currentTime
                
                updateGame(deltaTime)
                
                delay(16) // ~60 FPS
            }
        }
    }

    private fun updateGame(deltaTime: Float) {
        // Update sphere
        val boundaries = Pair(screenWidth, screenHeight)
        _sphere.value = _sphere.value.updatePosition(deltaTime, boundaries)
        
        // Update gems animation
        _gems.value = _gems.value.map { gem ->
            gem.updateAnimation(deltaTime)
        }
        
        // Update obstacles
        _obstacles.value = _obstacles.value.map { obstacle ->
            obstacle.update(deltaTime, boundaries)
        }
        
        // Check gem collisions
        _gems.value.forEach { gem ->
            if (gem.isCollidingWith(_sphere.value) && !gem.isCollected) {
                collectGem(gem)
            }
        }
        
        // Check obstacle collisions
        _obstacles.value.forEach { obstacle ->
            if (obstacle.isCollidingWith(_sphere.value) && !_sphere.value.isInvulnerable) {
                takeDamage()
            }
        }
        
        // Update game state timers
        updateTimers(deltaTime)
        
        // Check win/lose conditions
        checkGameConditions()
    }

    private fun collectGem(gem: Gem) {
        _gems.value = _gems.value.map { g ->
            if (g.id == gem.id) g.collect() else g
        }
        
        val scoreToAdd = (gem.scoreValue * _gameState.value.scoreMultiplier).toInt()
        _gameState.value = _gameState.value.copy(
            score = _gameState.value.score + scoreToAdd,
            gemsCollected = _gameState.value.gemsCollected + 1
        )
        
        activatePowerUp(gem.type)
    }

    private fun takeDamage() {
        _gameState.value = _gameState.value.copy(
            lives = _gameState.value.lives - 1
        )
        
        _sphere.value = _sphere.value.activateInvulnerability()
        
        if (_gameState.value.lives <= 0) {
            endGame()
        }
    }

    private fun updateTimers(deltaTime: Float) {
        val newTimeRemaining = (_gameState.value.timeRemaining - deltaTime).coerceAtLeast(0f)
        val newMultiplierTime = (_gameState.value.multiplierTimeLeft - deltaTime).coerceAtLeast(0f)
        
        _gameState.value = _gameState.value.copy(
            timeRemaining = newTimeRemaining,
            multiplierTimeLeft = newMultiplierTime,
            scoreMultiplier = if (newMultiplierTime > 0f) _gameState.value.scoreMultiplier else 1f
        )
    }

    private fun checkGameConditions() {
        val allGemsCollected = _gems.value.all { it.isCollected }
        val timeUp = _gameState.value.timeRemaining <= 0f
        
        when {
            timeUp && !allGemsCollected -> endGame()
            allGemsCollected -> {
                if (_gameState.value.score >= _gameState.value.targetScore) {
                    // Level completed successfully
                    _gameState.value = _gameState.value.copy(isLevelComplete = true)
                } else {
                    endGame()
                }
            }
        }
    }
}

data class GameState(
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val isLevelComplete: Boolean = false,
    val level: Int = 1,
    val score: Int = 0,
    val lives: Int = 3,
    val gemsCollected: Int = 0,
    val timeRemaining: Float = 60f,
    val targetScore: Int = 100,
    val scoreMultiplier: Float = 1f,
    val multiplierTimeLeft: Float = 0f
)
