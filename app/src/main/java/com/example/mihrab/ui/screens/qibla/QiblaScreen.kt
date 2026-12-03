package com.example.mihrab.ui.screens.qibla

import android.hardware.SensorManager
import android.view.Surface.ROTATION_0
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mihrab.R
import com.example.mihrab.ui.components.DecorativeDivider
import com.example.mihrab.ui.components.IslamicCornerOrnament
import com.example.mihrab.ui.components.MihrabBackground
import com.example.mihrab.ui.components.MihrabGlyph
import com.example.mihrab.ui.components.MihrabIconButton
import com.example.mihrab.ui.theme.AntiqueGold
import com.example.mihrab.ui.theme.CardCream
import com.example.mihrab.ui.theme.DeepEmerald
import com.example.mihrab.ui.theme.Midnight
import com.example.mihrab.ui.theme.MihrabTheme
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

// Centers of the artwork measured in the original PNGs, including transparent padding.
private val DialPivot = Offset(631f / 1262f, 617f / 1246f)
private val NeedlePivot = Offset(511.5f / 1024f, 742f / 1536f)
private val KaabaArtworkCenter = Offset(626.5f / 1254f, 687f / 1254f)
private const val KaabaVisibleWidthFraction = 631f / 1254f
private const val AlignmentFadeMillis = 220

@Composable
internal fun QiblaRoute(
    viewModel: QiblaViewModel,
    onBack: () -> Unit,
    location: QiblaLocation = GazaCity
) {
    val view = LocalView.current
    LifecycleResumeEffect(viewModel, view, location) {
        viewModel.startCompass(location) { view.display?.rotation ?: ROTATION_0 }
        onPauseOrDispose { viewModel.stopCompass() }
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    QiblaScreen(uiState, stringResource(location.label), onBack)
}

@Composable
private fun QiblaScreen(uiState: QiblaUiState, locationLabel: String, onBack: () -> Unit) {
    MihrabBackground(Modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            val compassSize = minOf(maxWidth * 0.84f, maxHeight * 0.43f, 350.dp)
            Column(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).heightIn(min = maxHeight)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                QiblaHeader(onBack)
                Column(
                    modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.compass_ornament),
                        contentDescription = null,
                        modifier = Modifier.width(88.dp).aspectRatio(2f),
                        alpha = 0.58f
                    )
                    QiblaCompass(compassSize, uiState)
                }
                QiblaAngleCard(uiState, locationLabel)
                Image(
                    painter = painterResource(R.drawable.ornament_bottom),
                    contentDescription = null,
                    modifier = Modifier.padding(top = 6.dp).width(150.dp).aspectRatio(2f),
                    alpha = 0.74f
                )
            }
        }
    }
}

@Composable
private fun QiblaHeader(onBack: () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        IslamicCornerOrnament(
            modifier = Modifier.align(AbsoluteAlignment.TopRight).size(80.dp),
            alpha = 0.62f
        )
        Column(
            modifier = Modifier.padding(horizontal = 50.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.qibla_title),
                modifier = Modifier.semantics { heading() },
                color = DeepEmerald,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.qibla_live_subtitle),
                color = Midnight,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            DecorativeDivider(Modifier.width(116.dp))
        }
        MihrabIconButton(
            glyph = MihrabGlyph.Back,
            label = stringResource(R.string.navigate_back),
            onClick = onBack,
            modifier = Modifier.align(AbsoluteAlignment.TopLeft)
        )
    }
}

@Composable
private fun QiblaCompass(compassSize: Dp, uiState: QiblaUiState) {
    val dial = painterResource(R.drawable.compass_dial)
    val needle = painterResource(R.drawable.compass_needle)
    val kaaba = painterResource(R.drawable.kaaba_marker)
    val targetDescription = stringResource(R.string.qibla_kaaba_target)
    val highlight by animateFloatAsState(
        targetValue = if (uiState.isAligned) 1f else 0f,
        animationSpec = tween(AlignmentFadeMillis),
        label = "Kaaba target highlight"
    )
    val trueHeading = uiState.trueHeading
    val relativeAngle = uiState.relativeQiblaAngle
    Canvas(Modifier.size(compassSize).semantics { contentDescription = targetDescription }) {
        val diameter = size.minDimension
        val dialWidth = diameter * 0.96f
        val dialSize = Size(dialWidth, dialWidth * dial.intrinsicSize.height / dial.intrinsicSize.width)
        rotate(degrees = -(trueHeading ?: 0f)) {
            drawCompassArtwork(dial, dialSize, DialPivot, alpha = if (trueHeading == null) 0.45f else 1f)
        }
        if (relativeAngle != null) {
            val needleHeight = diameter * 0.60f
            val needleSize = Size(
                needleHeight * needle.intrinsicSize.width / needle.intrinsicSize.height,
                needleHeight
            )
            // The upper point in the source artwork is the forward tip.
            rotate(degrees = relativeAngle) {
                drawCompassArtwork(needle, needleSize, NeedlePivot)
                val tipMarker = Offset(center.x, center.y - diameter * 0.31f)
                drawCircle(AntiqueGold, radius = 3.5.dp.toPx(), center = tipMarker)
                drawCircle(DeepEmerald, radius = 2.25.dp.toPx(), center = tipMarker)
            }
        }
        // The target is fixed to the screen at twelve o'clock, outside the dial markings.
        val targetCenter = Offset(center.x, center.y - diameter * 0.425f)
        val visibleWidth = diameter * 0.105f
        val artworkWidth = visibleWidth / KaabaVisibleWidthFraction
        val kaabaSize = Size(
            artworkWidth,
            artworkWidth * kaaba.intrinsicSize.height / kaaba.intrinsicSize.width
        )
        if (uiState.hasReliableReading && highlight > 0f) {
            val ringRadius = visibleWidth * 0.66f
            drawCircle(AntiqueGold.copy(alpha = 0.18f * highlight), ringRadius, targetCenter)
            drawCircle(
                color = AntiqueGold.copy(alpha = 0.70f * highlight),
                radius = ringRadius,
                center = targetCenter,
                style = Stroke(width = 1.dp.toPx())
            )
        }
        drawCompassArtwork(kaaba, kaabaSize, KaabaArtworkCenter, anchor = targetCenter)
    }
}

