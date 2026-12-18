package dev.deftu.helditemtweaks.mixin;

import dev.deftu.helditemtweaks.render.HeldItemHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.9 {
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
//?} else {
//?}
//? if >=26.3 {
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
//?} else if >=1.9 {
/*import net.minecraft.client.renderer.ItemInHandRenderer;
*///?} else {
/*import net.minecraft.client.render.ItemInHandRenderer;
*///?}

//? if >=26.3 {
@Mixin(FirstPersonHandsAndItemsRenderer.class)
//?} else
/*@Mixin(ItemInHandRenderer.class)*/
public class ArmMixin {
    //? if >=26.4 {
    /*@Unique
    private static final String helditemtweaks$ARM = "submitPlayerArm";
    @Unique
    private static final String helditemtweaks$DRAW_ARM = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;submitPlayerHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/world/entity/HumanoidArm;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;)V";
    *///?} else if >=26.3 {
    @Unique
    private static final String helditemtweaks$ARM = "renderPlayerArm";
    @Unique
    private static final String helditemtweaks$DRAW_ARM = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;renderPlayerHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/world/entity/HumanoidArm;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;)V";
    //?} else if >=1.21.11 {
    /*@Unique
    private static final String helditemtweaks$ARM = "renderPlayerArm";
    @Unique
    private static final String helditemtweaks$DRAW_ARM = "Lnet/minecraft/client/renderer/entity/player/AvatarRenderer;renderRightHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;Z)V";
    @Unique
    private static final String helditemtweaks$DRAW_LEFT_ARM = "Lnet/minecraft/client/renderer/entity/player/AvatarRenderer;renderLeftHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;Z)V";
    *///?} else if >=1.9 {
    /*@Unique
    private static final String helditemtweaks$ARM = "renderPlayerArm";
    @Unique
    private static final String helditemtweaks$DRAW_ARM = "Lnet/minecraft/client/renderer/entity/player/PlayerRenderer;renderRightHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;)V";
    @Unique
    private static final String helditemtweaks$DRAW_LEFT_ARM = "Lnet/minecraft/client/renderer/entity/player/PlayerRenderer;renderLeftHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;)V";
    *///?} else {
    /*@Unique
    private static final String helditemtweaks$ARM = "renderHand";
    @Unique
    private static final String helditemtweaks$DRAW_ARM = "Lnet/minecraft/client/render/entity/PlayerRenderer;renderRightArm(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;)V";
    *///?}

    //? if >=26.3 || <1.9 {
    @Inject(method = helditemtweaks$ARM, at = @At(value = "INVOKE", target = helditemtweaks$DRAW_ARM))
    //?} else
    /*@Inject(method = helditemtweaks$ARM, at = {@At(value = "INVOKE", target = helditemtweaks$DRAW_ARM), @At(value = "INVOKE", target = helditemtweaks$DRAW_LEFT_ARM)})*/
    //? if >=1.9 {
    private void helditemtweaks$transformArm(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack, @Local(argsOnly = true) HumanoidArm arm) {
        HeldItemHooks.arm(poseStack, arm);
    }
    //?} else {
    /*private void helditemtweaks$transformArm(CallbackInfo ci) {
        HeldItemHooks.arm();
    }
    *///?}
}
