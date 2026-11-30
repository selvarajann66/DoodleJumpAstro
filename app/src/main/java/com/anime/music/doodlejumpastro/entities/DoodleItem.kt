package com.anime.music.doodlejumpastro.entities

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF

enum class ItemType {
    COIN,
    GEM,
    HEART,
    STAR,
    STAR_2,
    STAR_SPECIAL,
    SPRING,
    ROCKET,
    SHIELD,
    MAGNET
}

class DoodleItem(
    var x: Float,
    var y: Float,
    var width: Float,
    var height: Float,
    val type: ItemType,
    val bitmaps: List<Bitmap>
) {

    var active = true
    var collected = false
    private var animFrame = 0
    private var animTimer = 0L

    fun rect(): RectF {
        return RectF(x, y, x + width, y + height)
    }

    fun update(deltaTime: Float) {
        if (!active || collected) return

        // Animate if multiple frames available (e.g. Coins)
        if (bitmaps.size > 1) {
            val now = System.currentTimeMillis()
            if (now - animTimer > 120L) {
                animFrame = (animFrame + 1) % bitmaps.size
                animTimer = now
            }
        }
    }

    fun draw(canvas: Canvas) {
        if (!active || collected || bitmaps.isEmpty()) return

        val currentBmp = bitmaps[animFrame % bitmaps.size]
        canvas.drawBitmap(currentBmp, null, rect(), null)
    }
}
