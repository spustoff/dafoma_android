package com.sphereshift.game.models

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

data class Sphere(
    val position: Offset = Offset.Zero,
    val velocity: Offset = Offset.Zero,
    val radius: Float = 20f,
    val color: Color = Color(0xFF28a809),
    val isInvulnerable: Boolean = false,
    val invulnerabilityTimeLeft: Float = 0f,
    val speedBoostMultiplier: Float = 1f,
    val speedBoostTimeLeft: Float = 0f
) {
    companion object {
        const val MAX_SPEED = 300f
        const val FRICTION = 0.85f
        const val ACCELERATION = 400f
        const val INVULNERABILITY_DURATION = 2f
        const val SPEED_BOOST_DURATION = 3f
        const val SPEED_BOOST_MULTIPLIER = 1.5f
    }

    fun updatePosition(deltaTime: Float, boundaries: Pair<Float, Float>): Sphere {
        val newPosition = Offset(
            x = (position.x + velocity.x * deltaTime).coerceIn(
                radius, boundaries.first - radius
            ),
            y = (position.y + velocity.y * deltaTime).coerceIn(
                radius, boundaries.second - radius
            )
        )

        val newVelocity = Offset(
            x = velocity.x * FRICTION,
            y = velocity.y * FRICTION
        )

        val newInvulnerabilityTime = (invulnerabilityTimeLeft - deltaTime).coerceAtLeast(0f)
        val newSpeedBoostTime = (speedBoostTimeLeft - deltaTime).coerceAtLeast(0f)

        return copy(
            position = newPosition,
            velocity = newVelocity,
            isInvulnerable = newInvulnerabilityTime > 0f,
            invulnerabilityTimeLeft = newInvulnerabilityTime,
            speedBoostMultiplier = if (newSpeedBoostTime > 0f) SPEED_BOOST_MULTIPLIER else 1f,
            speedBoostTimeLeft = newSpeedBoostTime
        )
    }

    fun applyForce(force: Offset): Sphere {
        val adjustedForce = force * speedBoostMultiplier
        val newVelocity = Offset(
            x = (velocity.x + adjustedForce.x).coerceIn(-MAX_SPEED, MAX_SPEED),
            y = (velocity.y + adjustedForce.y).coerceIn(-MAX_SPEED, MAX_SPEED)
        )
        return copy(velocity = newVelocity)
    }

    fun activateInvulnerability(): Sphere {
        return copy(
            isInvulnerable = true,
            invulnerabilityTimeLeft = INVULNERABILITY_DURATION
        )
    }

    fun activateSpeedBoost(): Sphere {
        return copy(
            speedBoostMultiplier = SPEED_BOOST_MULTIPLIER,
            speedBoostTimeLeft = SPEED_BOOST_DURATION
        )
    }
}
