package dev.deftu.helditemtweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;

//? if >=1.9 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.deftu.helditemtweaks.render.HeldItemHooks;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
//?}
//? if >=26.3 {
import net.minecraft.client.player.FirstPersonHandsAndItems;
//?} else if >=1.9 {
/*import net.minecraft.client.renderer.ItemInHandRenderer;
*///?} else {
/*import net.minecraft.client.render.ItemInHandRenderer;
*///?}

//? if >=26.3 {
@Mixin(FirstPersonHandsAndItems.class)
//?} else
/*@Mixin(ItemInHandRenderer.class)*/
public class UseDipMixin {
    //? if >=1.9 {
    @Shadow
    private float mainHandHeight;

    @Shadow
    private float offHandHeight;

    @ModifyExpressionValue(method = "itemUsed", at = @At(value = "CONSTANT", args = "floatValue=0.0"))
    private float helditemtweaks$softenDip(float dipped, InteractionHand hand) {
        boolean offhand = hand == InteractionHand.OFF_HAND;
        return HeldItemHooks.useDip(dipped, offhand ? this.offHandHeight : this.mainHandHeight, offhand);
    }
    //?}
}
