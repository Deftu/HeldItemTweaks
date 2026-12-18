package dev.deftu.helditemtweaks.editor.gizmo

import androidx.compose.ui.geometry.Offset
import dev.deftu.helditemtweaks.render.HandFrames
import dev.deftu.helditemtweaks.render.ItemPose
import dev.deftu.helditemtweaks.rules.Transform
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

// Render thread only
class GizmoGeometry {
    var valid = false
        private set
    var centreX = 0f
        private set
    var centreY = 0f
        private set
    var lengthPx = 0f
        private set

    // In hand space, already mirrored for the left hand
    val moveAxes = FloatArray(9)
    val moveDirX = FloatArray(3)
    val moveDirY = FloatArray(3)

    // Screen pixels per position unit. 0 hides the arrow.
    val movePxPerUnit = FloatArray(3)
    val sizeDirX = FloatArray(3)
    val sizeDirY = FloatArray(3)
    val sizeVisible = BooleanArray(3)
    val ringFacesViewer = BooleanArray(3)
    val ringPoints = Array(3) { FloatArray(RING_SEGMENTS * 2) }
    val ringFront = Array(3) { BooleanArray(RING_SEGMENTS) }
    val ringVisible = BooleanArray(3)

    private val gimbal = FloatArray(9)
    private val rotated = FloatArray(9)

    fun clear() {
        valid = false
    }

    fun update(view: HandView, transform: Transform, mirror: Float, slot: Int, targetPx: Float, itemAxes: Boolean) {
        valid = false
        val cx = mirror * transform.positionX * ItemPose.PIXEL + HandFrames.pivot(slot, 0)
        val cy = transform.positionY * ItemPose.PIXEL + HandFrames.pivot(slot, 1)
        val cz = transform.positionZ * ItemPose.PIXEL + HandFrames.pivot(slot, 2)
        val centre = view.project(cx, cy, cz) ?: return
        val perBlock = view.pixelsPerBlock(cx, cy, cz)
        if (perBlock <= 0f) return
        val centreDepth = view.depth(cx, cy, cz)
        centreX = centre.x
        centreY = centre.y
        lengthPx = targetPx
        val length = targetPx / perBlock

        val a = transform.rotationX * TO_RADIANS
        val sa = sin(a)
        val ca = cos(a)
        val b = mirror * transform.rotationY * TO_RADIANS
        val sb = sin(b)
        val cb = cos(b)
        val c = mirror * transform.rotationZ * TO_RADIANS
        val sc = sin(c)
        val cc = cos(c)
        // Same order as rotationXYZ, so each ring includes the rotations before it
        set(gimbal, 0, 1f, 0f, 0f)
        set(gimbal, 1, 0f, ca, sa)
        set(gimbal, 2, sb, -sa * cb, ca * cb)
        set(rotated, 0, cb * cc, ca * sc + sa * sb * cc, sa * sc - ca * sb * cc)
        set(rotated, 1, -cb * sc, ca * cc - sa * sb * sc, sa * cc + ca * sb * sc)
        set(rotated, 2, sb, -sa * cb, ca * cb)

        for (axis in 0 until 3) {
            if (itemAxes) {
                val sign = if (axis == 0) mirror else 1f
                set(moveAxes, axis, rotated[axis * 3] * sign, rotated[axis * 3 + 1] * sign, rotated[axis * 3 + 2] * sign)
            } else {
                set(moveAxes, axis, if (axis == 0) mirror else 0f, if (axis == 1) 1f else 0f, if (axis == 2) 1f else 0f)
            }
            val tip = view.project(cx + moveAxes[axis * 3] * length, cy + moveAxes[axis * 3 + 1] * length, cz + moveAxes[axis * 3 + 2] * length)
            if (tip == null) {
                movePxPerUnit[axis] = 0f
                continue
            }
            val dx = tip.x - centre.x
            val dy = tip.y - centre.y
            val screen = hypot(dx, dy)
            moveDirX[axis] = if (screen > 0f) dx / screen else 0f
            moveDirY[axis] = if (screen > 0f) dy / screen else 0f
            movePxPerUnit[axis] = if (screen < targetPx * MIN_VISIBLE) 0f else screen / length * ItemPose.PIXEL
        }

        for (ring in 0 until 3) {
            val nx = gimbal[ring * 3]
            val ny = gimbal[ring * 3 + 1]
            val nz = gimbal[ring * 3 + 2]
            ringFacesViewer[ring] = view.facesViewer(cx, cy, cz, nx, ny, nz)
            var ux = -ny
            var uy = nx
            var uz = 0f
            if (hypot(ux, uy) < 0.1f) {
                ux = 0f
                uy = -nz
                uz = ny
            }
            val ul = sqrt(ux * ux + uy * uy + uz * uz)
            ux /= ul; uy /= ul; uz /= ul
            val vx = ny * uz - nz * uy
            val vy = nz * ux - nx * uz
            val vz = nx * uy - ny * ux
            val points = ringPoints[ring]
            val front = ringFront[ring]
            var visible = true
            for (i in 0 until RING_SEGMENTS) {
                val c = RING_COS[i] * length * RING_SCALE
                val s = RING_SIN[i] * length * RING_SCALE
                val px = cx + ux * c + vx * s
                val py = cy + uy * c + vy * s
                val pz = cz + uz * c + vz * s
                val point = view.project(px, py, pz)
                if (point == null) {
                    visible = false
                    break
                }
                points[i * 2] = point.x
                points[i * 2 + 1] = point.y
                front[i] = view.depth(px, py, pz) <= centreDepth
            }
            ringVisible[ring] = visible
        }

        for (axis in 0 until 3) {
            val tip = view.project(
                cx + rotated[axis * 3] * length * SIZE_SCALE,
                cy + rotated[axis * 3 + 1] * length * SIZE_SCALE,
                cz + rotated[axis * 3 + 2] * length * SIZE_SCALE,
            )
            if (tip == null) {
                sizeVisible[axis] = false
                continue
            }
            val dx = tip.x - centre.x
            val dy = tip.y - centre.y
            val screen = hypot(dx, dy)
            sizeVisible[axis] = screen >= targetPx * SIZE_SCALE * MIN_VISIBLE
            sizeDirX[axis] = if (screen > 0f) dx / screen else 0f
            sizeDirY[axis] = if (screen > 0f) dy / screen else 0f
        }
        valid = true
    }

