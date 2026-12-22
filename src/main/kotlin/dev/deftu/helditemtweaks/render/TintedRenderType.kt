//? if >=1.21.11 {
package dev.deftu.helditemtweaks.render

import org.joml.Vector4f

interface TintedRenderType {
    fun `helditemtweaks$getTint`(): Vector4f? = throw AssertionError()

    fun `helditemtweaks$setTint`(tint: Vector4f?): Unit = throw AssertionError()
}
//?}
