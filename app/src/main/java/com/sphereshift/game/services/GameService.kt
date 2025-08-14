package com.sphereshift.game.services

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sphereshift.game.models.Gem
import com.sphereshift.game.models.Obstacle
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "game_preferences")

@Singleton
class GameService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val CURRENT_LEVEL = intPreferencesKey("current_level")
        private val HIGH_SCORE = intPreferencesKey("high_score")
        private val TOTAL_GEMS_COLLECTED = intPreferencesKey("total_gems_collected")
        private val PLAYER_NAME = stringPreferencesKey("player_name")
        private val GAME_COMPLETED_TUTORIAL = stringPreferencesKey("completed_tutorial")
    }

    val currentLevel: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[CURRENT_LEVEL] ?: 1
    }

    val highScore: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[HIGH_SCORE] ?: 0
    }

    val totalGemsCollected: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[TOTAL_GEMS_COLLECTED] ?: 0
    }

    val playerName: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PLAYER_NAME] ?: "Player"
    }

    val hasCompletedTutorial: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[GAME_COMPLETED_TUTORIAL] == "true"
    }

    suspend fun saveCurrentLevel(level: Int) {
        context.dataStore.edit { preferences ->
            preferences[CURRENT_LEVEL] = level
        }
    }

    suspend fun saveHighScore(score: Int) {
        context.dataStore.edit { preferences ->
            val currentHighScore = preferences[HIGH_SCORE] ?: 0
            if (score > currentHighScore) {
                preferences[HIGH_SCORE] = score
            }
        }
    }

    suspend fun saveGemsCollected(gems: Int) {
        context.dataStore.edit { preferences ->
            val currentTotal = preferences[TOTAL_GEMS_COLLECTED] ?: 0
            preferences[TOTAL_GEMS_COLLECTED] = currentTotal + gems
        }
    }

    suspend fun savePlayerName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[PLAYER_NAME] = name
        }
    }

    suspend fun completeTutorial() {
        context.dataStore.edit { preferences ->
            preferences[GAME_COMPLETED_TUTORIAL] = "true"
        }
    }

    suspend fun resetGameData() {
        context.dataStore.edit { preferences ->
            preferences[CURRENT_LEVEL] = 1
            preferences[TOTAL_GEMS_COLLECTED] = 0
        }
    }

    fun generateLevel(level: Int, screenWidth: Float, screenHeight: Float): LevelData {
        val difficulty = (level - 1) / 5 + 1 // Increases every 5 levels
        val gemCount = 5 + (level * 2).coerceAtMost(15)
        val obstacleCount = 2 + level.coerceAtMost(8)

        val gems = mutableListOf<Gem>()
        val obstacles = mutableListOf<Obstacle>()

        // Generate gems
        repeat(gemCount) {
            val position = generateSafePosition(screenWidth, screenHeight, gems + obstacles)
            gems.add(Gem.generateRandomGem(position, difficulty))
        }

        // Generate obstacles
        repeat(obstacleCount) {
            val position = generateSafePosition(screenWidth, screenHeight, gems + obstacles)
            obstacles.add(Obstacle.generateRandomObstacle(position, difficulty))
        }

        return LevelData(
            level = level,
            gems = gems,
            obstacles = obstacles,
            timeLimit = 60f + (level * 5f), // More time for higher levels
            targetScore = level * 100
        )
    }

    private fun generateSafePosition(
        screenWidth: Float,
        screenHeight: Float,
        existingItems: List<Any>
    ): androidx.compose.ui.geometry.Offset {
        var attempts = 0
        while (attempts < 20) {
            val x = (100f..(screenWidth - 100f)).random()
            val y = (150f..(screenHeight - 150f)).random()
            val position = androidx.compose.ui.geometry.Offset(x, y)
            
            var isSafe = true
            existingItems.forEach { item ->
                when (item) {
                    is Gem -> {
                        val distance = kotlin.math.sqrt(
                            (position.x - item.position.x).let { it * it } +
                            (position.y - item.position.y).let { it * it }
                        )
                        if (distance < 80f) isSafe = false
                    }
                    is Obstacle -> {
                        val distance = kotlin.math.sqrt(
                            (position.x - item.position.x).let { it * it } +
                            (position.y - item.position.y).let { it * it }
                        )
                        if (distance < 100f) isSafe = false
                    }
                }
            }
            
            if (isSafe) return position
            attempts++
        }
        
        // Fallback to center if no safe position found
        return androidx.compose.ui.geometry.Offset(screenWidth / 2f, screenHeight / 2f)
    }
}

data class LevelData(
    val level: Int,
    val gems: List<Gem>,
    val obstacles: List<Obstacle>,
    val timeLimit: Float,
    val targetScore: Int
)
