package com.sphereshift.game.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sphereshift.game.services.LeaderboardEntry
import com.sphereshift.game.services.ScoreService
import com.sphereshift.game.services.WeeklyScore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    private val scoreService: ScoreService
) : ViewModel() {

    private val _leaderboardState = MutableStateFlow(LeaderboardState())
    val leaderboardState: StateFlow<LeaderboardState> = _leaderboardState.asStateFlow()

    private val _allTimeLeaderboard = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val allTimeLeaderboard: StateFlow<List<LeaderboardEntry>> = _allTimeLeaderboard.asStateFlow()

    private val _weeklyLeaderboard = MutableStateFlow<List<WeeklyScore>>(emptyList())
    val weeklyLeaderboard: StateFlow<List<WeeklyScore>> = _weeklyLeaderboard.asStateFlow()

    init {
        loadLeaderboards()
    }

    fun loadLeaderboards() {
        _leaderboardState.value = _leaderboardState.value.copy(isLoading = true)
        
        viewModelScope.launch {
            try {
                scoreService.leaderboard.collect { leaderboard ->
                    _allTimeLeaderboard.value = leaderboard
                }
            } catch (e: Exception) {
                _leaderboardState.value = _leaderboardState.value.copy(
                    error = "Failed to load all-time leaderboard: ${e.message}"
                )
            }
        }

        viewModelScope.launch {
            try {
                scoreService.weeklyScores.collect { weeklyScores ->
                    _weeklyLeaderboard.value = weeklyScores
                    _leaderboardState.value = _leaderboardState.value.copy(isLoading = false)
                }
            } catch (e: Exception) {
                _leaderboardState.value = _leaderboardState.value.copy(
                    error = "Failed to load weekly leaderboard: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    fun switchToAllTime() {
        _leaderboardState.value = _leaderboardState.value.copy(
            selectedTab = LeaderboardTab.ALL_TIME
        )
    }

    fun switchToWeekly() {
        _leaderboardState.value = _leaderboardState.value.copy(
            selectedTab = LeaderboardTab.WEEKLY
        )
    }

    fun getPlayerRank(playerName: String): Int? {
        return when (_leaderboardState.value.selectedTab) {
            LeaderboardTab.ALL_TIME -> {
                _allTimeLeaderboard.value.indexOfFirst { it.playerName == playerName }
                    .let { if (it >= 0) it + 1 else null }
            }
            LeaderboardTab.WEEKLY -> {
                _weeklyLeaderboard.value.indexOfFirst { it.playerName == playerName }
                    .let { if (it >= 0) it + 1 else null }
            }
        }
    }

    fun getPlayerBestScore(playerName: String): Int? {
        return when (_leaderboardState.value.selectedTab) {
            LeaderboardTab.ALL_TIME -> {
                _allTimeLeaderboard.value.filter { it.playerName == playerName }
                    .maxByOrNull { it.score }?.score
            }
            LeaderboardTab.WEEKLY -> {
                _weeklyLeaderboard.value.filter { it.playerName == playerName }
                    .maxByOrNull { it.score }?.score
            }
        }
    }

    fun refreshLeaderboards() {
        loadLeaderboards()
    }

    fun clearError() {
        _leaderboardState.value = _leaderboardState.value.copy(error = null)
    }

    fun submitScore(playerName: String, score: Int, level: Int, gemsCollected: Int) {
        viewModelScope.launch {
            try {
                scoreService.submitScore(playerName, score, level, gemsCollected)
                // Refresh leaderboards after submitting
                loadLeaderboards()
            } catch (e: Exception) {
                _leaderboardState.value = _leaderboardState.value.copy(
                    error = "Failed to submit score: ${e.message}"
                )
            }
        }
    }

    fun formatTimestamp(timestamp: Long): String {
        val date = java.util.Date(timestamp)
        val formatter = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
        return formatter.format(date)
    }

    fun formatDuration(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val duration = now - timestamp
        
        return when {
            duration < 60_000 -> "Just now"
            duration < 3600_000 -> "${duration / 60_000}m ago"
            duration < 86400_000 -> "${duration / 3600_000}h ago"
            duration < 2592000_000 -> "${duration / 86400_000}d ago"
            else -> formatTimestamp(timestamp)
        }
    }
}

data class LeaderboardState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedTab: LeaderboardTab = LeaderboardTab.ALL_TIME
)

enum class LeaderboardTab {
    ALL_TIME,
    WEEKLY
}
