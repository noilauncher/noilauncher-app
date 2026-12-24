package com.movtery.zalithlauncher.ui.screens.content.elements

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.RuntimeShader
import android.graphics.Shader
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.Rect

// Pembiasan lensa + aberration di tepi kartu (hanya Android 13 ke atas)
private const val LENS = """
uniform shader img;
uniform float2 center;
uniform float2 half_size;
uniform float edge;
half4 main(float2 p) {
    float2 d = p - center;
    float2 q = half_size - abs(d);
    float t = 1.0 - clamp(min(q.x, q.y) / edge, 0.0, 1.0);
    float2 o = d / max(half_size, float2(1.0)) * t * t * edge * 0.9;
    float2 s = p - o;
    half4 col = img.eval(s);
    col.r = img.eval(s - o * 0.12).r;
    col.b = img.eval(s + o * 0.12).b;
    return col;
}
"""

@RequiresApi(33)
internal fun drawLens(canvas: Canvas, bitmap: Bitmap, background: Rect, card: RectF) {
    val image = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    image.setLocalMatrix(Matrix().apply {
        setScale(background.width / bitmap.width, background.height / bitmap.height)
        postTranslate(background.left, background.top)
    })
    val lens = RuntimeShader(LENS)
    lens.setInputShader("img", image)
    lens.setFloatUniform("center", card.centerX(), card.centerY())
    lens.setFloatUniform("half_size", card.width() / 2f, card.height() / 2f)
    lens.setFloatUniform("edge", minOf(card.width(), card.height(), 160f) / 3f)
    canvas.drawRect(card, Paint().apply { shader = lens })
}
