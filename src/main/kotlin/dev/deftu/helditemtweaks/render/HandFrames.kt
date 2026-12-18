package dev.deftu.helditemtweaks.render

//? if >=1.9 {
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import org.joml.Matrix4f
import kotlin.math.tan
//?} else {
/*import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11
*///?}

// Where the hand is before a rule moves it, so the editor knows where to put the handles
object HandFrames {
    const val ITEM = 0
    const val ARM = 2
    private const val FRESH_NANOS = 100_000_000L

    @Volatile
    @JvmField
    var active = false

    // Render thread only
    private val frames = Array(4) { FloatArray(16) }
    private val capturedAt = LongArray(4)
    private val pivots = FloatArray(12)

    //? if >=1.9 {
    private val view = Matrix4f()
    //?} else {
    /*private val projection = FloatArray(16)
    private val buffer = BufferUtils.createFloatBuffer(16)
    *///?}

    fun slot(arm: Boolean, offhand: Boolean): Int = (if (arm) ARM else ITEM) + if (offhand) 1 else 0

    //? if >=1.9 {
    fun capture(pose: PoseStack, slot: Int, pivotX: Float, pivotY: Float, pivotZ: Float) {
        view.set(RenderSystem.getModelViewStack()).mul(pose.last().pose()).get(frames[slot])
        stamp(slot, pivotX, pivotY, pivotZ)
    }
    //?} else {
    /*fun capture(slot: Int, pivotX: Float, pivotY: Float, pivotZ: Float) {
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, buffer)
        buffer.get(frames[slot]).clear()
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, buffer)
        buffer.get(projection).clear()
        stamp(slot, pivotX, pivotY, pivotZ)
    }
    *///?}

    private fun stamp(slot: Int, pivotX: Float, pivotY: Float, pivotZ: Float) {
        pivots[slot * 3] = pivotX
        pivots[slot * 3 + 1] = pivotY
        pivots[slot * 3 + 2] = pivotZ
        capturedAt[slot] = System.nanoTime()
    }

    // In blocks
    fun pivot(slot: Int, axis: Int): Float = pivots[slot * 3 + axis]

    fun frame(slot: Int): FloatArray? = if (System.nanoTime() - capturedAt[slot] < FRESH_NANOS) frames[slot] else null

    //? if >=1.9 {
    // The game always draws hands at 70 FOV
    private val projection = FloatArray(16).also {
        val focal = (1.0 / tan(Math.toRadians(35.0))).toFloat()
        it[0] = focal
        it[5] = focal
        it[11] = -1f
    }
    //?}

    // Newer versions only fill the X, Y and W rows. The editor doesn't need Z.
    fun projection(aspect: Float): FloatArray {
        //? if >=1.9 {
        projection[0] = projection[5] / aspect
        //?}
        return projection
    }
}
