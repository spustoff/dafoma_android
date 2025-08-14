package com.sphereshift.game.views

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sphereshift.game.services.GameService
import com.sphereshift.game.ui.theme.AccentOrange
import com.sphereshift.game.ui.theme.BackgroundDark
import com.sphereshift.game.ui.theme.PrimaryGreen
import com.sphereshift.game.ui.theme.PrimaryRed
import kotlinx.coroutines.delay

@Composable
fun ContentView(
    onNavigateToGame: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    gameService: GameService = hiltViewModel<MainMenuViewModel>().gameService
) {
    var hasCompletedTutorial by remember { mutableStateOf(false) }
    var currentLevel by remember { mutableStateOf(1) }
    var highScore by remember { mutableStateOf(0) }
    var animationPhase by remember { mutableStateOf(0f) }

    // Collect flows
    LaunchedEffect(Unit) {
        gameService.hasCompletedTutorial.collect { completed ->
            hasCompletedTutorial = completed
        }
    }

    LaunchedEffect(Unit) {
        gameService.currentLevel.collect { level ->
            currentLevel = level
        }
    }

    LaunchedEffect(Unit) {
        gameService.highScore.collect { score ->
            highScore = score
        }
    }

    // Animation loop
    LaunchedEffect(Unit) {
        while (true) {
            animationPhase += 0.02f
            delay(50)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                
                // Game title with animation
                AnimatedTitle(animationPhase = animationPhase)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Navigate • Collect • Survive",
                    color = PrimaryGreen.copy(alpha = 0.8f),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            }

            // Center animated sphere
            AnimatedSphereDemo(animationPhase = animationPhase)

            // Stats and buttons section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Player stats
                if (hasCompletedTutorial) {
                    PlayerStats(
                        currentLevel = currentLevel,
                        highScore = highScore
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Action buttons
                MenuButtons(
                    hasCompletedTutorial = hasCompletedTutorial,
                    onNavigateToGame = onNavigateToGame,
                    onNavigateToLeaderboard = onNavigateToLeaderboard,
                    onNavigateToOnboarding = onNavigateToOnboarding
                )
            }
        }

        // Version info
        Text(
            text = "v1.0",
            color = PrimaryGreen.copy(alpha = 0.5f),
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

@Composable
fun AnimatedTitle(animationPhase: Float) {
    val titleAnimation by animateFloatAsState(
        targetValue = 1f + 0.1f * kotlin.math.sin(animationPhase).toFloat(),
        animationSpec = tween(1000),
        label = "title_animation"
    )

    Text(
        text = "SphereShift",
        color = PrimaryGreen,
        fontSize = (48 * titleAnimation).sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.alpha(titleAnimation)
    )
}

@Composable
fun AnimatedSphereDemo(animationPhase: Float) {
    val sphereSize = 120.dp
    
    Box(
        modifier = Modifier.size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier.size(sphereSize)
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = 40f
            val pulseRadius = baseRadius + 10f * kotlin.math.sin(animationPhase * 2f).toFloat()
            
            // Outer glow effect
            drawCircle(
                color = PrimaryGreen.copy(alpha = 0.2f),
                radius = pulseRadius + 20f,
                center = center
            )
            
            // Main sphere
            drawCircle(
                color = PrimaryGreen,
                radius = pulseRadius,
                center = center
            )
            
            // Inner highlight
            drawCircle(
                color = PrimaryGreen.copy(alpha = 0.6f),
                radius = pulseRadius * 0.6f,
                center = center - Offset(10f, 10f)
            )
        }

        // Floating gems around the sphere
        FloatingGems(animationPhase = animationPhase)
    }
}

@Composable
fun FloatingGems(animationPhase: Float) {
    val gemPositions = listOf(
        Pair(0f, AccentOrange),
        Pair(120f, PrimaryRed),
        Pair(240f, PrimaryGreen)
    )

    gemPositions.forEach { (baseAngle, color) ->
        val angle = baseAngle + animationPhase * 30f // Degrees
        val radius = 80f
        val radians = Math.toRadians(angle.toDouble())
        
        val x = (radius * kotlin.math.cos(radians)).toFloat()
        val y = (radius * kotlin.math.sin(radians)).toFloat()
        
        Canvas(
            modifier = Modifier
                .offset(x = x.dp, y = y.dp)
                .size(16.dp)
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val gemRadius = 6f + 2f * kotlin.math.sin(animationPhase * 3f).toFloat()
            
            drawCircle(
                color = color,
                radius = gemRadius,
                center = center
            )
        }
    }
}

@Composable
fun PlayerStats(
    currentLevel: Int,
    highScore: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = BackgroundDark.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                label = "Current Level",
                value = currentLevel.toString(),
                color = PrimaryGreen
            )
            
            StatItem(
                label = "High Score",
                value = highScore.toString(),
                color = AccentOrange
            )
        }
    }
}

@Composable
fun StatItem(
    label: String,
    value: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = color,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = PrimaryGreen.copy(alpha = 0.8f),
            fontSize = 12.sp
        )
    }
}

@Composable
fun MenuButtons(
    hasCompletedTutorial: Boolean,
    onNavigateToGame: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToOnboarding: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Main play button
        Button(
            onClick = if (hasCompletedTutorial) onNavigateToGame else onNavigateToOnboarding,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            shape = RoundedCornerShape(25.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = if (hasCompletedTutorial) "Play Game" else "Start Tutorial",
                color = BackgroundDark,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Secondary buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onNavigateToLeaderboard,
                colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(
                    text = "Leaderboard",
                    color = BackgroundDark,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (hasCompletedTutorial) {
                Button(
                    onClick = onNavigateToOnboarding,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        text = "Tutorial",
                        color = BackgroundDark,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// Helper ViewModel for main menu
@dagger.hilt.android.lifecycle.HiltViewModel
class MainMenuViewModel @javax.inject.Inject constructor(
    val gameService: GameService
) : androidx.lifecycle.ViewModel()
