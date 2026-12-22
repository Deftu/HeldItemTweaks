//? if <1.9 {
/*package dev.deftu.helditemtweaks.render

import com.mojang.blaze3d.platform.GlStateManager
import dev.deftu.helditemtweaks.rules.Rule
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL14
import kotlin.math.roundToInt
import kotlin.math.sqrt

// Render thread only
object FadedQuads {
    private const val ALPHA = 0xFF shl 24

    private var opacity = 1f

    @JvmStatic
    var drawingGlint = false

    fun begin(step: Int) {
        opacity = if (step <= 0) 1f else step / Rule.OPACITY_STEPS.toFloat()
    }

    @JvmStatic
    fun end() {
        opacity = 1f
    }

    @JvmStatic
    fun color(color: Int): Int {
        if (opacity == 1f) return color
        if (!drawingGlint) return scale(color, 24, opacity) or (color and ALPHA.inv())
        // Glint gets squared when it's blended
        val strength = sqrt(opacity)
        return (color and ALPHA) or scale(color, 16, strength) or scale(color, 8, strength) or scale(color, 0, strength)
    }

    // Pixels below 10% opacity get dropped otherwise
    @JvmStatic
    fun alphaCutoff(cutoff: Float): Float = cutoff * opacity

    private fun scale(color: Int, shift: Int, by: Float): Int = ((color ushr shift and 0xFF) * by).roundToInt() shl shift

    // Chests, heads and banners have no vertex colours to fade
    @JvmStatic
    fun beginModel() {
        if (opacity == 1f) return
        GL14.glBlendColor(1f, 1f, 1f, opacity)
        GlStateManager.enableBlend()
        GlStateManager.blendFuncSeparate(GL14.GL_CONSTANT_ALPHA, GL14.GL_ONE_MINUS_CONSTANT_ALPHA, GL11.GL_ONE, GL11.GL_ZERO)
    }

    @JvmStatic
    fun endModel() {
        if (opacity == 1f) return
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO)
    }
}
*///?}
