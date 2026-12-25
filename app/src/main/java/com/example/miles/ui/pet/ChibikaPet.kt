package com.example.miles.ui.pet

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** The hardcoded name — that's the joke. Never user-configurable. */
const val CHIBIKA_NAME = "chibika"

/** Unlock rule: exactly 7 taps on "nothing here 👁". */
fun chibikaUnlockedAfterTap(tapsAfterClick: Int): Boolean = tapsAfterClick >= 7

/**
 * The chibika pet companion. Hidden until unlocked; long-press hides/shows it
 * without losing the unlock. Zero tracking, zero network, pure decoration.
 */
@Composable
fun ChibikaPet(modifier: Modifier = Modifier, onHide: () -> Unit) {
    val context = LocalContext.current
    val bitmap = remember {
        runCatching {
            context.assets.open("chibika.webp").use { BitmapFactory.decodeStream(it) }
        }.getOrNull()?.asImageBitmap()
    }
    Column(
        modifier = modifier
            .clickable(onClick = onHide)
            .pointerInput(Unit) { detectTapGestures(onLongPress = { onHide() }) }
            .background(
                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                RoundedCornerShape(16.dp)
            )
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = CHIBIKA_NAME,
                modifier = Modifier.size(64.dp)
            )
        }
        Text(
            text = CHIBIKA_NAME,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
