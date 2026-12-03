package com.example.mihrab.ui.screens.athkar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mihrab.R
import com.example.mihrab.ui.components.DecorativeDivider
import com.example.mihrab.ui.components.IslamicCornerOrnament
import com.example.mihrab.ui.components.MihrabBackground
import com.example.mihrab.ui.components.MihrabGlyph
import com.example.mihrab.ui.components.MihrabIcon
import com.example.mihrab.ui.components.MihrabIconButton
import com.example.mihrab.ui.components.SensorStatusCard
import com.example.mihrab.ui.sensors.ProximityState
import com.example.mihrab.ui.sensors.SensorReading
import com.example.mihrab.ui.sensors.SensorReadings
import com.example.mihrab.ui.theme.AntiqueGold
import com.example.mihrab.ui.theme.CardCream
import com.example.mihrab.ui.theme.DeepEmerald
import com.example.mihrab.ui.theme.Midnight
import com.example.mihrab.ui.theme.MihrabTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun AthkarScreen(
    uiState: AthkarUiState,
    sensorStatus: @Composable () -> Unit,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onSkip: (Int) -> Unit,
    onBrightnessChange: (Float) -> Unit
) {
    MihrabBackground(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item("header") { AthkarHeader(uiState.mode, onBack) }
                item("banner") { AthkarBanner(uiState.mode) }
                item("audio") { AthkarPlayerCard(uiState, onPlayPause, onSeek, onSkip) }
                item("sensors") { sensorStatus() }
                item("brightness") { BrightnessCard(uiState.brightness, onBrightnessChange) }
                item("reading") {
                    Text(
                        text = stringResource(R.string.athkar_reading_title),
                        modifier = Modifier.semantics { heading() },
                        color = DeepEmerald,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                val readingMessage = when {
                    uiState.reading.isLoading -> R.string.athkar_text_loading
                    uiState.reading.issue == AthkarTextIssue.Missing -> R.string.athkar_text_missing
                    uiState.reading.issue == AthkarTextIssue.Invalid -> R.string.athkar_text_invalid
                    uiState.reading.issue == AthkarTextIssue.Incomplete -> R.string.athkar_text_incomplete
                    else -> null
                }
                if (readingMessage != null) {
                    item("reading-status") {
                        Text(
                            text = stringResource(readingMessage),
                            color = Midnight,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                itemsIndexed(
                    items = uiState.reading.entries,
                    key = { index, athkar -> "athkar-${athkar.id.orEmpty()}-$index" }
                ) { _, athkar ->
                    AthkarReadingCard(athkar)
                }
                item("ornament") {
                    Image(
                        painter = painterResource(R.drawable.ornament_bottom),
                        contentDescription = null,
                        modifier = Modifier.width(144.dp).aspectRatio(2f),
                        alpha = 0.7f
                    )
                }
            }
        }
    }
}

@Composable
private fun AthkarHeader(mode: AthkarMode, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        IslamicCornerOrnament(
            modifier = Modifier.align(AbsoluteAlignment.TopRight).size(72.dp),
            alpha = 0.56f
        )
        Column(
            modifier = Modifier.padding(horizontal = 52.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(mode.title),
                modifier = Modifier.semantics { heading() },
                color = DeepEmerald,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineMedium
            )
            DecorativeDivider(Modifier.width(108.dp))
        }
        MihrabIconButton(
            glyph = MihrabGlyph.Back,
            label = stringResource(R.string.navigate_back),
            onClick = onBack,
            modifier = Modifier.align(AbsoluteAlignment.TopLeft)
        )
    }
}

private val BannerArch = GenericShape { size, _ ->
    val width = size.width
    val height = size.height
    val corner = height * 0.075f
    moveTo(0f, height * 0.30f)
    cubicTo(0f, height * 0.12f, width * 0.31f, height * 0.16f, width / 2f, 0f)
    cubicTo(width * 0.69f, height * 0.16f, width, height * 0.12f, width, height * 0.30f)
    lineTo(width, height - corner)
    quadraticTo(width, height, width - corner, height)
    lineTo(corner, height)
    quadraticTo(0f, height, 0f, height - corner)
    close()
}

@Composable
private fun AthkarBanner(mode: AthkarMode) {
    val accent = if (mode == AthkarMode.Morning) AntiqueGold else Midnight
    Surface(
        modifier = Modifier.fillMaxWidth().aspectRatio(1672f / 941f),
        shape = BannerArch,
        color = CardCream,
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.75f))
    ) {
        Box(Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(mode.banner),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Fit
            )
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(
                        0.55f to Color.Transparent,
                        1f to accent.copy(alpha = 0.22f)
                    )
                )
            )
        }
    }
}

