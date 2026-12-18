package dev.deftu.helditemtweaks.mixin;

import dev.deftu.helditemtweaks.render.HeldItemHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.9 {
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.injection.Slice;
*///?}
//? if >=1.21.11 {
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
//?} else if >=1.9 {
/*import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
*///?}

// Age is 0 when the first person arm is posed, and that needs vanilla's angle
@Mixin(HumanoidModel.class)
public class IdleSwayMixin {
    //? if >=1.9 {
    @Unique
    private static final float helditemtweaks$REST_ROLL = 0.05F;

    @Shadow
    @Final
    public ModelPart rightArm;
    //?}

    //? if >=1.21.11 {
    @ModifyArg(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/AnimationUtils;bobModelPart(Lnet/minecraft/client/model/geom/ModelPart;FF)V"), index = 2)
    private float helditemtweaks$idleSway(ModelPart part, float age, float scale, @Local(argsOnly = true) HumanoidRenderState entity) {
        HumanoidArm arm = part == this.rightArm ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
        boolean offhand = arm != entity.mainArm;
        ItemStack stack = arm == HumanoidArm.RIGHT ? entity.rightHandItemStack : entity.leftHandItemStack;
    //?} else if >=1.9 {
    /*@ModifyArg(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/AnimationUtils;bobModelPart(Lnet/minecraft/client/model/geom/ModelPart;FF)V"), index = 2)
    private float helditemtweaks$idleSway(ModelPart part, float age, float scale, @Local(argsOnly = true) LivingEntity entity) {
    HumanoidArm arm = part == this.rightArm ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
    boolean offhand = arm != entity.getMainArm();
    ItemStack stack = entity.getItemInHand(offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
    *///?}
        //? if >=1.9 {
        float sway = age == 0.0F ? 1.0F : HeldItemHooks.idleSway(stack, offhand, entity);
        // Scaling the sway also pulls the arm in, so push it back out to where vanilla has it
        part.zRot += scale * (1.0F - sway) * helditemtweaks$REST_ROLL;
        return scale * sway;
    }
        //?} else {
        /*// Each pair is the right arm's sway while standing, then while aiming a bow
        @ModifyExpressionValue(
            method = "setupAnimation",
            at = {
                @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;cos(F)F", ordinal = 0),
                @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;cos(F)F", ordinal = 2),
                @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;sin(F)F", ordinal = 0),
                @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;sin(F)F", ordinal = 2)
            },
            slice = @Slice(from = @At(value = "CONSTANT", args = "floatValue=0.09F", ordinal = 0))
        )
        private float helditemtweaks$idleSway(float wave, float walkProgress, float walkSpeed, float age, float headYaw, float headPitch, float scale, Entity entity) {
            return age == 0.0F ? wave : wave * HeldItemHooks.idleSway(entity);
        }
        *///?}
}