    fun moveTip(axis: Int): Offset = Offset(centreX + moveDirX[axis] * lengthPx, centreY + moveDirY[axis] * lengthPx)

    fun sizeBox(axis: Int): Offset = Offset(centreX + sizeDirX[axis] * lengthPx * SIZE_SCALE, centreY + sizeDirY[axis] * lengthPx * SIZE_SCALE)

    fun ringRadius(): Float = lengthPx * RING_SCALE

    fun uniformRadius(): Float = lengthPx * UNIFORM_SCALE

    fun centreRadius(): Float = lengthPx * CENTRE_SCALE

    fun hit(x: Float, y: Float, modes: Set<GizmoMode>, reach: Float, backs: RingBacks): GizmoHandle? {
        if (!valid) return null
        var best: GizmoHandle? = null
        var bestDistance = reach
        fun consider(handle: GizmoHandle, distance: Float) {
            if (distance < bestDistance) {
                bestDistance = distance
                best = handle
            }
        }
        if (GizmoMode.MOVE in modes) {
            val fromCentre = hypot(x - centreX, y - centreY)
            // Edge-on rings cross the middle, so check the centre circle first
            if (fromCentre <= centreRadius()) return GizmoHandle.of(GizmoMode.MOVE, 3)
            if (fromCentre <= centreRadius() + reach * 0.5f) consider(GizmoHandle.of(GizmoMode.MOVE, 3), fromCentre * CENTRE_PRIORITY)
        }
        if (GizmoMode.SIZE in modes) {
            for (axis in 0 until 3) {
                if (!sizeVisible[axis]) continue
                val box = sizeBox(axis)
                consider(GizmoHandle.of(GizmoMode.SIZE, axis), hypot(x - box.x, y - box.y) * BOX_PRIORITY)
            }
            consider(GizmoHandle.of(GizmoMode.SIZE, 3), abs(hypot(x - centreX, y - centreY) - uniformRadius()))
        }
        if (GizmoMode.MOVE in modes) {
            for (axis in 0 until 3) {
                if (movePxPerUnit[axis] <= 0f) continue
                val tip = moveTip(axis)
                consider(GizmoHandle.of(GizmoMode.MOVE, axis), segmentDistance(x, y, centreX, centreY, tip.x, tip.y))
            }
        }
        if (GizmoMode.TURN in modes) {
            for (ring in 0 until 3) {
                if (!ringVisible[ring]) continue
                val points = ringPoints[ring]
                val front = ringFront[ring]
                var nearest = Float.MAX_VALUE
                for (i in 0 until RING_SEGMENTS) {
                    if (!front[i] && backs == RingBacks.HIDDEN) continue
                    val j = (i + 1) % RING_SEGMENTS
                    val distance = segmentDistance(x, y, points[i * 2], points[i * 2 + 1], points[j * 2], points[j * 2 + 1])
                    nearest = minOf(nearest, if (front[i]) distance else distance * BACK_PENALTY)
                }
                consider(GizmoHandle.of(GizmoMode.TURN, ring), nearest)
            }
        }
        return best
    }

    private fun set(target: FloatArray, axis: Int, x: Float, y: Float, z: Float) {
        target[axis * 3] = x
        target[axis * 3 + 1] = y
        target[axis * 3 + 2] = z
    }

    private fun segmentDistance(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float): Float {
        val dx = bx - ax
        val dy = by - ay
        val lengthSquared = dx * dx + dy * dy
        val t = if (lengthSquared == 0f) 0f else (((px - ax) * dx + (py - ay) * dy) / lengthSquared).coerceIn(0f, 1f)
        return hypot(px - (ax + dx * t), py - (ay + dy * t))
    }

    companion object {
        fun centreOf(view: HandView, transform: Transform, mirror: Float, slot: Int): Offset? = view.project(
            mirror * transform.positionX * ItemPose.PIXEL + HandFrames.pivot(slot, 0),
            transform.positionY * ItemPose.PIXEL + HandFrames.pivot(slot, 1),
            transform.positionZ * ItemPose.PIXEL + HandFrames.pivot(slot, 2),
        )

        const val RING_SEGMENTS = 72
        const val RING_SCALE = 1.25f
        const val SIZE_SCALE = 0.55f
        const val UNIFORM_SCALE = 0.25f
        const val CENTRE_SCALE = 0.12f
        private const val MIN_VISIBLE = 0.2f
        private const val TO_RADIANS = (Math.PI / 180.0).toFloat()
        private val RING_COS = FloatArray(RING_SEGMENTS) { cos((it + 0.5) * 2.0 * Math.PI / RING_SEGMENTS).toFloat() }
        private val RING_SIN = FloatArray(RING_SEGMENTS) { sin((it + 0.5) * 2.0 * Math.PI / RING_SEGMENTS).toFloat() }

        // Boxes and the centre are drawn over the arrows, so prefer them when both are in reach
        private const val BOX_PRIORITY = 0.6f
        private const val CENTRE_PRIORITY = 0.5f
        private const val BACK_PENALTY = 1.4f
    }
}
