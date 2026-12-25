package com.movtery.zalithlauncher.ui.screens.main

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import kotlin.math.*

private val glyphs = mapOf(
    'N' to "0,8 0,0 6,8 6,0",
    'O' to "1.5,0 4.5,0 6,1.5 6,6.5 4.5,8 1.5,8 0,6.5 0,1.5 1.5,0 4.5,0",
    'I' to "1,0 1,8",
    'L' to "0,0 0,8 5,8",
    'A' to "0,8 0,2 2,0 4,0 6,2 6,8|0,5 6,5",
    'U' to "0,0 0,6.5 1.5,8 4.5,8 6,6.5 6,0",
    'C' to "6,1.5 4.5,0 1.5,0 0,1.5 0,6.5 1.5,8 4.5,8 6,6.5",
    'H' to "0,0 0,8|6,0 6,8|0,4 6,4",
    'E' to "5.5,0 0,0 0,8 5.5,8|0,4 4,4",
    'R' to "0,8 0,0 4.5,0 6,1.5 6,3 4.5,4.5 0,4.5|3,4.5 6,8"
)

private fun DrawScope.word(progress: Float) {
    val u = size.width / 82f
    var x = 1f
    "NOILAUNCHER".forEachIndexed { i, c ->
        val t = ((progress - i * 0.06f) / 0.34f).coerceIn(0f, 1f)
        val top = 1f - (1f - t) * 6f
        listOf(Color(0xFF4A2350) to 0.9f, Color(0xFFFFE3D3) to 0f).forEach { (color, depth) ->
            glyphs.getValue(c).split('|').forEach { line ->
                line.split(' ').map { p ->
                    val (px, py) = p.split(',').map(String::toFloat)
                    Offset((x + px) * u, (top + py + depth) * u)
                }.zipWithNext { a, b ->
                    if (depth == 0f) drawLine(
                        Brush.verticalGradient(
                            listOf(Color.White, Color(0xFFFFC7A1)), (top + 1f) * u, (top + 8f) * u
                        ),
                        a, b, 1.7f * u, StrokeCap.Square, alpha = t
                    ) else drawLine(color.copy(alpha = t), a, b, 1.7f * u, StrokeCap.Square)
                }
            }
        }
        x += if (c == 'I') 4.6f else 8.4f
    }
}

// Lapisan di atas semua layar: tulisan yang berpindah dan transisi portal
@Composable
fun NoiOverlay(atHome: Boolean, modifier: Modifier = Modifier) {
    val intro = remember { Animatable(0f) }
    val portal = remember { Animatable(1f) }
    var wasHome by remember { mutableStateOf(atHome) }
    LaunchedEffect(Unit) { intro.animateTo(1f, tween(1400, 300, LinearEasing)) }
    LaunchedEffect(atHome) {
        if (atHome != wasHome) {
            wasHome = atHome
            portal.snapTo(0f)
            portal.animateTo(1f, tween(1500, easing = LinearEasing))
        }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val move = tween<androidx.compose.ui.unit.Dp>(900, easing = CubicBezierEasing(0.77f, 0f, 0.18f, 1f))
        val width by animateDpAsState(if (atHome) maxWidth * 0.48f else 120.dp, move, label = "w")
        val x by animateDpAsState(if (atHome) maxWidth * 0.26f else 12.dp, move, label = "x")
        val y by animateDpAsState(if (atHome) maxHeight * 0.55f else 19.dp, move, label = "y")

        Canvas(Modifier.fillMaxSize()) {
            val p = portal.value
            if (p >= 1f) return@Canvas
            val cell = size.width / 72f
            val max = hypot(size.width, size.height) / 2f / cell + 8f
            val outer = FastOutSlowInEasing.transform((p / 0.2f).coerceAtMost(1f)) * max
            val inner = FastOutSlowInEasing.transform(((p - 0.3f) / 0.7f).coerceIn(0f, 1f)) * max
            val time = p * 6f
            for (row in 0..(size.height / cell).toInt()) for (col in 0 until 72) {
                val dx = col * cell + cell / 2 - center.x
                val dy = row * cell + cell / 2 - center.y
                val r = hypot(dx, dy) / cell
                val a = atan2(dy, dx)
                val wobble = 3f * sin(a * 5 + time * 2) + sin(a * 11 - time * 3)
                if (outer + wobble < r || (inner > 0f && r - inner - wobble < 0f)) continue
                val v = (0.5f + 0.3f * sin(a * 3 + r * 0.3f - time * 3) +
                    0.25f * sin(a * 7 - r * 0.2f + time * 2)).coerceIn(0f, 1f)
                //tepi portal menyala
                var edge = (1f - (outer + wobble - r) / 2f).coerceIn(0f, 1f)
                if (inner > 0f) edge = maxOf(edge, (1f - (r - inner - wobble) / 2f).coerceIn(0f, 1f))
                drawRect(
                    Color(
                        (0.1f + v * v * 0.65f + edge * 0.35f).coerceAtMost(1f),
                        (0.02f + v * v * v * 0.25f + edge * 0.27f).coerceAtMost(1f),
                        (0.23f + v * 0.75f + edge * 0.23f).coerceAtMost(1f)
                    ),
                    Offset(col * cell, row * cell), Size(cell + 1f, cell + 1f)
                )
            }
        }
        val sub by animateFloatAsState(if (atHome) 1f else 0f, tween(400), label = "sub")
        Column(Modifier.offset(x, y).width(width), horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.size(width, width * 12f / 82f)) { word(intro.value) }
            if (sub > 0f) Text(
                "JAVA EDITION",
                Modifier.alpha(sub * intro.value),
                color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 6.sp
            )
        }
    }
}
