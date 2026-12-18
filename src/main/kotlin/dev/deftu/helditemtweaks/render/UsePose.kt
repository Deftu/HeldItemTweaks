package dev.deftu.helditemtweaks.render

import kotlin.math.acos
import kotlin.math.sin
import kotlin.math.sqrt
//? if >=1.9 {
import com.mojang.blaze3d.vertex.PoseStack
import org.joml.Matrix4f
//?} else {
/*import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11
*///?}

// Moves an item in use back towards its resting pose. It only compares the two poses, so it works for bows, food,
// blocking and items from other mods. Matrices are column major. Render thread only.
object UsePose {
    private const val REST_X = 0.56f
    private const val REST_Y = -0.52f
    private const val REST_Z = -0.72f
    private const val DROP = -0.6f

    var handDrop = 0f

    private var active = false
    private val base = FloatArray(16)
    private val current = FloatArray(16)
    private val rest = FloatArray(16)
    private val hand = FloatArray(16)
    private val inverse = FloatArray(16)
    private val use = FloatArray(16)
    private val softened = FloatArray(16)
    private val turn = FloatArray(9)
    private val stretch = FloatArray(9)

    //? if >=1.9 {
    private val change = Matrix4f()

    fun begin(pose: PoseStack?, softens: Boolean) {
        handDrop = 0f
        active = softens && pose != null
        if (softens && pose != null) pose.last().pose().get(base)
    }

    fun soften(pose: PoseStack, strength: Float, direction: Float) {
        if (!active) return
        active = false
        pose.last().pose().get(current)
        identity(rest)
        rest[12] = direction * REST_X
        rest[13] = REST_Y + handDrop * DROP
        rest[14] = REST_Z
        solve(strength)
        pose.mulPose(change.set(softened))
    }
    //?} else {
    /*// This version turns and shrinks the item as part of its resting pose
    private const val REST_SCALE = 0.4f
    private val HALF_TURN = sqrt(0.5f)
    private val buffer = BufferUtils.createFloatBuffer(16)

    fun begin(softens: Boolean) {
        handDrop = 0f
        active = softens
        if (active) read(base)
    }

    fun soften(strength: Float) {
        if (!active) return
        active = false
        read(current)
        identity(rest)
        rest[0] = HALF_TURN * REST_SCALE
        rest[2] = -HALF_TURN * REST_SCALE
        rest[5] = REST_SCALE
        rest[8] = HALF_TURN * REST_SCALE
        rest[10] = HALF_TURN * REST_SCALE
        rest[12] = REST_X
        rest[13] = REST_Y + handDrop * DROP
        rest[14] = REST_Z
        solve(strength)
        buffer.put(softened).flip()
        GL11.glMultMatrix(buffer)
        buffer.clear()
    }

    private fun read(out: FloatArray) {
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, buffer)
        buffer.get(out).clear()
    }
    *///?}

    // Writes its result to softened
    private fun solve(strength: Float) {
        multiply(base, rest, hand)
        invert(hand, inverse)
        multiply(inverse, current, use)
        blend(strength)
        multiply(hand, use, rest)
        invert(current, inverse)
        multiply(inverse, rest, softened)
    }

    // Blends the turn separately, or a half strength turn would squash the item
    private fun blend(strength: Float) {
        orthonormal()
        for (column in 0 until 3) {
            for (row in 0 until 3) {
                var sum = 0f
                for (k in 0 until 3) sum += turn[row * 3 + k] * use[column * 4 + k]
                val unit = if (row == column) 1f else 0f
                stretch[column * 3 + row] = unit + (sum - unit) * strength
            }
        }
        scaleTurn(strength)
        for (column in 0 until 3) {
            for (row in 0 until 3) {
                var sum = 0f
                for (k in 0 until 3) sum += turn[k * 3 + row] * stretch[column * 3 + k]
                use[column * 4 + row] = sum
            }
            use[12 + column] *= strength
        }
    }

    private fun orthonormal() {
        val firstLength = length(use[0], use[1], use[2])
        val ax = use[0] / firstLength
        val ay = use[1] / firstLength
        val az = use[2] / firstLength
        val along = ax * use[4] + ay * use[5] + az * use[6]
        val ux = use[4] - along * ax
        val uy = use[5] - along * ay
        val uz = use[6] - along * az
        val secondLength = length(ux, uy, uz)
        val bx = ux / secondLength
        val by = uy / secondLength
        val bz = uz / secondLength
        turn[0] = ax
        turn[1] = ay
        turn[2] = az
        turn[3] = bx
        turn[4] = by
        turn[5] = bz
        turn[6] = ay * bz - az * by
        turn[7] = az * bx - ax * bz
        turn[8] = ax * by - ay * bx
    }

    private fun scaleTurn(strength: Float) {
        val cosine = ((turn[0] + turn[4] + turn[8] - 1f) / 2f).coerceIn(-1f, 1f)
        var x = turn[5] - turn[7]
        var y = turn[6] - turn[2]
        var z = turn[1] - turn[3]
        val size = length(x, y, z)
        if (size < 1e-5f) return
        x /= size
        y /= size
        z /= size
        val angle = acos(cosine) * strength
        val sine = sin(angle)
        val half = sin(angle / 2f)
        val rest = 2f * half * half
        val cos = 1f - rest
        turn[0] = cos + x * x * rest
        turn[1] = x * y * rest + z * sine
        turn[2] = x * z * rest - y * sine
        turn[3] = x * y * rest - z * sine
        turn[4] = cos + y * y * rest
        turn[5] = y * z * rest + x * sine
        turn[6] = x * z * rest + y * sine
        turn[7] = y * z * rest - x * sine
        turn[8] = cos + z * z * rest
    }

    private fun length(x: Float, y: Float, z: Float): Float = sqrt(x * x + y * y + z * z)

    private fun identity(out: FloatArray) {
        out.fill(0f)
        for (i in 0 until 4) out[i * 5] = 1f
    }

    private fun multiply(left: FloatArray, right: FloatArray, out: FloatArray) {
        for (column in 0 until 4) {
            for (row in 0 until 4) {
                var sum = 0f
                for (k in 0 until 4) sum += left[k * 4 + row] * right[column * 4 + k]
                out[column * 4 + row] = sum
            }
        }
    }

    // Only works for matrices that move, turn, scale or stretch
    private fun invert(m: FloatArray, out: FloatArray) {
        val c0 = m[5] * m[10] - m[9] * m[6]
        val c1 = m[9] * m[2] - m[1] * m[10]
        val c2 = m[1] * m[6] - m[5] * m[2]
        val scale = 1f / (m[0] * c0 + m[4] * c1 + m[8] * c2)
        out[0] = c0 * scale
        out[1] = c1 * scale
        out[2] = c2 * scale
        out[4] = (m[8] * m[6] - m[4] * m[10]) * scale
        out[5] = (m[0] * m[10] - m[8] * m[2]) * scale
        out[6] = (m[4] * m[2] - m[0] * m[6]) * scale
        out[8] = (m[4] * m[9] - m[8] * m[5]) * scale
        out[9] = (m[8] * m[1] - m[0] * m[9]) * scale
        out[10] = (m[0] * m[5] - m[4] * m[1]) * scale
        out[3] = 0f
        out[7] = 0f
        out[11] = 0f
        for (row in 0 until 3) out[12 + row] = -(out[row] * m[12] + out[4 + row] * m[13] + out[8 + row] * m[14])
        out[15] = 1f
    }
}
