package com.anime.music.doodlejumpastro

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF
import kotlin.math.min
import kotlin.math.exp

class DoodlePlayer(
    private val idle: Bitmap?,
    private val idle2: Bitmap? = null,
    private val jump: Bitmap?,
    private val jump2: Bitmap? = null,
    private val fall: Bitmap?,
    private val fall2: Bitmap? = null,
    private val land: Bitmap?,
    private val jetpack: Bitmap? = null,
    private val boost: Bitmap? = null
) {

    val width: Float = 64f
    val height: Float = 64f

    var x = 0f
    var y = 0f

    var velocityX = 0f
    var velocityY = 0f

    var grounded = false

    private var landingTimer = 0f
    var jetpackTimer = 0f
        private set

    var invincibleTimer = 0f
        private set

    var hasShield = false
    var shieldTimer = 0f

    var hasMagnet = false
    var magnetTimer = 0f

    private var frameTimer = 0f
    private var animFrame = 0

    // Configurable physics parameters
    var gravity: Float = 2100f
    var jumpSpeed: Float = -900f
    var moveSpeed: Float = 520f

    var isJetpackFlightActive: Boolean = false

    fun applyDifficulty(difficulty: DoodleDifficulty) {
        gravity = difficulty.gravity
        jumpSpeed = difficulty.jumpVelocity
        moveSpeed = difficulty.moveSpeed
    }

    fun setInvincibility(duration: Float) {
        invincibleTimer = duration
    }

    fun update(
        deltaTime: Float,
        screenWidth: Float,
        leftPressed: Boolean,
        rightPressed: Boolean
    ) {

        val dt = min(deltaTime, 0.033f)

        // Animate frames
        frameTimer += dt
        if (frameTimer > 0.15f) {
            animFrame = (animFrame + 1) % 2
            frameTimer = 0f
        }

        if (leftPressed) {
            velocityX -= moveSpeed * 5f * dt
        }

        if (rightPressed) {
            velocityX += moveSpeed * 5f * dt
        }

        if (!leftPressed && !rightPressed) {
            // Time-based damping keeps horizontal movement consistent at 30/60/120 Hz.
            velocityX *= exp(-10f * dt)
        }

        velocityX = velocityX.coerceIn(-moveSpeed, moveSpeed)

        x += velocityX * dt

        if (x < 0f) {
            x = 0f
            velocityX = 0f
        }

        if (x + width > screenWidth) {
            x = screenWidth - width
            velocityX = 0f
        }

        if (isJetpackFlightActive) {
            velocityY = -1300f // Continuous full-time jetpack flight
        } else if (jetpackTimer > 0f) {
            jetpackTimer = (jetpackTimer - dt).coerceAtLeast(0f)
            if (jetpackTimer > 0f) {
                velocityY = -1500f // Rocket boost upward while the timer is active
            } else {
                velocityY += gravity * dt
            }
        } else {
            velocityY += gravity * dt
        }

        y += velocityY * dt

        if (landingTimer > 0f) {
            landingTimer -= dt
        }

        if (invincibleTimer > 0f) {
            invincibleTimer -= dt
        }

        if (shieldTimer > 0f) {
            shieldTimer -= dt
            if (shieldTimer <= 0f) hasShield = false
        }

        if (magnetTimer > 0f) {
            magnetTimer -= dt
            if (magnetTimer <= 0f) hasMagnet = false
        }
    }

    fun bounce() {
        if (jetpackTimer <= 0f && !isJetpackFlightActive) {
            velocityY = jumpSpeed
            grounded = true
            landingTimer = 0.12f
        }
    }

    fun springBounce() {
        if (jetpackTimer <= 0f && !isJetpackFlightActive) {
            velocityY = jumpSpeed * 1.5f
            grounded = true
            landingTimer = 0.18f
        }
    }

    fun activateJetpack(durationSec: Float = 2.5f) {
        jetpackTimer = durationSec
        velocityY = -1500f
    }

    fun activateShield(durationSec: Float = 8f) {
        hasShield = true
        shieldTimer = durationSec
    }

    fun activateMagnet(durationSec: Float = 8f) {
        hasMagnet = true
        magnetTimer = durationSec
    }

    fun rect(): RectF {
        return RectF(
            x + width * 0.16f,
            y + height * 0.12f,
            x + width * 0.84f,
            y + height * 0.95f
        )
    }

    fun isFalling(): Boolean {
        return velocityY > 0f && jetpackTimer <= 0f && !isJetpackFlightActive
    }

    fun draw(canvas: Canvas) {

        // Flicker if invincible
        if (invincibleTimer > 0f) {
            val flicker = (System.currentTimeMillis() / 100) % 2 == 0L
            if (flicker) return
        }

        val bitmap = when {
            isJetpackFlightActive || jetpackTimer > 0f -> if (animFrame == 0) (jetpack ?: boost ?: jump ?: idle) else (boost ?: jetpack ?: jump ?: idle)
            landingTimer > 0f -> if (animFrame == 0) (land ?: idle2 ?: idle) else (idle2 ?: land ?: idle)
            velocityY < -100f -> if (animFrame == 0) (jump ?: idle) else (jump2 ?: jump ?: idle)
            velocityY > 100f -> if (animFrame == 0) (fall ?: idle) else (fall2 ?: fall ?: idle)
            else -> if (animFrame == 0) idle else (idle2 ?: idle)
        }

        bitmap ?: return

        val destination = RectF(
            x,
            y,
            x + width,
            y + height
        )

        if (velocityX < -20f) {
            canvas.save()
            canvas.scale(-1f, 1f, destination.centerX(), destination.centerY())
            canvas.drawBitmap(
                bitmap,
                null,
                destination,
                null
            )
            canvas.restore()
        } else {
            canvas.drawBitmap(
                bitmap,
                null,
                destination,
                null
            )
        }
    }
}
