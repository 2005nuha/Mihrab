package com.example.mihrab.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.example.mihrab.R
import com.example.mihrab.ui.theme.DeepEmerald

@Composable
fun MihrabWordmark(arabicStyle: TextStyle, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.app_name),
            color = DeepEmerald,
            textAlign = TextAlign.Center,
            style = arabicStyle
        )
        Text(
            text = stringResource(R.string.app_name_english),
            color = DeepEmerald,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelLarge.copy(
                textDirection = TextDirection.Ltr,
                letterSpacing = 3.sp
            )
        )
    }
}
