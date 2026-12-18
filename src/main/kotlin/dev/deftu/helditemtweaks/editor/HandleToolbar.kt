@file:OptIn(ExperimentalDesignUiApi::class)

package dev.deftu.helditemtweaks.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.deftu.helditemtweaks.editor.gizmo.GizmoMode
import dev.deftu.helditemtweaks.platform.Platform
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.Chip
import org.polyfrost.design.ui.components.ControlSize
import org.polyfrost.design.ui.components.IconButton
import org.polyfrost.design.ui.components.KeyCap
import org.polyfrost.design.ui.components.Switch
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.components.TooltipBox
import org.polyfrost.design.ui.theme.PolyTheme

@Composable
fun HandleToolbar(
    handles: Boolean,
    canPreview: Boolean,
    modes: Set<GizmoMode>,
    onToggle: (GizmoMode) -> Unit,
    itemAxes: Boolean,
    onItemAxesChange: (Boolean) -> Unit,
    hidden: Boolean,
    onHiddenChange: (Boolean) -> Unit,
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    settingsOpen: Boolean,
    onSettingsChange: (Boolean) -> Unit,
    preview: Boolean,
    onPreviewChange: (Boolean) -> Unit,
    dragging: Boolean,
    hint: String,
    modifier: Modifier = Modifier,
) {
    val theme = PolyTheme.current
    val spacing = theme.spacing
    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.s)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
            if (handles) {
                for (mode in GizmoMode.entries) {
                    TooltipBox(Platform.translate(mode.tooltipKey)) {
                        Chip(
                            Platform.translate(mode.labelKey), mode in modes, { onToggle(mode) },
                            size = ControlSize.Compact,
                            trailing = if (Platform.isHotbarKey(mode.keyLabel)) null else { { KeyCap(mode.keyLabel, height = 16.dp) } },
                        )
                    }
                }
                Spacer(Modifier.width(spacing.xs))
                IconButton(
                    "layers", Platform.translate(if (itemAxes) "toolbar.item_axes.on" else "toolbar.item_axes.off"), { onItemAxesChange(!itemAxes) },
                    size = ControlSize.Compact, selected = itemAxes,
                )
                IconButton(
                    if (hidden) "eye-off" else "eye", Platform.translate(if (hidden) "toolbar.show" else "toolbar.hide"), { onHiddenChange(!hidden) },
                    size = ControlSize.Compact, selected = hidden,
                )
            }
            IconButton("undo", Platform.translate("toolbar.undo", ActionKey.label), onUndo, enabled = canUndo, size = ControlSize.Compact)
            IconButton("redo", Platform.translate("toolbar.redo", ActionKey.label), onRedo, enabled = canRedo, size = ControlSize.Compact)
            if (handles) {
                IconButton("settings", Platform.translate("toolbar.settings"), { onSettingsChange(!settingsOpen) }, size = ControlSize.Compact, selected = settingsOpen)
            }
        }
        if (canPreview) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                Switch(preview, onPreviewChange, label = Platform.translate("editor.preview"), stateLabel = false)
                Text(Platform.translate("editor.preview"), Modifier, theme.textColor, PolyTheme.typography.body)
            }
        }
        Text(hint, Modifier, theme.textColorSecondary, PolyTheme.typography.small)
        if (handles && !hidden) {
            val keys = if (dragging) DRAG_KEYS else IDLE_KEYS
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                for ((cap, label) in keys) {
                    KeyCap(Platform.translate(cap, ActionKey.label), height = 14.dp)
                    Text(Platform.translate(label), Modifier, theme.textColorSecondary, PolyTheme.typography.small)
                }
            }
        }
    }
}

private val IDLE_KEYS = listOf("keys.action_z" to "keys.undo", "keys.h" to "keys.hide", "keys.scroll" to "keys.nudge", "keys.slots" to "keys.switch")
private val DRAG_KEYS = listOf("keys.shift" to "keys.fine", "keys.action" to "keys.snap", "keys.esc" to "keys.cancel")
