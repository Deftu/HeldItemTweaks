package dev.deftu.helditemtweaks.editor.gizmo

import androidx.compose.ui.input.key.Key

enum class GizmoMode(val key: Key, val keyLabel: String, val labelKey: String, val tooltipKey: String) {
    MOVE(Key.G, "G", "gizmo.move", "gizmo.move.tooltip"),
    TURN(Key.R, "R", "gizmo.turn", "gizmo.turn.tooltip"),
    SIZE(Key.S, "S", "gizmo.size", "gizmo.size.tooltip"),
}
