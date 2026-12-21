package com.neonsnake.game

import kotlin.random.Random

data class GameSnapshot(
    val snake: List<GridPoint>,
    val food: GridPoint,
    val score: Int,
    val paused: Boolean,
    val gameOver: Boolean
)

class GameEngine {

    companion object {
        const val BOARD_SIZE = 12
    }

    private val snake = Snake()

    private var food = GridPoint(3, 3)

    private var score = 0

    private var paused = true

    private var gameOver = false

    private var lastMoveTime = 0L

    private var moveInterval = 180L

    init {
        spawnFood()
    }

    @Synchronized
    fun update() {
        if (paused || gameOver) return

        val now = System.currentTimeMillis()

        if (now - lastMoveTime < moveInterval) {
            return
        }

        lastMoveTime = now

        val head = snake.body.first()

        val nextHead = GridPoint(
            head.x + snake.direction.dx,
            head.z + snake.direction.dz
        )

        val eating = nextHead == food

        val hitWall =
            nextHead.x < -BOARD_SIZE / 2 ||
            nextHead.x >= BOARD_SIZE / 2 ||
            nextHead.z < -BOARD_SIZE / 2 ||
            nextHead.z >= BOARD_SIZE / 2

        val collisionBody = if (eating) {
            snake.body
        } else {
            snake.body.dropLast(1)
        }

        val hitSelf = collisionBody.contains(nextHead)

        if (hitWall || hitSelf) {
            gameOver = true
            return
        }

        snake.move(eating)

        if (eating) {
            score += 10

            moveInterval = (180L - score / 5L).coerceAtLeast(75L)

            spawnFood()
        }
    }

    @Synchronized
    fun changeDirection(direction: Direction) {
        if (!paused && !gameOver) {
            snake.changeDirection(direction)
        }
    }

    @Synchronized
    fun togglePause() {
        if (!gameOver) {
            paused = !paused
            lastMoveTime = System.currentTimeMillis()
        }
    }

    @Synchronized
    fun start() {
        if (!gameOver) {
            paused = false
            lastMoveTime = System.currentTimeMillis()
        }
    }

    @Synchronized
    fun restart() {
        snake.reset()

        score = 0

        paused = false

        gameOver = false

        moveInterval = 180L

        lastMoveTime = System.currentTimeMillis()

        spawnFood()
    }

    @Synchronized
    fun snapshot(): GameSnapshot {
        return GameSnapshot(
            snake = snake.body.toList(),
            food = food,
            score = score,
            paused = paused,
            gameOver = gameOver
        )
    }

    private fun spawnFood() {
        val available = mutableListOf<GridPoint>()

        val half = BOARD_SIZE / 2

        for (x in -half until half) {
            for (z in -half until half) {
                val point = GridPoint(x, z)

                if (!snake.contains(point)) {
                    available.add(point)
                }
            }
        }

        if (available.isEmpty()) {
            gameOver = true
            return
        }

        food = available[Random.nextInt(available.size)]
    }
}
