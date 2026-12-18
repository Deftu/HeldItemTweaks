package dev.deftu.helditemtweaks.editor

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import dev.deftu.helditemtweaks.platform.Platform
import kotlin.math.sign

// Always in the modifier chain, because removing it during a drag cancels the drag
fun Modifier.hotbarScroll(enabled: () -> Boolean): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        // Trackpads scroll in tiny steps, so add them up
        var pending = 0f
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull() ?: continue
            if (event.type != PointerEventType.Scroll || change.isConsumed || !enabled()) continue
            val delta = change.scrollDelta.y
            pending = if (sign(delta) == sign(pending)) pending + delta else delta
            val steps = pending.toInt()
            if (steps == 0) continue
            pending -= steps
            Platform.stepSlot(steps)
            change.consume()
        }
    }
}
