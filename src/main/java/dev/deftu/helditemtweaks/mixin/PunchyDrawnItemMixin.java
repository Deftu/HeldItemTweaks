package dev.deftu.helditemtweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

//? if >=1.9 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.helditemtweaks.platform.Platform;
import dev.deftu.helditemtweaks.render.HeldItemHooks;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.At;
//?}

@Pseudo
@Mixin(targets = "punchy.client.animation.PunchyAnimationManager", remap = false)
public class PunchyDrawnItemMixin {
    //? if >=1.9 {
    @ModifyReturnValue(method = "resolveRenderStack", at = @At("RETURN"))
    private static ItemStack helditemtweaks$rememberDrawnItem(ItemStack stack, Player player, HumanoidArm arm) {
        HeldItemHooks.drawing(stack, Platform.isOffhand(arm), null);
        return stack;
    }
    //?}
}
