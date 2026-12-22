//? if >=1.9 <1.21.11 {
/*package dev.deftu.helditemtweaks.render

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.ByteBufferBuilder
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexConsumer
import dev.deftu.helditemtweaks.rules.Rule
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.Sheets
import java.util.IdentityHashMap
import kotlin.math.sqrt

// Render thread only
object FadedBuffers : MultiBufferSource {
    // Player heads each have their own render type
    private const val MAX_CACHED = 64

    private val cache = IdentityHashMap<RenderType, Array<RenderType?>>()

    // An enchanted item writes to both at once, and one source can only fill a single buffer at a time
    private val items = MultiBufferSource.immediate(ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE))
    private val glint = MultiBufferSource.immediate(ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE))
    private var step = 0

    fun begin(original: MultiBufferSource, step: Int): MultiBufferSource {
        if (step <= 0 || step >= Rule.OPACITY_STEPS) return original
        this.step = step
        return this
    }

    // Glint only draws where the item is already in the depth buffer, so it goes last
    @JvmStatic
    fun end() {
        if (step == 0) return
        step = 0
        items.endBatch()
        glint.endBatch()
    }

    override fun getBuffer(type: RenderType): VertexConsumer = (if (isGlint(type)) glint else items).getBuffer(faded(type))

    private fun isGlint(type: RenderType): Boolean = type.format() == DefaultVertexFormat.POSITION_TEX

    private fun faded(type: RenderType): RenderType {
        cache[type]?.get(step)?.let { return it }
        if (cache.size >= MAX_CACHED) cache.clear()
        // The translucent item shader drops pixels below 10% opacity
        val base = if (type === Sheets.translucentCullBlockSheet() || type === Sheets.translucentItemSheet()) Sheets.cutoutBlockSheet() else type
        return Faded(base, isGlint(type), step / Rule.OPACITY_STEPS.toFloat())
            .also { cache.getOrPut(type) { arrayOfNulls(Rule.OPACITY_STEPS) }[step] = it }
    }

    private class Faded(type: RenderType, glint: Boolean, opacity: Float) :
        RenderType(
            "helditemtweaks_faded",
            type.format(),
            type.mode(),
            type.bufferSize(),
            false,
            !glint,
            {
                type.setupRenderState()
                if (glint) {
                    // Glint gets squared when it's blended
                    val strength = sqrt(opacity)
                    RenderSystem.setShaderColor(strength, strength, strength, 1f)
                } else {
                    RenderSystem.enableBlend()
                    RenderSystem.defaultBlendFunc()
                    RenderSystem.setShaderColor(1f, 1f, 1f, opacity)
                }
            },
            {
                RenderSystem.setShaderColor(1f, 1f, 1f, 1f)
                RenderSystem.disableBlend()
                RenderSystem.defaultBlendFunc()
                type.clearRenderState()
            },
        )
}
*///?}
