package com.sphereshift.game.services

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScoreService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val LEADERBOARD_DATA = stringPreferencesKey("leaderboard_data")
        private val WEEKLY_SCORES = stringPreferencesKey("weekly_scores")
    }

    val leaderboard: Flow<List<LeaderboardEntry>> = context.dataStore.data.map { preferences ->
        try {
            val jsonString = preferences[LEADERBOARD_DATA] ?: "[]"
            parseLeaderboardEntries(jsonString)
                .sortedByDescending { it.score }
                .take(50) // Top 50 players
        } catch (e: Exception) {
            emptyList()
        }
    }

    val weeklyScores: Flow<List<WeeklyScore>> = context.dataStore.data.map { preferences ->
        try {
            val jsonString = preferences[WEEKLY_SCORES] ?: "[]"
            parseWeeklyScores(jsonString)
                .sortedByDescending { it.score }
                .take(20) // Top 20 weekly scores
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun submitScore(playerName: String, score: Int, level: Int, gemsCollected: Int) {
        val newEntry = LeaderboardEntry(
            playerName = playerName,
            score = score,
            level = level,
            gemsCollected = gemsCollected,
            timestamp = System.currentTimeMillis()
        )

        context.dataStore.edit { preferences ->
            try {
                val currentJsonString = preferences[LEADERBOARD_DATA] ?: "[]"
                val currentLeaderboard = parseLeaderboardEntries(currentJsonString).toMutableList()
                
                // Add new entry
                currentLeaderboard.add(newEntry)
                
                // Keep only top 100 entries to prevent data bloat
                val updatedLeaderboard = currentLeaderboard
                    .sortedByDescending { it.score }
                    .take(100)
                
                preferences[LEADERBOARD_DATA] = encodeLeaderboardEntries(updatedLeaderboard)
            } catch (e: Exception) {
                // If there's an error, start fresh with just this entry
                preferences[LEADERBOARD_DATA] = encodeLeaderboardEntries(listOf(newEntry))
            }
        }

        // Also add to weekly scores
        submitWeeklyScore(playerName, score, level)
    }

    suspend fun submitWeeklyScore(playerName: String, score: Int, level: Int) {
        val currentWeek = getCurrentWeek()
        val newWeeklyScore = WeeklyScore(
            playerName = playerName,
            score = score,
            level = level,
            week = currentWeek,
            timestamp = System.currentTimeMillis()
        )

        context.dataStore.edit { preferences ->
            try {
                val currentJsonString = preferences[WEEKLY_SCORES] ?: "[]"
                val currentWeeklyScores = parseWeeklyScores(currentJsonString).toMutableList()
                
                // Remove scores from previous weeks to keep only current week
                val filteredScores = currentWeeklyScores.filter { it.week == currentWeek }.toMutableList()
                
                // Add new score
                filteredScores.add(newWeeklyScore)
                
                // Keep only top 50 weekly scores
                val updatedWeeklyScores = filteredScores
                    .sortedByDescending { it.score }
                    .take(50)
                
                preferences[WEEKLY_SCORES] = encodeWeeklyScores(updatedWeeklyScores)
            } catch (e: Exception) {
                // If there's an error, start fresh with just this entry
                preferences[WEEKLY_SCORES] = encodeWeeklyScores(listOf(newWeeklyScore))
            }
        }
    }

    suspend fun getPlayerRank(playerName: String): Int? {
        return try {
            val preferences = context.dataStore.data.map { it }.first()
            val jsonString = preferences[LEADERBOARD_DATA] ?: "[]"
            val leaderboard = parseLeaderboardEntries(jsonString)
                .sortedByDescending { it.score }
            
            leaderboard.indexOfFirst { it.playerName == playerName }.let { index ->
                if (index >= 0) index + 1 else null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getPlayerBestScore(playerName: String): Int? {
        return try {
            val preferences = context.dataStore.data.map { it }.first()
            val jsonString = preferences[LEADERBOARD_DATA] ?: "[]"
            val leaderboard = parseLeaderboardEntries(jsonString)
            
            leaderboard.filter { it.playerName == playerName }
                .maxByOrNull { it.score }?.score
        } catch (e: Exception) {
            null
        }
    }

    private fun getCurrentWeek(): String {
        val calendar = java.util.Calendar.getInstance()
        val year = calendar.get(java.util.Calendar.YEAR)
        val week = calendar.get(java.util.Calendar.WEEK_OF_YEAR)
        return "$year-W$week"
    }

    suspend fun clearOldWeeklyScores() {
        val currentWeek = getCurrentWeek()
        
        context.dataStore.edit { preferences ->
            try {
                val currentJsonString = preferences[WEEKLY_SCORES] ?: "[]"
                val currentWeeklyScores = parseWeeklyScores(currentJsonString)
                
                // Keep only current week scores
                val filteredScores = currentWeeklyScores.filter { it.week == currentWeek }
                
                preferences[WEEKLY_SCORES] = encodeWeeklyScores(filteredScores)
            } catch (e: Exception) {
                preferences[WEEKLY_SCORES] = "[]"
            }
        }
    }

    private fun parseLeaderboardEntries(jsonString: String): List<LeaderboardEntry> {
        try {
            val jsonArray = JSONArray(jsonString)
            val entries = mutableListOf<LeaderboardEntry>()
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                entries.add(
                    LeaderboardEntry(
                        playerName = jsonObject.getString("playerName"),
                        score = jsonObject.getInt("score"),
                        level = jsonObject.getInt("level"),
                        gemsCollected = jsonObject.getInt("gemsCollected"),
                        timestamp = jsonObject.getLong("timestamp")
                    )
                )
            }
            return entries
        } catch (e: Exception) {
            return emptyList()
        }
    }

    private fun encodeLeaderboardEntries(entries: List<LeaderboardEntry>): String {
        return try {
            val jsonArray = JSONArray()
            entries.forEach { entry ->
                val jsonObject = JSONObject().apply {
                    put("playerName", entry.playerName)
                    put("score", entry.score)
                    put("level", entry.level)
                    put("gemsCollected", entry.gemsCollected)
                    put("timestamp", entry.timestamp)
                }
                jsonArray.put(jsonObject)
            }
            jsonArray.toString()
        } catch (e: Exception) {
            "[]"
        }
    }

    private fun parseWeeklyScores(jsonString: String): List<WeeklyScore> {
        try {
            val jsonArray = JSONArray(jsonString)
            val scores = mutableListOf<WeeklyScore>()
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                scores.add(
                    WeeklyScore(
                        playerName = jsonObject.getString("playerName"),
                        score = jsonObject.getInt("score"),
                        level = jsonObject.getInt("level"),
                        week = jsonObject.getString("week"),
                        timestamp = jsonObject.getLong("timestamp")
                    )
                )
            }
            return scores
        } catch (e: Exception) {
            return emptyList()
        }
    }

    private fun encodeWeeklyScores(scores: List<WeeklyScore>): String {
        return try {
            val jsonArray = JSONArray()
            scores.forEach { score ->
                val jsonObject = JSONObject().apply {
                    put("playerName", score.playerName)
                    put("score", score.score)
                    put("level", score.level)
                    put("week", score.week)
                    put("timestamp", score.timestamp)
                }
                jsonArray.put(jsonObject)
            }
            jsonArray.toString()
        } catch (e: Exception) {
            "[]"
        }
    }
}

data class LeaderboardEntry(
    val playerName: String,
    val score: Int,
    val level: Int,
    val gemsCollected: Int,
    val timestamp: Long
)

data class WeeklyScore(
    val playerName: String,
    val score: Int,
    val level: Int,
    val week: String,
    val timestamp: Long
)
