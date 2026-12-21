package com.neonsnake.graphics

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.neonsnake.game.GameEngine
import com.neonsnake.game.GameSnapshot
import com.neonsnake.game.GridPoint
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class SnakeRenderer(
    private val game: GameEngine
) : GLSurfaceView.Renderer {

    private var program = 0

    private var positionHandle = 0
    private var matrixHandle = 0
    private var colorHandle = 0

    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val tempMatrix = FloatArray(16)

    private lateinit var cubeBuffer: FloatBuffer
    private lateinit var gridBuffer: FloatBuffer

    private val cubeVertices = floatArrayOf(
        // Front
        -0.5f, -0.5f, 0.5f,
        0.5f, -0.5f, 0.5f,
        0.5f, 0.5f, 0.5f,

        -0.5f, -0.5f, 0.5f,
        0.5f, 0.5f, 0.5f,
        -0.5f, 0.5f, 0.5f,

        // Back
        0.5f, -0.5f, -0.5f,
        -0.5f, -0.5f, -0.5f,
        -0.5f, 0.5f, -0.5f,

        0.5f, -0.5f, -0.5f,
        -0.5f, 0.5f, -0.5f,
        0.5f, 0.5f, -0.5f,

        // Left
        -0.5f, -0.5f, -0.5f,
        -0.5f, -0.5f, 0.5f,
        -0.5f, 0.5f, 0.5f,

        -0.5f, -0.5f, -0.5f,
        -0.5f, 0.5f, 0.5f,
        -0.5f, 0.5f, -0.5f,

        // Right
        0.5f, -0.5f, 0.5f,
        0.5f, -0.5f, -0.5f,
        0.5f, 0.5f, -0.5f,

        0.5f, -0.5f, 0.5f,
        0.5f, 0.5f, -0.5f,
        0.5f, 0.5f, 0.5f,

        // Top
        -0.5f, 0.5f, 0.5f,
        0.5f, 0.5f, 0.5f,
        0.5f, 0.5f, -0.5f,

        -0.5f, 0.5f, 0.5f,
        0.5f, 0.5f, -0.5f,
        -0.5f, 0.5f, -0.5f,

        // Bottom
        -0.5f, -0.5f, -0.5f,
        0.5f, -0.5f, -0.5f,
        0.5f, -0.5f, 0.5f,

        -0.5f, -0.5f, -0.5f,
        0.5f, -0.5f, 0.5f,
        -0.5f, -0.5f, 0.5f
    )

    override fun onSurfaceCreated(
        gl: GL10?,
        config: EGLConfig?
    ) {

        GLES20.glClearColor(
            0.015f,
            0.015f,
            0.06f,
            1f
        )

        GLES20.glEnable(GLES20.GL_DEPTH_TEST)

        GLES20.glEnable(GLES20.GL_BLEND)

        GLES20.glBlendFunc(
            GLES20.GL_SRC_ALPHA,
            GLES20.GL_ONE_MINUS_SRC_ALPHA
        )

        val vertexShader = """
            uniform mat4 uMVPMatrix;
            attribute vec4 aPosition;

            void main() {
                gl_Position = uMVPMatrix * aPosition;
            }
        """.trimIndent()

        val fragmentShader = """
            precision mediump float;

            uniform vec4 uColor;

            void main() {
                gl_FragColor = uColor;
            }
        """.trimIndent()

        program = GLUtils.createProgram(
            vertexShader,
            fragmentShader
        )

        positionHandle = GLES20.glGetAttribLocation(
            program,
            "aPosition"
        )

        matrixHandle = GLES20.glGetUniformLocation(
            program,
            "uMVPMatrix"
        )

        colorHandle = GLES20.glGetUniformLocation(
            program,
            "uColor"
        )

        cubeBuffer = createFloatBuffer(cubeVertices)

        gridBuffer = createFloatBuffer(createGridVertices())
    }

    override fun onSurfaceChanged(
        gl: GL10?,
        width: Int,
        height: Int
    ) {

        GLES20.glViewport(0, 0, width, height)

        val ratio = width.toFloat() / height.coerceAtLeast(1)

        Matrix.perspectiveM(
            projectionMatrix,
            0,
            45f,
            ratio,
            0.1f,
            100f
        )

        Matrix.setLookAtM(
            viewMatrix,
            0,
            10f, 12f, 14f,
            0f, 0f, 0f,
            0f, 1f, 0f
        )
    }

    override fun onDrawFrame(gl: GL10?) {

        game.update()

        GLES20.glClear(
            GLES20.GL_COLOR_BUFFER_BIT or
                    GLES20.GL_DEPTH_BUFFER_BIT
        )

        GLES20.glUseProgram(program)

        drawGrid()

        val snapshot = game.snapshot()

        drawSnake(snapshot)

        drawFood(snapshot.food)
    }

    private fun drawGrid() {

        GLES20.glUniform4f(
            colorHandle,
            0.0f,
            0.75f,
            1.0f,
            0.45f
        )

        setIdentityMvp()

        GLES20.glLineWidth(2f)

        GLES20.glEnableVertexAttribArray(positionHandle)

        GLES20.glVertexAttribPointer(
            positionHandle,
            3,
            GLES20.GL_FLOAT,
            false,
            12,
            gridBuffer
        )

        GLES20.glDrawArrays(
            GLES20.GL_LINES,
            0,
            gridBuffer.limit() / 3
        )

        GLES20.glDisableVertexAttribArray(positionHandle)
    }

    private fun drawSnake(snapshot: GameSnapshot) {

        snapshot.snake.forEachIndexed { index, point ->

            val isHead = index == 0

            val color = if (isHead) {
                floatArrayOf(0.0f, 1.0f, 1.0f, 1f)
            } else {
                floatArrayOf(0.55f, 0.15f, 1.0f, 1f)
            }

            drawCube(
                point,
                color,
                0.82f
            )
        }
    }

    private fun drawFood(food: GridPoint) {

        drawCube(
            food,
            floatArrayOf(1f, 0.1f, 0.45f, 1f),
            0.7f
        )
    }

    private fun drawCube(
        point: GridPoint,
        color: FloatArray,
        size: Float
    ) {

        Matrix.setIdentityM(
            modelMatrix,
            0
        )

        Matrix.translateM(
            modelMatrix,
            0,
            point.x.toFloat(),
            0.35f,
            point.z.toFloat()
        )

        Matrix.scaleM(
            modelMatrix,
            0,
            size,
            size,
            size
        )

        Matrix.multiplyMM(
            tempMatrix,
            0,
            viewMatrix,
            0,
            modelMatrix,
            0
        )

        Matrix.multiplyMM(
            mvpMatrix,
            0,
            projectionMatrix,
            0,
            tempMatrix,
            0
        )

        GLES20.glUniformMatrix4fv(
            matrixHandle,
            1,
            false,
            mvpMatrix,
            0
        )

        GLES20.glUniform4f(
            colorHandle,
            color[0],
            color[1],
            color[2],
            color[3]
        )

        GLES20.glEnableVertexAttribArray(positionHandle)

        GLES20.glVertexAttribPointer(
            positionHandle,
            3,
            GLES20.GL_FLOAT,
            false,
            12,
            cubeBuffer
        )

        GLES20.glDrawArrays(
            GLES20.GL_TRIANGLES,
            0,
            36
        )

        GLES20.glDisableVertexAttribArray(positionHandle)
    }

    private fun setIdentityMvp() {

        Matrix.setIdentityM(
            modelMatrix,
            0
        )

        Matrix.multiplyMM(
            tempMatrix,
            0,
            viewMatrix,
            0,
            modelMatrix,
            0
        )

        Matrix.multiplyMM(
            mvpMatrix,
            0,
            projectionMatrix,
            0,
            tempMatrix,
            0
        )

        GLES20.glUniformMatrix4fv(
            matrixHandle,
            1,
            false,
            mvpMatrix,
            0
        )
    }

    private fun createGridVertices(): FloatArray {

        val result = mutableListOf<Float>()

        val half = GameEngine.BOARD_SIZE / 2f

        for (i in 0..GameEngine.BOARD_SIZE) {

            val position = -half + i

            // X direction
            result.add(-half)
            result.add(0f)
            result.add(position)

            result.add(half)
            result.add(0f)
            result.add(position)

            // Z direction
            result.add(position)
            result.add(0f)
            result.add(-half)

            result.add(position)
            result.add(0f)
            result.add(half)
        }

        return result.toFloatArray()
    }

    private fun createFloatBuffer(
        data: FloatArray
    ): FloatBuffer {

        return ByteBuffer
            .allocateDirect(data.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(data)
                position(0)
            }
    }
}
