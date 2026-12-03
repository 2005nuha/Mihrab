 package com.example.mihrab.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mihrab.R
import com.example.mihrab.ui.components.DecorativeDivider
import com.example.mihrab.ui.components.MihrabBackground
import com.example.mihrab.ui.components.MihrabFeatureCard
import com.example.mihrab.ui.components.MihrabGlyph
import com.example.mihrab.ui.components.MihrabIconButton
import com.example.mihrab.ui.components.MihrabWordmark
import com.example.mihrab.ui.components.SensorStatusCard
import com.example.mihrab.ui.sensors.ProximityState
import com.example.mihrab.ui.sensors.SensorReading
import com.example.mihrab.ui.sensors.SensorReadings
import com.example.mihrab.ui.theme.DeepEmerald
import com.example.mihrab.ui.theme.Ivory
import com.example.mihrab.ui.theme.Midnight
import com.example.mihrab.ui.theme.MihrabTheme

@Composable
fun HomeScreen(
    sensorStatus: @Composable () -> Unit,
    onQibla: () -> Unit,
    onMorningAthkar: () -> Unit,
    onEveningAthkar: () -> Unit,
    onSettings: () -> Unit
) {
    MihrabBackground(Modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
            ),
            contentAlignment = Alignment.TopCenter
        ) {
            val sidePadding = if (maxWidth < 360.dp) 16.dp else 24.dp
            Column(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HomeHeader(onSettings)
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = sidePadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    WelcomeSection()
                    Spacer(Modifier.height(20.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        MihrabFeatureCard(
                            title = stringResource(R.string.qibla_title),
                            subtitle = stringResource(R.string.qibla_subtitle),
                            glyph = MihrabGlyph.Compass,
                            onClick = onQibla,
                            modifier = Modifier.fillMaxWidth()
                        )
                        MihrabFeatureCard(
                            title = stringResource(R.string.morning_title),
                            subtitle = stringResource(R.string.morning_subtitle),
                            glyph = MihrabGlyph.Sun,
                            onClick = onMorningAthkar,
                            modifier = Modifier.fillMaxWidth()
                        )
                        MihrabFeatureCard(
                            title = stringResource(R.string.evening_title),
                            subtitle = stringResource(R.string.evening_subtitle),
                            glyph = MihrabGlyph.Moon,
                            onClick = onEveningAthkar,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    sensorStatus()
                    Spacer(Modifier.height(24.dp))
                    Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing))
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(onSettings: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val imageHeight = (maxWidth * 0.66f).coerceIn(218.dp, 390.dp)
        val logoSize = (maxWidth * 0.20f).coerceIn(66.dp, 104.dp)
        val wordmarkWidth = if (LocalDensity.current.fontScale > 1.3f) 0.68f else 0.48f
        Box(Modifier.fillMaxWidth().heightIn(min = imageHeight)) {
            Box(
                Modifier.matchParentSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.0f to Color.Black,
                                0.65f to Color.Black,
                                0.9f to Color.Black.copy(alpha = 0.35f),
                                1.0f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                    }
            ) {
                Image(
                    painter = painterResource(R.drawable.home_banner),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    alignment = BiasAlignment(0f, 0.4f),
                    contentScale = ContentScale.Crop
                )
                Box(
                    Modifier.matchParentSize().background(
                        Brush.horizontalGradient(
                            0.0f to Color.Transparent,
                            0.36f to Color.Transparent,
                            0.73f to Ivory.copy(alpha = 0.44f),
                            1.0f to Ivory.copy(alpha = 0.55f)
                        )
                    )
                )
            }
            Column(
                modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(wordmarkWidth)
                    .padding(start = 16.dp, end = 8.dp, top = 18.dp, bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.mihrab_logo),
                    contentDescription = null,
                    modifier = Modifier.size(logoSize)
                )
                Spacer(Modifier.height(2.dp))
                MihrabWordmark(arabicStyle = MaterialTheme.typography.headlineMedium)
            }
            MihrabIconButton(
                glyph = MihrabGlyph.Settings,
                label = stringResource(R.string.settings_title),
                onClick = onSettings,
                modifier = Modifier.align(Alignment.TopEnd).padding(14.dp)
            )
        }
    }
}

@Composable
private fun WelcomeSection() {
    Text(
        text = stringResource(R.string.home_welcome),
        modifier = Modifier.semantics { heading() },
        color = DeepEmerald,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineMedium
    )
    Text(
        text = stringResource(R.string.home_subtitle),
        color = Midnight.copy(alpha = 0.82f),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(Modifier.height(9.dp))
    DecorativeDivider(Modifier.width(92.dp))
}

@Preview(name = "Home (Arabic)", locale = "ar", widthDp = 390, heightDp = 820)
@Composable
private fun HomeScreenPreview() {
    MihrabTheme {
        HomeScreen(
            sensorStatus = {
                SensorStatusCard(
                    SensorReadings(
                        light = SensorReading(true, 32.5f),
                        gyroscopeY = SensorReading(true, 0.03f),
                        proximity = SensorReading(true, ProximityState.Far)
                    ),
                    Modifier.fillMaxWidth()
                )
            },
            onQibla = {},
            onMorningAthkar = {},
            onEveningAthkar = {},
            onSettings = {}
        )
    }
}
