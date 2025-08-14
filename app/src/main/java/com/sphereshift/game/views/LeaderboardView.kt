package com.sphereshift.game.views

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sphereshift.game.services.LeaderboardEntry
import com.sphereshift.game.services.WeeklyScore
import com.sphereshift.game.ui.theme.AccentOrange
import com.sphereshift.game.ui.theme.BackgroundDark
import com.sphereshift.game.ui.theme.PrimaryGreen
import com.sphereshift.game.ui.theme.PrimaryRed
import com.sphereshift.game.viewmodels.LeaderboardTab
import com.sphereshift.game.viewmodels.LeaderboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardView(
    onNavigateBack: () -> Unit,
    viewModel: LeaderboardViewModel = hiltViewModel()
) {
    val leaderboardState by viewModel.leaderboardState.collectAsState()
    val allTimeLeaderboard by viewModel.allTimeLeaderboard.collectAsState()
    val weeklyLeaderboard by viewModel.weeklyLeaderboard.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Text("←", color = PrimaryGreen, fontSize = 24.sp)
            }
            
            Text(
                text = "Leaderboard",
                color = PrimaryGreen,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            
            IconButton(onClick = { viewModel.refreshLeaderboards() }) {
                Text("⟲", color = PrimaryGreen, fontSize = 20.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tab selector
        TabSelector(
            selectedTab = leaderboardState.selectedTab,
            onTabSelected = { tab ->
                when (tab) {
                    LeaderboardTab.ALL_TIME -> viewModel.switchToAllTime()
                    LeaderboardTab.WEEKLY -> viewModel.switchToWeekly()
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Error display
        leaderboardState.error?.let { error ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryRed.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = error,
                        color = PrimaryRed,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { viewModel.clearError() }) {
                        Text("Dismiss", color = PrimaryRed)
                    }
                }
            }
        }

        // Loading indicator
        if (leaderboardState.isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryGreen)
            }
        } else {
            // Leaderboard content
            when (leaderboardState.selectedTab) {
                LeaderboardTab.ALL_TIME -> {
                    AllTimeLeaderboard(
                        entries = allTimeLeaderboard,
                        viewModel = viewModel
                    )
                }
                LeaderboardTab.WEEKLY -> {
                    WeeklyLeaderboard(
                        entries = weeklyLeaderboard,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun TabSelector(
    selectedTab: LeaderboardTab,
    onTabSelected: (LeaderboardTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(25.dp))
            .background(PrimaryGreen.copy(alpha = 0.2f))
            .padding(4.dp)
    ) {
        TabButton(
            text = "All Time",
            isSelected = selectedTab == LeaderboardTab.ALL_TIME,
            onClick = { onTabSelected(LeaderboardTab.ALL_TIME) },
            modifier = Modifier.weight(1f)
        )
        TabButton(
            text = "Weekly",
            isSelected = selectedTab == LeaderboardTab.WEEKLY,
            onClick = { onTabSelected(LeaderboardTab.WEEKLY) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .padding(2.dp)
            .animateContentSize(),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) PrimaryGreen else androidx.compose.ui.graphics.Color.Transparent
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (isSelected) 4.dp else 0.dp
        )
    ) {
        Text(
            text = text,
            color = if (isSelected) BackgroundDark else PrimaryGreen,
            fontSize = 16.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun AllTimeLeaderboard(
    entries: List<LeaderboardEntry>,
    viewModel: LeaderboardViewModel
) {
    if (entries.isEmpty()) {
        EmptyLeaderboardMessage("No scores yet. Be the first to play!")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(entries) { index, entry ->
                AllTimeLeaderboardItem(
                    rank = index + 1,
                    entry = entry,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun WeeklyLeaderboard(
    entries: List<WeeklyScore>,
    viewModel: LeaderboardViewModel
) {
    if (entries.isEmpty()) {
        EmptyLeaderboardMessage("No scores this week. Start playing!")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(entries) { index, entry ->
                WeeklyLeaderboardItem(
                    rank = index + 1,
                    entry = entry,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun AllTimeLeaderboardItem(
    rank: Int,
    entry: LeaderboardEntry,
    viewModel: LeaderboardViewModel
) {
    val rankColor = when (rank) {
                    1 -> androidx.compose.ui.graphics.Color(0xFFFFD700) // Gold
            2 -> androidx.compose.ui.graphics.Color(0xFFC0C0C0) // Silver
            3 -> androidx.compose.ui.graphics.Color(0xFFCD7F32) // Bronze
        else -> PrimaryGreen
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = if (rank <= 3) rankColor.copy(alpha = 0.1f) else BackgroundDark.copy(alpha = 0.3f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank and name
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (rank) {
                        1 -> "🥇"
                        2 -> "🥈"
                        3 -> "🥉"
                        else -> "#$rank"
                    },
                    color = rankColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(40.dp)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column {
                    Text(
                        text = entry.playerName,
                        color = PrimaryGreen,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = viewModel.formatTimestamp(entry.timestamp),
                        color = PrimaryGreen.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }
            
            // Score and stats
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "${entry.score}",
                    color = AccentOrange,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Level ${entry.level}",
                    color = PrimaryGreen.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
                Text(
                    text = "${entry.gemsCollected} gems",
                    color = AccentOrange.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun WeeklyLeaderboardItem(
    rank: Int,
    entry: WeeklyScore,
    viewModel: LeaderboardViewModel
) {
    val rankColor = when (rank) {
                    1 -> androidx.compose.ui.graphics.Color(0xFFFFD700) // Gold
            2 -> androidx.compose.ui.graphics.Color(0xFFC0C0C0) // Silver
            3 -> androidx.compose.ui.graphics.Color(0xFFCD7F32) // Bronze
        else -> PrimaryGreen
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = if (rank <= 3) rankColor.copy(alpha = 0.1f) else BackgroundDark.copy(alpha = 0.3f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank and name
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (rank) {
                        1 -> "🥇"
                        2 -> "🥈"
                        3 -> "🥉"
                        else -> "#$rank"
                    },
                    color = rankColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(40.dp)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column {
                    Text(
                        text = entry.playerName,
                        color = PrimaryGreen,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = viewModel.formatDuration(entry.timestamp),
                        color = PrimaryGreen.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }
            
            // Score and stats
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "${entry.score}",
                    color = AccentOrange,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Level ${entry.level}",
                    color = PrimaryGreen.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun EmptyLeaderboardMessage(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "🏆",
            fontSize = 48.sp
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = message,
            color = PrimaryGreen,
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )
    }
}
