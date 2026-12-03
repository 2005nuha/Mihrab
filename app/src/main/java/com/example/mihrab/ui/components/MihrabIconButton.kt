package com.example.mihrab.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.mihrab.ui.theme.AntiqueGold
import com.example.mihrab.ui.theme.CardCream

@Composable
fun MihrabIconButton(
    glyph: MihrabGlyph,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(48.dp).semantics {
            contentDescription = label
            role = Role.Button
        },
        shape = CircleShape,
        color = CardCream.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.52f)),
        shadowElevation = 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            MihrabIcon(glyph, modifier = Modifier.size(22.dp))
        }
    }
}
