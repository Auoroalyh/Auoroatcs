package com.neonsnake.game

data class GridPoint(
    val x: Int,
    val z: Int
)

enum class Direction(
    val dx: Int,
    val dz: Int
) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    fun isOpposite(other: Direction): Boolean {
        return dx + other.dx == 0 &&
                dz + other.dz == 0
    }
}

class Snake {

    val body = mutableListOf(
        GridPoint(0, 0),
        GridPoint(-1, 0),
        GridPoint(-2, 0)
    )

    var direction = Direction.RIGHT
        private set

    fun changeDirection(newDirection: Direction) {
        if (!newDirection.isOpposite(direction)) {
            direction = newDirection
        }
    }

    fun move(grow: Boolean) {
        val head = body.first()

        val newHead = GridPoint(
            head.x + direction.dx,
            head.z + direction.dz
        )

        body.add(0, newHead)

        if (!grow) {
            body.removeAt(body.lastIndex)
        }
    }

    fun reset() {
        body.clear()

        body.addAll(
            listOf(
                GridPoint(0, 0),
                GridPoint(-1, 0),
                GridPoint(-2, 0)
            )
        )

        direction = Direction.RIGHT
    }

    fun contains(point: GridPoint): Boolean {
        return body.contains(point)
    }
}
