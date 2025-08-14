package com.sphereshift.game.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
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
import javax.inject.Inject

@Composable
fun OnboardingView(
    onCompleteOnboarding: () -> Unit,
    gameService: GameService = hiltViewModel<OnboardingViewModel>().gameService
) {
    var currentStep by remember { mutableStateOf(0) }
    val totalSteps = 4

    LaunchedEffect(Unit) {
        // Auto-advance welcome screen
        if (currentStep == 0) {
            delay(3000)
            currentStep = 1
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(animationSpec = tween(500)),
            exit = fadeOut(animationSpec = tween(500))
        ) {
            when (currentStep) {
                0 -> WelcomeScreen()
                1 -> MovementTutorial(
                    onNext = { currentStep = 2 }
                )
                2 -> GemCollectionTutorial(
                    onNext = { currentStep = 3 }
                )
                3 -> ObstacleAvoidanceTutorial(
                    onNext = { currentStep = 4 }
                )
                4 -> ProfileSetupScreen(
                    onComplete = {
                        kotlinx.coroutines.runBlocking {
                            gameService.completeTutorial()
                        }
                        onCompleteOnboarding()
                    }
                )
            }
        }

        // Progress indicator
        if (currentStep > 0 && currentStep < totalSteps) {
            ProgressIndicator(
                currentStep = currentStep,
                totalSteps = totalSteps,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 32.dp)
            )
        }

        // Skip button
        if (currentStep > 0 && currentStep < totalSteps) {
            TextButton(
                onClick = { 
                    kotlinx.coroutines.runBlocking {
                        gameService.completeTutorial()
                    }
                    onCompleteOnboarding() 
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Skip",
                    color = AccentOrange,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
fun WelcomeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to",
            color = PrimaryGreen,
            fontSize = 24.sp,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "SphereShift",
            color = PrimaryGreen,
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Navigate your sphere through dynamic mazes, collect gems, and avoid obstacles in this unique puzzle-based adventure!",
            color = PrimaryGreen.copy(alpha = 0.8f),
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
        
        Spacer(modifier = Modifier.height(64.dp))
        
        // Animated sphere demo
        SphereAnimation()
    }
}

@Composable
fun MovementTutorial(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(64.dp))
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Movement Controls",
                color = PrimaryGreen,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Swipe in any direction to move your sphere",
                color = PrimaryGreen,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Tutorial canvas showing swipe gestures
            MovementDemo()
        }
        
        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            shape = RoundedCornerShape(25.dp),
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Text(
                text = "Got it!",
                color = BackgroundDark,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun GemCollectionTutorial(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(64.dp))
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Collect Gems",
                color = PrimaryGreen,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Different gems provide different bonuses:",
                color = PrimaryGreen,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Gem types demonstration
            GemTypesDemo()
        }
        
        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            shape = RoundedCornerShape(25.dp),
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Text(
                text = "Next",
                color = BackgroundDark,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ObstacleAvoidanceTutorial(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(64.dp))
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Avoid Obstacles",
                color = PrimaryGreen,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Watch out for moving obstacles and traps!",
                color = PrimaryGreen,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Obstacle types demonstration
            ObstacleTypesDemo()
        }
        
        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            shape = RoundedCornerShape(25.dp),
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Text(
                text = "Start Playing!",
                color = BackgroundDark,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ProfileSetupScreen(onComplete: () -> Unit) {
    var playerName by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Set Up Your Profile",
            color = PrimaryGreen,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = playerName,
            onValueChange = { playerName = it },
            label = { Text("Player Name", color = PrimaryGreen) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryGreen,
                unfocusedBorderColor = PrimaryGreen.copy(alpha = 0.6f),
                focusedTextColor = PrimaryGreen,
                unfocusedTextColor = PrimaryGreen
            ),
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onComplete,
                colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text(
                    text = "Continue as Guest",
                    color = BackgroundDark,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Button(
                onClick = onComplete,
                enabled = playerName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text(
                    text = "Create Profile",
                    color = BackgroundDark,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ProgressIndicator(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(totalSteps - 1) { index ->
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        if (index < currentStep) PrimaryGreen
                        else PrimaryGreen.copy(alpha = 0.3f)
                    )
            )
        }
    }
}

@Composable
fun SphereAnimation() {
    var animationPhase by remember { mutableStateOf(0f) }
    
    LaunchedEffect(Unit) {
        while (true) {
            animationPhase += 0.05f
            delay(50)
        }
    }
    
    Canvas(
        modifier = Modifier.size(100.dp)
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = 30f + 10f * kotlin.math.sin(animationPhase)
        
        drawCircle(
            color = PrimaryGreen,
            radius = radius,
            center = center
        )
    }
}

@Composable
fun MovementDemo() {
    Canvas(
        modifier = Modifier.size(200.dp)
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        
        // Draw sphere
        drawCircle(
            color = PrimaryGreen,
            radius = 20f,
            center = center
        )
        
        // Draw arrow indicators
        val arrowLength = 50f
        listOf(
            Offset(1f, 0f), // Right
            Offset(-1f, 0f), // Left
            Offset(0f, 1f), // Down
            Offset(0f, -1f)  // Up
        ).forEach { direction ->
            val start = center + direction * 30f
            val end = center + direction * (30f + arrowLength)
            
            drawLine(
                color = AccentOrange,
                start = start,
                end = end,
                strokeWidth = 4f
            )
        }
    }
}

@Composable
fun GemTypesDemo() {
    Column {
        listOf(
            Triple("Normal Gem", AccentOrange, "10 points"),
            Triple("Power-Up Gem", PrimaryRed, "25 points + Shield"),
            Triple("Multiplier Gem", PrimaryGreen, "50 points + 2x Score")
        ).forEach { (name, color, description) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(modifier = Modifier.size(24.dp)) {
                    drawCircle(
                        color = color,
                        radius = 12f,
                        center = Offset(size.width / 2f, size.height / 2f)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = name, color = PrimaryGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(text = description, color = PrimaryGreen.copy(alpha = 0.8f), fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun ObstacleTypesDemo() {
    Column {
        listOf(
            Triple("Static Obstacle", PrimaryRed, "Blocks your path"),
            Triple("Moving Obstacle", AccentOrange, "Moves in patterns"),
            Triple("Disappearing Obstacle", PrimaryGreen, "Appears and disappears")
        ).forEach { (name, color, description) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(modifier = Modifier.size(24.dp)) {
                    drawRect(
                        color = color,
                        size = androidx.compose.ui.geometry.Size(24f, 24f)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = name, color = PrimaryGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(text = description, color = PrimaryGreen.copy(alpha = 0.8f), fontSize = 14.sp)
                }
            }
        }
    }
}

// Helper ViewModel for onboarding
@dagger.hilt.android.lifecycle.HiltViewModel
class OnboardingViewModel @Inject constructor(
    val gameService: GameService
) : androidx.lifecycle.ViewModel()
