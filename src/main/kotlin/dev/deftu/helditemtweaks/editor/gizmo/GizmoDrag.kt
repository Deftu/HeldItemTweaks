package dev.deftu.helditemtweaks.editor.gizmo

import androidx.compose.ui.geometry.Offset
import dev.deftu.helditemtweaks.rules.Transform
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sign

class GizmoDrag(
    val handle: GizmoHandle,
    val start: Offset,
    val from: Transform,
    geometry: GizmoGeometry,
    private val mirror: Float,
) {
    val startCentre = Offset(geometry.centreX, geometry.centreY)
    private val centreX = geometry.centreX
    private val centreY = geometry.centreY
    private val axis = handle.axis
    private val axes = geometry.moveAxes.copyOf()
    private val screenX = FloatArray(3) { geometry.moveDirX[it] * geometry.movePxPerUnit[it] }
    private val screenY = FloatArray(3) { geometry.moveDirY[it] * geometry.movePxPerUnit[it] }
    private val sizeX = if (handle.mode == GizmoMode.SIZE && axis < 3) geometry.sizeDirX[axis] else 0f
    private val sizeY = if (handle.mode == GizmoMode.SIZE && axis < 3) geometry.sizeDirY[axis] else 0f
    private val turnSign = if (handle.mode == GizmoMode.TURN && !geometry.ringFacesViewer[axis]) -1f else 1f
    private val pair = if (handle.mode == GizmoMode.MOVE && axis == 3) freePair() else null

    // Added up step by step, so pressing Shift mid-drag doesn't make the item jump
    var pointer = start
        private set
    private var last = start
    val startAngle = angleOf(start)
    private val innerRadius = geometry.ringRadius() / 2f

    // Radians, counter-clockwise on screen
    var turned = 0f
        private set
    var current: Transform = from
        private set
    var fine = false
        private set
    var snapped = false
        private set

    fun dragTo(point: Offset, fine: Boolean, snap: Boolean, tuning: DragTuning): Transform {
        this.fine = fine
        snapped = snap
        val step = (point - last) * ((if (fine) tuning.fineSpeed else 1f) * tuning.speed)
        if (handle.mode == GizmoMode.TURN) turned += sweep((point + last) / 2f, step)
        pointer += step
        last = point
        current = when (handle.mode) {
            GizmoMode.MOVE -> move(snap, tuning)
            GizmoMode.TURN -> turn(snap, tuning)
            GizmoMode.SIZE -> size(snap, tuning)
        }
        return current
    }

    private fun move(snap: Boolean, tuning: DragTuning): Transform {
        val dx = pointer.x - start.x
        val dy = pointer.y - start.y
        var mx = 0f
        var my = 0f
        var mz = 0f
        fun along(axis: Int, units: Float) {
            mx += mirror * axes[axis * 3] * units
            my += axes[axis * 3 + 1] * units
            mz += axes[axis * 3 + 2] * units
        }
        if (axis < 3) {
            val px = hypot(screenX[axis], screenY[axis])
            if (px > 0f) along(axis, (dx * screenX[axis] + dy * screenY[axis]) / (px * px))
        } else if (pair != null) {
            val (a, b) = pair
            val det = screenX[a] * screenY[b] - screenY[a] * screenX[b]
            along(a, (dx * screenY[b] - dy * screenX[b]) / det)
            along(b, (screenX[a] * dy - screenY[a] * dx) / det)
        }
        fun place(base: Float, moved: Float): Float {
            if (abs(moved) < 1e-6f) return base
            val value = base + moved
            return position(if (snap) snapTo(value, tuning.moveStep) else value)
        }
        return from.copy(positionX = place(from.positionX, mx), positionY = place(from.positionY, my), positionZ = place(from.positionZ, mz))
    }

    private fun turn(snap: Boolean, tuning: DragTuning): Transform {
        // The left arm mirrors turn and roll, so flip them back to follow the mouse
        val degrees = turned * (180f / PI.toFloat()) * turnSign * if (axis == 0) 1f else mirror
        fun place(base: Float): Float {
            val value = base + degrees
            return angle(if (snap) snapTo(value, tuning.turnStep) else value)
        }
        return when (axis) {
            0 -> from.copy(rotationX = place(from.rotationX))
            1 -> from.copy(rotationY = place(from.rotationY))
            else -> from.copy(rotationZ = place(from.rotationZ))
        }
    }

    // In radians. Steps near the middle count for less, or crossing it would flip the item.
    private fun sweep(at: Offset, step: Offset): Float {
        val x = at.x - centreX
        val y = at.y - centreY
        val distance = hypot(x, y)
        if (distance < 1e-3f) return 0f
        return (y * step.x - x * step.y) / distance / maxOf(distance, innerRadius)
    }

    private fun size(snap: Boolean, tuning: DragTuning): Transform {
        fun place(value: Float): Float = size(if (snap) snapTo(value * 100f, tuning.sizeStep) / 100f else value)
        if (axis == 3) {
            val factor = hypot(pointer.x - centreX, pointer.y - centreY) / hypot(start.x - centreX, start.y - centreY).coerceAtLeast(MIN_GRAB)
            // Snap the width and keep the other sides in proportion
            val width = place(from.scaleX * factor)
            val ratio = width / from.scaleX
            return from.copy(scaleX = width, scaleY = size(from.scaleY * ratio), scaleZ = size(from.scaleZ * ratio))
        }
        var origin = (start.x - centreX) * sizeX + (start.y - centreY) * sizeY
        if (abs(origin) < MIN_GRAB) origin = MIN_GRAB * (sign(origin).takeIf { it != 0f } ?: 1f)
        val factor = ((pointer.x - centreX) * sizeX + (pointer.y - centreY) * sizeY) / origin
        return when (axis) {
            0 -> from.copy(scaleX = place(from.scaleX * factor))
            1 -> from.copy(scaleY = place(from.scaleY * factor))
            else -> from.copy(scaleZ = place(from.scaleZ * factor))
        }
    }

    private fun freePair(): Pair<Int, Int>? {
        var best: Pair<Int, Int>? = null
        var bestDet = 1e-3f
        for ((a, b) in PAIRS) {
            val det = abs(screenX[a] * screenY[b] - screenY[a] * screenX[b])
            if (det > bestDet) {
                bestDet = det
                best = a to b
            }
        }
        return best
    }

    private fun angleOf(point: Offset): Float = atan2(-(point.y - centreY), point.x - centreX)

    companion object {
        private const val MIN_GRAB = 4f
        private val PAIRS = arrayOf(0 to 1, 0 to 2, 1 to 2)

        fun snapTo(value: Float, step: Float): Float = if (step <= 0f) value else (value / step).roundToInt() * step

        fun position(value: Float): Float = ((value * 100f).roundToInt() / 100f).coerceIn(-Transform.MAX_OFFSET, Transform.MAX_OFFSET)

        fun angle(value: Float): Float {
            val wrapped = ((value + 180f) % 360f + 360f) % 360f - 180f
            return (wrapped * 2f).roundToInt() / 2f
        }

        fun size(value: Float): Float = ((value * 100f).roundToInt() / 100f).coerceIn(Transform.MIN_SCALE, Transform.MAX_SCALE)
    }
}
