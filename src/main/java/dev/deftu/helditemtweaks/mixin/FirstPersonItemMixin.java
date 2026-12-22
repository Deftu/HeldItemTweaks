package dev.deftu.helditemtweaks.mixin;

import dev.deftu.helditemtweaks.render.HeldItemHooks;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.9 {
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
//?} else
/*import org.spongepowered.asm.mixin.Shadow;*/
//? if >=1.21.11 {
import dev.deftu.helditemtweaks.render.FadedSubmits;
import net.minecraft.client.renderer.SubmitNodeCollector;
//?} else if >=1.9 {
/*import dev.deftu.helditemtweaks.render.FadedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?} else
/*import dev.deftu.helditemtweaks.render.FadedQuads;*/
//? if >=26.3 {
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
//?} else if >=1.9 {
/*import net.minecraft.client.renderer.ItemInHandRenderer;
*///?} else {
/*import net.minecraft.client.render.ItemInHandRenderer;
*///?}

// Runs after OverflowAnimations and similar mods move the item, but before the resource pack's transform
//? if >=26.3 {
@Mixin(FirstPersonHandsAndItemsRenderer.class)
//?} else
/*@Mixin(ItemInHandRenderer.class)*/
public class FirstPersonItemMixin {
    //? if >=26.3 {
    @Unique
    private static final String helditemtweaks$ARM = "submitArmWithItem";
    @Unique
    private static final String helditemtweaks$DRAW_ITEM = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V";
    //?} else if >=26.2 {
    /*@Unique
    private static final String helditemtweaks$ARM = "submitArmWithItem";
    @Unique
    private static final String helditemtweaks$DRAW_ITEM = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V";
    *///?} else if >=1.21.11 {
    /*@Unique
    private static final String helditemtweaks$ARM = "renderArmWithItem";
    @Unique
    private static final String helditemtweaks$DRAW_ITEM = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V";
    *///?} else if >=1.9 {
    /*@Unique
    private static final String helditemtweaks$ARM = "renderArmWithItem";
    @Unique
    private static final String helditemtweaks$DRAW_ITEM = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";
    *///?} else {
    /*@Unique
    private static final String helditemtweaks$ARM = "renderInFirstPerson";
    @Unique
    private static final String helditemtweaks$DRAW_ITEM = "Lnet/minecraft/client/render/ItemInHandRenderer;render(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/resource/model/ModelTransformations$Type;)V";

    @Shadow
    private ItemStack itemInHand;
    *///?}

    //? if >=1.9 {
    @Inject(method = helditemtweaks$ARM, at = @At("HEAD"))
    private void helditemtweaks$rememberDrawnItem(CallbackInfo ci, @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) PoseStack poseStack) {
        HeldItemHooks.drawing(stack, hand == InteractionHand.OFF_HAND, poseStack);
    }
    //?} else {
    /*@Inject(method = helditemtweaks$ARM, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;pushMatrix()V", shift = At.Shift.AFTER))
    private void helditemtweaks$rememberDrawnItem(float tickDelta, CallbackInfo ci) {
        HeldItemHooks.drawing(this.itemInHand);
    }
    *///?}

    @Inject(method = helditemtweaks$ARM, at = @At(value = "INVOKE", target = helditemtweaks$DRAW_ITEM))
    //? if >=1.9 {
    private void helditemtweaks$transformItem(CallbackInfo ci, @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) PoseStack poseStack) {
        boolean offhand = hand == InteractionHand.OFF_HAND;
    //?} else {
    /*private void helditemtweaks$transformItem(float tickDelta, CallbackInfo ci) {
    ItemStack stack = this.itemInHand;
    *///?}
        //? if >=1.9 {
        HeldItemHooks.firstPerson(poseStack, stack, offhand);
        //?} else
        /*HeldItemHooks.firstPerson(stack);*/
    }

    //? if >=1.21.11 {
    @Inject(method = helditemtweaks$ARM, at = @At(value = "INVOKE", target = helditemtweaks$DRAW_ITEM))
    private void helditemtweaks$beginFade(CallbackInfo ci, @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) SubmitNodeCollector collector) {
        HeldItemHooks.beginFade(collector, stack, hand == InteractionHand.OFF_HAND);
    }
    //?} else if >=1.9 {
    /*@ModifyArg(method = helditemtweaks$ARM, at = @At(value = "INVOKE", target = helditemtweaks$DRAW_ITEM))
    private MultiBufferSource helditemtweaks$beginFade(MultiBufferSource buffers, @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) ItemStack stack) {
        return HeldItemHooks.beginFade(buffers, stack, hand == InteractionHand.OFF_HAND);
    }
    *///?} else {
    /*@Inject(method = helditemtweaks$ARM, at = @At(value = "INVOKE", target = helditemtweaks$DRAW_ITEM))
    private void helditemtweaks$beginFade(float tickDelta, CallbackInfo ci) {
        HeldItemHooks.beginFade(this.itemInHand);
    }
    *///?}

    @Inject(method = helditemtweaks$ARM, at = @At(value = "INVOKE", target = helditemtweaks$DRAW_ITEM, shift = At.Shift.AFTER))
    private void helditemtweaks$endFade(CallbackInfo ci) {
        //? if >=1.21.11 {
        FadedSubmits.end();
        //?} else if >=1.9 {
        /*FadedBuffers.end();
        *///?} else
        /*FadedQuads.end();*/
    }

    //? if >=1.9 {
    @ModifyVariable(method = "applyItemArmTransform", at = @At("HEAD"), argsOnly = true)
    private float helditemtweaks$equipDrop(float inverseArmHeight, @Local(argsOnly = true) HumanoidArm arm) {
        return HeldItemHooks.equipHeight(inverseArmHeight, arm);
    }
    //?} else {
    /*@ModifyVariable(method = "applyFirstPersonTransform", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float helditemtweaks$equipDrop(float equipProgress) {
        return HeldItemHooks.equipHeight(equipProgress, this.itemInHand);
    }
    *///?}
}
