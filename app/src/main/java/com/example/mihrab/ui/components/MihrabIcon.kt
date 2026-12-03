package com.example.mihrab.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp

enum class MihrabGlyph {
    Compass, Sun, Moon, Motion, Proximity, Settings, Chevron, Back
}

private val IconStroke = Stroke(width = 1.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val IconCenter = Offset(12f, 12f)

@Composable
fun MihrabIcon(
    glyph: MihrabGlyph,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier.size(24.dp)) {
        scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
            when (glyph) {
                MihrabGlyph.Compass -> {
                    drawCircle(color, 9.5f, IconCenter, style = IconStroke)
                    outline(color) {
                        moveTo(15.8f, 8.2f)
                        lineTo(13.8f, 13.8f)
                        lineTo(8.2f, 15.8f)
                        lineTo(10.2f, 10.2f)
                        close()
                    }
                }
                MihrabGlyph.Sun -> {
                    drawCircle(color, 4.1f, IconCenter, style = IconStroke)
                    repeat(8) { ray ->
                        rotate(ray * 45f, pivot = IconCenter) {
                            drawLine(color, Offset(12f, 2.5f), Offset(12f, 5f), 1.5f, StrokeCap.Round)
                        }
                    }
                }
                MihrabGlyph.Moon -> outline(color) {
                    moveTo(20.9f, 15f)
                    cubicTo(18.8f, 19.8f, 13.3f, 21.9f, 8.8f, 19.6f)
                    cubicTo(1.6f, 16.1f, 3.5f, 5.2f, 11f, 3.5f)
                    cubicTo(9.2f, 10.5f, 14.5f, 16.2f, 20.9f, 15f)
                    close()
                }
                MihrabGlyph.Motion -> {
                    rotate(-18f, pivot = IconCenter) {
                        drawRoundRect(
                            color, Offset(8f, 4.5f), Size(8f, 15f), CornerRadius(1.7f),
                            style = IconStroke
                        )
                        drawLine(color, Offset(11f, 16.9f), Offset(13f, 16.9f), 1.5f, StrokeCap.Round)
                    }
                    outline(color) {
                        moveTo(6.5f, 5.5f)
                        quadraticTo(3.5f, 7f, 3.5f, 10.5f)
                        moveTo(17.5f, 18.5f)
                        quadraticTo(20.5f, 17f, 20.5f, 13.5f)
                    }
                }
                MihrabGlyph.Proximity -> {
                    drawCircle(color, 1.35f, IconCenter)
                    for (radius in listOf(4.7f, 8.3f)) {
                        val topLeft = IconCenter - Offset(radius, radius)
                        val size = Size(radius * 2f, radius * 2f)
                        drawArc(color, -50f, 100f, false, topLeft, size, style = IconStroke)
                        drawArc(color, 130f, 100f, false, topLeft, size, style = IconStroke)
                    }
                }
                MihrabGlyph.Settings -> {
                    outline(color) {
                        moveTo(10f, 2.8f)
                        lineTo(14f, 2.8f)
                        lineTo(14.6f, 5.4f)
                        lineTo(16.2f, 6.3f)
                        lineTo(18.7f, 5.5f)
                        lineTo(20.7f, 9f)
                        lineTo(18.8f, 10.8f)
                        lineTo(18.8f, 12.9f)
                        lineTo(20.7f, 14.7f)
                        lineTo(18.7f, 18.2f)
                        lineTo(16.2f, 17.5f)
                        lineTo(14.6f, 18.4f)
                        lineTo(14f, 21.2f)
                        lineTo(10f, 21.2f)
                        lineTo(9.4f, 18.4f)
                        lineTo(7.8f, 17.5f)
                        lineTo(5.3f, 18.2f)
                        lineTo(3.3f, 14.7f)
                        lineTo(5.2f, 12.9f)
                        lineTo(5.2f, 10.8f)
                        lineTo(3.3f, 9f)
                        lineTo(5.3f, 5.5f)
                        lineTo(7.8f, 6.3f)
                        lineTo(9.4f, 5.4f)
                        close()
                    }
                    drawCircle(color, 3f, IconCenter, style = IconStroke)
                }
                MihrabGlyph.Chevron -> outline(color) {
                    moveTo(14f, 6f)
                    lineTo(8f, 12f)
                    lineTo(14f, 18f)
                }
                MihrabGlyph.Back -> outline(color) {
                    moveTo(5f, 12f)
                    lineTo(19f, 12f)
                    moveTo(13f, 6f)
                    lineTo(19f, 12f)
                    lineTo(13f, 18f)
                }
            }
        }
    }
}

private inline fun DrawScope.outline(color: Color, shape: Path.() -> Unit) {
    drawPath(Path().apply(shape), color, style = IconStroke)
}
