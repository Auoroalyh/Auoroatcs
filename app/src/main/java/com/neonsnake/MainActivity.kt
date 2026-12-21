package com.neonsnake

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.neonsnake.game.Direction
import com.neonsnake.game.GameEngine
import com.neonsnake.graphics.SnakeGLView

class MainActivity : Activity() {

    private lateinit var game: GameEngine
    private lateinit var glView: SnakeGLView

    private lateinit var scoreText: TextView
    private lateinit var pauseButton: Button
    private lateinit var overlay: LinearLayout

    private var touchStartX = 0f
    private var touchStartY = 0f

    private val uiHandler = android.os.Handler(
        android.os.Looper.getMainLooper()
    )

    private val updateUiTask = object : Runnable {
        override fun run() {
            if (!::game.isInitialized) return

            val snapshot = game.snapshot()

            scoreText.text = "SCORE: ${snapshot.score}"

            if (snapshot.gameOver) {
                pauseButton.text = "RESTART"
                overlay.visibility = View.VISIBLE
            } else {
                pauseButton.text =
                    if (snapshot.paused) "RESUME" else "PAUSE"
            }

            uiHandler.postDelayed(this, 150)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(5, 5, 16)
        window.navigationBarColor = Color.rgb(5, 5, 16)

        game = GameEngine()

        glView = SnakeGLView(
            this,
            game
        )

        buildInterface()

        uiHandler.post(updateUiTask)
    }

    private fun buildInterface() {

        val root = FrameLayout(this)

        root.setBackgroundColor(
            Color.rgb(5, 5, 16)
        )

        root.addView(
            glView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        val hud = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        val title = TextView(this).apply {
            text = "NEON SNAKE 3D"
            textSize = 18f
            setTextColor(Color.CYAN)
        }

        scoreText = TextView(this).apply {
            text = "SCORE: 0"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.END
        }

        hud.addView(
            title,
            LinearLayout.LayoutParams(
                0,
                dp(48),
                1f
            )
        )

        hud.addView(
            scoreText,
            LinearLayout.LayoutParams(
                0,
                dp(48),
                1f
            )
        )

        root.addView(
            hud,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
            )
        )

        pauseButton = Button(this).apply {
            text = "PAUSE"
            textSize = 14f
            setTextColor(Color.CYAN)
            setBackgroundColor(Color.rgb(25, 20, 65))

            setOnClickListener {
                val snapshot = game.snapshot()

                when {
                    snapshot.gameOver -> {
                        game.restart()
                        overlay.visibility = View.GONE
                    }

                    snapshot.paused -> {
                        game.start()
                    }

                    else -> {
                        game.togglePause()
                    }
                }
            }
        }

        root.addView(
            pauseButton,
            FrameLayout.LayoutParams(
                dp(130),
                dp(52),
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            ).apply {
                bottomMargin = dp(24)
            }
        )

        overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(24), dp(24), dp(24))
            setBackgroundColor(Color.argb(220, 5, 5, 25))
        }

        val overlayTitle = TextView(this).apply {
            text = "NEON SNAKE"
            textSize = 32f
            gravity = Gravity.CENTER
            setTextColor(Color.CYAN)
        }

        val overlaySubtitle = TextView(this).apply {
            text = "3D ARCADE EXPERIENCE"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.MAGENTA)
        }

        val startButton = Button(this).apply {
            text = "START GAME"
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(20, 100, 160))

            setOnClickListener {
                val snapshot = game.snapshot()

                if (snapshot.gameOver) {
                    game.restart()
                } else {
                    game.start()
                }

                overlay.visibility = View.GONE
            }
        }

        overlay.addView(
            overlayTitle,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(60)
            )
        )

        overlay.addView(
            overlaySubtitle,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(40)
            )
        )

        overlay.addView(
            startButton,
            LinearLayout.LayoutParams(
                dp(200),
                dp(56)
            ).apply {
                topMargin = dp(24)
            }
        )

        root.addView(
            overlay,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        setContentView(root)

        setupTouchControls()
    }

    private fun setupTouchControls() {

        glView.setOnTouchListener { _, event ->

            when (event.action) {

                MotionEvent.ACTION_DOWN -> {
                    touchStartX = event.x
                    touchStartY = event.y
                    true
                }

                MotionEvent.ACTION_UP -> {

                    val dx = event.x - touchStartX
                    val dy = event.y - touchStartY

                    val threshold = dp(25).toFloat()

                    if (kotlin.math.abs(dx) < threshold &&
                        kotlin.math.abs(dy) < threshold
                    ) {
                        return@setOnTouchListener true
                    }

                    if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {

                        if (dx > 0) {
                            game.changeDirection(Direction.RIGHT)
                        } else {
                            game.changeDirection(Direction.LEFT)
                        }

                    } else {

                        if (dy > 0) {
                            game.changeDirection(Direction.DOWN)
                        } else {
                            game.changeDirection(Direction.UP)
                        }
                    }

                    true
                }

                else -> true
            }
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onResume() {
        super.onResume()

        if (::glView.isInitialized) {
            glView.onResume()
        }
    }

    override fun onPause() {
        if (::glView.isInitialized) {
            glView.onPause()
        }

        super.onPause()
    }

    override fun onDestroy() {
        uiHandler.removeCallbacks(updateUiTask)
        super.onDestroy()
    }
}
