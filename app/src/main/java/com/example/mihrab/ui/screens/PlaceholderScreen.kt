package com.example.mihrab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mihrab.R
import com.example.mihrab.ui.components.MihrabBackground
import com.example.mihrab.ui.components.MihrabGlyph
import com.example.mihrab.ui.components.MihrabIconButton
import com.example.mihrab.ui.theme.DeepEmerald
import com.example.mihrab.ui.theme.Midnight

@Composable
fun PlaceholderScreen(title: String, onBack: () -> Unit) {
    MihrabBackground(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(64.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    MihrabIconButton(
                        glyph = MihrabGlyph.Back,
                        label = stringResource(R.string.navigate_back),
                        onClick = onBack
                    )
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f).semantics { heading() },
                        color = DeepEmerald,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                Text(
                    text = stringResource(R.string.placeholder_message),
                    color = Midnight,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
