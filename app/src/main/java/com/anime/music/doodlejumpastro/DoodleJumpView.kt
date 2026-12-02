package com.anime.music.doodlejumpastro

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import com.anime.music.doodlejumpastro.DoodleDifficulty
import com.anime.music.doodlejumpastro.DoodleEnemy
import com.anime.music.doodlejumpastro.DoodleGameState
import com.anime.music.doodlejumpastro.DoodleItem
import com.anime.music.doodlejumpastro.DoodlePlatform
import com.anime.music.doodlejumpastro.DoodlePlayer
import com.anime.music.doodlejumpastro.EnemyType
import com.anime.music.doodlejumpastro.ItemType
import com.anime.music.doodlejumpastro.PlatformType
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.random.Random

// Asset Usage Tracker for final verification report
object AssetUsageTracker {
    val discoveredAssets = mutableSetOf<String>()
    val exercisedAssets = mutableSetOf<String>()
    fun recordDiscovered(path: String) = discoveredAssets.add(path)
    fun recordLoaded(path: String) = exercisedAssets.add(path)
    fun record(path: String) = exercisedAssets.add(path)
}

class DoodleJumpView(context: Context) : View(context) {

    var gameState = DoodleGameState.HOME
        private set
    
    private var screenWidth = 0f
    private var screenHeight = 0f
    private var lastFrameTime = 0L

    var selectedDifficulty = DoodleDifficulty.NORMAL
        private set

    private val sharedPrefs = context.getSharedPreferences("doodle_jump_save", Context.MODE_PRIVATE)
    private val audio = DoodleAudio(context)

    // Economy (Persistent)
    private var coinCount = 0
    private var gemCount = 0
    private var heartCount = 0
    private var shieldCount = 0
    private var jetpackCount = 0
    private var gemsSpawnedThisRun = 0
    private var jetpackActivateRect = RectF()

    // World & Scoring
    private var worldOffset = 0f
    private var maxHeightReached = 0f
    private var starBonusScore = 0
    private var score = 0
    private var highScore = 0

    private val platforms = mutableListOf<DoodlePlatform>()
    private val items = mutableListOf<DoodleItem>()
    private val enemies = mutableListOf<DoodleEnemy>()

    private class DoodleDecoration(var x: Float, var y: Float, var w: Float, var h: Float, val bitmap: Bitmap?, val scrollSpeed: Float)
    private val decorations = mutableListOf<DoodleDecoration>()

    private val random = Random(System.currentTimeMillis())

    // Inputs
    private var leftPressed = false
    private var rightPressed = false

    private lateinit var player: DoodlePlayer

    // Bitmaps (66 Total)
    private var backgroundCity: Bitmap? = null
    private var menuSpaceBackground: Bitmap? = null
    private var backgroundMountain: Bitmap? = null
    private var moonBm: Bitmap? = null
    private var cloudLargeBm: Bitmap? = null
    private var cloudMediumBm: Bitmap? = null
    private var cloudSmall1Bm: Bitmap? = null
    private var cloudSmall2Bm: Bitmap? = null
    private var islandLargeBm: Bitmap? = null
    private var islandSmall1Bm: Bitmap? = null
    private var islandSmall2Bm: Bitmap? = null
    private var islandSmall3Bm: Bitmap? = null
    private var blueStarBm: Bitmap? = null
    private var pinkStarBm: Bitmap? = null
    private var purpleStarBm: Bitmap? = null

    private val platformBitmaps = mutableMapOf<PlatformType, Bitmap?>()
    private var springBm: Bitmap? = null
    private var rocketBm: Bitmap? = null
    private var shieldBm: Bitmap? = null
    private var magnetBm: Bitmap? = null

    private val coinBitmaps = mutableListOf<Bitmap>()
    private var gemBm: Bitmap? = null
    private var heartBm: Bitmap? = null
    private var starBm: Bitmap? = null
    private var star2Bm: Bitmap? = null
    private var starSpecialBm: Bitmap? = null

    private var enemyAlienBm: Bitmap? = null
    private var enemyBatBm: Bitmap? = null
    private var enemyBatPurpleBm: Bitmap? = null
    private var enemyBeeBm: Bitmap? = null
    private var enemyMonsterBm: Bitmap? = null
    private var enemySpikeBm: Bitmap? = null
    private var enemyUfoBm: Bitmap? = null

    private var explosionBm: Bitmap? = null
    private var projectileBm: Bitmap? = null

    private var playerIdleBm: Bitmap? = null
    private var playerIdle2Bm: Bitmap? = null
    private var playerRiseBm: Bitmap? = null
    private var playerRise2Bm: Bitmap? = null
    private var playerFallBm: Bitmap? = null
    private var playerFall2Bm: Bitmap? = null
    private var playerBoostBm: Bitmap? = null
    private var playerJetpackBm: Bitmap? = null

    // UI & DEV
    private var restartButton = RectF()
    private var devButtonRect = RectF()
    private var pauseButtonRect = RectF()
    private var backButtonRect = RectF()
    private var shopButtonRect = RectF()
    private var easyRect = RectF()
    private var normalRect = RectF()
    private var hardRect = RectF()
    private var ultraRect = RectF()
    private var continueRect = RectF()
    private var musicToggleRect = RectF()
    private var effectsToggleRect = RectF()
    private var homePlayRect = RectF()
    private var homeShopRect = RectF()
    private var homeSettingsRect = RectF()
    private var homeExitRect = RectF()
    private var settingsBackRect = RectF()
    private var settingsMusicRect = RectF()
    private var settingsEffectsRect = RectF()
    private var readyStartRect = RectF()
    private var readyBackRect = RectF()
    private var gameOverHomeRect = RectF()

    private var resumeBtnRect = RectF()
    private var restartPauseBtnRect = RectF()

    var isDeveloperModeActive = false
        private set
    var isJetpackModeActive = false
        private set
    private var isShopActive = false
    private var isContinuePromptActive = false

    private var lastPurchaseTime = 0L

    // In-game notification system
    private class InGameNotification(val text: String, var timer: Float)
    private var currentNotification: InGameNotification? = null
    private val notificationDuration = 2.5f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val uiPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val buttonPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shopPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tempRect = RectF()

    private val gameLoop = object : Runnable {
        override fun run() {
            val now = System.nanoTime()
            if (lastFrameTime == 0L) lastFrameTime = now
            val dt = min((now - lastFrameTime) / 1_000_000_000f, 0.033f)
            lastFrameTime = now
            update(dt)
            invalidate()
            postOnAnimation(this)
        }
    }

    init {
        isFocusable = true
        discoverAllAssets()
        loadPersistentData()
        loadAllAssets()
    }

    private fun loadPersistentData() {
        coinCount = sharedPrefs.getInt("coin_balance", 0)
        gemCount = sharedPrefs.getInt("gem_balance", 0)
        heartCount = sharedPrefs.getInt("heart_balance", 0)
        shieldCount = sharedPrefs.getInt("shield_balance", 0)
        jetpackCount = sharedPrefs.getInt("jetpack_balance", 0)
        selectedDifficulty = DoodleDifficulty.fromKey(sharedPrefs.getString("doodle_jump_difficulty", "NORMAL"))
        highScore = sharedPrefs.getInt(selectedDifficulty.prefKeyHighScore, 0)
    }

    private fun savePersistentData() {
        sharedPrefs.edit()
            .putInt("coin_balance", coinCount)
            .putInt("gem_balance", gemCount)
            .putInt("heart_balance", heartCount)
            .putInt("shield_balance", shieldCount)
            .putInt("jetpack_balance", jetpackCount)
            .putString("doodle_jump_difficulty", selectedDifficulty.key)
            .putInt(selectedDifficulty.prefKeyHighScore, highScore)
            .putInt("high_score", sharedPrefs.getInt("high_score", 0).coerceAtLeast(highScore))
            .apply()
    }

    private fun loadBitmap(path: String): Bitmap? {
        return try {
            context.assets.open(path).use { BitmapFactory.decodeStream(it) }.also { if (it != null) AssetUsageTracker.recordLoaded(path) }
        } catch (_: Exception) { null }
    }

