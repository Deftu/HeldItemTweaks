//? if <1.9 {
/*package dev.deftu.helditemtweaks.mixin;

import dev.deftu.helditemtweaks.render.FadedQuads;
import net.minecraft.client.render.entity.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {
    @Unique
    private static final String helditemtweaks$DRAW_MODEL = "Lnet/minecraft/client/render/entity/BlockEntityItemRenderer;render(Lnet/minecraft/world/item/ItemStack;)V";

    @ModifyArg(method = "renderItemInHand(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/render/model/block/BakedModel;Lnet/minecraft/client/resource/model/ModelTransformations$Type;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;alphaFunc(IF)V"), index = 1)
    private float helditemtweaks$fadeCutoff(float cutoff) {
        return FadedQuads.alphaCutoff(cutoff);
    }

    @ModifyVariable(method = "renderQuad", at = @At("HEAD"), argsOnly = true)
    private int helditemtweaks$fadeQuad(int color) {
        return FadedQuads.color(color);
    }

    @Inject(method = "renderEnchantmentGlint", at = @At("HEAD"))
    private void helditemtweaks$beginGlint(CallbackInfo ci) {
        FadedQuads.setDrawingGlint(true);
    }

    @Inject(method = "renderEnchantmentGlint", at = @At("RETURN"))
    private void helditemtweaks$endGlint(CallbackInfo ci) {
        FadedQuads.setDrawingGlint(false);
    }

    @Inject(method = "renderItem", at = @At(value = "INVOKE", target = helditemtweaks$DRAW_MODEL))
    private void helditemtweaks$beginModel(CallbackInfo ci) {
        FadedQuads.beginModel();
    }

    @Inject(method = "renderItem", at = @At(value = "INVOKE", target = helditemtweaks$DRAW_MODEL, shift = At.Shift.AFTER))
    private void helditemtweaks$endModel(CallbackInfo ci) {
        FadedQuads.endModel();
    }
}
*///?}
