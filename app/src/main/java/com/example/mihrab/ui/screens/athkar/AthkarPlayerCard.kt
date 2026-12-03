package com.example.mihrab.ui.screens.athkar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.mihrab.R
import com.example.mihrab.ui.sensors.ProximityState
import com.example.mihrab.ui.theme.AntiqueGold
import com.example.mihrab.ui.theme.CardCream
import com.example.mihrab.ui.theme.DeepEmerald
import com.example.mihrab.ui.theme.Ivory
import com.example.mihrab.ui.theme.Midnight
import com.example.mihrab.ui.theme.WarmSand
import java.util.Locale
import kotlin.math.roundToInt

private const val SkipIntervalMs = 10_000

@Composable
internal fun AthkarPlayerCard(
    uiState: AthkarUiState,
    onPlayPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onSkip: (Int) -> Unit
) {
    val playback = uiState.playback
    val playing = playback.status == PlaybackStatus.Playing
    val enabled = !playback.isPreparing && playback.issue != AthkarAudioIssue.Missing &&
        (playing || uiState.canPlay)
    val accent = if (uiState.mode == AthkarMode.Morning) DeepEmerald else Midnight
    AthkarCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.athkar_audio_title, stringResource(uiState.mode.title)),
                color = DeepEmerald,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                AthkarTimeline(playback, onSeek)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    SkipButton(
                        value = "−10",
                        label = stringResource(R.string.athkar_rewind),
                        enabled = playback.canSeek,
                        onClick = { onSkip(-SkipIntervalMs) }
                    )
                    PlayPauseButton(playing, enabled, accent, onPlayPause)
                    SkipButton(
                        value = "+10",
                        label = stringResource(R.string.athkar_forward),
                        enabled = playback.canSeek,
                        onClick = { onSkip(SkipIntervalMs) }
                    )
                }
            }
            Text(
                text = stringResource(playbackStatusText(uiState)),
                color = if (playing) DeepEmerald else Midnight,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun AthkarTimeline(playback: AthkarPlayback, onSeek: (Int) -> Unit) {
    val duration = playback.durationMs.coerceAtLeast(1)
    var requestedPosition by remember(playback.canSeek) { mutableStateOf<Float?>(null) }
    val displayedPosition = requestedPosition?.roundToInt() ?: playback.positionMs
    val timelineLabel = stringResource(R.string.athkar_progress)
    Column(Modifier.fillMaxWidth()) {
        Slider(
            value = displayedPosition.toFloat().coerceIn(0f, duration.toFloat()),
            onValueChange = { requestedPosition = it },
            onValueChangeFinished = {
                requestedPosition?.let { onSeek(it.roundToInt()) }
                requestedPosition = null
            },
            valueRange = 0f..duration.toFloat(),
            enabled = playback.canSeek,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = timelineLabel }
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = formatPlaybackTime(displayedPosition),
                color = Midnight,
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = if (playback.durationMs > 0) formatPlaybackTime(playback.durationMs)
                else stringResource(R.string.sensor_placeholder),
                color = Midnight,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun SkipButton(value: String, label: String, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(48.dp).semantics {
            role = Role.Button
            contentDescription = label
        },
        shape = CircleShape,
        color = CardCream,
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = value,
                color = DeepEmerald.copy(alpha = if (enabled) 1f else 0.45f),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun PlayPauseButton(playing: Boolean, enabled: Boolean, accent: Color, onClick: () -> Unit) {
    val label = stringResource(if (playing) R.string.athkar_pause else R.string.athkar_play)
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(62.dp).semantics {
            role = Role.Button
            contentDescription = label
        },
        shape = CircleShape,
        color = if (enabled) accent else WarmSand,
        border = BorderStroke(1.dp, AntiqueGold),
        shadowElevation = if (enabled) 2.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(24.dp)) {
                val color = if (enabled) Ivory else DeepEmerald
                if (playing) {
                    val top = size.height * 0.24f
                    val bottom = size.height * 0.76f
                    for (fraction in listOf(0.35f, 0.65f)) {
                        val x = size.width * fraction
                        drawLine(color, Offset(x, top), Offset(x, bottom), 2.6.dp.toPx(), StrokeCap.Round)
                    }
                } else {
                    val triangle = Path().apply {
                        moveTo(size.width * 0.34f, size.height * 0.18f)
                        lineTo(size.width * 0.80f, size.height * 0.50f)
                        lineTo(size.width * 0.34f, size.height * 0.82f)
                        close()
                    }
                    drawPath(triangle, color)
                }
            }
        }
    }
}

private fun playbackStatusText(state: AthkarUiState): Int = when {
    state.playback.issue == AthkarAudioIssue.Missing -> R.string.athkar_audio_missing
    state.playback.issue == AthkarAudioIssue.Playback -> R.string.athkar_audio_failed
    state.playback.issue == AthkarAudioIssue.Focus -> R.string.athkar_audio_focus
    state.playback.status == PlaybackStatus.ProximityPaused -> R.string.athkar_audio_proximity_paused
    state.proximityPause == true && state.proximity.value == ProximityState.Near ->
        R.string.athkar_audio_proximity_blocked
    state.playback.isPreparing -> R.string.athkar_audio_loading
    state.playback.status == PlaybackStatus.Playing -> R.string.athkar_audio_playing
    state.playback.status == PlaybackStatus.Completed -> R.string.athkar_audio_completed
    state.playback.status == PlaybackStatus.Interrupted -> R.string.athkar_audio_interrupted
    else -> R.string.athkar_audio_paused
}

private fun formatPlaybackTime(milliseconds: Int): String {
    val seconds = milliseconds.coerceAtLeast(0) / 1000
    return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)
}
