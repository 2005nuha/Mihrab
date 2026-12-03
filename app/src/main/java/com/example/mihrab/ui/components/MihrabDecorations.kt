package com.example.mihrab.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.mihrab.R
import com.example.mihrab.ui.theme.AntiqueGold
import com.example.mihrab.ui.theme.Ivory

@Composable
fun MihrabBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier.background(Ivory)) {
        Image(
            painter = painterResource(R.drawable.paper_texture),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.18f
        )
        content()
    }
}

@Composable
fun IslamicCornerOrnament(
    modifier: Modifier = Modifier,
    mirrorHorizontally: Boolean = false,
    mirrorVertically: Boolean = false,
    alpha: Float = 1f
) {
    Image(
        painter = painterResource(R.drawable.ornament_corner),
        contentDescription = null,
        modifier = modifier.scale(
            scaleX = if (mirrorHorizontally) -1f else 1f,
            scaleY = if (mirrorVertically) -1f else 1f
        ),
        alpha = alpha
    )
}

@Composable
fun DecorativeDivider(modifier: Modifier = Modifier) {
    Canvas(modifier.height(10.dp)) {
        val diamondRadius = 3.5.dp.toPx()
        val lineGap = 7.dp.toPx()
        val lineWidth = 1.dp.toPx()
        if (center.x > lineGap) {
            val lineColor = AntiqueGold.copy(alpha = 0.75f)
            drawLine(lineColor, Offset(0f, center.y), Offset(center.x - lineGap, center.y), lineWidth)
            drawLine(lineColor, Offset(center.x + lineGap, center.y), Offset(size.width, center.y), lineWidth)
        }
        drawPath(
            path = Path().apply {
                moveTo(center.x, center.y - diamondRadius)
                lineTo(center.x + diamondRadius, center.y)
                lineTo(center.x, center.y + diamondRadius)
                lineTo(center.x - diamondRadius, center.y)
                close()
            },
            color = AntiqueGold
        )
    }
}
