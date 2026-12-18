package dev.deftu.helditemtweaks.mixin;

import dev.deftu.helditemtweaks.render.HeldItemHooks;
import dev.deftu.helditemtweaks.render.ItemPose;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.9 {
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
//?} else
/*import net.minecraft.client.render.entity.layer.ItemInHandLayer;*/
//? if >=1.21.11 {
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
//?} else
/*import net.minecraft.world.entity.LivingEntity;*/

@Mixin(ItemInHandLayer.class)
public class ThirdPersonItemMixin {
    //? if >=1.21.11 {
    @Unique
    private static final String helditemtweaks$ARM = "submitArmWithItem";
    @Unique
    private static final String helditemtweaks$DRAW_ITEM = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V";
    //?} else if >=1.9 {
    /*@Unique
    private static final String helditemtweaks$ARM = "renderArmWithItem";
    @Unique
    private static final String helditemtweaks$DRAW_ITEM = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";
    *///?} else {
    /*@Unique
    private static final String helditemtweaks$ARM = "render";
    @Unique
    private static final String helditemtweaks$TRANSLATE = "Lcom/mojang/blaze3d/platform/GlStateManager;translatef(FFF)V";
    *///?}

    //? if >=1.9 {
    @Inject(method = helditemtweaks$ARM, at = @At(value = "INVOKE", target = helditemtweaks$DRAW_ITEM))
    //?} else {
    /*// Blocks get their own turn and size after this, so injecting later would tilt the axes for them
    @Inject(method = helditemtweaks$ARM, at = @At(value = "INVOKE", target = helditemtweaks$TRANSLATE, ordinal = 1, shift = At.Shift.AFTER))
    *///?}
    //? if >=1.21.11 {
    private void helditemtweaks$transformItem(CallbackInfo ci, @Local(argsOnly = true) ArmedEntityRenderState entity, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) HumanoidArm arm, @Local(argsOnly = true) PoseStack poseStack) {
        boolean offhand = arm != entity.mainArm;
    //?} else if >=1.9 {
    /*private void helditemtweaks$transformItem(CallbackInfo ci, @Local(argsOnly = true) LivingEntity entity, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) HumanoidArm arm, @Local(argsOnly = true) PoseStack poseStack) {
    boolean offhand = arm != entity.getMainArm();
    *///?} else {
    /*private void helditemtweaks$transformItem(LivingEntity entity, float walkAnimationProgress, float walkAnimationSpeed, float tickDelta, float bob, float yaw, float pitch, float scale, CallbackInfo ci) {
    ItemStack stack = entity.getDisplayItemInHand();
    boolean offhand = false;
    *///?}
        float[] transform = HeldItemHooks.thirdPerson(stack, offhand, entity);
        if (transform != null) {
            //? if >=1.9 {
            ItemPose.applyThirdPerson(poseStack, transform, arm == HumanoidArm.RIGHT ? 1.0F : -1.0F);
            //?} else
            /*ItemPose.applyThirdPerson(transform, entity.isSneaking());*/
        }
    }
}
