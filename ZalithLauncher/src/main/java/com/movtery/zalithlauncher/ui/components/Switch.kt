package com.movtery.zalithlauncher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

// Toggle liquid glass: saat ditekan, tombolnya membesar jadi lensa bening
@Composable
fun DefaultSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors(),
    interactionSource: MutableInteractionSource? = null
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val bouncy = spring<Float>(dampingRatio = 0.55f, stiffness = 400f)
    val scaleX by animateFloatAsState(if (pressed) 1.34f else 1f, bouncy, label = "sx")
    val scaleY by animateFloatAsState(if (pressed) 1.46f else 1f, bouncy, label = "sy")
    val fill by animateFloatAsState(if (pressed) 0.12f else 1f, label = "fill")
    val x by animateDpAsState(
        if (checked) 23.dp else 2.dp,
        spring(dampingRatio = 0.65f, stiffness = 350f), label = "x"
    )
    val track by animateColorAsState(
        if (checked) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f), label = "track"
    )
    val rim = if (pressed) {
        Brush.linearGradient(listOf(Color(0xCC46B9FF), Color.White, Color(0xBBFF7DB9)))
    } else {
        Brush.linearGradient(listOf(Color.White, Color.White.copy(alpha = 0.2f), Color.White.copy(alpha = 0.7f)))
    }

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.4f)
            .size(width = 62.dp, height = 40.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = source,
                indication = null,
                onValueChange = onCheckedChange
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(Modifier.size(width = 62.dp, height = 28.dp).background(track, CircleShape))
        Box(
            Modifier
                .offset(x = x)
                .size(width = 37.dp, height = 24.dp)
                .graphicsLayer {
                    this.scaleX = scaleX
                    this.scaleY = scaleY
                }
                .background(Color.White.copy(alpha = fill), CircleShape)
                .border(1.dp, rim, CircleShape)
        )
    }
}
