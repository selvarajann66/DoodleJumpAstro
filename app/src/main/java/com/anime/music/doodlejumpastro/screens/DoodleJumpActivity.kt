package com.anime.music.doodlejumpastro.screens

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.Window
import android.view.WindowManager
import com.anime.music.doodlejumpastro.core.DoodleGameState


class DoodleJumpActivity : Activity() {

    private lateinit var gameView: DoodleJumpView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestWindowFeature(Window.FEATURE_NO_TITLE)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE

        gameView = DoodleJumpView(this)
        setContentView(gameView)
    }

    override fun onResume() {
        super.onResume()
        if (::gameView.isInitialized) {
            gameView.resumeGame()
        }
    }

    override fun onPause() {
        if (::gameView.isInitialized) {
            gameView.pauseGame()
        }
        super.onPause()
    }

    override fun onBackPressed() {
        if (::gameView.isInitialized) {
            if (gameView.gameState == DoodleGameState.PLAYING) {
                gameView.pauseGame()
                return
            }
        }
        super.onBackPressed()
    }
}
