package com.yellowdoc.app.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import kotlin.math.PI
import kotlin.math.sin

/** Moving light and a stationary grain layer behind the native splash icon. */
internal class SplashGradientView(context: Context) : View(context) {
    private val paint = Paint()
    private val grain = grainPaint()
    private val transform = Matrix()
    private val amber = RadialGradient(
        0f, 0f, 1f,
        intArrayOf(0xFFFFC47A.toInt(), 0xEAF17335.toInt(), 0x804C2031.toInt(), 0x004C2031),
        floatArrayOf(0f, 0.23f, 0.61f, 1f),
        Shader.TileMode.CLAMP,
    )
    private val violet = RadialGradient(
        0f, 0f, 1f,
        intArrayOf(0xFFC396FF.toInt(), 0xB0703DCC.toInt(), 0x65431D69, 0x00431D69),
        floatArrayOf(0f, 0.29f, 0.62f, 1f),
        Shader.TileMode.CLAMP,
    )
    private val ribbon = LinearGradient(
        0f, -1f, 0f, 1f,
        intArrayOf(0x00FF8F50, 0x28FF8F50, 0x8AFFD4A6.toInt(), 0x42CC94FF, 0x00CC94FF),
        floatArrayOf(0f, 0.36f, 0.51f, 0.64f, 1f),
        Shader.TileMode.CLAMP,
    )

    var progress = 0f
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w == 0f || h == 0f) return
        val t = progress
        val bloom = sin(PI * t).toFloat()
        val intensity = (bloom * 255).toInt().coerceIn(0, 255)

        transform.setScale(w * (0.72f + 0.58f * t), h * 0.62f)
        transform.postRotate(-23f)
        transform.postTranslate(w * (0.12f + 0.69f * t), h * (0.84f - 0.57f * t))
        drawLight(canvas, amber, intensity)

        transform.setScale(w * 0.88f, h * (0.37f + 0.24f * t))
        transform.postRotate(27f)
        transform.postTranslate(w * (0.92f - 0.68f * t), h * (0.13f + 0.55f * t))
        drawLight(canvas, violet, intensity)

        transform.setScale(1f, h * 0.20f)
        transform.postRotate(-29f + 12f * t)
        transform.postTranslate(w * 0.5f, h * (0.93f - 0.83f * t))
        drawLight(canvas, ribbon, intensity)

        grain.alpha = (120 * bloom).toInt().coerceIn(0, 120)
        canvas.drawRect(0f, 0f, w, h, grain)
        paint.shader = null
    }

    private fun drawLight(canvas: Canvas, shader: Shader, opacity: Int) {
        shader.setLocalMatrix(transform)
        paint.shader = shader
        paint.alpha = opacity
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }
}
