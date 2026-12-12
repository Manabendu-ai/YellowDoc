package com.yellowdoc.app.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import com.yellowdoc.app.ui.theme.Ink
import kotlin.random.Random

private val grainTile by lazy {
    val edge = 192
    val random = Random(42)
    val pixels = IntArray(edge * edge) {
        val alpha = random.nextInt(8, 80)
        val tone = if (random.nextBoolean()) 0xFFFFFF else 0
        (alpha shl 24) or tone
    }
    Bitmap.createBitmap(pixels, edge, edge, Bitmap.Config.ARGB_8888)
}

internal fun Modifier.grainGradient(
    highlight: Color,
    midtone: Color,
    base: Color,
): Modifier = drawWithCache {
    val glow = Brush.radialGradient(
        0f to highlight,
        0.42f to midtone,
        1f to base,
        center = Offset(size.width * 0.82f, 0f),
        radius = maxOf(size.width * 0.95f, size.height),
    )
    val fade = Brush.verticalGradient(
        0f to Color.Transparent,
        0.42f to base.copy(alpha = 0.18f),
        1f to base,
    )
    val grainPaint = grainPaint()

    onDrawBehind {
        drawRect(glow)
        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawRect(0f, 0f, size.width, size.height, grainPaint)
        }
        drawRect(fade)
    }
}

internal fun Modifier.bottomGrainWave(): Modifier = drawWithCache {
    val width = size.width
    val bottom = size.height
    val depth = (bottom * 0.23f).coerceAtMost(width * 0.48f)
    val wave = Path().apply {
        moveTo(0f, bottom - depth * 0.62f)
        cubicTo(
            width * 0.26f, bottom - depth * 0.95f,
            width * 0.32f, bottom - depth * 0.24f,
            width * 0.61f, bottom - depth * 0.49f,
        )
        cubicTo(
            width * 0.78f, bottom - depth * 0.60f,
            width * 0.86f, bottom - depth,
            width, bottom - depth,
        )
        lineTo(width, bottom)
        lineTo(0f, bottom)
        close()
    }
    val color = Brush.horizontalGradient(
        colors = listOf(Color(0xFF4B251C), Color(0xFF262043), Color(0xFF47264E)),
        endX = width.coerceAtLeast(1f),
    )
    val fade = Brush.verticalGradient(
        colors = listOf(Ink, Color.Transparent),
        startY = bottom - depth,
        endY = bottom,
    )
    val grain = grainPaint().apply { alpha = 110 }
    onDrawBehind {
        if (depth > 0f) {
            clipPath(wave) {
                drawRect(color, topLeft = Offset(0f, bottom - depth))
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawRect(0f, bottom - depth, width, bottom, grain)
                }
                drawRect(fade, topLeft = Offset(0f, bottom - depth))
            }
        }
    }
}

internal fun Modifier.buttonGrain(enabled: Boolean, dark: Boolean = false): Modifier {
    if (!enabled) return this
    return clip(CircleShape).then(
        if (dark) {
            Modifier.grainGradient(
                highlight = Color(0xFF4B415B),
                midtone = Color(0xFF312A3B),
                base = Color(0xFF201C25),
            )
        } else {
            Modifier.grainGradient(
                highlight = Color(0xFFFFE3A9),
                midtone = Color(0xFFFFB878),
                base = Color(0xFFF19A62),
            )
        },
    )
}

internal fun grainPaint() = Paint().apply {
    shader = BitmapShader(grainTile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
}
