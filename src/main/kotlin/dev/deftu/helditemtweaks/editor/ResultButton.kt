@file:OptIn(ExperimentalDesignUiApi::class)

package dev.deftu.helditemtweaks.editor

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.deftu.helditemtweaks.platform.Platform
import kotlinx.coroutines.delay
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.ControlSize
import org.polyfrost.design.ui.components.Icon
import org.polyfrost.design.ui.components.TextButton

private const val RESULT_MILLIS = 1500L

@Composable
fun ResultButton(labelKey: String, icon: String, onClick: () -> ButtonResult, modifier: Modifier = Modifier) {
    var presses by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<ButtonResult?>(null) }
    LaunchedEffect(presses) {
        if (presses == 0) return@LaunchedEffect
        delay(RESULT_MILLIS)
        result = null
    }
    val shown = result
    TextButton(
        Platform.translate(shown?.labelKey ?: labelKey),
        {
            result = onClick()
            presses++
        },
        modifier,
        size = ControlSize.Compact,
        leading = { Icon(if (shown == null) icon else if (shown.success) "tick" else "close", null, Modifier.size(14.dp)) },
    )
}
