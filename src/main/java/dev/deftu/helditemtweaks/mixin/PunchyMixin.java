package dev.deftu.helditemtweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

//? if >=1.9 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.deftu.helditemtweaks.platform.Platform;
import dev.deftu.helditemtweaks.render.HeldItemHooks;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//?}
//? if >=26.3 {
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?} else if >=1.9 {
/*import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}
//? if >=1.21.11 {
import dev.deftu.helditemtweaks.render.FadedSubmits;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
//?} else if >=1.9 {
/*import dev.deftu.helditemtweaks.render.FadedBuffers;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}

// Punchy! replaces the game's first person arm and item drawing with its own
@Pseudo
@Mixin(targets = "punchy.client.render.PunchyArmRenderer", remap = false)
public class PunchyMixin {
    //? if >=1.9 {
    @WrapMethod(method = "renderArm")
    //? if >=1.21.11 {
    private static void helditemtweaks$transformArm(PlayerModel model, AbstractClientPlayer player, HumanoidArm arm, PoseStack poseStack, SubmitNodeCollector collector, int light, Identifier skin, boolean slim, float partialTick, Operation<Void> original) {
    //?} else
    /*private static void helditemtweaks$transformArm(PlayerModel<?> model, AbstractClientPlayer player, HumanoidArm arm, PoseStack poseStack, MultiBufferSource collector, int light, ResourceLocation skin, boolean slim, float partialTick, Operation<Void> original) {*/
        boolean pushed = HeldItemHooks.punchyArm(poseStack, arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm, arm, true);
        original.call(model, player, arm, poseStack, collector, light, skin, slim, partialTick);
        if (pushed) poseStack.popPose();
    }

    @WrapMethod(method = "renderItemInHand")
    //? if >=26.3 {
    private static void helditemtweaks$moveItemWithArm(FirstPersonHandsAndItemsRenderer renderer, PlayerModel model, AvatarRenderState state, LocalPlayer player, HumanoidArm arm, PoseStack poseStack, SubmitNodeCollector collector, int light, Matrix4f armMatrix, ModelPart armPart, ModelPart sleevePart, ModelPart handPart, float partialTick, FirstPersonHandsAndItemsRenderState handsState, Operation<Void> original) {
    //?} else if >=1.21.11 {
    /*private static void helditemtweaks$moveItemWithArm(ItemInHandRenderer renderer, PlayerModel model, AvatarRenderState state, LocalPlayer player, HumanoidArm arm, PoseStack poseStack, SubmitNodeCollector collector, int light, Matrix4f armMatrix, ModelPart armPart, ModelPart sleevePart, ModelPart handPart, float partialTick, Operation<Void> original) {
    *///?} else
    /*private static void helditemtweaks$moveItemWithArm(ItemInHandRenderer renderer, PlayerModel<?> model, LocalPlayer player, HumanoidArm arm, PoseStack poseStack, MultiBufferSource collector, int light, Matrix4f armMatrix, ModelPart armPart, ModelPart sleevePart, ModelPart handPart, float partialTick, Operation<Void> original) {*/
        boolean pushed = HeldItemHooks.punchyArm(poseStack, arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm, arm, false);
        //? if >=26.3 {
        original.call(renderer, model, state, player, arm, poseStack, collector, light, armMatrix, armPart, sleevePart, handPart, partialTick, handsState);
        //?} else if >=1.21.11 {
        /*original.call(renderer, model, state, player, arm, poseStack, collector, light, armMatrix, armPart, sleevePart, handPart, partialTick);
        *///?} else
        /*original.call(renderer, model, player, arm, poseStack, collector, light, armMatrix, armPart, sleevePart, handPart, partialTick);*/
        if (pushed) poseStack.popPose();
    }

    //? if >=26.3 {
    @Inject(method = "submitVanillaItem", at = @At("HEAD"))
    private static void helditemtweaks$transformItem(CallbackInfoReturnable<ItemDisplayContext> cir, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) ItemDisplayContext context, @Local(argsOnly = true) PoseStack poseStack, @Local(argsOnly = true) SubmitNodeCollector collector) {
        HumanoidArm arm = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
        HeldItemHooks.firstPerson(poseStack, stack, Platform.isOffhand(arm));
        HeldItemHooks.beginFade(collector, stack, Platform.isOffhand(arm));
    }

    @Inject(method = "submitVanillaItem", at = @At("RETURN"))
    private static void helditemtweaks$endFade(CallbackInfoReturnable<ItemDisplayContext> cir) {
        FadedSubmits.end();
    }
    //?} else if >=1.21.11 {
    /*@Inject(method = "renderItemInHandBase", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V", remap = true))
    *///?} else
    /*@Inject(method = "renderItemInHandBase", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", remap = true))*/
    //? if <26.3 {
    /*private static void helditemtweaks$transformItem(CallbackInfo ci, @Local(argsOnly = true) HumanoidArm arm, @Local(argsOnly = true) PoseStack poseStack) {
        HeldItemHooks.firstPerson(poseStack, HeldItemHooks.drawnStack(arm), Platform.isOffhand(arm));
    }
    *///?}

    //? if >=1.21.11 <26.3 {
    /*@Inject(method = "renderItemInHandBase", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V", remap = true))
    private static void helditemtweaks$beginFade(CallbackInfo ci, @Local(argsOnly = true) HumanoidArm arm, @Local(argsOnly = true) SubmitNodeCollector collector) {
        HeldItemHooks.beginFade(collector, HeldItemHooks.drawnStack(arm), Platform.isOffhand(arm));
    }

    @Inject(method = "renderItemInHandBase", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V", shift = At.Shift.AFTER, remap = true))
    private static void helditemtweaks$endFade(CallbackInfo ci) {
        FadedSubmits.end();
    }
    *///?}

    //? if <1.21.11 {
    /*@ModifyArg(method = "renderItemInHandBase", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", remap = true))
    private static MultiBufferSource helditemtweaks$beginFade(MultiBufferSource buffers, @Local(argsOnly = true) HumanoidArm arm) {
        return HeldItemHooks.beginFade(buffers, HeldItemHooks.drawnStack(arm), Platform.isOffhand(arm));
    }

    @Inject(method = "renderItemInHandBase", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", shift = At.Shift.AFTER, remap = true))
    private static void helditemtweaks$endFade(CallbackInfo ci) {
        FadedBuffers.end();
    }
    *///?}
    //?}
}
