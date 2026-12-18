package dev.deftu.helditemtweaks.editor

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import org.polyfrost.oneconfig.api.platform.v1.DesktopHelper

// Cmd on a Mac, because Ctrl-click is a right-click there
object ActionKey {
    val label: String = if (DesktopHelper.isMac) "Cmd" else "Ctrl"

    fun isPressed(event: KeyEvent): Boolean = if (DesktopHelper.isMac) event.isMetaPressed else event.isCtrlPressed

    fun matches(key: Key): Boolean =
        if (DesktopHelper.isMac) key == Key.MetaLeft || key == Key.MetaRight else key == Key.CtrlLeft || key == Key.CtrlRight
}
