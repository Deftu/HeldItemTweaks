package dev.deftu.helditemtweaks.editor.gizmo

import dev.deftu.helditemtweaks.platform.Platform
import dev.deftu.helditemtweaks.rules.Transform
import java.util.Locale
import kotlin.math.roundToInt

object HandleEdits {
    fun reset(handle: GizmoHandle, t: Transform): Transform = when (handle.mode) {
        GizmoMode.MOVE -> when (handle.axis) {
            0 -> t.copy(positionX = 0f)
            1 -> t.copy(positionY = 0f)
            2 -> t.copy(positionZ = 0f)
            else -> t.copy(positionX = 0f, positionY = 0f, positionZ = 0f)
        }

        GizmoMode.TURN -> when (handle.axis) {
            0 -> t.copy(rotationX = 0f)
            1 -> t.copy(rotationY = 0f)
            else -> t.copy(rotationZ = 0f)
        }

        GizmoMode.SIZE -> when (handle.axis) {
            0 -> t.copy(scaleX = 1f)
            1 -> t.copy(scaleY = 1f)
            2 -> t.copy(scaleZ = 1f)
            else -> t.copy(scaleX = 1f, scaleY = 1f, scaleZ = 1f)
        }
    }

    // The centre has no direction of its own, so it nudges up and down
    fun nudge(handle: GizmoHandle, t: Transform, steps: Float, tuning: DragTuning): Transform {
        val move = tuning.moveStep * steps
        val turn = tuning.turnStep * steps
        val grow = tuning.sizeStep / 100f * steps
        return when (handle.mode) {
            GizmoMode.MOVE -> when (handle.axis) {
                0 -> t.copy(positionX = GizmoDrag.position(t.positionX + move))
                2 -> t.copy(positionZ = GizmoDrag.position(t.positionZ + move))
                else -> t.copy(positionY = GizmoDrag.position(t.positionY + move))
            }

            GizmoMode.TURN -> when (handle.axis) {
                0 -> t.copy(rotationX = GizmoDrag.angle(t.rotationX + turn))
                1 -> t.copy(rotationY = GizmoDrag.angle(t.rotationY + turn))
                else -> t.copy(rotationZ = GizmoDrag.angle(t.rotationZ + turn))
            }

            GizmoMode.SIZE -> when (handle.axis) {
                0 -> t.copy(scaleX = GizmoDrag.size(t.scaleX + grow))
                1 -> t.copy(scaleY = GizmoDrag.size(t.scaleY + grow))
                2 -> t.copy(scaleZ = GizmoDrag.size(t.scaleZ + grow))
                else -> t.copy(scaleX = GizmoDrag.size(t.scaleX + grow), scaleY = GizmoDrag.size(t.scaleY + grow), scaleZ = GizmoDrag.size(t.scaleZ + grow))
            }
        }
    }

    fun readout(handle: GizmoHandle, from: Transform, t: Transform): List<Pair<String, String>> = buildList {
        fun position(axis: Int, key: String, before: Float, value: Float) {
            if (handle.axis == axis || before != value) add(Platform.translate(key) to "%.2f".format(Locale.ROOT, value))
        }
        when (handle.mode) {
            GizmoMode.MOVE -> {
                position(0, "value.left_right", from.positionX, t.positionX)
                position(1, "value.down_up", from.positionY, t.positionY)
                position(2, "value.further_closer", from.positionZ, t.positionZ)
            }

            GizmoMode.TURN -> when (handle.axis) {
                0 -> add(Platform.translate("value.tilt") to "%.1f°".format(Locale.ROOT, t.rotationX))
                1 -> add(Platform.translate("value.turn") to "%.1f°".format(Locale.ROOT, t.rotationY))
                else -> add(Platform.translate("value.roll") to "%.1f°".format(Locale.ROOT, t.rotationZ))
            }

            GizmoMode.SIZE -> when (handle.axis) {
                0 -> add(Platform.translate("value.width") to percent(t.scaleX))
                1 -> add(Platform.translate("value.height") to percent(t.scaleY))
                2 -> add(Platform.translate("value.depth") to percent(t.scaleZ))
                else -> add(Platform.translate("value.size") to percent(t.scaleX))
            }
        }
    }

    private fun percent(scale: Float): String = "${(scale * 100f).roundToInt()}%"
}
