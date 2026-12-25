package com.example.miles.ui.pet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * The unlabeled-looking button at the bottom of Settings. 7 taps unlock
 * chibika. Says nothing, promises nothing.
 */
@Composable
fun ChibikaEggButton(unlocked: Boolean, onTap: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedButton(onClick = onTap) {
            Text("nothing here 👁", style = MaterialTheme.typography.labelMedium)
        }
        if (unlocked) {
            Text(
                "👁 chibika is on your dashboard.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
