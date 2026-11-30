package com.anime.music.doodlejumpastro.core

enum class DoodleDifficulty(
    val key: String,
    val displayName: String,
    val gravity: Float,
    val jumpVelocity: Float,
    val moveSpeed: Float,
    val minPlatformWidth: Float,
    val maxPlatformWidth: Float,
    val minVerticalGap: Float,
    val maxVerticalGap: Float,
    val scrollSpeedMultiplier: Float,
    val movingPlatformChance: Float,
    val prefKeyHighScore: String
) {
    EASY(
        key = "EASY",
        displayName = "EASY",
        gravity = 1800f,
        jumpVelocity = -850f,
        moveSpeed = 430f,
        minPlatformWidth = 140f,
        maxPlatformWidth = 200f,
        minVerticalGap = 85f,
        maxVerticalGap = 130f,
        scrollSpeedMultiplier = 0.85f,
        movingPlatformChance = 0.05f,
        prefKeyHighScore = "doodle_jump_high_score_easy"
    ),
    NORMAL(
        key = "NORMAL",
        displayName = "NORMAL",
        gravity = 2100f,
        jumpVelocity = -900f,
        moveSpeed = 520f,
        minPlatformWidth = 110f,
        maxPlatformWidth = 180f,
        minVerticalGap = 95f,
        maxVerticalGap = 150f,
        scrollSpeedMultiplier = 1.00f,
        movingPlatformChance = 0.20f,
        prefKeyHighScore = "doodle_jump_high_score_normal"
    ),
    HARD(
        key = "HARD",
        displayName = "HARD",
        gravity = 2300f,
        jumpVelocity = -930f,
        moveSpeed = 580f,
        minPlatformWidth = 95f,
        maxPlatformWidth = 150f,
        minVerticalGap = 110f,
        maxVerticalGap = 165f,
        scrollSpeedMultiplier = 1.20f,
        movingPlatformChance = 0.40f,
        prefKeyHighScore = "doodle_jump_high_score_hard"
    ),
    ULTRA_HARD(
        key = "ULTRA_HARD",
        displayName = "ULTRA HARD",
        gravity = 2500f,
        jumpVelocity = -960f,
        moveSpeed = 630f,
        minPlatformWidth = 80f,
        maxPlatformWidth = 130f,
        minVerticalGap = 120f,
        maxVerticalGap = 180f,
        scrollSpeedMultiplier = 1.40f,
        movingPlatformChance = 0.60f,
        prefKeyHighScore = "doodle_jump_high_score_ultra_hard"
    );

    companion object {
        fun fromKey(key: String?): DoodleDifficulty {
            return values().firstOrNull { it.key == key } ?: NORMAL
        }
    }
}
