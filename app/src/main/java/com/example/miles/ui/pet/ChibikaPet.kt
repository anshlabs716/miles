package com.example.miles.ui.pet

import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** The hardcoded name — that's the joke. Never user-configurable. */
const val CHIBIKA_NAME = "chibika"

/** Unlock rule: exactly 7 taps on "nothing here 👁". */
fun chibikaUnlockedAfterTap(tapsAfterClick: Int): Boolean = tapsAfterClick >= 7

private val CHIBIKA_LINES = listOf(
    "chibika stretched.",
    "chibika is watching your pace.",
    "chibika napped through that split.",
    "just chibika.",
    "chibika believes in you.",
    "touch grass — chibika will count it."
)

/**
 * The chibika pet: a transparent cutout that lives on the dashboard —
 * bobs gently, wanders side to side, and when you tap her she hops and
 * says something. Long-press hides her without losing the unlock.
 */
@Composable
fun ChibikaPet(modifier: Modifier = Modifier, onHide: () -> Unit) {
    val context = LocalContext.current
    val bitmap = remember {
        runCatching {
            context.assets.open("chibika.webp").use { BitmapFactory.decodeStream(it) }
        }.getOrNull()?.asImageBitmap()
    }

    // Gentle vertical bob
    val bob = rememberInfiniteTransition(label = "chibika-bob")
    val bobY by bob.animateFloat(
        initialValue = 0f, targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "chibika-bob-y"
    )
    // Slow wander left-right
    val wander = rememberInfiniteTransition(label = "chibika-wander")
    val wanderX by wander.animateFloat(
        initialValue = -14f, targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(5200, easing = { x -> x }), RepeatMode.Reverse),
        label = "chibika-wander-x"
    )
    // Hop on tap
    val hop = remember { Animatable(0f) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    // Speech bubble
    var bubble by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(bubble) {
        if (bubble != null) {
            kotlinx.coroutines.delay(2600)
            bubble = null
        }
    }

    Column(
        modifier = modifier
            .offset { IntOffset(wanderX.roundToInt(), (bobY + -hop.value * 18f).roundToInt()) }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        if (!hop.isRunning) scope.launch {
                            hop.animateTo(-1f, tween(140))
                            hop.animateTo(0f, tween(220))
                        }
                        bubble = CHIBIKA_LINES.random()
                    },
                    onLongPress = { onHide() }
                )
            },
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
        bubble?.let { line ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                shadowElevation = 2.dp,
                modifier = Modifier.width(150.dp).padding(top = 2.dp)
            ) {
                Text(
                    line,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}