    private fun loadAllAssets() {
        // Environment & Decoration (14)
        backgroundCity = loadBitmap("doodle_jump/environment/space_city.png")
        menuSpaceBackground = loadBitmap("doodle_jump/environment/menu_space.jpg")
        backgroundMountain = loadBitmap("doodle_jump/environment/mountain.png")
        moonBm = loadBitmap("doodle_jump/environment/moon.png")
        cloudLargeBm = loadBitmap("doodle_jump/environment/cloud_large.png")
        cloudMediumBm = loadBitmap("doodle_jump/environment/cloud_medium.png")
        cloudSmall1Bm = loadBitmap("doodle_jump/environment/cloud_small_01.png")
        cloudSmall2Bm = loadBitmap("doodle_jump/environment/cloud_small_02.png")
        islandLargeBm = loadBitmap("doodle_jump/environment/floating_island_large.png")
        islandSmall1Bm = loadBitmap("doodle_jump/environment/floating_island_small_01.png")
        islandSmall2Bm = loadBitmap("doodle_jump/environment/floating_island_small_02.png")
        islandSmall3Bm = loadBitmap("doodle_jump/environment/floating_island_small_03.png")
        blueStarBm = loadBitmap("doodle_jump/decoration/blue_star.png")
        pinkStarBm = loadBitmap("doodle_jump/decoration/pink_star.png")
        purpleStarBm = loadBitmap("doodle_jump/decoration/purple_star.png")

        // Platforms (22)
        PlatformType.entries.forEach { platformBitmaps[it] = loadBitmap("doodle_jump/platforms/platform_${it.name.lowercase()}.png") }

        // Powerups (4)
        springBm = loadBitmap("doodle_jump/powerups/spring.png")
        rocketBm = loadBitmap("doodle_jump/powerups/rocket_powerup.png")
        shieldBm = loadBitmap("doodle_jump/powerups/shield.png")
        magnetBm = loadBitmap("doodle_jump/powerups/magnet.png")

        // Collectibles (9)
        for (i in 1..4) loadBitmap("doodle_jump/collectibles/coin_0$i.png")?.let { coinBitmaps.add(it) }
        gemBm = loadBitmap("doodle_jump/collectibles/gem.png")
        heartBm = loadBitmap("doodle_jump/collectibles/heart.png")
        starBm = loadBitmap("doodle_jump/collectibles/star.png")
        star2Bm = loadBitmap("doodle_jump/collectibles/star_2.png")
        starSpecialBm = loadBitmap("doodle_jump/collectibles/star_special.png")

        // Enemies & Effects (9)
        enemyAlienBm = loadBitmap("doodle_jump/enemies/enemy_alien.png")
        enemyBatBm = loadBitmap("doodle_jump/enemies/enemy_bat.png")
        enemyBatPurpleBm = loadBitmap("doodle_jump/enemies/enemy_bat_purple.png")
        enemyBeeBm = loadBitmap("doodle_jump/enemies/enemy_bee.png")
        enemyMonsterBm = loadBitmap("doodle_jump/enemies/enemy_monster.png")
        enemySpikeBm = loadBitmap("doodle_jump/enemies/enemy_spike.png")
        enemyUfoBm = loadBitmap("doodle_jump/enemies/enemy_ufo.png")
        explosionBm = loadBitmap("doodle_jump/effects/explosion.png")
        projectileBm = loadBitmap("doodle_jump/effects/enemy_projectile.png")

        // Player (8)
        val pIdle = loadBitmap("doodle_jump/player/player_idle.png")
        val pIdle2 = loadBitmap("doodle_jump/player/player_idle2.png")
        val pRise = loadBitmap("doodle_jump/player/player_rise.png")
        val pRise2 = loadBitmap("doodle_jump/player/player_rise2.png")
        val pFall = loadBitmap("doodle_jump/player/player_fall.png")
        val pFall2 = loadBitmap("doodle_jump/player/player_fall2.png")
        val pBoost = loadBitmap("doodle_jump/player/player_boost.png")
        val pJetpack = loadBitmap("doodle_jump/player/player_jetpack.png")

        player = DoodlePlayer(
            pIdle,
            pIdle2,
            pRise,
            pRise2,
            pFall,
            pFall2,
            pIdle2,
            pJetpack,
            pBoost
        ).apply {
            applyDifficulty(selectedDifficulty)
        }
    }

    private fun discoverAllAssets() {
        try {
            context.assets.list("doodle_jump")?.forEach { sub ->
                val list = context.assets.list("doodle_jump/$sub")
                if (!list.isNullOrEmpty()) list.forEach { if (it.endsWith(".png")) AssetUsageTracker.recordDiscovered("doodle_jump/$sub/$it") }
                else if (sub.endsWith(".png")) AssetUsageTracker.recordDiscovered("doodle_jump/$sub")
            }
        } catch (_: Exception) {}
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh); screenWidth = w.toFloat(); screenHeight = h.toFloat()
        restartButton.set(w * 0.3f, h * 0.58f, w * 0.7f, h * 0.68f)
        devButtonRect.set(w - 110f, 15f, w - 20f, 55f)
        pauseButtonRect.set(w - 110f, 65f, w - 20f, 105f)
        backButtonRect.set(20f, 15f, 110f, 55f)
        jetpackActivateRect.set(w - 155f, 178f, w - 20f, 230f)
        shopButtonRect.set(20f, 120f, 150f, 170f)
        val bw = w * 0.68f; val bh = (h * 0.052f).coerceIn(48f, 64f); val bs = (h * 0.012f).coerceIn(10f, 16f); val sy = h * 0.47f; val sx = (w - bw) / 2f
        easyRect.set(sx, sy, sx + bw, sy + bh)
        normalRect.set(sx, sy + bh + bs, sx + bw, sy + bh + bs + bh)
        hardRect.set(sx, sy + (bh + bs) * 2, sx + bw, sy + (bh + bs) * 2 + bh)
        ultraRect.set(sx, sy + (bh + bs) * 3, sx + bw, sy + (bh + bs) * 3 + bh)
        continueRect.set(w * 0.25f, h * 0.65f, w * 0.75f, h * 0.75f)
        val audioW = w * 0.38f
        musicToggleRect.set(w * 0.08f, h * 0.91f, w * 0.08f + audioW, h * 0.91f + 52f)
        effectsToggleRect.set(w * 0.54f, h * 0.91f, w * 0.54f + audioW, h * 0.91f + 52f)

        val homeButtonW = w * 0.66f
        val homeButtonH = (h * 0.062f).coerceIn(58f, 86f)
        val homeButtonX = (w - homeButtonW) / 2f
        val homeGap = (h * 0.018f).coerceIn(14f, 24f)
        val homeTop = h * 0.49f
        homePlayRect.set(homeButtonX, homeTop, homeButtonX + homeButtonW, homeTop + homeButtonH)
        homeShopRect.set(homeButtonX, homeTop + homeButtonH + homeGap, homeButtonX + homeButtonW, homeTop + (homeButtonH + homeGap) * 2f)
        homeSettingsRect.set(homeButtonX, homeTop + (homeButtonH + homeGap) * 2f, homeButtonX + homeButtonW, homeTop + (homeButtonH + homeGap) * 3f)
        homeExitRect.set(homeButtonX, homeTop + (homeButtonH + homeGap) * 3f, homeButtonX + homeButtonW, homeTop + (homeButtonH + homeGap) * 4f)
        settingsBackRect.set(w * 0.18f, h * 0.78f, w * 0.82f, h * 0.85f)
        settingsMusicRect.set(w * 0.14f, h * 0.42f, w * 0.86f, h * 0.50f)
        settingsEffectsRect.set(w * 0.14f, h * 0.54f, w * 0.86f, h * 0.62f)
        readyStartRect.set(w * 0.18f, h * 0.80f, w * 0.82f, h * 0.87f)
        readyBackRect.set(w * 0.18f, h * 0.89f, w * 0.82f, h * 0.95f)
        gameOverHomeRect.set(w * 0.30f, h * 0.71f, w * 0.70f, h * 0.80f)

        // Pause Menu Buttons
        val menuW = w * 0.5f; val menuH = 70f; val menuX = (w - menuW) / 2f
        resumeBtnRect.set(menuX, h * 0.45f, menuX + menuW, h * 0.45f + menuH)
        restartPauseBtnRect.set(menuX, h * 0.58f, menuX + menuW, h * 0.58f + menuH)

