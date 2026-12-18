package dev.deftu.helditemtweaks.editor.gizmo

import dev.deftu.helditemtweaks.config.HeldItemTweaksConfig

// Steps are in pixels, degrees and percent
class DragTuning(
    val speed: Float,
    val fineSpeed: Float,
    val moveStep: Float,
    val turnStep: Float,
    val sizeStep: Float,
) {
    companion object {
        fun current(): DragTuning = with(HeldItemTweaksConfig) {
            DragTuning(dragSpeed / 100f, fineSpeed / 100f, moveSnap, turnSnap, sizeSnap)
        }
    }
}
