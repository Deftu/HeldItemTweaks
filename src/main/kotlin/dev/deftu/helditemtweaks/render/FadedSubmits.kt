//? if >=1.21.11 {
package dev.deftu.helditemtweaks.render

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.MatrixUtil
import dev.deftu.helditemtweaks.rules.Rule
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType
import net.minecraft.client.renderer.rendertype.RenderType
//? if >=26.1 {
import com.mojang.blaze3d.vertex.QuadInstance
import net.minecraft.client.resources.model.geometry.BakedQuad
//?} else {
/*import net.minecraft.client.renderer.block.model.BakedQuad
*///?}
//? if >=26.3 {
import net.minecraft.client.model.Model
import net.minecraft.client.renderer.texture.UvMapping
//?}
//? if <26.2 {
/*import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.renderer.texture.TextureAtlasSprite
*///?}

// Render thread only
object FadedSubmits {
    // Glint only draws where the item is already in the depth buffer, so it goes after every shield pattern
    private const val GLINT_ORDER = 1000
    private const val SPECIAL_GLINT_POSE_SCALE = 0.75f
    private const val SPECIAL_GLINT_TEXTURE_SCALE = 0.0078125f

    private var collector: SubmitNodeCollector? = null
    private var step = 0
    private val submitted = ArrayList<RenderType>()

    //? if >=26.1
    private val quadInstance = QuadInstance()

    @JvmStatic
    val isActive: Boolean
        get() = collector != null

    fun begin(collector: SubmitNodeCollector, step: Int) {
        if (step <= 0 || step >= Rule.OPACITY_STEPS) return
        this.collector = collector
        this.step = step
    }

    @JvmStatic
    fun end() {
        collector = null
    }

    @JvmStatic
    //? if >=26.1 {
    fun item(quads: List<BakedQuad>, pose: PoseStack, light: Int, overlay: Int, tints: IntArray, foil: FoilType) {
    //?} else
    /*fun item(quads: List<BakedQuad>, pose: PoseStack, light: Int, overlay: Int, tints: IntArray, foil: FoilType, type: RenderType) {*/
        val collector = collector ?: return
        //? if >=26.1 {
        submitted.clear()
        for (quad in quads) {
            val type = quad.materialInfo().itemRenderType()
            if (type in submitted) continue
            submitted += type
            collector.submitCustomGeometry(pose, FadedRenderTypes.of(type, step)) { last, buffer ->
                for (other in quads) {
                    if (other.materialInfo().itemRenderType() === type) put(buffer, last, other, tints, light, overlay)
                }
            }
        }
        //?} else {
        /*collector.submitCustomGeometry(pose, FadedRenderTypes.of(type, step)) { last, buffer ->
            for (quad in quads) put(buffer, last, quad, tints, light, overlay)
        }
        *///?}
        if (foil == FoilType.NONE) return
        collector.order(GLINT_ORDER).submitCustomGeometry(pose, FadedRenderTypes.glint(step, true)) { last, buffer ->
            val target = if (foil == FoilType.SPECIAL) specialGlint(buffer, last) else buffer
            for (quad in quads) put(target, last, quad, tints, light, overlay)
        }
    }

    // Compasses and clocks map the glint from the screen instead of the texture
    private fun specialGlint(buffer: VertexConsumer, last: PoseStack.Pose): VertexConsumer {
        val decal = last.copy()
        MatrixUtil.mulComponentWise(decal.pose(), SPECIAL_GLINT_POSE_SCALE)
        return SheetedDecalTextureGenerator(buffer, decal, SPECIAL_GLINT_TEXTURE_SCALE)
    }

    private fun put(buffer: VertexConsumer, last: PoseStack.Pose, quad: BakedQuad, tints: IntArray, light: Int, overlay: Int) {
        //? if >=26.1 {
        val material = quad.materialInfo()
        quadInstance.setColor(if (material.isTinted) tints.getOrElse(material.tintIndex()) { -1 } else -1)
        quadInstance.setLightCoords(light)
        quadInstance.setOverlayCoords(overlay)
        buffer.putBakedQuad(last, quad, quadInstance)
        //?} else {
        /*val color = if (quad.isTinted) tints.getOrElse(quad.tintIndex()) { -1 } else -1
        buffer.putBulkData(last, quad, channel(color, 16), channel(color, 8), channel(color, 0), channel(color, 24), light, overlay)
        *///?}
    }

    //? if <26.1
    /*private fun channel(color: Int, shift: Int): Float = (color shr shift and 0xFF) / 255f*/

    //? if >=26.3 {
    // The game's combined item and glint shader never gets more see-through than the glint, so draw the two separately
    @JvmStatic
    // The model and its state come from the same submit, so their types match
    @Suppress("UNCHECKED_CAST")
    fun model(type: RenderType, model: Model<*>, state: Any, pose: PoseStack, light: Int, overlay: Int, mapping: UvMapping?): RenderType {
        if (FadedRenderTypes.hasBuiltInGlint(type)) {
            collector?.order(GLINT_ORDER)?.submitModel(model as Model<Any>, state, pose, FadedRenderTypes.glint(step, false), light, overlay, -1, mapping, 0)
        }
        return FadedRenderTypes.of(type, step)
    }
    //?} else {
    /*@JvmStatic
    fun model(type: RenderType): RenderType = FadedRenderTypes.of(type, step)
    *///?}

    //? if <26.2 {
    /*@JvmStatic
    fun partGlint(part: ModelPart, pose: PoseStack, light: Int, overlay: Int, sprite: TextureAtlasSprite?, sheeted: Boolean) {
        collector?.order(GLINT_ORDER)?.submitModelPart(part, pose, FadedRenderTypes.glint(step, sheeted), light, overlay, sprite, false, false, -1, null, 0)
    }
    *///?}
}
//?}
