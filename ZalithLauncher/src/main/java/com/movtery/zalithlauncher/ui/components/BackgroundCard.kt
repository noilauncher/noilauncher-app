/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.viewmodel.LocalBackgroundViewModel
import kotlin.math.roundToInt
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.UiComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.cardTitleColor
import com.movtery.zalithlauncher.ui.theme.onCardColor

@Composable
private fun flatCardElevation() = CardDefaults.cardElevation(
    defaultElevation = 0.dp,
    pressedElevation = 0.dp,
    focusedElevation = 0.dp,
    hoveredElevation = 0.dp,
    draggedElevation = 0.dp,
    disabledElevation = 0.dp
)

// Tepi kaca: kilau putih dengan sedikit pembiasan biru dan merah muda
private val glassRim = BorderStroke(
    1.5.dp,
    Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.65f),
        0.2f to Color(0x61707070),
        0.85f to Color(0x61707070),
        1f to Color.White.copy(alpha = 0.40f)
    )
)

/**
 * 背景卡片组件，
 * 使用方式与原本的[Card]无异，但[BackgroundCard]配置了更舒适的背景颜色
 */
@Composable
fun BackgroundCard(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    shape: Shape = RoundedCornerShape(4.dp),
    colors: CardColors = CardDefaults.cardColors(
        containerColor = cardColor(influencedByBackground),
        contentColor = onCardColor()
    ),
    elevation: CardElevation = flatCardElevation(),
    blur: Int = LauncherSettings.backgroundBlur.state,
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val frosted = LocalBackgroundViewModel.current?.isValid != true
    Card(
        modifier = modifier,
        shape = shape,
        colors = if (frosted) colors.copy(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        ) else colors,
        elevation = elevation,
        border = border ?: glassRim,
    ) {
        Column(
            modifier = if (frosted) Modifier.frostedNoi(colors.containerColor)
            else Modifier.backgroundGlass(blur, colors.containerColor, influencedByBackground),
            content = content
        )
    }
}

/**
 * 背景卡片组件，
 * 使用方式与原本的[Card]无异，但[BackgroundCard]配置了更舒适的背景颜色
 */
@Composable
fun BackgroundCard(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    shape: Shape = RoundedCornerShape(30.dp),
    colors: CardColors = CardDefaults.cardColors(
        containerColor = cardColor(influencedByBackground),
        contentColor = onCardColor(),
        disabledContainerColor = cardColor(influencedByBackground)
    ),
    elevation: CardElevation = flatCardElevation(),
    blur: Int = LauncherSettings.backgroundBlur.state,
    border: BorderStroke? = null,
    onClick: () -> Unit,
    enabled: Boolean = true,
    content: @Composable @UiComposable ColumnScope.() -> Unit
) {
    val frosted = LocalBackgroundViewModel.current?.isValid != true
    Card(
        modifier = modifier,
        shape = shape,
        colors = if (frosted) colors.copy(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        ) else colors,
        elevation = elevation,
        border = border ?: glassRim,
        onClick = onClick,
        enabled = enabled,
    ) {
        Column(
            modifier = if (frosted) Modifier.frostedNoi(colors.containerColor)
            else Modifier.backgroundGlass(blur, colors.containerColor, influencedByBackground),
            content = content
        )
    }
}

/** Kaca buram: potongan latar (diperkecil agar blur) tepat di posisi kartu, lalu diberi tint */
@Composable
private fun Modifier.frostedNoi(tint: Color): Modifier {
    val resources = LocalResources.current
    val image = remember(resources) {
        var bitmap = BitmapFactory.decodeResource(resources, R.drawable.noi_bg)
        while (bitmap.width > 120) {
            bitmap = Bitmap.createScaledBitmap(bitmap, bitmap.width / 2, bitmap.height / 2, true)
        }
        bitmap.asImageBitmap()
    }
    var position by remember { mutableStateOf(Offset.Zero) }
    var root by remember { mutableStateOf(IntSize.Zero) }
    return this
        .onGloballyPositioned {
            position = it.positionInRoot()
            root = it.findRootCoordinates().size
        }
        .drawBehind {
            if (root.width > 0) clipRect {
                val scale = maxOf(root.width / image.width.toFloat(), root.height / image.height.toFloat())
                val w = image.width * scale
                val h = image.height * scale
                drawImage(
                    image,
                    dstOffset = IntOffset(
                        ((root.width - w) / 2f - position.x).roundToInt(),
                        ((root.height - h) / 2f - position.y).roundToInt()
                    ),
                    dstSize = IntSize(w.roundToInt(), h.roundToInt()),
                    filterQuality = FilterQuality.Medium
                )
            }
            drawRect(tint.copy(alpha = 0.58f))
            drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent)))
        }
}

/**
 * 适合在背景卡片组件顶部使用的标题栏Layout
 * @param alpha 组件背景颜色不透明度
 */
@Composable
fun CardTitleLayout(
    modifier: Modifier = Modifier,
    influencedByBackground: Boolean = true,
    alpha: Float = 0.5f,
    color: Color = influencedByBackgroundColor(
        color = cardTitleColor(alpha),
        enabled = influencedByBackground
    ),
    contentColor: Color = onCardColor(),
    blur: Int = LauncherSettings.backgroundBlur.state,
    showDivider: Boolean = true,
    content: @Composable @UiComposable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = color,
            contentColor = contentColor,
        ) {
            Column(
                modifier = Modifier.backgroundGlass(blur, color, influencedByBackground),
                content = content
            )
        }
        if (showDivider) HorizontalDivider(modifier = Modifier.fillMaxWidth())
    }
}