package com.example.miles.ui.pet

import android.graphics.BitmapFactory
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** The hardcoded name — that's the joke. Never user-configurable. */
const val CHIBIKA_NAME = "chibika"

/** Unlock rule: exactly 7 taps on "nothing here 👁". */
fun chibikaUnlockedAfterTap(tapsAfterClick: Int): Boolean = tapsAfterClick >= 7

/**
 * The chibika pet: transparent cutout (no box, no card), gently bobbing like
 * a little companion that lives on the dashboard. Tap or long-press hides it
 * without losing the unlock.
 */
@Composable
fun ChibikaPet(modifier: Modifier = Modifier, onHide: () -> Unit) {
    val context = LocalContext.current
    val bitmap = remember {
        runCatching {
            context.assets.open("chibika.webp").use { BitmapFactory.decodeStream(it) }
        }.getOrNull()?.asImageBitmap()
    }
    val bob = rememberInfiniteTransition(label = "chibika-bob")
    val dy by bob.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "chibika-bob-dy"
    )
    Column(
        modifier = modifier
            .offset { IntOffset(0, dy.roundToInt()) }
            .pointerInput(Unit) { detectTapGestures(onLongPress = { onHide() }) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = CHIBIKA_NAME,
                modifier = Modifier.size(72.dp)
            )
        }
        Text(
            text = CHIBIKA_NAME,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
