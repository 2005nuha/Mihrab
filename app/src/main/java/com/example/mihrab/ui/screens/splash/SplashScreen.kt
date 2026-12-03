package com.example.mihrab.ui.screens.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mihrab.R
import com.example.mihrab.ui.components.DecorativeDivider
import com.example.mihrab.ui.components.IslamicCornerOrnament
import com.example.mihrab.ui.components.MihrabBackground
import com.example.mihrab.ui.components.MihrabWordmark
import com.example.mihrab.ui.theme.Midnight
import com.example.mihrab.ui.theme.MihrabTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onComplete: () -> Unit) {
    val isPreview = LocalInspectionMode.current
    val currentOnComplete by rememberUpdatedState(onComplete)
    var revealed by remember { mutableStateOf(isPreview) }
    val logoProgress by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 740, easing = FastOutSlowInEasing),
        label = "Splash logo"
    )
    val wordmarkProgress by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 650, delayMillis = 220),
        label = "Splash wordmark"
    )

    if (!isPreview) {
        LaunchedEffect(Unit) {
            revealed = true
            delay(1_800)
            currentOnComplete()
        }
    }

    MihrabBackground(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
            val compactHeight = maxHeight < 380.dp
            val ornamentSize = minOf(maxWidth * 0.29f, maxHeight * 0.24f, 140.dp)
            val logoHeightFraction = if (compactHeight) 0.27f else 0.37f
            val logoSize = minOf(maxWidth * 0.46f, maxHeight * logoHeightFraction, 188.dp)
            val verticalPadding = if (compactHeight) {
                ornamentSize * 0.24f + 6.dp
            } else {
                ornamentSize * 0.65f + 14.dp
            }
            val nameStyle = if (compactHeight) {
                MaterialTheme.typography.headlineMedium
            } else {
                MaterialTheme.typography.displayLarge
            }
            val subtitleStyle = if (compactHeight) {
                MaterialTheme.typography.bodyMedium
            } else {
                MaterialTheme.typography.titleMedium
            }
            Box(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight),
                contentAlignment = Alignment.Center
            ) {
                IslamicCornerOrnament(
                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp).size(ornamentSize),
                    alpha = 0.77f
                )
                IslamicCornerOrnament(
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).size(ornamentSize),
                    mirrorHorizontally = true,
                    alpha = 0.77f
                )
                IslamicCornerOrnament(
                    modifier = Modifier.align(Alignment.BottomStart).padding(10.dp).size(ornamentSize),
                    mirrorVertically = true,
                    alpha = 0.77f
                )
                IslamicCornerOrnament(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp).size(ornamentSize),
                    mirrorHorizontally = true,
                    mirrorVertically = true,
                    alpha = 0.77f
                )
                Column(
                    modifier = Modifier.widthIn(max = 440.dp)
                        .padding(horizontal = 24.dp, vertical = verticalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.mihrab_logo),
                        contentDescription = null,
                        modifier = Modifier.size(logoSize).graphicsLayer {
                            alpha = logoProgress
                            scaleX = 0.94f + 0.06f * logoProgress
                            scaleY = scaleX
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier.graphicsLayer { alpha = wordmarkProgress },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MihrabWordmark(arabicStyle = nameStyle)
                        Spacer(Modifier.height(14.dp))
                        DecorativeDivider(Modifier.width(118.dp))
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.splash_subtitle),
                            color = Midnight,
                            textAlign = TextAlign.Center,
                            style = subtitleStyle
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Splash (Arabic)", locale = "ar", widthDp = 390, heightDp = 820)
@Composable
private fun SplashScreenPreview() {
    MihrabTheme {
        SplashScreen(onComplete = {})
    }
}
