package com.anime.music.doodlejumpastro

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

/** Original offline soundtrack and effects for Doodle Jump Astro. */
class DoodleAudio(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("doodle_jump_audio", Context.MODE_PRIVATE)
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(5)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        ).build()
    private val sounds = mutableMapOf<String, Int>()
    private var musicPlayer: MediaPlayer? = null
    @Volatile private var musicPrepared = false
    var musicEnabled: Boolean = prefs.getBoolean("music_enabled", true)
        private set
    var effectsEnabled: Boolean = prefs.getBoolean("effects_enabled", true)
        private set

    init {
        loadSound("jump")
        loadSound("collect")
        loadSound("powerup")
        loadSound("game_over")
        loadSound("click")
        try {
            val afd = appContext.assets.openFd("doodle_jump/audio/space_arcade_theme.wav")
            musicPlayer = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                isLooping = true
                setVolume(0.62f, 0.62f)
                setOnPreparedListener { player ->
                    musicPrepared = true
                    if (musicEnabled) {
                        try { player.start() } catch (_: IllegalStateException) { }
                    }
                }
                setOnErrorListener { player, _, _ ->
                    musicPrepared = false
                    try { player.release() } catch (_: Exception) { }
                    if (musicPlayer === player) musicPlayer = null
                    true
                }
                prepareAsync()
            }
            afd.close()
        } catch (_: Exception) {
            musicPlayer?.release()
            musicPlayer = null
        }
    }

    private fun loadSound(name: String) {
        try {
            val afd = appContext.assets.openFd("doodle_jump/audio/$name.wav")
            val id = soundPool.load(afd, 1)
            sounds[name] = id
            afd.close()
        } catch (_: Exception) { }
    }

    fun play(name: String) {
        if (!effectsEnabled) return
        sounds[name]?.let { soundPool.play(it, 0.85f, 0.85f, 1, 0, 1f) }
    }

    fun toggleMusic(): Boolean {
        musicEnabled = !musicEnabled
        prefs.edit().putBoolean("music_enabled", musicEnabled).apply()
        if (musicEnabled) resumeMusic() else pauseMusic()
        return musicEnabled
    }

    fun toggleEffects(): Boolean {
        effectsEnabled = !effectsEnabled
        prefs.edit().putBoolean("effects_enabled", effectsEnabled).apply()
        return effectsEnabled
    }

    fun resumeMusic() {
        if (musicEnabled && musicPrepared) {
            try { if (musicPlayer?.isPlaying == false) musicPlayer?.start() } catch (_: Exception) { }
        }
    }

    fun pauseMusic() {
        if (musicPrepared) {
            try { if (musicPlayer?.isPlaying == true) musicPlayer?.pause() } catch (_: Exception) { }
        }
    }

    fun release() {
        pauseMusic()
        musicPrepared = false
        musicPlayer?.release()
        musicPlayer = null
        soundPool.release()
    }
}