@Composable
private fun BrightnessCard(value: Float?, onBrightnessChange: (Float) -> Unit) {
    val title = stringResource(R.string.athkar_brightness)
    val percent = remember { NumberFormat.getPercentInstance(Locale.forLanguageTag("ar")) }
    AthkarCard {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MihrabIcon(MihrabGlyph.Sun, Modifier.size(22.dp))
                Text(title, Modifier.weight(1f), color = DeepEmerald, style = MaterialTheme.typography.labelLarge)
                Text(
                    text = value?.let { percent.format(it.toDouble()) }
                        ?: stringResource(R.string.sensor_placeholder),
                    color = DeepEmerald,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Slider(
                value = (value ?: MinimumAthkarBrightness).coerceIn(MinimumAthkarBrightness, 1f),
                onValueChange = onBrightnessChange,
                valueRange = MinimumAthkarBrightness..1f,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = title }
            )
        }
    }
}

@Composable
private fun AthkarReadingCard(athkar: Athkar) {
    AthkarCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = athkar.text,
                modifier = Modifier.fillMaxWidth(),
                color = Midnight,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal, lineHeight = 36.sp),
                textAlign = TextAlign.Start
            )
            DecorativeDivider(Modifier.width(72.dp).align(Alignment.CenterHorizontally))
            athkar.count?.let { count ->
                Text(
                    text = stringResource(R.string.athkar_repetition, count),
                    color = DeepEmerald,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            athkar.reference?.let { reference ->
                Text(
                    text = stringResource(R.string.athkar_reference, reference),
                    color = Midnight,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
internal fun AthkarCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardCream,
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.48f)),
        shadowElevation = 2.dp,
        content = content
    )
}

@Preview(name = "Morning Athkar", locale = "ar", widthDp = 390, heightDp = 1320)
@Composable
private fun MorningAthkarPreview() {
    AthkarPreview(AthkarMode.Morning, PlaybackStatus.Playing)
}

@Preview(name = "Evening Athkar", locale = "ar", widthDp = 390, heightDp = 1320)
@Composable
private fun EveningAthkarPreview() {
    AthkarPreview(AthkarMode.Evening, PlaybackStatus.Playing)
}

@Preview(name = "Athkar paused", locale = "ar", widthDp = 390, heightDp = 1320)
@Composable
private fun PausedAthkarPreview() {
    AthkarPreview(AthkarMode.Morning, PlaybackStatus.ProximityPaused)
}

@Composable
private fun AthkarPreview(mode: AthkarMode, status: PlaybackStatus) {
    val proximity = SensorReading(true, ProximityState.Far)
    MihrabTheme {
        AthkarScreen(
            uiState = AthkarUiState(
                mode = mode,
                reading = AthkarReading(
                    entries = listOf(
                        Athkar("1", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "١٠٠", null),
                        Athkar("2", "لَا إِلَٰهَ إِلَّا اللَّهُ", null, null)
                    ),
                    isLoading = false
                ),
                playback = AthkarPlayback(
                    status = status, positionMs = 249_000, durationMs = 1_211_000, isPreparing = false
                ),
                brightness = 0.65f,
                proximity = proximity
            ),
            sensorStatus = {
                val morning = mode == AthkarMode.Morning
                SensorStatusCard(
                    SensorReadings(
                        light = SensorReading(true, if (morning) 36.4f else 8.2f),
                        gyroscopeY = SensorReading(true, if (morning) -0.42f else 0.65f),
                        proximity = proximity
                    ),
                    Modifier.fillMaxWidth()
                )
            },
            onBack = {},
            onPlayPause = {},
            onSeek = {},
            onSkip = {},
            onBrightnessChange = {}
        )
    }
}
