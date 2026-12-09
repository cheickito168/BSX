package com.bsx.app

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class SkinPreviewView(context: Context) : GLSurfaceView(context) {
    private val skinRenderer = SkinPreviewRenderer()
    init {
        setEGLContextClientVersion(2)
        setRenderer(skinRenderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }
    fun show(asset: SkinAsset?) { skinRenderer.setAsset(asset) }
}

private class SkinPreviewRenderer : GLSurfaceView.Renderer {
    @Volatile private var asset: SkinAsset? = null
    private var program = 0
    private var positionHandle = 0
    private var matrixHandle = 0
    private var colorHandle = 0
    private lateinit var vertices: FloatBuffer
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val modelView = FloatArray(16)
    private val mvp = FloatArray(16)
    private var angle = 0f

    fun setAsset(value: SkinAsset?) { asset = value }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.035f, 0.045f, 0.065f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        val vertexShader = """
            attribute vec4 aPosition;
            uniform mat4 uMvp;
            void main() { gl_Position = uMvp * aPosition; }
        """.trimIndent()
        val fragmentShader = """
            precision mediump float;
            uniform vec4 uColor;
            void main() { gl_FragColor = uColor; }
        """.trimIndent()
        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, compile(GLES20.GL_VERTEX_SHADER, vertexShader))
            GLES20.glAttachShader(it, compile(GLES20.GL_FRAGMENT_SHADER, fragmentShader))
            GLES20.glLinkProgram(it)
        }
        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        matrixHandle = GLES20.glGetUniformLocation(program, "uMvp")
        colorHandle = GLES20.glGetUniformLocation(program, "uColor")
        vertices = ByteBuffer.allocateDirect(CUBE.size * 4).order(ByteOrder.nativeOrder())
            .asFloatBuffer().put(CUBE).apply { position(0) }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1)
        Matrix.frustumM(projection, 0, -ratio, ratio, -1f, 1f, 2f, 20f)
        Matrix.setLookAtM(view, 0, 0f, 2.2f, 6.5f, 0f, 0f, 0f, 0f, 1f, 0f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)
        vertices.position(0)
        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 12, vertices)
        val current = asset
        val base = color(current?.accentColor ?: "#E84A5F")
        angle = (angle + 0.35f) % 360f
        if (current?.category == SkinCategory.CHARACTER) {
            drawPart(-0.0f, 0.8f, 0f, 0.55f, 0.65f, 0.35f, base, angle)
            drawPart(0f, 0.05f, 0f, 0.85f, 0.95f, 0.42f, shade(base, 0.78f), angle)
            drawPart(-0.65f, 0.0f, 0f, 0.28f, 0.85f, 0.3f, shade(base, 0.9f), angle)
            drawPart(0.65f, 0.0f, 0f, 0.28f, 0.85f, 0.3f, shade(base, 0.9f), angle)
            drawPart(-0.28f, -0.95f, 0f, 0.32f, 0.85f, 0.34f, shade(base, 0.65f), angle)
            drawPart(0.28f, -0.95f, 0f, 0.32f, 0.85f, 0.34f, shade(base, 0.65f), angle)
        } else {
            drawPart(0f, 0f, 0f, 2.15f, 0.42f, 0.42f, base, angle)
            drawPart(1.25f, 0.02f, 0f, 0.95f, 0.22f, 0.22f, shade(base, 0.72f), angle)
            drawPart(-1.35f, 0.0f, 0f, 0.72f, 0.52f, 0.52f, shade(base, 0.82f), angle)
            drawPart(-0.25f, -0.48f, 0f, 0.48f, 0.72f, 0.3f, shade(base, 0.58f), angle)
            drawPart(0.2f, 0.38f, 0f, 0.65f, 0.12f, 0.12f, floatArrayOf(0.75f, 0.8f, 0.86f), angle)
        }
        GLES20.glDisableVertexAttribArray(positionHandle)
    }

    private fun drawPart(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float,
                         rgb: FloatArray, rotation: Float) {
        Matrix.setIdentityM(model, 0)
        Matrix.rotateM(model, 0, rotation, 0f, 1f, 0f)
        Matrix.translateM(model, 0, x, y, z)
        Matrix.scaleM(model, 0, sx, sy, sz)
        Matrix.multiplyMM(modelView, 0, view, 0, model, 0)
        Matrix.multiplyMM(mvp, 0, projection, 0, modelView, 0)
        GLES20.glUniformMatrix4fv(matrixHandle, 1, false, mvp, 0)
        GLES20.glUniform4f(colorHandle, rgb[0], rgb[1], rgb[2], 1f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 36)
    }

    private fun compile(type: Int, source: String): Int =
        GLES20.glCreateShader(type).also {
            GLES20.glShaderSource(it, source)
            GLES20.glCompileShader(it)
        }

    private fun color(hex: String): FloatArray {
        val value = android.graphics.Color.parseColor(hex)
        return floatArrayOf(android.graphics.Color.red(value) / 255f,
            android.graphics.Color.green(value) / 255f, android.graphics.Color.blue(value) / 255f)
    }

    private fun shade(c: FloatArray, factor: Float) =
        floatArrayOf((c[0] * factor).coerceAtMost(1f),
            (c[1] * factor).coerceAtMost(1f), (c[2] * factor).coerceAtMost(1f))

    companion object {
        private val CUBE = floatArrayOf(
            -1f,-1f,1f, 1f,-1f,1f, 1f,1f,1f, -1f,-1f,1f, 1f,1f,1f, -1f,1f,1f,
            -1f,-1f,-1f, -1f,1f,-1f, 1f,1f,-1f, -1f,-1f,-1f, 1f,1f,-1f, 1f,-1f,-1f,
            -1f,1f,-1f, -1f,1f,1f, 1f,1f,1f, -1f,1f,-1f, 1f,1f,1f, 1f,1f,-1f,
            -1f,-1f,-1f, 1f,-1f,-1f, 1f,-1f,1f, -1f,-1f,-1f, 1f,-1f,1f, -1f,-1f,1f,
            1f,-1f,-1f, 1f,1f,-1f, 1f,1f,1f, 1f,-1f,-1f, 1f,1f,1f, 1f,-1f,1f,
            -1f,-1f,-1f, -1f,-1f,1f, -1f,1f,1f, -1f,-1f,-1f, -1f,1f,1f, -1f,1f,-1f
        )
    }
}
