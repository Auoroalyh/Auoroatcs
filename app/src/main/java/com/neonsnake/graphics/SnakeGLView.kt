package com.neonsnake.graphics

import android.content.Context
import android.opengl.GLSurfaceView
import com.neonsnake.game.GameEngine

class SnakeGLView(
    context: Context,
    game: GameEngine
) : GLSurfaceView(context) {

    init {
        setEGLContextClientVersion(2)

        setRenderer(
            SnakeRenderer(game)
        )

        renderMode = RENDERMODE_CONTINUOUSLY

        preserveEGLContextOnPause = true
    }
}
