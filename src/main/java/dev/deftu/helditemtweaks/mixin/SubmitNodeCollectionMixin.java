//? if >=1.21.11 {
package dev.deftu.helditemtweaks.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.deftu.helditemtweaks.render.FadedSubmits;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

//? if >=26.3 {
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.ItemQuads;
//?} else {
/*import java.util.List;
*///?}
//? if >=26.1 <26.3
/*import net.minecraft.client.resources.model.geometry.BakedQuad;*/
//? if <26.1
/*import net.minecraft.client.renderer.block.model.BakedQuad;*/
//? if <26.2 {
/*import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
*///?}

@Mixin(SubmitNodeCollection.class)
public class SubmitNodeCollectionMixin {
    // Submits its own copy and leaves the original call with nothing to draw
    @ModifyVariable(method = "submitItem", at = @At("HEAD"), argsOnly = true)
    //? if >=26.3 {
    private ItemQuads helditemtweaks$fadeItem(ItemQuads quads, @Local(argsOnly = true) PoseStack pose, @Local(argsOnly = true, ordinal = 0) int light, @Local(argsOnly = true, ordinal = 1) int overlay, @Local(argsOnly = true) int[] tints, @Local(argsOnly = true) ItemStackRenderState.FoilType foil) {
        if (!FadedSubmits.isActive()) return quads;
        FadedSubmits.item(quads.all(), pose, light, overlay, tints, foil);
        return ItemQuads.EMPTY;
    }
    //?} else if >=26.1 {
    /*private List<BakedQuad> helditemtweaks$fadeItem(List<BakedQuad> quads, @Local(argsOnly = true) PoseStack pose, @Local(argsOnly = true, ordinal = 0) int light, @Local(argsOnly = true, ordinal = 1) int overlay, @Local(argsOnly = true) int[] tints, @Local(argsOnly = true) ItemStackRenderState.FoilType foil) {
        if (!FadedSubmits.isActive()) return quads;
        FadedSubmits.item(quads, pose, light, overlay, tints, foil);
        return List.of();
    }
    *///?} else {
    /*private List<BakedQuad> helditemtweaks$fadeItem(List<BakedQuad> quads, @Local(argsOnly = true) PoseStack pose, @Local(argsOnly = true, ordinal = 0) int light, @Local(argsOnly = true, ordinal = 1) int overlay, @Local(argsOnly = true) int[] tints, @Local(argsOnly = true) RenderType type, @Local(argsOnly = true) ItemStackRenderState.FoilType foil) {
        if (!FadedSubmits.isActive()) return quads;
        FadedSubmits.item(quads, pose, light, overlay, tints, foil, type);
        return List.of();
    }
    *///?}

    @ModifyVariable(method = "submitModel", at = @At("HEAD"), argsOnly = true)
    //? if >=26.3 {
    private RenderType helditemtweaks$fadeModel(RenderType type, @Local(argsOnly = true) Model<?> model, @Local(argsOnly = true) Object state, @Local(argsOnly = true) PoseStack pose, @Local(argsOnly = true, ordinal = 0) int light, @Local(argsOnly = true, ordinal = 1) int overlay, @Local(argsOnly = true) UvMapping mapping) {
        return FadedSubmits.isActive() ? FadedSubmits.model(type, model, state, pose, light, overlay, mapping) : type;
    }
    //?} else {
    /*private RenderType helditemtweaks$fadeModel(RenderType type) {
        return FadedSubmits.isActive() ? FadedSubmits.model(type) : type;
    }
    *///?}

    //? if <26.2 {
    /*@ModifyVariable(method = "submitModelPart", at = @At("HEAD"), argsOnly = true)
    private RenderType helditemtweaks$fadePart(RenderType type) {
        return FadedSubmits.isActive() ? FadedSubmits.model(type) : type;
    }

    @ModifyVariable(method = "submitModelPart", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private boolean helditemtweaks$fadePartGlint(boolean hasFoil, @Local(argsOnly = true) ModelPart part, @Local(argsOnly = true) PoseStack pose, @Local(argsOnly = true, ordinal = 0) int light, @Local(argsOnly = true, ordinal = 1) int overlay, @Local(argsOnly = true) TextureAtlasSprite sprite, @Local(argsOnly = true, ordinal = 0) boolean sheeted) {
        if (!hasFoil || !FadedSubmits.isActive()) return hasFoil;
        FadedSubmits.partGlint(part, pose, light, overlay, sprite, sheeted);
        return false;
    }
    *///?}
}
//?}
