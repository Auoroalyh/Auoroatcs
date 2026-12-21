package com.neonsnake.graphics

import android.opengl.GLES20

object GLUtils {

    fun createShader(
        type: Int,
        source: String
    ): Int {

        val shader = GLES20.glCreateShader(type)

        GLES20.glShaderSource(shader, source)

        GLES20.glCompileShader(shader)

        val compiled = IntArray(1)

        GLES20.glGetShaderiv(
            shader,
            GLES20.GL_COMPILE_STATUS,
            compiled,
            0
        )

        if (compiled[0] == 0) {
            val error = GLES20.glGetShaderInfoLog(shader)

            GLES20.glDeleteShader(shader)

            throw RuntimeException(
                "Shader compilation failed: $error"
            )
        }

        return shader
    }

    fun createProgram(
        vertexSource: String,
        fragmentSource: String
    ): Int {

        val vertexShader = createShader(
            GLES20.GL_VERTEX_SHADER,
            vertexSource
        )

        val fragmentShader = createShader(
            GLES20.GL_FRAGMENT_SHADER,
            fragmentSource
        )

        val program = GLES20.glCreateProgram()

        GLES20.glAttachShader(program, vertexShader)

        GLES20.glAttachShader(program, fragmentShader)

        GLES20.glLinkProgram(program)

        val linked = IntArray(1)

        GLES20.glGetProgramiv(
            program,
            GLES20.GL_LINK_STATUS,
            linked,
            0
        )

        GLES20.glDeleteShader(vertexShader)

        GLES20.glDeleteShader(fragmentShader)

        if (linked[0] == 0) {
            val error = GLES20.glGetProgramInfoLog(program)

            GLES20.glDeleteProgram(program)

            throw RuntimeException(
                "Program linking failed: $error"
            )
        }

        return program
    }
}
