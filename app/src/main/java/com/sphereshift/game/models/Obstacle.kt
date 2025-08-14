package com.sphereshift.game.models

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

data class Obstacle(
    val id: String = Random.nextInt().toString(),
    val position: Offset,
    val size: Offset,
    val type: ObstacleType = ObstacleType.STATIC,
    val movementPattern: MovementPattern = MovementPattern.NONE,
    val speed: Float = 50f,
    val phase: Float = 0f,
    val originalPosition: Offset = position,
    val isActive: Boolean = true
) {
    val color: Color
        get() = when (type) {
            ObstacleType.STATIC -> Color(0xFFe6053a)
            ObstacleType.MOVING -> Color(0xFFd17305)
            ObstacleType.ROTATING -> Color(0xFF28a809)
            ObstacleType.DISAPPEARING -> Color(0xFFe6053a).copy(alpha = if (isActive) 1f else 0.3f)
        }

    val bounds: Rect
        get() = Rect(
            offset = position,
            size = androidx.compose.ui.geometry.Size(size.x, size.y)
        )

    fun update(deltaTime: Float, boundaries: Pair<Float, Float>): Obstacle {
        val newPhase = phase + deltaTime
        
        val newPosition = when (movementPattern) {
            MovementPattern.HORIZONTAL -> {
                val movement = kotlin.math.sin(newPhase * speed / 50f) * 100f
                Offset(
                    x = (originalPosition.x + movement).coerceIn(0f, boundaries.first - size.x),
                    y = position.y
                )
            }
            MovementPattern.VERTICAL -> {
                val movement = kotlin.math.sin(newPhase * speed / 50f) * 100f
                Offset(
                    x = position.x,
                    y = (originalPosition.y + movement).coerceIn(0f, boundaries.second - size.y)
                )
            }
            MovementPattern.CIRCULAR -> {
                val radius = 80f
                Offset(
                    x = originalPosition.x + kotlin.math.cos(newPhase * speed / 50f) * radius,
                    y = originalPosition.y + kotlin.math.sin(newPhase * speed / 50f) * radius
                )
            }
            MovementPattern.NONE -> position
        }

        val newIsActive = when (type) {
            ObstacleType.DISAPPEARING -> {
                // Disappear and reappear every 3 seconds
                (newPhase % 6f) < 3f
            }
            else -> isActive
        }

        return copy(
            position = newPosition,
            phase = newPhase,
            isActive = newIsActive
        )
    }

    fun isCollidingWith(sphere: Sphere): Boolean {
        if (!isActive) return false
        
        val sphereBounds = Rect(
            center = sphere.position,
            radius = sphere.radius
        )
        
        return bounds.overlaps(sphereBounds)
    }

    companion object {
        fun generateRandomObstacle(
            position: Offset,
            levelDifficulty: Int = 1
        ): Obstacle {
            val types = ObstacleType.values()
            val type = types[Random.nextInt(types.size)]
            
            val size = when (type) {
                ObstacleType.STATIC -> Offset(60f, 60f)
                ObstacleType.MOVING -> Offset(80f, 40f)
                ObstacleType.ROTATING -> Offset(50f, 50f)
                ObstacleType.DISAPPEARING -> Offset(70f, 70f)
            }
            
            val movementPattern = when (type) {
                ObstacleType.MOVING -> {
                    val patterns = listOf(MovementPattern.HORIZONTAL, MovementPattern.VERTICAL, MovementPattern.CIRCULAR)
                    patterns[Random.nextInt(patterns.size)]
                }
                else -> MovementPattern.NONE
            }
            
            val speed = 50f + (levelDifficulty * 10f)
            
            return Obstacle(
                position = position,
                size = size,
                type = type,
                movementPattern = movementPattern,
                speed = speed,
                originalPosition = position
            )
        }
    }
}

enum class ObstacleType {
    STATIC,
    MOVING,
    ROTATING,
    DISAPPEARING
}

enum class MovementPattern {
    NONE,
    HORIZONTAL,
    VERTICAL,
    CIRCULAR
}
