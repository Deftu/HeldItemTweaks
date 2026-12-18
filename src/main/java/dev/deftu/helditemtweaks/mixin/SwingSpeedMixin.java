package dev.deftu.helditemtweaks.mixin;

import dev.deftu.helditemtweaks.render.HeldItemHooks;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26.3 {
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//?} else if >=1.9 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Shadow;
*///?} else
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;*/

@Mixin(LivingEntity.class)
public abstract class SwingSpeedMixin {
    //? if >=26.3 {
    @ModifyArg(method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity$SwingState;startIfAble(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;I)Z"), index = 2)
    private int helditemtweaks$swingDuration(InteractionHand hand, SwingAnimation animation, int ticks) {
    //?} else if >=1.9 {
    /*@Shadow
    public InteractionHand swingingArm;

    @ModifyReturnValue(method = "getCurrentSwingDuration", at = @At("RETURN"))
    private int helditemtweaks$swingDuration(int ticks) {
    *///?} else {
    /*@ModifyReturnValue(method = "getArmSwingDuration", at = @At("RETURN"))
    private int helditemtweaks$swingDuration(int ticks) {
    *///?}
        LivingEntity self = (LivingEntity) (Object) this;
        if (!HeldItemHooks.changesSwing(self)) {
            return ticks;
        }

        //? if >=26.3 {
        return HeldItemHooks.swingDuration(ticks, self.getItemInHand(hand), hand == InteractionHand.OFF_HAND, self);
        //?} else if >=1.9 {
        /*return HeldItemHooks.swingDuration(ticks, self.getItemInHand(this.swingingArm != null ? this.swingingArm : InteractionHand.MAIN_HAND), this.swingingArm == InteractionHand.OFF_HAND, self);
        *///?} else
        /*return HeldItemHooks.swingDuration(ticks, self.getDisplayItemInHand(), false, self);*/
    }
}
