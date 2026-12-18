package dev.deftu.helditemtweaks.editor.gizmo

// Axis 3 is the centre circle for MOVE and the outer ring for SIZE
data class GizmoHandle(val mode: GizmoMode, val axis: Int) {
    val index: Int get() = mode.ordinal * 4 + axis

    companion object {
        const val COUNT = 12
        private val ALL = Array(COUNT) { GizmoHandle(GizmoMode.entries[it / 4], it % 4) }

        fun of(mode: GizmoMode, axis: Int): GizmoHandle = ALL[mode.ordinal * 4 + axis]
    }
}