private fun DrawScope.drawCompassArtwork(
    painter: Painter,
    artworkSize: Size,
    pivot: Offset,
    alpha: Float = 1f,
    anchor: Offset = center
) {
    translate(anchor.x - artworkSize.width * pivot.x, anchor.y - artworkSize.height * pivot.y) {
        with(painter) { draw(artworkSize, alpha = alpha) }
    }
}

@Composable
private fun QiblaAngleCard(uiState: QiblaUiState, locationLabel: String) {
    val numberFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("ar")) }
    val trueHeading = angleText(uiState.trueHeading, numberFormat)
    val bearing = angleText(uiState.qiblaBearing, numberFormat)
    Column(
        modifier = Modifier.widthIn(max = 340.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = CardCream,
            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.48f)),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.qibla_heading_label),
                    color = DeepEmerald,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = trueHeading,
                    color = DeepEmerald,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp, lineHeight = 58.sp)
                )
                Text(
                    text = stringResource(R.string.qibla_bearing_label, locationLabel, bearing),
                    color = Midnight,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
        QiblaAlignmentFeedback(uiState)
    }
}

@Composable
private fun QiblaAlignmentFeedback(uiState: QiblaUiState) {
    val status = when {
        uiState.sensorsAvailable == false -> R.string.qibla_sensors_unavailable
        uiState.needsCalibration -> R.string.qibla_calibration
        uiState.trueHeading == null -> R.string.qibla_waiting_for_heading
        else -> R.string.qibla_align_instruction
    }
    Box(Modifier.heightIn(min = 28.dp).padding(top = 6.dp), contentAlignment = Alignment.Center) {
        if (uiState.hasReliableReading) {
            Crossfade(
                targetState = uiState.isAligned,
                animationSpec = tween(AlignmentFadeMillis),
                label = "Qibla alignment feedback"
            ) { aligned ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (aligned) QiblaAlignmentCheck()
                    Text(
                        text = stringResource(if (aligned) R.string.qibla_aligned else status),
                        color = if (aligned) DeepEmerald else Midnight,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Text(
                text = stringResource(status),
                color = Midnight,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun QiblaAlignmentCheck() {
    Canvas(Modifier.size(16.dp)) {
        val check = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.53f)
            lineTo(size.width * 0.41f, size.height * 0.75f)
            lineTo(size.width * 0.82f, size.height * 0.27f)
        }
        drawPath(
            path = check,
            color = DeepEmerald,
            style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun angleText(angle: Float?, numberFormat: NumberFormat): String {
    return if (angle == null) {
        stringResource(R.string.sensor_placeholder)
    } else {
        val degrees = (angle.roundToInt() % 360).toLong()
        stringResource(R.string.qibla_degrees, numberFormat.format(degrees))
    }
}

@Preview(name = "Qibla — Not aligned", locale = "ar", widthDp = 390, heightDp = 820)
@Composable
private fun QiblaUnalignedPreview() {
    QiblaPreview(headingOffset = -35f)
}

@Preview(name = "Qibla — Aligned", locale = "ar", widthDp = 390, heightDp = 820)
@Composable
private fun QiblaAlignedPreview() {
    QiblaPreview(headingOffset = 0f)
}

@Composable
private fun QiblaPreview(headingOffset: Float) {
    val bearing = 153f
    val heading = normalizeDegrees(bearing + headingOffset)
    MihrabTheme {
        QiblaScreen(
            uiState = QiblaUiState(
                trueHeading = heading,
                qiblaBearing = bearing,
                relativeQiblaAngle = normalizeDegrees(bearing - heading),
                sensorsAvailable = true,
                sensorAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_HIGH
            ),
            locationLabel = stringResource(R.string.qibla_location_gaza),
            onBack = {}
        )
    }
}
