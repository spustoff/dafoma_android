package com.sphereshift.game.views

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sphereshift.game.models.Gem
import com.sphereshift.game.models.Obstacle
import com.sphereshift.game.models.Sphere
import com.sphereshift.game.ui.theme.AccentOrange
import com.sphereshift.game.ui.theme.BackgroundDark
import com.sphereshift.game.ui.theme.PrimaryGreen
import com.sphereshift.game.ui.theme.PrimaryRed
import com.sphereshift.game.viewmodels.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameView(
    onNavigateToMenu: () -> Unit,
    viewModel: GameViewModel = hiltViewModel()
) {
    val gameState by viewModel.gameState.collectAsState()
    val sphere by viewModel.sphere.collectAsState()
    val gems by viewModel.gems.collectAsState()
    val obstacles by viewModel.obstacles.collectAsState()

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    val screenWidth = with(density) { configuration.screenWidthDp.dp.toPx() }
    val screenHeight = with(density) { configuration.screenHeightDp.dp.toPx() }

    LaunchedEffect(screenWidth, screenHeight) {
        viewModel.initializeGame(screenWidth, screenHeight)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        // Game Area
        GameCanvas(
            modifier = Modifier.fillMaxSize(),
            sphere = sphere,
            gems = gems,
            obstacles = obstacles,
            onSwipe = { velocity -> viewModel.handleSwipeGesture(velocity) }
        )

        // Top UI
        TopGameUI(
            gameState = gameState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        // Game Controls
        if (!gameState.isPlaying && !gameState.isGameOver) {
            CenterButton(
                text = "Start Game",
                onClick = { viewModel.startGame() },
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if (gameState.isPaused) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CenterButton(
                    text = "Resume",
                    onClick = { viewModel.resumeGame() }
                )
                Spacer(modifier = Modifier.height(16.dp))
                CenterButton(
                    text = "Menu",
                    onClick = onNavigateToMenu,
                    backgroundColor = PrimaryRed
                )
            }
        }

        if (gameState.isGameOver) {
            GameOverDialog(
                score = gameState.score,
                level = gameState.level,
                gemsCollected = gameState.gemsCollected,
                onRestart = { viewModel.resetGame() },
                onMenu = onNavigateToMenu
            )
        }

        if (gameState.isLevelComplete) {
            LevelCompleteDialog(
                level = gameState.level,
                score = gameState.score,
                onNextLevel = { viewModel.nextLevel() },
                onMenu = onNavigateToMenu
            )
        }

        // Pause button
        if (gameState.isPlaying && !gameState.isPaused) {
            IconButton(
                onClick = { viewModel.pauseGame() },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Text("⏸", color = PrimaryGreen, fontSize = 24.sp)
            }
        }
    }
}

@Composable
fun GameCanvas(
    modifier: Modifier = Modifier,
    sphere: Sphere,
    gems: List<Gem>,
    obstacles: List<Obstacle>,
    onSwipe: (Offset) -> Unit
) {
    Canvas(
        modifier = modifier.pointerInput(Unit) {
            detectDragGestures(
                onDragEnd = {}
            ) { change, dragAmount ->
                onSwipe(dragAmount)
            }
        }
    ) {
        // Draw obstacles
        obstacles.forEach { obstacle ->
            if (obstacle.isActive) {
                drawObstacle(obstacle)
            }
        }

        // Draw gems
        gems.forEach { gem ->
            if (!gem.isCollected) {
                drawGem(gem)
            }
        }

        // Draw sphere
        drawSphere(sphere)
    }
}

fun DrawScope.drawSphere(sphere: Sphere) {
    val alpha = if (sphere.isInvulnerable) {
        0.5f + 0.5f * kotlin.math.sin(sphere.invulnerabilityTimeLeft * 10f).toFloat()
    } else 1f

    drawCircle(
        color = sphere.color.copy(alpha = alpha),
        radius = sphere.radius,
        center = sphere.position
    )

    // Draw speed boost effect
    if (sphere.speedBoostMultiplier > 1f) {
        drawCircle(
            color = AccentOrange.copy(alpha = 0.3f),
            radius = sphere.radius + 10f,
            center = sphere.position
        )
    }
}

fun DrawScope.drawGem(gem: Gem) {
    val animatedRadius = gem.radius * gem.pulseIntensity
    
    drawCircle(
        color = gem.color,
        radius = animatedRadius,
        center = gem.position
    )
    
    // Inner glow effect
    drawCircle(
        color = gem.color.copy(alpha = 0.3f),
        radius = animatedRadius + 5f,
        center = gem.position
    )
}

fun DrawScope.drawObstacle(obstacle: Obstacle) {
    val rect = androidx.compose.ui.geometry.Rect(
        offset = obstacle.position,
        size = androidx.compose.ui.geometry.Size(obstacle.size.x, obstacle.size.y)
    )
    
    drawRect(
        color = obstacle.color,
        topLeft = rect.topLeft,
        size = rect.size
    )
}

@Composable
fun TopGameUI(
    gameState: com.sphereshift.game.viewmodels.GameState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // Left side - Score and Level
        Column {
            Text(
                text = "Score: ${gameState.score}",
                color = PrimaryGreen,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Level: ${gameState.level}",
                color = PrimaryGreen,
                fontSize = 14.sp
            )
            if (gameState.scoreMultiplier > 1f) {
                Text(
                    text = "Multiplier: ${gameState.scoreMultiplier}x",
                    color = AccentOrange,
                    fontSize = 12.sp
                )
            }
        }

        // Right side - Lives and Time
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "Lives: ${"❤".repeat(gameState.lives)}",
                color = PrimaryRed,
                fontSize = 16.sp
            )
            Text(
                text = "Time: ${gameState.timeRemaining.toInt()}s",
                color = if (gameState.timeRemaining < 10f) PrimaryRed else PrimaryGreen,
                fontSize = 14.sp
            )
            Text(
                text = "Gems: ${gameState.gemsCollected}",
                color = AccentOrange,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun CenterButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = PrimaryGreen
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(25.dp)
    ) {
        Text(
            text = text,
            color = BackgroundDark,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GameOverDialog(
    score: Int,
    level: Int,
    gemsCollected: Int,
    onRestart: () -> Unit,
    onMenu: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark.copy(alpha = 0.9f))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Game Over",
            color = PrimaryRed,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = BackgroundDark.copy(alpha = 0.8f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Final Score: $score",
                    color = PrimaryGreen,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Level Reached: $level",
                    color = PrimaryGreen,
                    fontSize = 18.sp
                )
                Text(
                    text = "Gems Collected: $gemsCollected",
                    color = AccentOrange,
                    fontSize = 18.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CenterButton(
                text = "Play Again",
                onClick = onRestart
            )
            CenterButton(
                text = "Menu",
                onClick = onMenu,
                backgroundColor = PrimaryRed
            )
        }
    }
}

@Composable
fun LevelCompleteDialog(
    level: Int,
    score: Int,
    onNextLevel: () -> Unit,
    onMenu: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark.copy(alpha = 0.9f))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Level Complete!",
            color = PrimaryGreen,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Level $level cleared!",
            color = PrimaryGreen,
            fontSize = 20.sp
        )
        Text(
            text = "Score: $score",
            color = AccentOrange,
            fontSize = 18.sp
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CenterButton(
                text = "Next Level",
                onClick = onNextLevel
            )
            CenterButton(
                text = "Menu",
                onClick = onMenu,
                backgroundColor = PrimaryRed
            )
        }
    }
}
