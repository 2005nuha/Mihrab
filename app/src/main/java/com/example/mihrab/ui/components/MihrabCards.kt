package com.example.mihrab.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mihrab.R
import com.example.mihrab.ui.sensors.LightCondition
import com.example.mihrab.ui.sensors.ProximityState
import com.example.mihrab.ui.sensors.RotationDirection
import com.example.mihrab.ui.sensors.SensorReadings
import com.example.mihrab.ui.sensors.lightCondition
import com.example.mihrab.ui.theme.AntiqueGold
import com.example.mihrab.ui.theme.CardCream
import com.example.mihrab.ui.theme.DeepEmerald
import com.example.mihrab.ui.theme.Midnight
import com.example.mihrab.ui.theme.MutedTeal
import com.example.mihrab.ui.theme.WarmSand
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.abs

private val ManuscriptCardShape = RoundedCornerShape(18.dp)
private val ManuscriptCardBorder = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.48f))

@Composable
fun MihrabFeatureCard(
    title: String,
    subtitle: String,
    glyph: MihrabGlyph,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.semantics { role = Role.Button },
        shape = ManuscriptCardShape,
        color = CardCream,
        border = ManuscriptCardBorder,
        shadowElevation = 3.dp
    ) {
        Box {
            IslamicCornerOrnament(
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(35.dp),
                mirrorHorizontally = true,
                alpha = 0.34f
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 78.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp).background(WarmSand.copy(alpha = 0.38f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    MihrabIcon(glyph, modifier = Modifier.size(27.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, color = DeepEmerald, style = MaterialTheme.typography.titleLarge)
                    Text(
                        subtitle,
                        color = Midnight.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.width(6.dp))
                MihrabIcon(MihrabGlyph.Chevron, modifier = Modifier.size(20.dp), color = DeepEmerald)
            }
        }
    }
}

@Composable
internal fun LiveSensorStatusCard(readings: StateFlow<SensorReadings>, modifier: Modifier = Modifier) {
    val state by readings.collectAsStateWithLifecycle()
    SensorStatusCard(state, modifier)
}

@Composable
internal fun SensorStatusCard(
    readings: SensorReadings,
    modifier: Modifier = Modifier
) {
    val numberFormat = remember {
        NumberFormat.getNumberInstance(Locale.forLanguageTag("ar")).apply {
            maximumFractionDigits = 2
        }
    }
    val lightValue = readings.light.value?.let {
        stringResource(R.string.sensor_light_value, numberFormat.format(it.toDouble()))
    }
    val lightStatus = readings.light.value?.let {
        stringResource(when (lightCondition(it)) {
            LightCondition.High -> R.string.sensor_high_light
            LightCondition.Medium -> R.string.sensor_medium_light
            LightCondition.Low -> R.string.sensor_low_light
        })
    }
    val gyroscopeValue = readings.gyroscopeY.value?.let { speed ->
        val sign = when {
            speed > 0f -> "+"
            speed < 0f -> "−"
            else -> ""
        }
        stringResource(R.string.sensor_gyroscope_value, sign + numberFormat.format(abs(speed).toDouble()))
    }
    val gyroscopeStatus = when (readings.rotationDirection) {
        RotationDirection.PositiveY -> stringResource(R.string.sensor_positive_y)
        RotationDirection.NegativeY -> stringResource(R.string.sensor_negative_y)
        RotationDirection.Stable -> stringResource(R.string.sensor_stable)
        null -> null
    }
    val proximityValue = when (readings.proximity.value) {
        ProximityState.Near -> stringResource(R.string.athkar_proximity_near)
        ProximityState.Far -> stringResource(R.string.athkar_proximity_far)
        null -> null
    }
    val unavailable = stringResource(R.string.sensor_not_available)
    Surface(
        modifier = modifier,
        shape = ManuscriptCardShape,
        color = CardCream,
        border = ManuscriptCardBorder,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.sensor_title),
                modifier = Modifier.semantics { heading() },
                color = DeepEmerald,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SensorStatusItem(
                    label = stringResource(R.string.sensor_light),
                    value = if (readings.light.available == false) unavailable else lightValue,
                    status = lightStatus,
                    glyph = MihrabGlyph.Sun,
                    modifier = Modifier.weight(1f).align(Alignment.Top)
                )
                SensorStatusSeparator()
                SensorStatusItem(
                    label = stringResource(R.string.sensor_motion),
                    value = if (readings.gyroscopeY.available == false) unavailable else gyroscopeValue,
                    status = gyroscopeStatus,
                    glyph = MihrabGlyph.Motion,
                    modifier = Modifier.weight(1f).align(Alignment.Top)
                )
                SensorStatusSeparator()
                SensorStatusItem(
                    label = stringResource(R.string.sensor_proximity),
                    value = if (readings.proximity.available == false) unavailable else proximityValue,
                    glyph = MihrabGlyph.Proximity,
                    modifier = Modifier.weight(1f).align(Alignment.Top)
                )
            }
        }
    }
}

@Composable
private fun SensorStatusItem(
    label: String,
    value: String?,
    glyph: MihrabGlyph,
    modifier: Modifier = Modifier,
    status: String? = null
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp).semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        MihrabIcon(glyph, modifier = Modifier.size(21.dp), color = MutedTeal)
        Text(
            text = label,
            textAlign = TextAlign.Center,
            color = Midnight,
            style = MaterialTheme.typography.labelMedium
        )
        if (value == null) {
            val unavailable = stringResource(R.string.sensor_unavailable)
            Text(
                text = stringResource(R.string.sensor_placeholder),
                modifier = Modifier.clearAndSetSemantics { contentDescription = unavailable },
                color = DeepEmerald,
                style = MaterialTheme.typography.labelLarge
            )
        } else {
            Text(value, color = DeepEmerald, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge)
            if (status != null) {
                Text(
                    status,
                    color = Midnight,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun SensorStatusSeparator() {
    Box(Modifier.width(1.dp).height(38.dp).background(AntiqueGold.copy(alpha = 0.32f)))
}