        startNewGame()
        gameState = DoodleGameState.HOME
    }

    private fun startNewGame() {
        score = 0; starBonusScore = 0; worldOffset = 0f; maxHeightReached = 0f; isContinuePromptActive = false
        gemsSpawnedThisRun = 0
        platforms.clear(); items.clear(); enemies.clear(); decorations.clear()
        player.applyDifficulty(selectedDifficulty); player.isJetpackFlightActive = isJetpackModeActive
        player.x = screenWidth / 2f - player.width / 2f; player.y = screenHeight * 0.7f
        player.velocityX = 0f; player.velocityY = selectedDifficulty.jumpVelocity; player.grounded = false
        generateInitialPlatforms(); generateInitialDecorations()
        gameState = DoodleGameState.READY
        lastFrameTime = System.nanoTime()
    }

    fun returnToHome() {
        leftPressed = false
        rightPressed = false
        isContinuePromptActive = false
        isShopActive = false
        gameState = DoodleGameState.HOME
        lastFrameTime = 0L
        invalidate()
    }

    private fun generateInitialDecorations() {
        repeat(12) { decorations.add(DoodleDecoration(random.nextFloat() * screenWidth, random.nextFloat() * screenHeight, 24f, 24f, listOf(blueStarBm, pinkStarBm, purpleStarBm)[random.nextInt(3)], 0.08f)) }
        repeat(4) { decorations.add(DoodleDecoration(random.nextFloat() * screenWidth, random.nextFloat() * screenHeight, 90f, 60f, if (random.nextBoolean()) cloudSmall1Bm else cloudSmall2Bm, 0.25f)) }
        repeat(3) { decorations.add(DoodleDecoration(random.nextFloat() * screenWidth, random.nextFloat() * screenHeight, 100f, 70f, cloudMediumBm, 0.35f)) }
        repeat(2) { decorations.add(DoodleDecoration(random.nextFloat() * screenWidth, random.nextFloat() * screenHeight, 110f, 70f, listOf(islandSmall1Bm, islandSmall2Bm, islandSmall3Bm)[random.nextInt(3)], 0.15f)) }
    }

    private fun generateInitialPlatforms() {
        platforms.add(
            DoodlePlatform(
                screenWidth / 2f - 90f,
                screenHeight * 0.86f,
                180f,
                28f,
                platformBitmaps[PlatformType.GRASS_01],
                type = PlatformType.GRASS_01
            )
        )
        repeat(12) { generateNextReachablePlatform(platforms.last()) }

        // Three guaranteed gems per run, placed on separate early reachable platforms.
        // Extra gems can still appear later as rare random drops.
        listOf(2, 6, 10).forEach { platformIndex ->
            val platform = platforms.getOrNull(platformIndex) ?: return@forEach
            // Replace any random drop on these guaranteed-gem platforms to avoid stacked pickups.
            items.removeAll { existing ->
                existing.y in (platform.y - 45f)..(platform.y - 25f) &&
                    existing.x < platform.x + platform.width &&
                    existing.x + existing.width > platform.x
            }
            gemBm?.let { bitmap ->
                items.add(
                    DoodleItem(
                        platform.x + (platform.width - 32f) / 2f,
                        platform.y - 38f,
                        32f,
                        32f,
                        ItemType.GEM,
                        listOf(bitmap)
                    )
                )
                gemsSpawnedThisRun++
            }
        }
    }

    private fun generateNextReachablePlatform(prev: DoodlePlatform) {
        val diff = selectedDifficulty; val progress = (maxHeightReached / 5000f).coerceAtMost(1f)
        val v0 = abs(diff.jumpVelocity); val g = diff.gravity; val maxH = (v0 * v0) / (2f * g)
        val gap = diff.minVerticalGap + random.nextFloat() * (min(diff.maxVerticalGap + progress * 20f, maxH * 0.85f) - diff.minVerticalGap)
        val newY = prev.y - gap
        val flightT = (v0 + sqrt(max(0f, v0 * v0 - 2f * g * gap))) / g
        val reach = diff.moveSpeed * flightT * 0.8f
        val pw = (diff.minPlatformWidth + random.nextFloat() * (diff.maxPlatformWidth - diff.minPlatformWidth)).coerceIn(80f, screenWidth * 0.5f)
        // Reachability is based on platform centers, not their left edges.
        // The old bounds added half a platform width to the horizontal jump range.
        val previousCenter = prev.x + prev.width / 2f
        val minX = max(0f, previousCenter - reach - pw / 2f)
        val maxX = min(screenWidth - pw, previousCenter + reach - pw / 2f)
        val newX = if (minX <= maxX) minX + random.nextFloat() * (maxX - minX) else (screenWidth - pw) / 2f

        val pts = PlatformType.entries
        val idx = when { maxHeightReached < 1000f -> random.nextInt(4); maxHeightReached < 2000f -> 4 + random.nextInt(4); maxHeightReached < 3000f -> 8 + random.nextInt(4); maxHeightReached < 4000f -> 12 + random.nextInt(6); else -> random.nextInt(pts.size) }
        val pt = pts[idx.coerceIn(0, pts.size - 1)]
        val isM = (pt == PlatformType.METAL_01 || pt == PlatformType.METAL_02 || random.nextFloat() < (diff.movingPlatformChance + progress * 0.15f))
        val ms = if (isM) (80f + random.nextFloat() * 100f) * diff.scrollSpeedMultiplier * (if (random.nextBoolean()) 1f else -1f) else 0f
        val plat =
            DoodlePlatform(newX, newY, pw, 26f, platformBitmaps[pt], isM, ms, 0f, screenWidth, pt)
        platforms.add(plat)

        if (!isM) {
            val r = random.nextFloat()
            if (r < 0.08f) items.add(
                DoodleItem(
                    newX + (pw - 32f) / 2f,
                    newY - 28f,
                    32f,
                    32f,
                    ItemType.SPRING,
                    listOfNotNull(springBm)
                )
            )
            else if (r < 0.12f) items.add(
                DoodleItem(
                    newX + (pw - 36f) / 2f,
                    newY - 36f,
                    36f,
                    40f,
                    ItemType.ROCKET,
                    listOfNotNull(rocketBm)
                )
            )
            else if (r < 0.128f) items.add(
                DoodleItem(
                    newX + (pw - 34f) / 2f,
                    newY - 30f,
                    34f,
                    34f,
                    ItemType.SHIELD,
                    listOfNotNull(shieldBm)
                )
            )
            else if (r < 0.136f) items.add(
                DoodleItem(
                    newX + (pw - 34f) / 2f,
                    newY - 30f,
                    34f,
                    34f,
                    ItemType.MAGNET,
                    listOfNotNull(magnetBm)
                )
            )
            else if (r < 0.45f) spawnCollectible(plat)
        }
        if (maxHeightReached > 1000f && random.nextFloat() < 0.08f + progress * 0.12f) spawnEnemy(plat)
    }

    private fun spawnCollectible(p: DoodlePlatform) {
        val r = random.nextFloat(); val type: ItemType; val bms: List<Bitmap>
        when {
            r < 0.75f -> { type = ItemType.COIN; bms = coinBitmaps } // COMMON
            r < 0.775f -> { type = ItemType.GEM; bms = listOfNotNull(gemBm); gemsSpawnedThisRun++ } // EPIC (extra drops)
            r < 0.79f -> { type = ItemType.HEART; bms = listOfNotNull(heartBm) } // EPIC
            r < 0.91f -> { type = ItemType.STAR; bms = listOfNotNull(starBm) }
            r < 0.97f -> { type = ItemType.STAR_2; bms = listOfNotNull(star2Bm) }
            else -> { type = ItemType.STAR_SPECIAL; bms = listOfNotNull(starSpecialBm) }
        }
        if (bms.isNotEmpty()) items.add(
            DoodleItem(
                p.x + (p.width - 32f) / 2f,
                p.y - 36f,
                32f,
                32f,
                type,
                bms
            )
        )
    }

    private fun spawnEnemy(p: DoodlePlatform) {
        val types = EnemyType.entries; val t = types[random.nextInt(types.size)]
        val bm = when (t) { EnemyType.ALIEN -> enemyAlienBm; EnemyType.BAT -> enemyBatBm; EnemyType.BAT_PURPLE -> enemyBatPurpleBm; EnemyType.BEE -> enemyBeeBm; EnemyType.MONSTER -> enemyMonsterBm; EnemyType.SPIKE -> enemySpikeBm; EnemyType.UFO -> enemyUfoBm }
        if (bm != null) enemies.add(
            DoodleEnemy(
                (p.x + p.width / 2f - 30f).coerceIn(
                    10f,
                    screenWidth - 70f
                ), p.y - 150f, 60f, 60f, t, bm, projectileBm, explosionBm
            )
        )
    }

    fun setSelectedDifficulty(difficulty: DoodleDifficulty) {
        selectedDifficulty = difficulty
        // Load this difficulty's record before saving, otherwise the previous
        // difficulty's high score could overwrite the newly selected record.
        highScore = sharedPrefs.getInt(selectedDifficulty.prefKeyHighScore, 0)
        savePersistentData()
        if (::player.isInitialized) player.applyDifficulty(selectedDifficulty)
    }

    private fun showNotification(text: String, important: Boolean = false) {
        if (important || currentNotification == null || currentNotification?.timer ?: 0f < 0.5f) {
            currentNotification = InGameNotification(text, notificationDuration)
        }
    }

    private fun update(dt: Float) {
        if (gameState != DoodleGameState.PLAYING || isContinuePromptActive) return

        // Update notification timer
        currentNotification?.let {
            it.timer -= dt
            if (it.timer <= 0f) currentNotification = null
        }

        val oldBottom = player.y + player.height * 0.95f

        player.update(dt, screenWidth, leftPressed, rightPressed)
        platforms.forEach { it.update(dt) }; items.forEach { it.update(dt) }; enemies.forEach { it.update(dt, screenWidth) }
        checkCollisions(oldBottom, dt)
        updateCamera()
        refreshScoreAndBest()
        generatePlatformsAbove()
        removeOldEntities()
        checkGameOver()
    }

    private fun checkCollisions(oldBottom: Float, dt: Float) {
        val pRect = player.rect(); val currentBottom = pRect.bottom

        // Skip dangerous collisions if invincible
        val isInvincible = player.invincibleTimer > 0f

        val itIter = items.iterator(); while (itIter.hasNext()) {
            val i = itIter.next(); if (!i.active || i.collected) continue
            if (player.hasMagnet) {
                val dx = (player.x + player.width / 2f) - (i.x + i.width / 2f)
                val dy = (player.y + player.height / 2f) - (i.y + i.height / 2f)
                if (abs(dx) < 300f && abs(dy) < 300f) {
                    // Exponential-style attraction with a frame-rate-independent step.
                    val attraction = (dt * 6f).coerceIn(0f, 1f)
                    i.x += dx * attraction
                    i.y += dy * attraction
                }
            }
            if (RectF.intersects(pRect, i.rect())) {
                i.collected = true; i.active = false
                audio.play(if (i.type == ItemType.COIN || i.type == ItemType.STAR || i.type == ItemType.STAR_2 || i.type == ItemType.STAR_SPECIAL) "collect" else "powerup")
                when (i.type) {
                    ItemType.COIN -> {
                        coinCount++
                        savePersistentData()
                        AssetUsageTracker.record("doodle_jump/collectibles/coin_01.png")
                        showNotification("+1 COIN 🪙")
                    }
                    ItemType.GEM -> {
                        gemCount++
                        savePersistentData()
                        AssetUsageTracker.record("doodle_jump/collectibles/gem.png")
                        showNotification("+1 GEM 💎", true)
                    }
                    ItemType.HEART -> {
                        heartCount++
                        savePersistentData()
                        AssetUsageTracker.record("doodle_jump/collectibles/heart.png")
                        showNotification("+1 HEART ❤️", true)
                    }
                    ItemType.STAR -> {
                        starBonusScore += 100
                        AssetUsageTracker.record("doodle_jump/collectibles/star.png")
                        showNotification("+100 ⭐")
                    }
                    ItemType.STAR_2 -> {
                        starBonusScore += 250
                        AssetUsageTracker.record("doodle_jump/collectibles/star_2.png")
                        showNotification("+250 ⭐")
                    }
                    ItemType.STAR_SPECIAL -> {
                        starBonusScore += 500
                        AssetUsageTracker.record("doodle_jump/collectibles/star_special.png")
                        showNotification("+500 ⭐", true)
                    }
                    ItemType.SPRING -> {
                        player.springBounce()
                        AssetUsageTracker.record("doodle_jump/powerups/spring.png")
                    }
                    ItemType.ROCKET -> {
                        if (!isJetpackModeActive && jetpackCount == 0 && player.jetpackTimer <= 0f) {
                            player.activateJetpack(4f)
                            showNotification("JETPACK ACTIVATED! 🚀", true)
                        } else {
                            jetpackCount++
                            savePersistentData()
                            showNotification("JETPACK STORED — x$jetpackCount 🚀", true)
                        }
                        AssetUsageTracker.record("doodle_jump/powerups/rocket_powerup.png")
                    }
                    ItemType.SHIELD -> {
                        if (isJetpackModeActive) {
                            player.activateShield(10f)
                        } else {
                            shieldCount++
                            savePersistentData()
                            showNotification("SHIELD STORED 🛡️", true)
                        }
                        AssetUsageTracker.record("doodle_jump/powerups/shield.png")
                    }
                    ItemType.MAGNET -> {
                        player.activateMagnet(10f)
                        AssetUsageTracker.record("doodle_jump/powerups/magnet.png")
                        showNotification("MAGNET ACQUIRED 🧲", true)
                    }
                }
            }
        }
        if (!player.isJetpackFlightActive && player.jetpackTimer <= 0f && !isInvincible) {
            for (e in enemies) { if (!e.active || e.isDefeated) continue
                if (RectF.intersects(pRect, e.rect())) {
                    if (player.isFalling() && pRect.bottom < e.y + e.height * 0.5f) {
                        e.defeat(); player.bounce(); AssetUsageTracker.record("doodle_jump/effects/explosion.png")
                    } else if (player.hasShield) {
                        // The active shield protects for its full timer, including repeated hits.
                        e.defeat()
                        AssetUsageTracker.record("doodle_jump/effects/explosion.png")
                    } else if (shieldCount > 0) {
                        // Auto-activate Shield from inventory
                        shieldCount--
                        savePersistentData()
                        e.defeat()
                        player.activateShield(10f)
                        showNotification("SHIELD DEPLOYED! 🛡️", true)
                        AssetUsageTracker.record("doodle_jump/effects/explosion.png")
                    } else {
                        triggerDeath()
                        return
                    }
                } else if (e.projectileActive && RectF.intersects(pRect, e.projectileRect())) {
                    e.projectileActive = false
                    if (player.hasShield) {
                        // An active shield remains active for its full duration.
                    } else if (shieldCount > 0) {
                        shieldCount--
                        savePersistentData()
                        player.activateShield(10f)
                        showNotification("SHIELD DEPLOYED! 🛡️", true)
                    } else {
                        triggerDeath()
                        return
                    }
                }
            }
        }
        if (player.isFalling()) {
            for (p in platforms) { if (!p.active) continue
                // Swept vertical collision check: previous bottom above surface, current bottom below surface
                if (pRect.right > p.x && pRect.left < p.x + p.width && oldBottom <= p.y && currentBottom >= p.y) {
                    player.y = p.y - player.height * 0.95f // Correct position to exactly on top
                    player.bounce()
                    audio.play("jump")
                    if (p.isDisappearingCloud()) { p.active = false; AssetUsageTracker.record("doodle_jump/platforms/platform_cloud_01.png") }
                    AssetUsageTracker.record("doodle_jump/platforms/platform_${p.type.name.lowercase()}.png"); break
                }
            }
        }
    }

    /**
     * Applies exactly one death/revive transaction.
     * Returns true when the collision loop must stop for this frame.
     */
    private fun triggerDeath(): Boolean {
        if (gameState != DoodleGameState.PLAYING || isContinuePromptActive) return true

        if (player.invincibleTimer > 0f) {
            // Safety: if the player somehow falls out while invincible, restore them once.
            if (player.y > screenHeight) findSafeRevivePlatform()
            return true
        }

        if (heartCount > 0) {
            heartCount--
            savePersistentData()
            findSafeRevivePlatform()
            player.setInvincibility(3f)
            showNotification("EXTRA LIFE USED ❤️", true)
            return true
        }

        if (gemCount > 0) {
            isContinuePromptActive = true
            return true
        }

        gameState = DoodleGameState.GAME_OVER
        audio.play("game_over")
        return true
    }

    private fun findSafeRevivePlatform() {
        // Find a platform near the vertical middle of the screen
        val targetY = screenHeight * 0.5f
        val safePlat: DoodlePlatform? = platforms.filter { it.active }.minByOrNull { abs(it.y - targetY) }
        
        if (safePlat != null) {
            val px: Float = safePlat.x
            val py: Float = safePlat.y
            val pw: Float = safePlat.width
            player.x = px + (pw - player.width) / 2f
            player.y = py - player.height
            player.velocityY = -600f // Upward boost on revive
        } else {
            // Fallback if no active platform
            player.y = screenHeight * 0.4f
            player.velocityY = -800f
        }
    }

    private fun refreshScoreAndBest() {
        score = (maxHeightReached / 10f * selectedDifficulty.scrollSpeedMultiplier).toInt() + starBonusScore
        if (score > highScore) {
            highScore = score
            savePersistentData()
        }
    }

    private fun updateCamera() {
        val cameraLine = screenHeight * 0.38f
        if (player.y < cameraLine) {
            val difference = cameraLine - player.y
            player.y += difference
            for (platform in platforms) platform.y += difference
            for (item in items) item.y += difference
            for (enemy in enemies) enemy.shiftWorldDown(difference)
            for (dec in decorations) { dec.y += difference * dec.scrollSpeed; if (dec.y > screenHeight + 200f) { dec.y = -200f; dec.x = random.nextFloat() * screenWidth } }
            worldOffset += difference
            if (worldOffset > maxHeightReached) {
                maxHeightReached = worldOffset
                score = (maxHeightReached / 10f * selectedDifficulty.scrollSpeedMultiplier).toInt() + starBonusScore
            }
        }
    }

    private fun removeOldEntities() {
        platforms.removeAll { it.y > screenHeight + 200f }
        items.removeAll { it.y > screenHeight + 200f || !it.active }
        enemies.removeAll { it.y > screenHeight + 300f || !it.active }
    }

    private fun generatePlatformsAbove() {
        if (platforms.isEmpty()) return
        var h = platforms.minBy { it.y }
        while (h.y > -screenHeight) { generateNextReachablePlatform(h); h = platforms.minBy { it.y } }
    }

    private fun checkGameOver() { if (player.y > screenHeight + 100f) triggerDeath() }

    override fun onDraw(canvas: Canvas) {
        if (gameState == DoodleGameState.HOME) {
            drawMenuBackdrop(canvas)
            if (isShopActive) drawShopOverlay(canvas) else drawHomeScreen(canvas)
            return
        }
        if (gameState == DoodleGameState.SETTINGS) {
            drawMenuBackdrop(canvas)
            drawSettingsScreen(canvas)
            return
        }

        drawBackground(canvas)
        drawParallaxClouds(canvas)
        drawPlatforms(canvas)
        drawItems(canvas)
        drawEnemies(canvas)
        player.draw(canvas)

        if (isContinuePromptActive) {
            drawContinuePrompt(canvas)
        } else if (isShopActive) {
            drawShopOverlay(canvas)
        } else {
            if (gameState == DoodleGameState.READY) {
                drawReadyScreen(canvas)
            } else {
                drawHUD(canvas)
                when (gameState) {
                    DoodleGameState.PAUSED -> drawPauseScreen(canvas)
                    DoodleGameState.GAME_OVER -> drawGameOverScreen(canvas)
                    else -> {}
                }
            }
        }
    }

    private fun drawBackground(canvas: Canvas) {
        canvas.drawColor(Color.rgb(160, 215, 250))
        val horizonBitmaps = listOfNotNull(backgroundMountain, backgroundCity)
        for ((idx, bitmap) in horizonBitmaps.withIndex()) {
            val ratio = bitmap.width.toFloat() / bitmap.height.toFloat()
            val w = screenWidth
            val h = screenWidth / ratio
            val parallax = if (idx == 0) 0.05f else 0.15f
            val scroll = (worldOffset * parallax) % h
            canvas.drawBitmap(bitmap, null, RectF(0f, max(0f, screenHeight - h + scroll), w, screenHeight + scroll), paint)
            if (bitmap == backgroundCity) AssetUsageTracker.record("doodle_jump/environment/space_city.png")
            if (bitmap == backgroundMountain) AssetUsageTracker.record("doodle_jump/environment/mountain.png")
        }
        moonBm?.let {
            val offset = (worldOffset * 0.02f) % (screenHeight + 200f)
            canvas.drawBitmap(it, null, RectF(screenWidth - 140f, 40f + offset, screenWidth - 20f, 160f + offset), paint)
            AssetUsageTracker.record("doodle_jump/environment/moon.png")
        }
    }

    private fun drawParallaxClouds(canvas: Canvas) {
        for (dec in decorations) {
            dec.bitmap?.let {
                tempRect.set(dec.x, dec.y, dec.x + dec.w, dec.y + dec.h)
                canvas.drawBitmap(it, null, tempRect, paint)
                if (it == blueStarBm) AssetUsageTracker.record("doodle_jump/decoration/blue_star.png")
                if (it == pinkStarBm) AssetUsageTracker.record("doodle_jump/decoration/pink_star.png")
                if (it == purpleStarBm) AssetUsageTracker.record("doodle_jump/decoration/purple_star.png")
                if (it == cloudSmall1Bm) AssetUsageTracker.record("doodle_jump/environment/cloud_small_01.png")
                if (it == cloudSmall2Bm) AssetUsageTracker.record("doodle_jump/environment/cloud_small_02.png")
                if (it == islandSmall1Bm) AssetUsageTracker.record("doodle_jump/environment/floating_island_small_01.png")
                if (it == islandSmall2Bm) AssetUsageTracker.record("doodle_jump/environment/floating_island_small_02.png")
                if (it == islandSmall3Bm) AssetUsageTracker.record("doodle_jump/environment/floating_island_small_03.png")
            }
        }
        cloudLargeBm?.let {
            AssetUsageTracker.record("doodle_jump/environment/cloud_large.png")
            val y = screenHeight * 0.15f
            canvas.drawBitmap(it, null, RectF(worldOffset * 0.1f % screenWidth - 200f, y, worldOffset * 0.1f % screenWidth + 100f, y + 120f), paint)
        }
        cloudMediumBm?.let {
            AssetUsageTracker.record("doodle_jump/environment/cloud_medium.png")
            val y = screenHeight * 0.32f
            canvas.drawBitmap(it, null, RectF(worldOffset * 0.18f % screenWidth - 150f, y, worldOffset * 0.18f % screenWidth + 80f, y + 90f), paint)
        }
        islandLargeBm?.let {
            AssetUsageTracker.record("doodle_jump/environment/floating_island_large.png")
            canvas.drawBitmap(it, null, RectF(30f, screenHeight * 0.22f, 180f, screenHeight * 0.22f + 100f), paint)
        }
    }

    private fun drawPlatforms(canvas: Canvas) { platforms.forEach { it.draw(canvas) } }
    private fun drawItems(canvas: Canvas) {
        items.forEach { it.draw(canvas)
            val b = "doodle_jump/collectibles/"; val p = "doodle_jump/powerups/"
            when (it.type) {
                ItemType.COIN -> AssetUsageTracker.record("${b}coin_01.png")
                ItemType.GEM -> AssetUsageTracker.record("${b}gem.png")
                ItemType.HEART -> AssetUsageTracker.record("${b}heart.png")
                ItemType.STAR -> AssetUsageTracker.record("${b}star.png")
                ItemType.STAR_2 -> AssetUsageTracker.record("${b}star_2.png")
                ItemType.STAR_SPECIAL -> AssetUsageTracker.record("${b}star_special.png")
                ItemType.SPRING -> AssetUsageTracker.record("${p}spring.png")
                ItemType.ROCKET -> AssetUsageTracker.record("${p}rocket_powerup.png")
                ItemType.SHIELD -> AssetUsageTracker.record("${p}shield.png")
                ItemType.MAGNET -> AssetUsageTracker.record("${p}magnet.png")
            }
        }
    }
    private fun drawEnemies(canvas: Canvas) {
        enemies.forEach { it.draw(canvas)
            val b = "doodle_jump/enemies/"
            when (it.type) {
                EnemyType.ALIEN -> AssetUsageTracker.record("${b}enemy_alien.png")
                EnemyType.BAT -> AssetUsageTracker.record("${b}enemy_bat.png")
                EnemyType.BAT_PURPLE -> AssetUsageTracker.record("${b}enemy_bat_purple.png")
                EnemyType.BEE -> AssetUsageTracker.record("${b}enemy_bee.png")
                EnemyType.MONSTER -> AssetUsageTracker.record("${b}enemy_monster.png")
                EnemyType.SPIKE -> AssetUsageTracker.record("${b}enemy_spike.png")
                EnemyType.UFO -> { AssetUsageTracker.record("${b}enemy_ufo.png"); if (it.projectileActive) AssetUsageTracker.record("doodle_jump/effects/enemy_projectile.png") }
            }
            if (it.isDefeated) AssetUsageTracker.record("doodle_jump/effects/explosion.png")
        }
    }

    private fun drawHUD(canvas: Canvas) {
        uiPaint.textAlign = Paint.Align.LEFT; uiPaint.textSize = 36f; uiPaint.color = Color.WHITE; uiPaint.setShadowLayer(4f, 2f, 2f, Color.BLACK)
        canvas.drawText("SCORE $score", 125f, 55f, uiPaint); uiPaint.textAlign = Paint.Align.RIGHT; canvas.drawText("HI $highScore", screenWidth - 130f, 55f, uiPaint)
        
        uiPaint.textAlign = Paint.Align.LEFT; uiPaint.textSize = 24f
        canvas.drawText("🪙 $coinCount", 125f, 100f, uiPaint)
        uiPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("❤️ x$heartCount", screenWidth - 130f, 100f, uiPaint)
        
        uiPaint.clearShadowLayer()

        // Back Button
        buttonPaint.style = Paint.Style.FILL; buttonPaint.color = Color.argb(140, 20, 25, 35)
        canvas.drawRoundRect(backButtonRect, 10f, 10f, buttonPaint)
        buttonPaint.style = Paint.Style.STROKE; buttonPaint.color = Color.WHITE; canvas.drawRoundRect(backButtonRect, 10f, 10f, buttonPaint)
        uiPaint.textAlign = Paint.Align.CENTER; uiPaint.textSize = 18f; uiPaint.color = Color.WHITE
        canvas.drawText("BACK", backButtonRect.centerX(), backButtonRect.centerY() + 6f, uiPaint)
        buttonPaint.style = Paint.Style.FILL

        // Inventory Strip (Shield, Gem, Jetpack)
        val stripW = 340f
        val stripH = 50f
        val stripX = 20f
        val stripY = 120f
        
        buttonPaint.color = Color.argb(120, 20, 30, 50)
        canvas.drawRoundRect(stripX, stripY, stripX + stripW, stripY + stripH, 15f, 15f, buttonPaint)
        buttonPaint.style = Paint.Style.STROKE; buttonPaint.color = Color.argb(150, 255, 255, 255); buttonPaint.strokeWidth = 2f
        canvas.drawRoundRect(stripX, stripY, stripX + stripW, stripY + stripH, 15f, 15f, buttonPaint)
        buttonPaint.style = Paint.Style.FILL

        val iconSize = 34f
        val itemX = stripX + 15f
        val itemY = stripY + (stripH - iconSize) / 2f
        val gap = 110f

        // Shield
        shieldBm?.let { canvas.drawBitmap(it, null, RectF(itemX, itemY, itemX + iconSize, itemY + iconSize), null) }
        uiPaint.textAlign = Paint.Align.LEFT; uiPaint.textSize = 22f; uiPaint.color = Color.WHITE
        canvas.drawText("x$shieldCount", itemX + iconSize + 5f, stripY + 33f, uiPaint)

        // Gem
        gemBm?.let { canvas.drawBitmap(it, null, RectF(itemX + gap, itemY, itemX + gap + iconSize, itemY + iconSize), null) }
        canvas.drawText("x$gemCount", itemX + gap + iconSize + 5f, stripY + 33f, uiPaint)

        // Jetpack
        rocketBm?.let { canvas.drawBitmap(it, null, RectF(itemX + gap * 2, itemY, itemX + gap * 2 + iconSize, itemY + iconSize), null) }
        val jetLabel = if (isJetpackModeActive) "∞" else "x$jetpackCount"
        canvas.drawText(jetLabel, itemX + gap * 2 + iconSize + 5f, stripY + 33f, uiPaint)

        if (jetpackCount > 0 && gameState == DoodleGameState.PLAYING) {
            buttonPaint.style = Paint.Style.FILL
            buttonPaint.color = Color.rgb(255, 145, 35)
            canvas.drawRoundRect(jetpackActivateRect, 14f, 14f, buttonPaint)
            buttonPaint.style = Paint.Style.STROKE
            buttonPaint.strokeWidth = 2f
            buttonPaint.color = Color.WHITE
            canvas.drawRoundRect(jetpackActivateRect, 14f, 14f, buttonPaint)
            buttonPaint.style = Paint.Style.FILL
            uiPaint.textAlign = Paint.Align.CENTER
            uiPaint.textSize = 20f
            uiPaint.isFakeBoldText = true
            uiPaint.color = Color.WHITE
            canvas.drawText("USE 🚀  x$jetpackCount", jetpackActivateRect.centerX(), jetpackActivateRect.centerY() + 7f, uiPaint)
            uiPaint.isFakeBoldText = false
        }

        // Draw In-game Notification
        currentNotification?.let {
            uiPaint.textAlign = Paint.Align.CENTER
            uiPaint.textSize = 34f
            uiPaint.color = Color.WHITE
            val alpha = (min(1f, it.timer * 2f) * 255).toInt()
            uiPaint.alpha = alpha
            uiPaint.setShadowLayer(5f, 0f, 0f, Color.BLACK)
            canvas.drawText(it.text, screenWidth / 2f, 220f, uiPaint) // Avoid overlap
            uiPaint.clearShadowLayer()
            uiPaint.alpha = 255
        }

        buttonPaint.style = Paint.Style.FILL; buttonPaint.color = if (isJetpackModeActive) Color.rgb(255, 152, 0) else if (isDeveloperModeActive) Color.rgb(76, 175, 80) else Color.argb(140, 20, 25, 35)
        canvas.drawRoundRect(devButtonRect, 10f, 10f, buttonPaint)
        buttonPaint.style = Paint.Style.STROKE; buttonPaint.color = Color.WHITE; canvas.drawRoundRect(devButtonRect, 10f, 10f, buttonPaint)
        uiPaint.textAlign = Paint.Align.CENTER; uiPaint.textSize = 18f; uiPaint.color = Color.WHITE
        canvas.drawText(if (isJetpackModeActive) "JETPACK ON" else if (isDeveloperModeActive) "DEV ON" else "DEV", devButtonRect.centerX(), devButtonRect.centerY() + 6f, uiPaint)

        // Pause Button (Only during gameplay)
        if (gameState == DoodleGameState.PLAYING) {
            buttonPaint.style = Paint.Style.FILL; buttonPaint.color = Color.argb(140, 20, 25, 35)
            canvas.drawRoundRect(pauseButtonRect, 10f, 10f, buttonPaint)
            buttonPaint.style = Paint.Style.STROKE; buttonPaint.color = Color.WHITE; canvas.drawRoundRect(pauseButtonRect, 10f, 10f, buttonPaint)
            uiPaint.textAlign = Paint.Align.CENTER; uiPaint.textSize = 18f; uiPaint.color = Color.WHITE
            canvas.drawText("PAUSE", pauseButtonRect.centerX(), pauseButtonRect.centerY() + 6f, uiPaint)
        }

        if (gameState == DoodleGameState.READY) {
            buttonPaint.style = Paint.Style.FILL; buttonPaint.color = Color.argb(180, 100, 100, 255); canvas.drawRoundRect(shopButtonRect, 12f, 12f, buttonPaint)
            uiPaint.color = Color.WHITE; uiPaint.textSize = 24f; canvas.drawText("SHOP", shopButtonRect.centerX(), shopButtonRect.centerY() + 8f, uiPaint)
        }
    }

    private val shopPanelRect = RectF()

    private fun drawShopOverlay(canvas: Canvas) {
        canvas.drawColor(Color.argb(200, 0, 0, 0))
        
        // Define Shop Panel
        val pw = screenWidth * 0.9f
        val ph = screenHeight * 0.8f
        shopPanelRect.set((screenWidth - pw) / 2f, (screenHeight - ph) / 2f, (screenWidth + pw) / 2f, (screenHeight + ph) / 2f)
        
        shopPaint.style = Paint.Style.FILL
        shopPaint.color = Color.argb(245, 15, 20, 35)
        canvas.drawRoundRect(shopPanelRect, 40f, 40f, shopPaint)
        shopPaint.style = Paint.Style.STROKE
        shopPaint.strokeWidth = 3f
        shopPaint.color = Color.argb(180, 0, 255, 255)
        canvas.drawRoundRect(shopPanelRect, 40f, 40f, shopPaint)
        shopPaint.style = Paint.Style.FILL

        uiPaint.textAlign = Paint.Align.CENTER
        uiPaint.color = Color.WHITE
        uiPaint.textSize = 50f
        uiPaint.isFakeBoldText = true
        canvas.drawText("SPACE SHOP", screenWidth / 2f, shopPanelRect.top + 80f, uiPaint)

        uiPaint.textSize = 28f
        uiPaint.color = Color.rgb(255, 215, 0)
        canvas.drawText("🪙 COINS: $coinCount", screenWidth / 2f, shopPanelRect.top + 130f, uiPaint)

        val itemData = listOf(
            Triple("GEM", "Continue", 100),
            Triple("HEART", "Extra Life", 150),
            Triple("SHIELD", "Protection", 200),
            Triple("JETPACK", "Power Flight", 250)
        )
        val ownedCounts = listOf(gemCount, heartCount, shieldCount, jetpackCount)
        val icons = listOf(gemBm, heartBm, shieldBm, rocketBm)

        val startY = shopPanelRect.top + 180f
        val cardH = 120f
        val cardS = 25f

        for (i in itemData.indices) {
            val top = startY + i * (cardH + cardS)
            val rect = RectF(shopPanelRect.left + 30f, top, shopPanelRect.right - 30f, top + cardH)
            
            shopPaint.color = Color.argb(120, 30, 45, 70)
            canvas.drawRoundRect(rect, 25f, 25f, shopPaint)

            icons[i]?.let {
                val isize = 80f
                canvas.drawBitmap(it, null, RectF(rect.left + 20f, rect.centerY() - isize / 2f, rect.left + 20f + isize, rect.centerY() + isize / 2f), null)
            }

            uiPaint.textAlign = Paint.Align.LEFT
            uiPaint.color = Color.WHITE
            uiPaint.textSize = 34f
            canvas.drawText(itemData[i].first, rect.left + 120f, rect.top + 45f, uiPaint)
            
            uiPaint.textSize = 20f
            uiPaint.color = Color.argb(200, 255, 255, 255)
            canvas.drawText(itemData[i].second, rect.left + 120f, rect.top + 72f, uiPaint)

            uiPaint.textSize = 17f
            uiPaint.color = Color.rgb(255, 215, 0)
            canvas.drawText("${itemData[i].third} Coins  •  Owned: ${ownedCounts[i]}", rect.left + 120f, rect.top + 105f, uiPaint)

            val buyBtn = RectF(rect.right - 150f, rect.centerY() - 35f, rect.right - 25f, rect.centerY() + 35f)
            buttonPaint.color = if (coinCount >= itemData[i].third) Color.rgb(76, 175, 80) else Color.GRAY
            canvas.drawRoundRect(buyBtn, 15f, 15f, buttonPaint)
            
            uiPaint.textAlign = Paint.Align.CENTER
            uiPaint.color = Color.WHITE
            uiPaint.textSize = 24f
            canvas.drawText("BUY", buyBtn.centerX(), buyBtn.centerY() + 10f, uiPaint)
        }

        uiPaint.color = Color.rgb(255, 100, 100)
        uiPaint.textSize = 26f
        canvas.drawText("TAP OUTSIDE TO CLOSE", screenWidth / 2f, shopPanelRect.bottom - 40f, uiPaint)
        uiPaint.isFakeBoldText = false
    }

    private fun drawContinuePrompt(canvas: Canvas) {
        canvas.drawColor(Color.argb(180, 0, 0, 0)); uiPaint.textAlign = Paint.Align.CENTER; uiPaint.color = Color.WHITE; uiPaint.textSize = 48f; canvas.drawText("CONTINUE?", screenWidth / 2f, screenHeight * 0.45f, uiPaint)
        uiPaint.textSize = 28f; canvas.drawText("COST: 1 GEM (Owned: $gemCount)", screenWidth / 2f, screenHeight * 0.52f, uiPaint); buttonPaint.color = Color.GREEN; canvas.drawRoundRect(continueRect, 20f, 20f, buttonPaint)
        uiPaint.color = Color.BLACK; canvas.drawText("YES", continueRect.centerX(), continueRect.centerY() + 10f, uiPaint); uiPaint.color = Color.WHITE; canvas.drawText("TAP ELSEWHERE TO EXIT", screenWidth / 2f, screenHeight * 0.85f, uiPaint)
    }

    private fun drawMenuBackdrop(canvas: Canvas) {
        canvas.drawColor(Color.rgb(5, 8, 28))
        val bitmap = menuSpaceBackground
        if (bitmap != null && bitmap.width > 0 && bitmap.height > 0) {
            val srcRatio = bitmap.width.toFloat() / bitmap.height
            val dstRatio = screenWidth / screenHeight
            val src = if (srcRatio > dstRatio) {
                val cropW = (bitmap.height * dstRatio).toInt().coerceAtLeast(1)
                Rect((bitmap.width - cropW) / 2, 0, (bitmap.width + cropW) / 2, bitmap.height)
            } else {
                val cropH = (bitmap.width / dstRatio).toInt().coerceAtLeast(1)
                Rect(0, (bitmap.height - cropH) / 2, bitmap.width, (bitmap.height + cropH) / 2)
            }
            canvas.drawBitmap(bitmap, src, RectF(0f, 0f, screenWidth, screenHeight), paint)
        }
        buttonPaint.style = Paint.Style.FILL
        buttonPaint.color = Color.argb(105, 2, 5, 24)
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, buttonPaint)
        // A subtle lower glow gives the menu depth without obscuring the supplied art.
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, screenHeight * 0.45f, 0f, screenHeight,
                intArrayOf(Color.TRANSPARENT, Color.argb(115, 30, 35, 125)), null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, screenHeight * 0.45f, screenWidth, screenHeight, glow)
    }

    private fun drawMenuButton(canvas: Canvas, rect: RectF, label: String, accent: Int, subtitle: String? = null) {
        buttonPaint.style = Paint.Style.FILL
        buttonPaint.color = Color.argb(225, 13, 22, 52)
        canvas.drawRoundRect(rect, 22f, 22f, buttonPaint)
        buttonPaint.style = Paint.Style.STROKE
        buttonPaint.strokeWidth = 2.5f
        buttonPaint.color = accent
        canvas.drawRoundRect(rect, 22f, 22f, buttonPaint)
        buttonPaint.style = Paint.Style.FILL
        uiPaint.textAlign = Paint.Align.CENTER
        uiPaint.color = Color.WHITE
        uiPaint.textSize = if (subtitle == null) 25f else 27f
        uiPaint.isFakeBoldText = true
        val baseline = if (subtitle == null) rect.centerY() + 9f else rect.centerY() - 3f
        canvas.drawText(label, rect.centerX(), baseline, uiPaint)
        if (subtitle != null) {
            uiPaint.textSize = 13f
            uiPaint.color = Color.rgb(185, 208, 255)
            uiPaint.isFakeBoldText = false
            canvas.drawText(subtitle, rect.centerX(), rect.centerY() + 21f, uiPaint)
        }
        uiPaint.isFakeBoldText = false
    }

    private fun drawHomeScreen(canvas: Canvas) {
        uiPaint.textAlign = Paint.Align.CENTER
        uiPaint.setShadowLayer(12f, 0f, 0f, Color.rgb(0, 190, 255))
        uiPaint.color = Color.WHITE
        uiPaint.textSize = (screenWidth * 0.105f).coerceIn(38f, 62f)
        uiPaint.isFakeBoldText = true
        canvas.drawText("DOODLE JUMP", screenWidth / 2f, screenHeight * 0.19f, uiPaint)
        uiPaint.color = Color.rgb(105, 225, 255)
        uiPaint.textSize = (screenWidth * 0.095f).coerceIn(34f, 56f)
        canvas.drawText("ASTRO", screenWidth / 2f, screenHeight * 0.255f, uiPaint)
        uiPaint.clearShadowLayer()
        uiPaint.isFakeBoldText = false
        uiPaint.color = Color.rgb(225, 235, 255)
        uiPaint.textSize = 17f
        canvas.drawText("A COSMIC ARCADE ADVENTURE", screenWidth / 2f, screenHeight * 0.30f, uiPaint)

        val statsY = screenHeight * 0.385f
        val statRect = RectF(screenWidth * 0.12f, statsY - 34f, screenWidth * 0.88f, statsY + 28f)
        buttonPaint.color = Color.argb(180, 8, 15, 40)
        canvas.drawRoundRect(statRect, 18f, 18f, buttonPaint)
        uiPaint.textSize = 16f
        uiPaint.color = Color.rgb(255, 225, 120)
        canvas.drawText("COINS  $coinCount     •     GEMS  $gemCount", screenWidth / 2f, statsY - 5f, uiPaint)
        uiPaint.textSize = 14f
        uiPaint.color = Color.rgb(220, 232, 255)
        canvas.drawText("HEARTS $heartCount  •  SHIELDS $shieldCount  •  JETPACKS $jetpackCount", screenWidth / 2f, statsY + 21f, uiPaint)
        uiPaint.textSize = 15f
        uiPaint.color = Color.WHITE
        canvas.drawText("BEST  $highScore     •     ${selectedDifficulty.displayName}", screenWidth / 2f, screenHeight * 0.455f, uiPaint)

        drawMenuButton(canvas, homePlayRect, "PLAY", Color.rgb(50, 220, 255), "START YOUR SPACE JOURNEY")
        drawMenuButton(canvas, homeShopRect, "SPACE SHOP", Color.rgb(255, 194, 70))
        drawMenuButton(canvas, homeSettingsRect, "SETTINGS", Color.rgb(183, 125, 255))
        drawMenuButton(canvas, homeExitRect, "EXIT GAME", Color.rgb(255, 105, 125))

        uiPaint.textSize = 13f
        uiPaint.color = Color.rgb(190, 205, 235)
        canvas.drawText("OFFLINE • SINGLE PLAYER", screenWidth / 2f, screenHeight * 0.965f, uiPaint)
    }

    private fun drawSettingsScreen(canvas: Canvas) {
        uiPaint.textAlign = Paint.Align.CENTER
        uiPaint.color = Color.WHITE
        uiPaint.textSize = 42f
        uiPaint.isFakeBoldText = true
        canvas.drawText("SETTINGS", screenWidth / 2f, screenHeight * 0.25f, uiPaint)
        uiPaint.isFakeBoldText = false
        uiPaint.textSize = 17f
        uiPaint.color = Color.rgb(200, 215, 245)
        canvas.drawText("Customize your game experience", screenWidth / 2f, screenHeight * 0.30f, uiPaint)
        drawAudioToggle(canvas, settingsMusicRect, "MUSIC", audio.musicEnabled)
        drawAudioToggle(canvas, settingsEffectsRect, "SOUND EFFECTS", audio.effectsEnabled)
        drawMenuButton(canvas, settingsBackRect, "BACK TO HOME", Color.rgb(50, 220, 255))
    }

    private fun drawReadyScreen(canvas: Canvas) {
        menuSpaceBackground?.let { bitmap ->
            val srcRatio = bitmap.width.toFloat() / bitmap.height
            val dstRatio = screenWidth / screenHeight
            val src = if (srcRatio > dstRatio) {
                val cropW = (bitmap.height * dstRatio).toInt()
                Rect((bitmap.width - cropW) / 2, 0, (bitmap.width + cropW) / 2, bitmap.height)
            } else {
                val cropH = (bitmap.width / dstRatio).toInt()
                Rect(0, (bitmap.height - cropH) / 2, bitmap.width, (bitmap.height + cropH) / 2)
            }
            canvas.drawBitmap(bitmap, src, RectF(0f, 0f, screenWidth, screenHeight), paint)
            buttonPaint.color = Color.argb(72, 3, 8, 28)
            canvas.drawRect(0f, 0f, screenWidth, screenHeight, buttonPaint)
        }
        uiPaint.textAlign = Paint.Align.CENTER; uiPaint.color = Color.WHITE; uiPaint.setShadowLayer(5f, 3f, 3f, Color.BLACK); uiPaint.textSize = 52f; canvas.drawText("DOODLE JUMP ASTRO", screenWidth / 2f, screenHeight * 0.28f, uiPaint)
        uiPaint.textSize = 28f; canvas.drawText("SPACE ARCADE ADVENTURE", screenWidth / 2f, screenHeight * 0.36f, uiPaint); uiPaint.clearShadowLayer()
        uiPaint.textSize = 20f
        canvas.drawText("CHOOSE DIFFICULTY", screenWidth / 2f, screenHeight * 0.435f, uiPaint)
        drawDifficultyButton(canvas, easyRect, DoodleDifficulty.EASY); drawDifficultyButton(canvas, normalRect, DoodleDifficulty.NORMAL); drawDifficultyButton(canvas, hardRect, DoodleDifficulty.HARD); drawDifficultyButton(canvas, ultraRect, DoodleDifficulty.ULTRA_HARD)
        drawMenuButton(canvas, readyStartRect, "START GAME", Color.rgb(50, 220, 255))
        drawMenuButton(canvas, readyBackRect, "BACK", Color.rgb(180, 190, 220))
    }

    private fun drawAudioToggle(canvas: Canvas, rect: RectF, label: String, enabled: Boolean) {
        buttonPaint.style = Paint.Style.FILL
        buttonPaint.color = if (enabled) Color.argb(210, 13, 115, 145) else Color.argb(190, 65, 65, 80)
        canvas.drawRoundRect(rect, 18f, 18f, buttonPaint)
        buttonPaint.style = Paint.Style.STROKE
        buttonPaint.strokeWidth = 2f
        buttonPaint.color = Color.argb(220, 130, 235, 255)
        canvas.drawRoundRect(rect, 18f, 18f, buttonPaint)
        buttonPaint.style = Paint.Style.FILL
        uiPaint.textAlign = Paint.Align.CENTER
        uiPaint.textSize = 20f
        uiPaint.color = Color.WHITE
        canvas.drawText("$label: ${if (enabled) "ON" else "OFF"}", rect.centerX(), rect.centerY() + 7f, uiPaint)
    }

    private fun drawDifficultyButton(canvas: Canvas, rect: RectF, diff: DoodleDifficulty) {
        val sel = (selectedDifficulty == diff); buttonPaint.style = Paint.Style.FILL; buttonPaint.color = if (sel) Color.rgb(76, 175, 80) else Color.argb(160, 20, 25, 35); canvas.drawRoundRect(rect, 24f, 20f, buttonPaint)
        buttonPaint.style = Paint.Style.STROKE; buttonPaint.strokeWidth = if (sel) 4f else 2f; buttonPaint.color = Color.WHITE; canvas.drawRoundRect(rect, 24f, 20f, buttonPaint)
        uiPaint.textAlign = Paint.Align.CENTER; uiPaint.textSize = 28f; uiPaint.color = Color.WHITE; uiPaint.isFakeBoldText = sel; canvas.drawText(diff.displayName, rect.centerX(), rect.centerY() + 10f, uiPaint)
    }

    private fun drawPauseScreen(canvas: Canvas) {
        canvas.drawColor(Color.argb(150, 0, 0, 0))
        uiPaint.textAlign = Paint.Align.CENTER; uiPaint.textSize = 52f; uiPaint.color = Color.WHITE; uiPaint.setShadowLayer(5f, 3f, 3f, Color.BLACK)
        canvas.drawText("GAME PAUSED", screenWidth / 2f, screenHeight * 0.35f, uiPaint)
        uiPaint.clearShadowLayer()

        // Resume Button
        buttonPaint.style = Paint.Style.FILL; buttonPaint.color = Color.rgb(76, 175, 80)
        canvas.drawRoundRect(resumeBtnRect, 15f, 15f, buttonPaint)
        uiPaint.textSize = 30f; uiPaint.color = Color.WHITE; uiPaint.isFakeBoldText = true
        canvas.drawText("RESUME", resumeBtnRect.centerX(), resumeBtnRect.centerY() + 10f, uiPaint)

        // Restart Button
        buttonPaint.color = Color.rgb(33, 150, 243)
        canvas.drawRoundRect(restartPauseBtnRect, 15f, 15f, buttonPaint)
        uiPaint.color = Color.WHITE; uiPaint.textSize = 30f; uiPaint.isFakeBoldText = true
        canvas.drawText("RESTART", restartPauseBtnRect.centerX(), restartPauseBtnRect.centerY() + 10f, uiPaint)
        
        // Back Button in Pause Menu
        val backMenuRect = RectF(restartPauseBtnRect.left, restartPauseBtnRect.bottom + 25f, restartPauseBtnRect.right, restartPauseBtnRect.bottom + 25f + 70f)
        buttonPaint.color = Color.rgb(100, 100, 100)
        canvas.drawRoundRect(backMenuRect, 15f, 15f, buttonPaint)
        canvas.drawText("BACK TO HOME", backMenuRect.centerX(), backMenuRect.centerY() + 10f, uiPaint)
        uiPaint.isFakeBoldText = false
    }

    private fun drawGameOverScreen(canvas: Canvas) {
        uiPaint.textAlign = Paint.Align.CENTER; uiPaint.color = Color.WHITE; uiPaint.setShadowLayer(5f, 3f, 3f, Color.BLACK); uiPaint.textSize = 48f; canvas.drawText("GAME OVER", screenWidth / 2f, screenHeight * 0.32f, uiPaint)
        if (score >= highScore && score > 0) { uiPaint.textSize = 34f; uiPaint.color = Color.rgb(255, 215, 0); canvas.drawText("★ NEW BEST! ★", screenWidth / 2f, screenHeight * 0.40f, uiPaint); uiPaint.color = Color.WHITE }
        uiPaint.textSize = 28f; canvas.drawText("Difficulty: ${selectedDifficulty.displayName}", screenWidth / 2f, screenHeight * 0.46f, uiPaint); canvas.drawText("Final Score: $score", screenWidth / 2f, screenHeight * 0.51f, uiPaint); canvas.drawText("Best: $highScore", screenWidth / 2f, screenHeight * 0.56f, uiPaint)
        uiPaint.clearShadowLayer(); buttonPaint.style = Paint.Style.FILL; buttonPaint.color = Color.WHITE; canvas.drawRoundRect(restartButton, 20f, 20f, buttonPaint); uiPaint.textSize = 28f; uiPaint.color = Color.DKGRAY; canvas.drawText("RESTART", restartButton.centerX(), restartButton.centerY() + 10f, uiPaint)
        drawMenuButton(canvas, gameOverHomeRect, "HOME", Color.rgb(80, 205, 255))
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x; val y = event.y
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            if ((gameState == DoodleGameState.PLAYING || gameState == DoodleGameState.PAUSED || gameState == DoodleGameState.GAME_OVER) && devButtonRect.contains(x, y)) { handleDevButtonTap(); return true }
            
            // In-game BACK returns to the title screen instead of unexpectedly closing the app.
            if ((gameState == DoodleGameState.PLAYING || gameState == DoodleGameState.READY || gameState == DoodleGameState.GAME_OVER) && backButtonRect.contains(x, y)) {
                returnToHome()
                return true
            }

            if (gameState == DoodleGameState.PLAYING && pauseButtonRect.contains(x, y)) {
                pauseGame()
                return true
            }

            if (gameState == DoodleGameState.PLAYING && jetpackCount > 0 && jetpackActivateRect.contains(x, y)) {
                if (!isJetpackModeActive && player.jetpackTimer <= 0f && !player.isJetpackFlightActive) {
                    jetpackCount--
                    savePersistentData()
                    player.activateJetpack(4f)
                    showNotification("STORED JETPACK ACTIVATED! 🚀", true)
                } else {
                    showNotification("JETPACK ALREADY ACTIVE", false)
                }
                invalidate()
                return true
            }

            if (gameState == DoodleGameState.PAUSED) {
                if (resumeBtnRect.contains(x, y)) {
                    resumeGame()
                    return true
                }
                if (restartPauseBtnRect.contains(x, y)) {
                    startNewGame()
                    gameState = DoodleGameState.PLAYING
                    lastFrameTime = System.nanoTime()
                    return true
                }
                
                val backMenuRect = RectF(restartPauseBtnRect.left, restartPauseBtnRect.bottom + 25f, restartPauseBtnRect.right, restartPauseBtnRect.bottom + 25f + 70f)
                if (backMenuRect.contains(x, y)) {
                    returnToHome()
                    return true
                }
                
                return true // Consume all taps while paused
            }

            if (isShopActive) {
                // BUY Buttons Detection within Shop Panel
                val startY = shopPanelRect.top + 180f
                val cardH = 120f
                val cardS = 25f
                
                val now = System.currentTimeMillis()
                if (now - lastPurchaseTime > 400L) {
                    for (i in 0..3) {
                        val top = startY + i * (cardH + cardS)
                        val buyBtn = RectF(shopPanelRect.right - 150f, top + (cardH / 2f) - 35f, shopPanelRect.right - 25f, top + (cardH / 2f) + 35f)
                        if (buyBtn.contains(x, y)) {
                            lastPurchaseTime = now
                            processShopPurchase(i)
                            return true
                        }
                    }
                }

                // If tapped outside the shop panel, close it
                if (!shopPanelRect.contains(x, y)) {
                    isShopActive = false
                    return true
                }
                
                // Consuming any other tap inside the shop panel to prevent game start
                return true
            }
            if (isContinuePromptActive) {
                if (continueRect.contains(x, y) && gemCount > 0) {
                    gemCount--
                    savePersistentData()
                    isContinuePromptActive = false
                    findSafeRevivePlatform()
                    player.setInvincibility(3f)
                    showNotification("GEM USED — CONTINUE!", true)
                    return true
                }
                isContinuePromptActive = false
                gameState = DoodleGameState.GAME_OVER
                audio.play("game_over")
                return true
            }
            when (gameState) {
                DoodleGameState.HOME -> {
                    if (homePlayRect.contains(x, y)) {
                        audio.play("click")
                        startNewGame()
                        gameState = DoodleGameState.READY
                        return true
                    }
                    if (homeShopRect.contains(x, y)) { isShopActive = true; audio.play("click"); invalidate(); return true }
                    if (homeSettingsRect.contains(x, y)) { gameState = DoodleGameState.SETTINGS; audio.play("click"); invalidate(); return true }
                    if (homeExitRect.contains(x, y)) { audio.play("click"); (context as? android.app.Activity)?.finish(); return true }
                }
                DoodleGameState.SETTINGS -> {
                    if (settingsMusicRect.contains(x, y)) { audio.toggleMusic(); audio.play("click"); invalidate(); return true }
                    if (settingsEffectsRect.contains(x, y)) { audio.toggleEffects(); audio.play("click"); invalidate(); return true }
                    if (settingsBackRect.contains(x, y)) { gameState = DoodleGameState.HOME; audio.play("click"); invalidate(); return true }
                }
                DoodleGameState.READY -> {
                    if (readyStartRect.contains(x, y)) { audio.play("click"); startNewGame(); gameState = DoodleGameState.PLAYING; lastFrameTime = System.nanoTime(); return true }
                    if (readyBackRect.contains(x, y)) { gameState = DoodleGameState.HOME; audio.play("click"); invalidate(); return true }
                    when {
                        easyRect.contains(x, y) -> setSelectedDifficulty(DoodleDifficulty.EASY)
                        normalRect.contains(x, y) -> setSelectedDifficulty(DoodleDifficulty.NORMAL)
                        hardRect.contains(x, y) -> setSelectedDifficulty(DoodleDifficulty.HARD)
                        ultraRect.contains(x, y) -> setSelectedDifficulty(DoodleDifficulty.ULTRA_HARD)
                        else -> return true
                    }
                    audio.play("click"); invalidate(); return true
                }
                DoodleGameState.GAME_OVER -> {
                    if (restartButton.contains(x, y)) { startNewGame(); gameState = DoodleGameState.PLAYING; lastFrameTime = System.nanoTime(); return true }
                    if (gameOverHomeRect.contains(x, y)) { returnToHome(); return true }
                }
                DoodleGameState.PLAYING -> { if (x < screenWidth / 2f) leftPressed = true else rightPressed = true }
                DoodleGameState.PAUSED -> resumeGame()
            }
        }
        if (event.actionMasked == MotionEvent.ACTION_MOVE && gameState == DoodleGameState.PLAYING) {
            if (jetpackCount > 0 && jetpackActivateRect.contains(x, y)) {
                leftPressed = false
                rightPressed = false
            } else {
                leftPressed = (x < screenWidth / 2f)
                rightPressed = (x >= screenWidth / 2f)
            }
        }
        if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) { leftPressed = false; rightPressed = false }
        return true
    }

    private fun handleDevButtonTap() { if (!isDeveloperModeActive) showDeveloperAuthenticationDialog() else showDeveloperMenuDialog() }

    private fun processShopPurchase(index: Int) {
        val prices = listOf(100, 150, 200, 250)
        val names = listOf("Gem 💎", "Heart ❤️", "Shield 🛡️", "Jetpack 🚀")
        if (index !in prices.indices) return
        val price = prices[index]

        if (coinCount >= price) {
            coinCount -= price
            when (index) {
                0 -> gemCount++
                1 -> heartCount++
                2 -> shieldCount++
                3 -> jetpackCount++
            }
            savePersistentData()
            val purchaseMessage = if (index == 3) "Jetpack purchased and stored! x$jetpackCount" else "${names[index]} purchased! Coins: $coinCount"
            android.widget.Toast.makeText(context, "$purchaseMessage  •  Coins: $coinCount", android.widget.Toast.LENGTH_SHORT).show()
        } else {
            android.widget.Toast.makeText(context, "Not enough coins! 🪙", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDeveloperAuthenticationDialog() {
        val activity = context as? android.app.Activity ?: return
        activity.runOnUiThread {
            val editText = android.widget.EditText(context).apply { inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD; hint = "Enter password" }
            android.app.AlertDialog.Builder(context).setTitle("Developer Mode").setMessage("Enter developer password:").setView(editText).setPositiveButton("Authenticate") { _, _ -> if (editText.text.toString().trim() == "dev_selvarajan") { isDeveloperModeActive = true; showDeveloperMenuDialog() } else android.widget.Toast.makeText(context, "Invalid Password", android.widget.Toast.LENGTH_SHORT).show() }.setNegativeButton("Cancel", null).show()
        }
    }
    private fun showDeveloperMenuDialog() {
        val activity = context as? android.app.Activity ?: return
        activity.runOnUiThread {
            val label = if (isJetpackModeActive) "JETPACK MODE: ON" else "JETPACK MODE: OFF"
            android.app.AlertDialog.Builder(context).setTitle("Developer Controls").setItems(arrayOf(label)) { _, _ -> isJetpackModeActive = !isJetpackModeActive; player.isJetpackFlightActive = isJetpackModeActive; if (isJetpackModeActive && gameState == DoodleGameState.READY) { gameState = DoodleGameState.PLAYING; lastFrameTime = System.nanoTime() }; android.widget.Toast.makeText(context, "Jetpack Mode ${if (isJetpackModeActive) "ON" else "OFF"}", android.widget.Toast.LENGTH_SHORT).show() }.setNegativeButton("Close", null).show()
        }
    }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); lastFrameTime = System.nanoTime(); removeCallbacks(gameLoop); postOnAnimation(gameLoop) }
    override fun onDetachedFromWindow() {
        val ex = AssetUsageTracker.exercisedAssets.size; val d = AssetUsageTracker.discoveredAssets.size
        android.util.Log.d("DoodleAudit", "Audit: $ex / $d exercised."); removeCallbacks(gameLoop); super.onDetachedFromWindow()
    }
    fun pauseAudio() = audio.pauseMusic()
    fun resumeAudio() = audio.resumeMusic()
    fun releaseAudio() = audio.release()

    fun pauseGame() { if (gameState == DoodleGameState.PLAYING) gameState = DoodleGameState.PAUSED; leftPressed = false; rightPressed = false }
    fun resumeGame() {
        if (gameState == DoodleGameState.PAUSED) gameState = DoodleGameState.PLAYING
        lastFrameTime = 0L // Re-base timestamp to prevent physics skip
        removeCallbacks(gameLoop)
        postOnAnimation(gameLoop)
    }
}
