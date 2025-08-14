package com.sphereshift.game.models

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

data class Gem(
    val id: String = Random.nextInt().toString(),
    val position: Offset,
    val type: GemType = GemType.NORMAL,
    val radius: Float = 12f,
    val isCollected: Boolean = false,
    val animationPhase: Float = 0f,
    val pulseIntensity: Float = 1f
) {
    val color: Color
        get() = when (type) {
            GemType.NORMAL -> Color(0xFFd17305)
            GemType.POWER_UP -> Color(0xFFe6053a)
            GemType.SCORE_MULTIPLIER -> Color(0xFF28a809)
        }

    val scoreValue: Int
        get() = when (type) {
            GemType.NORMAL -> 10
            GemType.POWER_UP -> 25
            GemType.SCORE_MULTIPLIER -> 50
        }

    fun updateAnimation(deltaTime: Float): Gem {
        val newPhase = (animationPhase + deltaTime * 2f) % (2f * Math.PI.toFloat())
        val newPulse = 1f + 0.3f * kotlin.math.sin(newPhase)
        return copy(
            animationPhase = newPhase,
            pulseIntensity = newPulse
        )
    }

    fun collect(): Gem {
        return copy(isCollected = true)
    }

    fun isCollidingWith(sphere: Sphere): Boolean {
        if (isCollected) return false
        val distance = kotlin.math.sqrt(
            (position.x - sphere.position.x).let { it * it } +
            (position.y - sphere.position.y).let { it * it }
        )
        return distance <= (radius + sphere.radius)
    }

    companion object {
        fun generateRandomGem(
            position: Offset,
            levelDifficulty: Int = 1
        ): Gem {
            val type = when (Random.nextFloat()) {
                in 0f..0.7f -> GemType.NORMAL
                in 0.7f..0.9f -> GemType.POWER_UP
                else -> GemType.SCORE_MULTIPLIER
            }
            return Gem(position = position, type = type)
        }
    }
}

enum class GemType {
    NORMAL,
    POWER_UP,
    SCORE_MULTIPLIER
}
