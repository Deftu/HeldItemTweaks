package dev.deftu.helditemtweaks.render

//? if >=1.9 {
import com.mojang.blaze3d.vertex.PoseStack
import org.joml.Quaternionf
//?} else
/*import com.mojang.blaze3d.platform.GlStateManager*/

object ItemPose {
    const val PIXEL = 1f / 16f
    private const val UPRIGHT = 90f
    private const val TO_RADIANS = (Math.PI / 180.0).toFloat()

    // Middle of a held item in the right hand, in pixels
    const val ITEM_PIVOT_X = 1.13f
    const val ITEM_PIVOT_Y = 3.2f
    const val ITEM_PIVOT_Z = 1.13f

    // The hand in the right arm's model, in pixels
    const val ARM_PIVOT_X = -6f
    const val ARM_PIVOT_Y = 11f

    //? if >=1.9 {
    // Render thread only
    private val rotation = Quaternionf()

    // Up on the item points forwards in third person, so turn the axes to make up mean up
    @JvmStatic
    fun applyThirdPerson(pose: PoseStack, transform: FloatArray, direction: Float) {
        turn(pose, rotation.rotationX(UPRIGHT * TO_RADIANS))
        apply(pose, transform, direction, 0f, 0f, 0f)
        turn(pose, rotation.rotationX(-UPRIGHT * TO_RADIANS))
    }

    private fun turn(pose: PoseStack, by: Quaternionf) {
        //? if >=26.3 {
        pose.rotate(by)
        //?} else
        /*pose.mulPose(by)*/
    }
    //?} else {
    /*// 1.8.9 turns and shrinks the item itself. Newer versions leave that to the item model.
    private const val FIRST_PERSON_YAW = 45f
    private const val FIRST_PERSON_SCALE = 0.4f

    // From this version's hand origin to where newer versions have it, in pixels
    private const val THIRD_PERSON_PIVOT_Y = 3f
    private const val THIRD_PERSON_PIVOT_Z = -3f
    private const val SNEAK_OFFSET = 3.25f

    fun enterFirstPerson() {
        GlStateManager.scalef(1f / FIRST_PERSON_SCALE, 1f / FIRST_PERSON_SCALE, 1f / FIRST_PERSON_SCALE)
        GlStateManager.rotatef(-FIRST_PERSON_YAW, 0f, 1f, 0f)
    }

    fun leaveFirstPerson() {
        GlStateManager.rotatef(FIRST_PERSON_YAW, 0f, 1f, 0f)
        GlStateManager.scalef(FIRST_PERSON_SCALE, FIRST_PERSON_SCALE, FIRST_PERSON_SCALE)
    }

    // Vanilla lowers the item for sneaking after this, so lower the pivot to match
    @JvmStatic
    fun applyThirdPerson(transform: FloatArray, sneaking: Boolean) {
        val pivotZ = THIRD_PERSON_PIVOT_Z - if (sneaking) SNEAK_OFFSET else 0f
        GlStateManager.rotatef(-90f, 1f, 0f, 0f)
        GlStateManager.rotatef(180f, 0f, 1f, 0f)
        GlStateManager.rotatef(UPRIGHT, 1f, 0f, 0f)
        apply(transform, 1f, 0f, pivotZ * PIXEL, -THIRD_PERSON_PIVOT_Y * PIXEL)
        GlStateManager.rotatef(-UPRIGHT, 1f, 0f, 0f)
        GlStateManager.rotatef(-180f, 0f, 1f, 0f)
        GlStateManager.rotatef(90f, 1f, 0f, 0f)
    }
    *///?}

    // The pivot is in blocks and already mirrored for the left hand
    @JvmStatic
    //? if >=1.9 {
    fun apply(pose: PoseStack, transform: FloatArray, direction: Float, pivotX: Float, pivotY: Float, pivotZ: Float) {
    //?} else {
    /*fun apply(transform: FloatArray, direction: Float, pivotX: Float, pivotY: Float, pivotZ: Float) {
    *///?}
        val x = direction * transform[3] * PIXEL + pivotX
        val y = transform[4] * PIXEL + pivotY
        val z = transform[5] * PIXEL + pivotZ
        val pitch = transform[6]
        val yaw = direction * transform[7]
        val roll = direction * transform[8]
        //? if >=1.9 {
        pose.translate(x, y, z)
        turn(pose, rotation.rotationXYZ(pitch * TO_RADIANS, yaw * TO_RADIANS, roll * TO_RADIANS))
        pose.scale(transform[0], transform[1], transform[2])
        pose.translate(-pivotX, -pivotY, -pivotZ)
        //?} else {
        /*GlStateManager.translatef(x, y, z)
        GlStateManager.rotatef(pitch, 1f, 0f, 0f)
        GlStateManager.rotatef(yaw, 0f, 1f, 0f)
        GlStateManager.rotatef(roll, 0f, 0f, 1f)
        GlStateManager.scalef(transform[0], transform[1], transform[2])
        GlStateManager.translatef(-pivotX, -pivotY, -pivotZ)
        *///?}
    }
}
