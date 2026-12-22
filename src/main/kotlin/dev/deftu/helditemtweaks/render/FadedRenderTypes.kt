//? if >=1.21.11 {
package dev.deftu.helditemtweaks.render

import dev.deftu.helditemtweaks.rules.Rule
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.resources.Identifier
import org.joml.Vector4f
import java.util.IdentityHashMap
import kotlin.math.sqrt
//? if >=26.4 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline
import net.minecraft.client.renderer.pipeline.RenderPipelines
*///?} else if >=26.3 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import net.minecraft.client.renderer.RenderPipelines
//?} else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline
import net.minecraft.client.renderer.RenderPipelines
*///?}
//? if >=26.3 {
import net.minecraft.client.renderer.feature.ItemFeatureRenderer
import net.minecraft.client.renderer.rendertype.TextureTransform
//?}

// Translucent copies of the game's render types, tinted by opacity. Render thread only.
object FadedRenderTypes {
    // Player heads each have their own render type
    private const val MAX_CACHED = 64

    // 1.21.11's culled item shader drops faint pixels, which starts at 25% opacity for stained glass
    //? if >=26.1 {
    private const val MIN_CULLED_STEP = 0

    //?} else
    /*private const val MIN_CULLED_STEP = 6*/
    private const val NAME = "helditemtweaks_faded"
    private const val TEXTURE = "Sampler0"
    private const val GLINT_TEXTURE = "GlintSampler"

    private val cache = IdentityHashMap<RenderType, Array<RenderType?>>()

    //? if >=26.3 {
    private val itemGlint = RenderType.create(NAME, glintSetup(TextureTransform.GLINT_TEXTURING))
    private val modelGlint = RenderType.create(NAME, glintSetup(TextureTransform.ENTITY_GLINT_TEXTURING))

    private fun glintSetup(transform: TextureTransform): RenderSetup {
        //? if >=26.4 {
        /*val builder = RenderSetup.nonOitBuilder(RenderPipelines.GLINT)
        *///?} else
        val builder = RenderSetup.builder(RenderPipelines.GLINT)
        return builder.withTexture(TEXTURE, ItemFeatureRenderer.ENCHANTED_GLINT_ITEM).setTextureTransform(transform).createRenderSetup()
    }

    fun hasBuiltInGlint(type: RenderType): Boolean = GLINT_TEXTURE in type.state.textures
    //?} else {
    /*private val itemGlint = RenderTypes.glint()
    private val modelGlint = RenderTypes.entityGlint()
    *///?}

    fun glint(step: Int, item: Boolean): RenderType = of(if (item) itemGlint else modelGlint, step)

    fun of(type: RenderType, step: Int): RenderType {
        if (type.`helditemtweaks$getTint`() != null) return type
        cache[type]?.get(step)?.let { return it }
        if (cache.size >= MAX_CACHED) cache.clear()
        return create(type, step).also { cache.getOrPut(type) { arrayOfNulls(Rule.OPACITY_STEPS) }[step] = it }
    }

    private fun create(type: RenderType, step: Int): RenderType {
        val opacity = step / Rule.OPACITY_STEPS.toFloat()
        val glint = pipeline(type) === RenderPipelines.GLINT
        val setup = (if (glint) glintSetup(type) else translucentSetup(type, step)) ?: return type
        val faded = RenderType.create(NAME, setup)
        // Glint gets squared when it's blended
        val strength = if (glint) sqrt(opacity) else 1f
        faded.`helditemtweaks$setTint`(Vector4f(strength, strength, strength, if (glint) 1f else opacity))
        return faded
    }

    // The game draws shield glint before anything translucent, which would be before the faded shield
    private fun glintSetup(type: RenderType): RenderSetup =
        //? if >=26.3 {
        (if (type.forceSolidModelPhase()) modelGlint else type).state
        //?} else
        /*type.state*/

    private fun translucentSetup(type: RenderType, step: Int): RenderSetup? {
        val textures = type.state.textures
        val culled = pipeline(type).isCull && step >= MIN_CULLED_STEP
        if (blends(type) && GLINT_TEXTURE !in textures && (culled || !pipeline(type).isCull)) return type.state
        val texture = textures[TEXTURE]?.location() ?: return null
        return (if (culled) culled(texture) else RenderTypes.entityTranslucent(texture)).state
    }

    private fun culled(texture: Identifier): RenderType =
        //? if >=26.3 {
        RenderTypes.entityTranslucentCull(texture)
        //?} else if >=26.1 {
        /*RenderTypes.entityTranslucentCullItemTarget(texture)
        *///?} else
        /*RenderTypes.itemEntityTranslucentCull(texture)*/

    private fun blends(type: RenderType): Boolean =
        //? if >=26.1 {
        type.hasBlending()
        //?} else
        /*type.pipeline().blendFunction.isPresent*/

    private fun pipeline(type: RenderType): RenderPipeline =
        //? if >=26.4 {
        /*type.nonOitPipeline
        *///?} else
        type.pipeline()
}
//?}
