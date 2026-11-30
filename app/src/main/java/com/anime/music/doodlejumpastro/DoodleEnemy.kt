package com.anime.music.doodlejumpastro

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF
import kotlin.math.sin

enum class EnemyType {
    ALIEN,
    BAT,
    BAT_PURPLE,
    BEE,
    MONSTER,
    SPIKE,
    UFO
}

class DoodleEnemy(
    var x: Float,
    var y: Float,
    var width: Float,
    var height: Float,
    val type: EnemyType,
    val bitmap: Bitmap?,
    val projectileBitmap: Bitmap? = null,
    val explosionBitmap: Bitmap? = null
) {

    var active = true
    var isDefeated = false
    private var explosionTimer = 0f

    private var initialX = x
    private var initialY = y
    private var timeAlive = 0f
    var projectileX = -100f
    var projectileY = -100f
    var projectileActive = false

    init {
        initialX = x
        initialY = y
    }

    fun rect(): RectF {
        return RectF(x, y, x + width, y + height)
    }

    fun projectileRect(): RectF {
        return RectF(projectileX, projectileY, projectileX + 24f, projectileY + 24f)
    }

    fun update(deltaTime: Float, screenWidth: Float) {
        if (!active) return

        if (isDefeated) {
            explosionTimer += deltaTime
            if (explosionTimer > 0.35f) {
                active = false
            }
            return
        }

        timeAlive += deltaTime

        // Enemy Movement behavior
        when (type) {
            EnemyType.BAT, EnemyType.BAT_PURPLE -> {
                x = initialX + sin(timeAlive * 3f) * 120f
            }
            EnemyType.BEE -> {
                x = initialX + sin(timeAlive * 2.5f) * 90f
                y = initialY + sin(timeAlive * 5f) * 12f
            }
            EnemyType.UFO -> {
                // Shoot projectile periodically
                if (!projectileActive && timeAlive > 1.5f && (timeAlive % 3.0f < 0.05f)) {
                    projectileActive = true
                    projectileX = x + width / 2f - 12f
                    projectileY = y + height
                }
            }
            else -> {}
        }

        // Keep oscillating enemies inside the visible playfield.
        x = x.coerceIn(0f, (screenWidth - width).coerceAtLeast(0f))

        // Projectile update
        if (projectileActive) {
            projectileY += 280f * deltaTime
            if (projectileY > y + 1000f) {
                projectileActive = false
            }
        }
    }

    fun shiftWorldDown(amount: Float) {
        y += amount
        initialY += amount
        if (projectileActive) projectileY += amount
    }

    fun defeat() {
        if (!isDefeated) {
            isDefeated = true
            explosionTimer = 0f
        }
    }

    fun draw(canvas: Canvas) {
        if (!active) return

        if (isDefeated && explosionBitmap != null) {
            canvas.drawBitmap(explosionBitmap, null, rect(), null)
            return
        }

        bitmap?.let {
            canvas.drawBitmap(it, null, rect(), null)
        }

        if (projectileActive && projectileBitmap != null) {
            canvas.drawBitmap(projectileBitmap, null, projectileRect(), null)
        }
    }
}
