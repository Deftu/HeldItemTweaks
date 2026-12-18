package dev.deftu.helditemtweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.deftu.helditemtweaks.render.HeldItemHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26.3 {
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
//?} else if >=1.9 {
/*import net.minecraft.client.renderer.ItemInHandRenderer;
*///?} else {
/*import net.minecraft.client.render.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Shadow;
*///?}

// Everything in these methods is multiplied by a sine, so scaling the sines scales the whole swing
//? if >=26.3 {
@Mixin(FirstPersonHandsAndItemsRenderer.class)
//?} else
/*@Mixin(ItemInHandRenderer.class)*/
public class SwingSizeMixin {
    //? if >=1.21.11 {
    @Unique
    private static final String helditemtweaks$SIN = "Lnet/minecraft/util/Mth;sin(D)F";
    //?} else {
    /*@Unique
    private static final String helditemtweaks$SIN = "Lnet/minecraft/util/Mth;sin(F)F";
    *///?}

    //? if <1.9 {
    /*@Shadow
    private ItemStack itemInHand;
    *///?}

    //? if >=26.4 {
    /*@ModifyExpressionValue(method = {"applyArmSwing", "positionArmPreSwing", "applyItemArmAttackTransform", "swingArmWithItem", "submitOneHandedMap", "submitTwoHandedMap"}, at = @At(value = "INVOKE", target = helditemtweaks$SIN))
    *///?} else if >=1.21.11 {
    @ModifyExpressionValue(method = {"renderPlayerArm", "applyItemArmAttackTransform", "swingArm", "renderOneHandedMap", "renderTwoHandedMap"}, at = @At(value = "INVOKE", target = helditemtweaks$SIN))
    //?} else if >=1.9 {
    /*@ModifyExpressionValue(method = {"renderPlayerArm", "applyItemArmAttackTransform", "renderOneHandedMap", "renderTwoHandedMap"}, at = @At(value = "INVOKE", target = helditemtweaks$SIN))
    *///?} else
    /*@ModifyExpressionValue(method = {"renderHand", "applyArmSwing", "applyFirstPersonTransform", "renderMap"}, at = @At(value = "INVOKE", target = helditemtweaks$SIN))*/
    private float helditemtweaks$scaleSwing(float sine) {
        //? if >=1.9 {
        return sine * HeldItemHooks.swingSize();
        //?} else
        /*return sine * HeldItemHooks.swingSize(this.itemInHand);*/
    }

    //? if >=1.9 && <1.21.11 {
    /*// The other sines in here shake crossbows, bows and tridents while they're drawn
    @ModifyExpressionValue(method = "renderArmWithItem", at = {
        @At(value = "INVOKE", target = helditemtweaks$SIN, ordinal = 1), @At(value = "INVOKE", target = helditemtweaks$SIN, ordinal = 2), @At(value = "INVOKE", target = helditemtweaks$SIN, ordinal = 3),
        @At(value = "INVOKE", target = helditemtweaks$SIN, ordinal = 6), @At(value = "INVOKE", target = helditemtweaks$SIN, ordinal = 7), @At(value = "INVOKE", target = helditemtweaks$SIN, ordinal = 8)
    })
    private float helditemtweaks$scaleItemSwing(float sine) {
        return sine * HeldItemHooks.swingSize();
    }
    *///?}
}
