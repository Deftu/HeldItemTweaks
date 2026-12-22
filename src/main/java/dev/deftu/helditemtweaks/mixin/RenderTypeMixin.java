//? if >=1.21.11 {
package dev.deftu.helditemtweaks.mixin;

import dev.deftu.helditemtweaks.render.TintedRenderType;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26.2 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
//?} else {
/*import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}
//? if >=26.3 {
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
//?} else if >=26.2 {
/*import com.mojang.blaze3d.buffers.GpuBufferSlice;
*///?}

@Mixin(RenderType.class)
public class RenderTypeMixin implements TintedRenderType {
    //? if >=26.2 {
    @Shadow
    @Final
    private RenderSetup state;
    //?}

    @Unique
    @Nullable
    private Vector4f helditemtweaks$tint;

    @Override
    @Nullable
    public Vector4f helditemtweaks$getTint() {
        return this.helditemtweaks$tint;
    }

    @Override
    public void helditemtweaks$setTint(@Nullable Vector4f tint) {
        this.helditemtweaks$tint = tint;
    }

    //? if >=26.2 {
    @ModifyReturnValue(method = "writeDynamicTransforms", at = @At("RETURN"))
    private GpuBufferSlice helditemtweaks$applyTint(GpuBufferSlice original, Matrix4f modelView) {
        if (this.helditemtweaks$tint == null) return original;
        Matrix4f texture = this.state.textureTransform.createMatrix();
        return RenderSystem.getDynamicUniforms().writeTransform(modelView, this.helditemtweaks$tint, new Vector3f(), texture);
    }
    //?} else {
    /*@ModifyArg(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4fc;Lorg/joml/Vector4fc;Lorg/joml/Vector3fc;Lorg/joml/Matrix4fc;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"), index = 1)
    private Vector4fc helditemtweaks$applyTint(Vector4fc original) {
        return this.helditemtweaks$tint == null ? original : this.helditemtweaks$tint;
    }
    *///?}
}
//?}
