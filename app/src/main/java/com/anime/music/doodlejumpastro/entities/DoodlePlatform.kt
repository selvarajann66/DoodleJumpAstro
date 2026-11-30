package com.anime.music.doodlejumpastro.entities

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF

enum class PlatformType {
    GRASS_01, GRASS_02, GRASS_03, GRASS_04,
    WOOD_01, WOOD_02, WOOD_03, WOOD_04,
    STONE_01, STONE_02, STONE_03, STONE_04,
    CLOUD_01, CLOUD_02,
    ICE_01, ICE_02,
    METAL_01, METAL_02,
    LAVA_01, LAVA_02,
    ALIEN_01, ALIEN_02
}

class DoodlePlatform(
    var x: Float,
    var y: Float,
    var width: Float,
    var height: Float,
    val bitmap: Bitmap?,
    var isMoving: Boolean = false,
    var moveSpeed: Float = 0f,
    var minX: Float = 0f,
    var maxX: Float = 0f,
    val type: PlatformType = PlatformType.GRASS_01
) {

    var active = true
    private val tempRect = RectF()

    fun rect(): RectF {
        return RectF(x, y, x + width, y + height)
    }

    fun isDisappearingCloud(): Boolean {
        return type == PlatformType.CLOUD_01 || type == PlatformType.CLOUD_02
    }

    fun update(deltaTime: Float) {
        if (!active) return

        if (isMoving && moveSpeed != 0f) {
            x += moveSpeed * deltaTime
            if (x < minX) {
                x = minX
                moveSpeed = -moveSpeed
            } else if (x + width > maxX) {
                x = maxX - width
                moveSpeed = -moveSpeed
            }
        }
    }

    fun draw(canvas: Canvas) {
        if (!active) return

        bitmap?.let {
            canvas.drawBitmap(it, null, rect(), null)
        }
    }
}
